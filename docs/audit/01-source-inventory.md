# 01 — Source inventory

Source root: `F:\Projects\OpenArcadium\src\main\java` (read-only audit).
Machine data: [`data/summary.json`](data/summary.json), [`data/files.json`](data/files.json),
[`data/packages.json`](data/packages.json), [`data/boundaries.json`](data/boundaries.json).

## 1.1 Headline numbers

| Metric | Value |
|---|---|
| Java files | **314** |
| Lines (editor numbering) | **38,099** |
| Non-blank lines | **30,921** |
| Blank lines | 7,178 (19 %) |
| Packages | 62 |
| Module implementations | **39** |
| Mixin / accessor classes | **39** (14 accessors + 25 mixins) |
| `@EventTarget` handler methods | **65** (in 36 classes) |
| Settings (Property instances) | **264** |
| Largest files | `HUD.java` 3,038 · `NeverloseMenu.java` 1,685 · `I18n.java` 1,442 · `Rage.java` 965 · `BossAndThreatTracker.java` 825 |

> **Line-count caveat (finding B-19).** Counting line numbers in this tree is unreliable unless the
> parse is fixed: 168 of 314 files use `\r\r\n` (CR CR LF) endings, so tools that split on lone `\r`
> report up to 2× the editor-visible count — `Get-Content`/`Select-String` on `Rage.java` report
> 1,905 while the file has 965 lines. Seven files are additionally blank-padded (`Zomrat.java` is
> 54 % blank). **All line citations in these documents use editor numbering** (what VS Code and the
> `read` tool show). When copying this source into the new tree, normalise line endings as a
> separate whitespace-only commit so later references are stable.

## 1.2 Boundaries (first three package segments) — 25 units

| Boundary | Files | Lines | Classes | Character |
|---|---|---|---|---|
| `zomrat.clientother.module` | 42 | 8,139 | 44 | 39 modules + `Module`/`ModuleManager`/`Description` |
| `zomrat.clientvisual.ui` | 29 | 7,147 | 32 | Neverlose menu, account mgr, proxy mgr, click GUI |
| `dev.vonrommel.org` | 32 | 3,987 | 38 | FisProxy integration (legacy) |
| `zomrat.clientother.zombies` | 37 | 3,468 | 43 | Detection engine, detectors, data, databases |
| `zomrat.clientmain.mixin` | 39 | 2,699 | 39 | All mixins + accessors |
| `zomrat.clientother.util` | 14 | 2,516 | 16 | `ZombiesInfoHelper`, `TeamUtil`, text, network |
| `zomrat.clientvisual.capes` | 14 | 2,334 | 18 | Cape/skin subsystem + vendored utils |
| `zomrat.clientmisc.event` | 35 | 1,008 | 34 | EventManager, 24 event types, 4 base types |
| `zomrat.clientvisual.font` | 5 | 980 | 6 | Font manager + atlas renderers |
| `zomrat.clientvisual.skins` | 11 | 906 | 14 | 3D skin layers, model accessors |
| `zomrat.clientother.management` | 10 | 691 | 11 | Rotation/Blink/Lag/Delay/Float/PlayerState |
| `zomrat.clientvisual.render` | 3 | 682 | 5 | `RenderUtil`, ColorUtil, etc. |
| `zomrat.clientvisual.shaders` | 9 | 665 | 9 | Glow/Outline/Gaussian/Bloom/Shader/ShaderUtil |
| `zomrat.clientother.property` | 10 | 607 | 10 | Property base + 9 property types |
| `zomrat.clientmisc.config` | 3 | 568 | 3 | `Config`, `GuiConfig`, `ConfigManager` |
| `zomrat.clientmisc.aiassistant` | 4 | 499 | 4 | AI assistant, `AiGameTracker` |
| `zomrat` | 1 | 340 | 1 | `Zomrat.java` (bootstrap + wiring) |
| `zomrat.clientmisc.cosmetics` | 1 | 322 | 2 | `CosmeticsManager` |
| `zomrat.clientmisc.backend` | 3 | 174 | 5 | `WebClient`, `WsClient`, `NativeGuard` facade |
| `zomrat.clientmain.init` | 2 | 146 | 2 | `FMLLoadingPlugin`, `Initializer` |
| `zomrat.clientmisc.enums` | 4 | 75 | 4 | Blink/Delay/Float/ChatColors enums |
| `org.slf4j.impl` | 3 | 69 | 3 | Vendored SLF4J binding |
| `zomrat.clientother.component` | 1 | 51 | 1 | — |
| `zomrat.clientmisc.chineseinputfix` | 1 | 17 | 1 | — |
| `zomrat.clientmisc.data` | 1 | 9 | 1 | — |

## 1.3 Module census (39 files, 264 settings)

Machine data: [`data/module-inventory.tsv`](data/module-inventory.tsv).

Default-enabled (8): `HUD`, `DroppedPowerUpESP`, `BabyZombieWarning`, `FullBright`,
`LastMobWarning`, `ClientTheme`, `HologramFixer`, `SkinLayers3D`.

Largest: `Rage` (86 settings, 965 lines), `HUD` (43 settings, 3,038 lines), `Radar` (14),
`ClientTheme` (12), `Chams` (11), `SkinLayers3D` (10), `ViewModel` (10).

Entity-scanning modules (must be rewritten against `EntityTracker`): `ESP` (2 sites),
`AutoRevive`, `BabyZombieWarning`, `DownedESP`, `DroppedPowerUpESP`, `KillEffect` (`contains`),
`Rage`, `SkinLayers3D`.

Listener-free modules (no `@EventTarget`; they act through mixins or utility calls only — the
migration must not assume "no handler ⇒ no work"): `AiAssistant`, `ChatBypass`, `ClientTheme`,
`FreeLook`, `GuiModule`, `HurtColor`, `ItemPhysics`, `NameHider`, `NoHurtCam`, `SkinLayers3D`,
`ViewClip`, `ViewModel`.

Setting type distribution: `BooleanProperty` 107, `FloatProperty` 90, `IntProperty` 25,
`ModeProperty` 11, `ColorProperty` 10, `PercentProperty` 5, `TextProperty` 1.

## 1.4 Mixin census (39 files)

| Group | Count | Files |
|---|---|---|
| Accessor / invoker interfaces | 14 | `IAccessorC03PacketPlayer`, `IAccessorC0DPacketCloseWindow`, `IAccessorEntity`, `IAccessorEntityLivingBase`, `IAccessorEntityPlayer`, `IAccessorEntityRenderer`, `IAccessorGuiChat`, `IAccessorGuiScreen`, `IAccessorItemSword`, `IAccessorKeyBinding`, `IAccessorMinecraft`, `IAccessorPlayerControllerMP`, `IAccessorRenderManager` |
| Behaviour mixins | 25 | `MixinAbstractClientPlayer`, `MixinEntity`, `MixinEntityLivingBase`, `MixinEntityPlayer`, `MixinEntityPlayerSP`, `MixinEntityRenderer`, `MixinFontRenderer`, `MixinGuiIngame`, `MixinGuiIngameForge`, `MixinGuiMainMenu`, `MixinGuiPlayerTabOverlay`, `MixinGuiScreen`, `MixinItemRenderer`, `MixinItemStack`, `MixinKeyBinding`, `MixinLayerCape`, `MixinMinecraft`, `MixinNetworkManager`, `MixinNetworkPlayerInfo`, `MixinPlayerControllerMP`, `MixinRenderEntityItem`, `MixinRenderGlobal`, `MixinRenderManager`, `MixinRenderPlayer`, `MixinRendererLivingEntity`, `MixinVisGraph` |

Injection density: `MixinEntityRenderer` alone carries 8 `@Inject` + 10 `@Redirect` +
2 `@ModifyConstant` + 1 `@ModifyVariable` (21 sites, all per-frame). Two `@Overwrite`s exist
(`MixinLayerCape.doRenderLayer`, `MixinRenderEntityItem.doRender`) — both are compatibility
hazards with other mods and both swallow state restoration in places.

## 1.5 Event handler distribution (65 methods)

| Event | Handlers | Frequency | Thread |
|---|---|---|---|
| `Render3DEvent` | 15 | per frame | client render |
| `UpdateEvent` | 12 | per tick | client |
| `PacketEvent` | 10 | per packet | **Netty** for RECEIVE |
| `TickEvent` | 9 | **2× per tick** (PRE+POST) | client |
| `Render2DEvent` | 5 | per frame | client render |
| `RenderLivingEvent` | 3 | per rendered entity per frame | client render |
| `AttackEvent`, `MoveInputEvent` | 2 each | per action | client |
| `PlayerUpdateEvent`, `KeyEvent`, `ResizeEvent`, `LoadWorldEvent`, `LeftClickMouseEvent`, `RightClickMouseEvent`, `EntityJoinWorldEvent` | 1 each | per action | client |

Priority spread: 61 `NORMAL`, 2 `HIGHEST`, 1 `HIGH`, 1 `LOWEST`.
Data: [`data/event-handlers.tsv`](data/event-handlers.tsv).

## 1.6 Resources and binary artifacts

| Path | Size | Note |
|---|---|---|
| `src/main/resources/assets/zomrat/fonts/misans_cn/*` | ~81 MB (10 TTFs) | CJK faces loaded at runtime |
| `assets/zomrat/fonts/misams/misans/*` | ~2.2 MB | Latin faces |
| `assets/zomrat/shaders/*` | 9 files | blur/down/up/glass/bloom/roq/rq |
| `assets/fisproxygui/lang/*` | EN + ZH | FisProxy GUI strings |
| `assets/zomrat/ai/system_prompt.md` | 5.3 KB | AI assistant prompt |
| `src/main.7z` | 46 MB | source archive, unreferenced by the build |
| `src/main/java/zomrat/clientmisc/backend/NativeGuard.class` | 1,936 B | **foreign binary**, see §03.6 |

The shipped jar is 58 MB, dominated by fonts. Font loading strategy is a real cost on startup and
in VRAM; it is in scope for Phase 6 but was not profiled (§07.9).

## 1.7 External dependencies actually imported

`net.minecraft` 622 imports · `java.util` 324 · `org.spongepowered` 154 · `net.minecraftforge` 79 ·
`org.lwjgl` 71 · `java.io` 53 · `java.awt` 53 · `java.nio` 29 · `com.google` (gson) 28 ·
`org.apache` 7 (bcel, logging) · `javax.vecmath` 3.

No JSON library beyond Gson, no web framework, no modern rendering library. This matches the
target: LWJGL 2 + Minecraft 1.8.9 APIs only.
Full table: [`data/external-imports.tsv`](data/external-imports.tsv).
