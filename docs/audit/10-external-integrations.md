# 10 — External integrations

Spec §10 requires that these are audited, kept separate and **not deleted**, and that their public
API is preserved until dependencies are migrated.

## 10.1 FisProxy (`dev.vonrommel.org`)

| Fact | Value |
|---|---|
| Files | 32 (3,987 lines) — the largest external boundary |
| Entry points | `FisProxyMod`, `FisProxyConfig`, `FisProxyManager`, `Client`, `McServerHelper`, `NodePingService`, `GuiProxyManager`, `GuiSetProxyToken` |
| Transport | `HttpURLConnectionTransport` (blocking HTTP) with HMAC signing (`Hmac`, `internal/`) |
| Client-side deps | `clientvisual.ui.proxymanager.gui` (11 imports), `MixinGuiMainMenu` (`actionPerformed` → `FisProxyConfig.getInstance()`) |
| Assets | `assets/fisproxygui/lang/{en_US,zh_CN}.lang` |

**Audit findings:**

- It is a self-contained SDK with its own `Client`/`options/model/exception` layers; it does not
  reference client internals (dependency direction is client → FisProxy only). That is good.
- All calls are **blocking HTTP**. They are currently reached only from user actions (opening the
  proxy GUI, pressing the button), not from render/tick — verified for `MixinGuiMainMenu`
  (`actionPerformed`, not `drawScreen`). This must remain a hard rule: **no FisProxy call from a
  render or tick callback**.
- It performs real network I/O and reads/writes its own config; it must not be initialised during
  the render-thread `Zomrat.init()` hot path.

**Decision:** keep it, move it verbatim to `dev.m1ckey.zombies.integration.fisproxy` in Phase 7
(last), preserve every public signature, and keep its `dev.vonrommel` package until the UI is
migrated (moving the package is a mechanical rename with an import update, not a rewrite).

## 10.2 Cosmetics and capes

| Fact | Value |
|---|---|
| `CosmeticsManager` | 1 file, 322 lines; singleton; used by **4 mixins** (`MixinAbstractClientPlayer`, `MixinNetworkPlayerInfo`, `MixinLayerCape`, and the skin layer renderer) |
| `clientvisual.capes/**` | 14 files, 2,334 lines incl. vendored utils |
| `clientvisual.skins/**` | 11 files, 906 lines (3D skin layers, model accessors) |

`CosmeticsManager.getInstance().getCustomSkin(name)` is called from **render-path mixins per player
per frame**. Any per-call work (map lookups, string building, texture lookup misses) is therefore
per-frame. Audit of its internals is deferred to Phase 6, but the contract is established here:
`getCustomSkin/getCustomCape/getCustomSkinType` must be **O(1) cached lookups** with no allocation on
a miss path, or the mixin call sites must be cached.

## 10.3 Authentication and licensing — `NativeGuard` / `WebClient`

This is the area where the spec explicitly forbids silent changes, so the facts are stated plainly.

| Fact | Evidence |
|---|---|
| `NativeGuard.java` is an **offline facade** over `WebClient` (22 methods, no native code) | `NativeGuard.java:3-28` |
| `WebClient` is a **local-only** implementation: `API_BASE = "offline://zomrat"`; config read/write under `<mcDataDir>/config/zomrat/` | `WebClient.java:17-20, 52-65, 101-110` |
| Session bootstrap sets `isLoggedIn = true` and `validationToken = 0x1337BEEF` | `WebClient.java:40-48`, called from `MixinMinecraft.java:56,77` |
| `Module.toggle()` **deliberately throws NPE** when `getValidationToken() == 0` | `Module.java:66-69` |
| The stray `NativeGuard.class` (`arcadium/auth/NativeGuard`, native DLL loader) is **not referenced and not packaged** | §03.6 |
| The shipped jar contains the remapped facade, not the binary | jar entry inspection |

**What this means:** the authentication surface in *this source* already has no remote dependency and
no native component. The `Module.toggle()` token check is the only live enforcement point, and it
passes because `initSession()` ran at startup.

**Migration rules:**

1. **Do not delete the gate and do not silently bypass it.** It is licensing behaviour, and removing
   it is a product decision for the owner (M1CK3Y), not an implementation detail of a refactor.
2. Wrap it behind `integration/auth/AuthService` with the same semantics:
   `isSessionValid()`, `validationToken()`, `onToggleGate()`. The module lifecycle calls the service;
   the service delegates to `WebClient`/`NativeGuard` unchanged in Phase 1–6.
3. **Do not copy `NativeGuard.class`** into the new tree. It is a foreign binary with a different
   internal class name that loads `arcadium_guard.dll`; keeping it would be a supply-chain risk with
   zero benefit. Record its removal in `CHANGELOG.md` (it is dead in this build).
4. If a real native guard is reintroduced later, it belongs behind the same `AuthService` interface
   with a documented trust boundary — not inline in `Module.toggle()`.

## 10.4 AI assistant (`clientmisc.aiassistant`, 4 files, 499 lines)

- `AiGameTracker` registers on the bus and handles `PacketEvent`; its summary methods
  (`getThreatSummary`, `getTeammatesSummary`) are called **only** by `AiContextHelper`.
- `AiContextHelper` is **not referenced anywhere** (grep: definition only) → the whole AI context
  path is currently dead, and with it the only consumer of `ZombiesDetectionEngine.getPrimaryTarget()`
  and `hudData.indicatorTargets`.
- `AiClient` performs network calls and **does** use `mc.addScheduledTask` (`AiClient.java:51`) —
  i.e. it already respects the main-thread rule. That is the pattern the packet path should follow.

**Decision:** keep the module and the tracker, but in Phase 3/7 either (a) wire `AiContextHelper`
into a real feature, or (b) remove the dead path with the owner's explicit approval. Do not delete it
silently, and do not count its absence as an optimisation win.

## 10.5 Account manager (`clientvisual.ui.accountmanager`, 10 files)

- `AccountManager.load()` walks a directory (default `C:\arc.yuzaki.xyz\Acc`) and parses JSON.
- It is called from `MixinGuiMainMenu.drawScreen` RETURN → **per frame on the main menu** (F-14).
- `GuiAccountManager` imports `GaussianBlurShader` and `BloomShader` but **never calls** them
  (part of the dead-shader finding).

**Decision:** preserve the feature, move `load()` to screen-open / explicit refresh with a dirty
flag, and delete the dead shader imports.

## 10.6 Integration rules for the migration

1. Integrations live under `integration/<name>/` and depend **only** on `core/` and `util/`.
2. No integration type may appear in `game/`, `render/` or `module/` public APIs.
3. No new runtime dependency may be added for an integration (spec §17.8). HTTP stays on
   `HttpURLConnection`; JSON stays on Gson.
4. Every integration keeps its existing public API until its last consumer is migrated; removals are
   recorded in `CHANGELOG.md` with the consumer that made them dead.
5. Network or disk work never runs on the render thread or on the Netty thread.
