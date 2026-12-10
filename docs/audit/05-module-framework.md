# 05 — Module, setting and configuration framework

Files: `clientother/module/Module.java` (112 lines), `ModuleManager.java` (66),
`Description.java`, `clientother/property/**` (10 files, 1,014 lines),
`clientmisc/config/{Config,GuiConfig}.java`. Bootstrap: `Zomrat.java:92-315`.

## 5.1 `Module` — the whole API

| Member | Behaviour | Note |
|---|---|---|
| `name` | display name, e.g. `"ClickGUI"`, `"Fullbright"` | **used as the config key** (§5.4) |
| `enabled` / `defaultEnabled` | state / initial state | constructor arg #2 |
| `key` / `defaultKey` | bind, default `0` | constructor always sets `key = 0`; real binds come from config |
| `hidden` / `defaultHidden` | hide from menu | constructor arg #3 |
| `hold` | momentary toggle | persisted, not in constructor |
| `onEnabled()` / `onDisabled()` | lifecycle hooks | **do not touch the event bus** |
| `verifyValue(String)` | called when a property changes | used by a few modules |
| `getSuffix()` | HUD suffix array | allocates per call |
| `getDescription()` | static lookup via `Description` | |
| `toggle()` | flips and plays sound | **contains a deliberate NPE if `NativeGuard.getValidationToken() == 0`** (`:66-69`) |

There is **no** lifecycle contract beyond `onEnabled`/`onDisabled`, no category, no event
subscription, and no cleanup hook.

## 5.2 `ModuleManager` — 66 lines

- `LinkedHashMap<Class<?>, Module> modules` — insertion-ordered, keyed by class.
- `getModule(String)` — linear `stream().filter(...).findFirst()`; not on a hot path.
- `getModule(Class)` — O(1) map get; used by **mixins on hot paths** (e.g.
  `MixinGuiIngameForge.renderCrosshairs` every frame).
- `onKey(KeyEvent)` — iterates **all** modules per key event.
- `onTick(TickEvent)` — plays the deferred click sound and releases hold-mode binds; iterates all
  modules every tick.
- `playSound()` — a deferred-sound flag, read on the next tick.

`items` are registered in `Zomrat.init()` **by hand** (`Zomrat.java:135-215`, 39 `put` calls);
`XRay` is the only commented-out module and has no source file, so **no dead module files exist**.

## 5.3 Setting system (264 settings)

```
Property<T>                         name, default(type), value, validator, visibleChecker, owner
├── BooleanProperty    107          read/write via getAsBoolean/addProperty
├── FloatProperty       90
├── IntProperty         25
├── ModeProperty        11          string[] modes, index-valued
├── ColorProperty       10
├── PercentProperty      5
└── TextProperty         1
```

Key facts:

- The property's **`name` is the serialization key** (`BooleanProperty.write` →
  `jsonObject.addProperty(this.getName(), ...)`, `read` → `jsonObject.get(this.getName())`).
- `visibleChecker` is a `BooleanSupplier` evaluated by the UI — **settings visibility is data, not
  UI code**; it must be preserved or the GUI loses its conditional rows.
- `setValue` runs an optional `Predicate` validator and then calls `owner.verifyValue(name)`.
- `Property.owner` is a `Module` reference → this is cycle **C1** (§02.2).
- `PropertyManager.properties` is a `LinkedHashMap<Class<?>, ArrayList<Property<?>>>` populated once
  at startup by reflection over each module's declared fields (`Zomrat.java:217-251`).

## 5.4 Configuration — keys and ordering (this is the compatibility contract)

`Config.save()` writes, per module:

```json
"<module display name>": {
  "toggled": true, "key": 0, "hidden": false, "hold": false,
  "<Setting 1 name>": <value>, "<Setting 2 name>": <value>, ...
}
```

Storage: `<mcDataDir>/config/zomrat/<name>.json` via `WebClient.uploadConfig/downloadConfig`
(`WebClient.java:52-65`, `:101-110`). Despite the "Local config" chat text and the `WebClient`
name, **there is no network I/O** — it is a local file.

**Therefore the compatibility contract is:**

> A setting survives migration iff the module's **display name** and the setting's **name string**
> are unchanged.

Consequences the migration must respect (spec §17.11/§17.12):

1. Do **not** rename module display names or setting names. `Fullbright` (not `FullBright`),
   `ClickGUI` (module `GuiModule`), `Rage Indicator`, `Animations`, … are all live keys.
2. The class→module mapping is *not* persisted, so classes may be renamed/moved freely **provided
   the display name and setting names survive**.
3. If a module must be split (e.g. `HUD`), keep the original display name on the module that owns
   the settings, or ship a config migration that rewrites the JSON.
4. Defaults must not change (spec §17.12). The 8 default-on modules are listed in §01.3.

**Load ordering** (`Zomrat.init`): managers → font → services registered → modules constructed and
registered → property reflection → `Config.load()` → friends/targets → `GuiConfig.init()` →
shutdown hook. So during `Config.load()`, `module.setEnabled(...)` is called **after** all modules
are already subscribed to the event bus — i.e. `onEnabled()` runs against a fully built client,
but the bus cannot react to the state change because there is no subscription lifecycle (§04.5 E-1).
Also note `Config.load()` calls `hud.clampAllToSafetyZone(...)` directly
(`Config.java:189-195`), hard-wiring config to one module.

## 5.5 Module inventory and migration classification (39)

Classification: **KEEP** = port with minimal adaptation · **REFACTOR** = keep behaviour, rework
internals/wiring · **REIMPLEMENT** = rebuild the implementation, preserve the feature ·
**REMOVE** = delete (none qualify — no dead module file was found).

| Module | Settings | Handlers | Scan sites | Class |
|---|---|---|---|---|
| HUD | 43 | Packet, Render2D | 2 (`contains` via TeamUtil) | **REIMPLEMENT** (split into HUD shell + widgets; 3,038 lines) |
| Rage | 86 | MoveInput, Update | 1 (stream over world) | **REIMPLEMENT** (targeting pipeline; O(k·n) LastMob use, §08.5) |
| ESP | 2 | Render2D, Render3D, Resize | 2 (stream over world) | **REIMPLEMENT** (projection + outline path, §07) |
| NameTags | 5 | EntityJoinWorld, Packet, Render3D, Tick | via `TeamUtil` sort | REFACTOR |
| FreeCam | 6 | 6 events | — | REFACTOR |
| Radar | 14 | Render2D | via `TeamUtil` sort | REFACTOR (entity source → `EntityTracker`) |
| BulletTrails | 3 | Render3D, Update | — | REFACTOR |
| DroppedPowerUpESP | 2 | Packet, Render3D, Tick | 1 (world scan on tick) | REFACTOR (default-on; → `EntityTracker`) |
| BabyZombieWarning | 0 | Render3D | 1 (world scan) | REFACTOR (default-on; → `EntityTracker`) |
| Chams | 11 | RenderLiving | — | REFACTOR |
| VisualAntiAim | 7 | RenderLiving, Update | — | REFACTOR |
| HighLight | 6 | Render3D | — | REFACTOR |
| FullBright | 1 | Tick | — | **KEEP** (rename-free; display name `Fullbright`) |
| NameHider | 2 | — | — | **KEEP** (mixin-driven) |
| JumpCircles | 3 | Render3D, Update | — | REFACTOR |
| ChatBypass | 1 | — | — | **KEEP** |
| Crosshair | 8 | Attack, Render2D | — | REFACTOR |
| LastMobWarning | 2 | Render3D | via tracker | REFACTOR (default-on; consumes cached last mob) |
| TargetMarker | 4 | Render3D | — | REFACTOR |
| BreadCrumbs | 2 | Render3D, Update | — | REFACTOR |
| AutoRevive | 0 | Update | 1 (`playerEntities`) | REFACTOR |
| ClientTheme | 12 | — | — | **KEEP** (theme values consumed by UI) |
| Ambience | 3 | Packet, Render3D, Update | — | REFACTOR |
| MotionCamera | 2 | Update | — | REFACTOR |
| KillEffect | 4 | Attack, Update | 1 (`contains`) | REFACTOR (→ `EntityTracker`) |
| DownedESP | 0 | Render3D | 1 (`playerEntities`) | REFACTOR |
| HologramFixer | 2 | Packet | — | **KEEP** (default-on) |
| SkinLayers3D | 10 | — | 1 (`playerEntities`, toggle only) | **KEEP** |
| FreeLook | 2 | — | — | **KEEP** |
| ViewClip | 0 | — | — | **KEEP** |
| GuiModule (`ClickGUI`) | 0 | — | — | **KEEP** (opens the preserved menu) |
| PerspectiveFollowing | 1 | Update | — | **KEEP** |
| FlameTrail | 3 | Update | — | REFACTOR |
| GhostTeammates | 1 | RenderLiving | — | REFACTOR |
| HurtColor | 3 | — | — | **KEEP** |
| NoHurtCam | 1 | — | — | **KEEP** |
| ViewModel | 10 | — | — | **KEEP** |
| AiAssistant | 1 | — | — | **KEEP** (depends on `AiGameTracker`; see §10.4) |
| ItemPhysics | 1 | — | — | **KEEP** (mixin-driven) |

Totals: **REIMPLEMENT 3 · REFACTOR 17 · KEEP 19 · REMOVE 0.**
`KEEP` still requires the lifecycle change (subscribe on enable), but no behavioural rewrite.

## 5.6 Defects found in this framework

| ID | Defect | Evidence |
|---|---|---|
| B-14 | `Module.toggle()` deliberately throws NPE when the auth token is 0 | `Module.java:66-69` |
| M-1 | Enabled state is not connected to the event bus at all | `Module.java:54-63` |
| M-2 | Config keys are display names; nothing enforces stability | `Config.java:262` |
| M-3 | `Config.load()` reaches into `HUD` by type and calls `clampAllToSafetyZone` | `Config.java:189-195` |
| M-4 | `getSuffix()` allocates a new array per call (called from HUD/menu rendering) | `Module.java:46-48` |
| M-5 | `ModuleManager.getModule(String)` streams the whole map | `ModuleManager.java:20-22` |
| M-6 | `hold` mode is only released on `TickEvent.PRE`; a hold module enabled while a key is already down stays enabled | `ModuleManager.java:57-63` |
| M-7 | No categories exist, yet the UI groups modules with hardcoded lists | `NeverloseMenu.java:131-155` |

## 5.7 Target design (Phases 1 and 5)

```
dev.m1ckey.zombies.module
├── Module.java            name, description, category, enabled, keybind, settings, subscriptions
├── ModuleManager.java     registration, category index, keybind dispatch, config integration
├── Category.java          enum (Combat, Render, Player, World, Misc) — new, UI reads it
├── combat/ render/ player/ world/ misc/
dev.m1ckey.zombies.setting
├── Setting.java           name (frozen), value, validator, visibility, serializer
└── impl/ BooleanSetting, FloatSetting, IntSetting, ModeSetting, ColorSetting, PercentSetting, TextSetting
```

Rules:

1. `Setting.name` is **frozen**; add a `legacyName` only if a rename is unavoidable, and migrate the
   JSON on load (documented in `CHANGELOG.md`).
2. `Module` gains `onEnable/onDisable` **and** `Subscription` management; `setEnabled` becomes the
   single point that subscribes/unsubscribes (§04.6).
3. `Category` is **new** (spec assumed it existed). The UI's hardcoded lists are replaced by
   category queries; the visual page layout is preserved (§09 of the brief).
4. `Property.owner` is replaced by `SettingOwner` in `setting/` to cut cycle C1.
5. No compatibility shim after Phase 7: the legacy `Module`/`Property` types are deleted once all
   39 modules and the UI are migrated (spec §16 Phase 7).

## 5.8 Validation for Phase 5

| Checkpoint | Test | Pass criteria |
|---|---|---|
| P5-1 | Golden config test: save with the legacy client, load with the new one, re-save, diff | **JSON keys and values identical**, ignore key order |
| P5-2 | Setting count parity per module | 264 total, per-module counts match §01.3 |
| P5-3 | Default state parity | 8 modules default-on, same names |
| P5-4 | Keybind parity | binds round-trip through save/load |
| P5-5 | Lifecycle test | disable → 0 event invocations; enable → expected count |
| P5-6 | UI smoke test | every module row renders, every setting is reachable, conditional visibility unchanged |
