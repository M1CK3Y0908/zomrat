# 06 — Mixin layer audit

39 classes: 14 accessor/invoker interfaces + 25 behaviour mixins.
Config: `mixins.zomrat.json` declares **no mixin list**; `FMLLoadingPlugin` registers every class in
the package by classpath scan (see §03.3). There is **no access transformer**; all private-member
access goes through the 13 accessors.

Injection counts below were cross-checked against every source file; target descriptors were
resolved through the generated refmap (`build/classes/java/main/mixins.zomrat.refmap.json`).

## 6.1 Full inventory

| # | Class | Target | Injections | Thread | Dispatches |
|---|---|---|---|---|---|
| 1 | `IAccessorC03PacketPlayer` | `C03PacketPlayer` | Accessor `onGround` | — | — |
| 2 | `IAccessorC0DPacketCloseWindow` | `C0DPacketCloseWindow` | Accessor `windowId` | — | — |
| 3 | `IAccessorEntity` | `Entity` | Accessor `isInWeb`; Invoker `getVectorForRotation` | — | — |
| 4 | `IAccessorEntityLivingBase` | `EntityLivingBase` | Accessors `activePotionsMap`, `sprintingSpeedBoostModifier`, `jumpTicks` | — | — |
| 5 | `IAccessorEntityPlayer` | `EntityPlayer` | Accessors `itemInUse`, `itemInUseCount` | — | — |
| 6 | `IAccessorEntityRenderer` | `EntityRenderer` | Invoker `setupCameraTransform` | render | — |
| 7 | `IAccessorGuiChat` | `GuiChat` | Accessor `inputField` | client | — |
| 8 | `IAccessorGuiScreen` | `GuiScreen` | Invokers `mouseClicked`, `keyTyped` | client | — |
| 9 | `IAccessorItemSword` | `ItemSword` | Accessor `material` | — | — |
| 10 | `IAccessorKeyBinding` | `KeyBinding` | Accessor `pressed` | client | — |
| 11 | `IAccessorMinecraft` | `Minecraft` | Accessors `logger`, `timer`, `rightClickDelayTimer`; Invokers `rightClickMouse`, `clickMouse` | client | — |
| 12 | `IAccessorPlayerControllerMP` | `PlayerControllerMP` | Accessors `curBlockDamageMP`, `blockHitDelay`, `isHittingBlock`, `currentPlayerItem`; Invoker `syncCurrentPlayItem` | client | — |
| 13 | `IAccessorRenderManager` | `RenderManager` | Accessors `renderPosX/Y/Z` | render | — |
| 14 | `MixinAbstractClientPlayer` | `AbstractClientPlayer` | 3 × `Inject HEAD cancel` (skin, cape, skin type) | render | — |
| 15 | `MixinEntity` | `Entity` | `setVelocity` HEAD cancel; `setAngles` HEAD cancel; `moveEntity` ModifyVariable STORE | client | `KnockbackEvent`, `SafeWalkEvent` |
| 16 | `MixinEntityLivingBase` | `EntityLivingBase` (+ extends `MixinEntity`) | `jump` ModifyVariable; `moveEntityWithHeading` Redirect `moveFlying`; `moveEntityWithHeading` ModifyVariable (no-op); `getArmSwingAnimationEnd` HEAD | client | `StrafeEvent` |
| 17 | `MixinEntityPlayer` | `EntityPlayer` | `onUpdate` HEAD | client | — (cape sim) |
| 18 | `MixinEntityPlayerSP` | `EntityPlayerSP` (+ extends `MixinEntityLivingBase`) | 6 × Inject, 2 × Redirect across `onUpdate`/`onLivingUpdate`/`sendChatMessage` | client | `UpdateEvent` PRE/POST, `PlayerUpdateEvent`, `LivingUpdateEvent`, `MoveInputEvent` |
| 19 | `MixinEntityRenderer` | `EntityRenderer` | **21 sites**: 8 Inject, 10 Redirect, 2 ModifyConstant, 1 ModifyVariable | **per frame** | `Render3DEvent`, `PickEvent`, `RaytraceEvent` |
| 20 | `MixinFontRenderer` | `FontRenderer` | ModifyVariable ×2, Redirect `charAt` | **per string drawn** | — (`NameHider`) |
| 21 | `MixinGuiIngame` | `GuiIngame` | `renderScoreboard` HEAD cancel | per frame | — |
| 22 | `MixinGuiIngameForge` | `GuiIngameForge` | `renderGameOverlay` Inject, 2 × Redirect (pass-through), `renderCrosshairs` HEAD cancel | per frame | `Render2DEvent` |
| 23 | `MixinGuiMainMenu` | `GuiMainMenu` | `initGui` ×2, `actionPerformed` HEAD, `drawScreen` RETURN | per frame (main menu) | — |
| 24 | `MixinGuiPlayerTabOverlay` | `GuiPlayerTabOverlay` | `drawPing` HEAD, `getPlayerName` RETURN | per frame (TAB) | — |
| 25 | `MixinGuiScreen` | `GuiScreen` | `handleKeyboardInput` HEAD cancel (always) | client | — |
| 26 | `MixinItemRenderer` | `ItemRenderer` | `renderItemInFirstPerson` INVOKE | per frame | — |
| 27 | `MixinItemStack` | `ItemStack` | `hasEffect` HEAD cancel | per item render | — |
| 28 | `MixinKeyBinding` | `KeyBinding` | `isPressed` RETURN | input | `SwapItemEvent` |
| 29 | `MixinLayerCape` | `LayerCape` | **`@Overwrite doRenderLayer`** | per player per frame | — |
| 30 | `MixinMinecraft` | `Minecraft` | 10 Inject, 2 Redirect | client | `TickEvent` PRE/POST, `LoadWorldEvent`, `ResizeEvent`, `LeftClickMouseEvent`, `RightClickMouseEvent`, `HitBlockEvent`, `KeyEvent`, `SwapItemEvent` |
| 31 | `MixinNetworkManager` | `NetworkManager` | 3 Inject (`channelRead0*`, `sendPacket`, `sendPacket` overload) | **Netty** (receive) / client (send) | `PacketEvent` RECEIVE/SEND |
| 32 | `MixinNetworkPlayerInfo` | `NetworkPlayerInfo` | 3 Inject | client | — |
| 33 | `MixinPlayerControllerMP` | `PlayerControllerMP` | `attackEntity` INVOKE, `windowClick` HEAD, `onStoppedUsingItem` HEAD | client | `AttackEvent`, `WindowClickEvent`, `CancelUseEvent` |
| 34 | `MixinRenderEntityItem` | `RenderEntityItem` | **`@Overwrite doRender`** | per item entity per frame | — |
| 35 | `MixinRenderGlobal` | `RenderGlobal` | `drawSelectionBox` HEAD cancel | per frame | — |
| 36 | `MixinRenderManager` | `RenderManager` | `renderEntityStatic` HEAD + RETURN | per entity per frame | — |
| 37 | `MixinRenderPlayer` | `RenderPlayer` | `<init>` RETURN, `setModelVisibilities` RETURN, `renderRightArm`/`renderLeftArm` RETURN | per player per frame | — |
| 38 | `MixinRendererLivingEntity` | `RendererLivingEntity` | `doRender` HEAD/RETURN, `canRenderName` HEAD, `renderModel` TAIL, `getColorMultiplier` HEAD | per living entity per frame | `RenderLivingEvent` PRE/POST |
| 39 | `MixinVisGraph` | `VisGraph` | `func_178606_a` HEAD, `computeVisibility` HEAD | **chunk-render worker threads** | — |

## 6.2 Confirmed defects (verified by reading the source)

### B-03 — Four injector handlers cannot match their targets

A `@Inject` handler's signature must be `(target params…, CallbackInfo)` (or
`CallbackInfoReturnable<T>`). These four omit the target parameters:

| File:line | Handler | Target (refmap descriptor) |
|---|---|---|
| `MixinEntity.java:149` | `private void setAngles(CallbackInfo ci)` | `Entity.func_70082_c(FF)V` |
| `MixinMinecraft.java:281` | `private void sendClickBlockToController(CallbackInfo ci)` | `Minecraft.func_147115_a(Z)V` |
| `MixinPlayerControllerMP.java:103` | `private void onStoppedUsingItem(CallbackInfo ci)` | `PlayerControllerMP.func_78766_c(Lnet/minecraft/entity/player/EntityPlayer;)V` |
| `MixinVisGraph.java:27` | `private void func_178606_a(CallbackInfo ci)` | `VisGraph.func_178606_a(Lnet/minecraft/util/BlockPos;)V` |

Mixin cannot bind these; the injection fails. Whether that aborts the transform (crash) or is logged
and skipped depends on `injectionErrorLevel`, which is **not configured in this repo**
(`mixins.zomrat.json` has no `injectionErrorLevel`). Observed evidence that the client runs at all
suggests the class still loads and the injection is skipped — i.e. **dead features, not a crash** —
but this must be confirmed from a real game log at Phase 6 (finding B-03 remains *partially
undetermined*). Either way, the effect is dead code today.

### B-04 — `setReturnValue` without `cancel()` (silent no-ops)

Spot-verified in `MixinItemStack.java:25` (`hasEffect`: `setReturnValue(false)` and
`cancellable = true`, but `cancel()` is never called → the value never applies, so the "hide
enchantment glow when ESP glow is off" feature does nothing). The same pattern was reported by the
refmap cross-check in 100+ further handlers; the full list is re-verified in Phase 6, one handler at
a time, because each is either a dead feature or an intentional no-op.

### B-05 — `sendPacket` overload bypasses `PacketEvent(SEND)`

`MixinNetworkManager.sendPacket2` (`:76-98`) repeats the blink/lag/player-state logic but **never
creates or dispatches a `PacketEvent`**. Packets sent through the listener overload are invisible to
all SEND listeners (10 of them). Behavioural inconsistency to preserve or fix deliberately — not
silently.

### B-15 — State restoration without `try/finally` (ESP outline path)

`ESP.java:107-141` temporarily changes `mc.gameSettings.entityShadows`, `entity.setInvisible(false)`,
`this.outline`, `this.glow` and the bound framebuffer. If `renderEntityStatic` throws, the entity
stays visible, shadows stay off and the framebuffer stays bound. Violates spec §17.14.

### B-16 — `@Overwrite` hazards

`MixinLayerCape.doRenderLayer` and `MixinRenderEntityItem.doRender` replace vanilla methods wholesale.
`MixinLayerCape` wraps its body in `catch (Throwable ignored)` (`:48`), which hides both its own bugs
and other mods' failures. Compatibility and debuggability risk; replace with `@Inject`/`@Redirect`
where possible in Phase 6.

### B-17 — Dead handler capturing 13 locals per frame

`MixinEntityRenderer.java:177-203`: `@Inject(... LocalCapture.CAPTURE_FAILSOFT)` capturing 13 locals,
empty body. Pure per-frame overhead; remove in Phase 6 after confirming no debugger relies on it.

### B-18 — NPE hazards on `moduleManager`

`MixinGuiIngame.java:17`, `MixinRenderEntityItem.java:42`, `MixinRenderPlayer.java:49` dereference
`Zomrat.moduleManager` without the null guard the other 30+ mixins use. `moduleManager` is created at
`Minecraft.startGame` RETURN (`MixinMinecraft.java:60-63`), so anything earlier in startup crashes.

## 6.3 Thread contexts (matters for §09)

| Context | Mixins | Evidence |
|---|---|---|
| **Netty IO thread** | `MixinNetworkManager.channelRead0` | dispatches `PacketEvent(RECEIVE)` synchronously; 10 listeners run there |
| **Chunk-render worker pool** | `MixinVisGraph` | `VisGraph` is used by `RenderChunk` rebuilds; reads `moduleManager.modules` and module flags |
| Client thread (tick) | `MixinMinecraft` (tick/input), `MixinEntity*`, `MixinEntityPlayerSP`, `MixinKeyBinding`, `MixinPlayerControllerMP`, `MixinGuiScreen`, `MixinGuiMainMenu` (init/action) | vanilla call sites |
| Client render thread | All 14 render-path mixins (`MixinEntityRenderer`, `MixinGuiIngameForge`, `MixinRender*`, `MixinLayerCape`, `MixinItemRenderer`, `MixinFontRenderer`, `MixinItemStack`, `MixinAbstractClientPlayer`, `MixinNetworkPlayerInfo`) | vanilla call sites |
| Main-menu render | `MixinGuiMainMenu.drawScreen` | **does disk I/O**, see §07.10 |

## 6.4 Migration rules for the mixin layer (spec §15)

1. **Do not remove mixins to achieve "no mixins".** They are the only way to reach these vanilla
   methods in 1.8.9; the goal is a thin boundary, not their absence.
2. **Keep gameplay logic out of mixins.** Today several mixins contain feature logic
   (`MixinRenderEntityItem` full item rendering, `MixinLayerCape` cape simulation,
   `MixinRenderManager` local-player rotation overwrite). These move to `render/` or `module/` in
   Phases 4–6, leaving the mixin a single event dispatch or accessor.
3. **Preserve cancellation semantics exactly.** Every `cancellable = true` with a `cancel()` call is
   behaviour; a cancelled packet must stay cancelled.
4. **Record the audit table above in the repo** (it is the migration checklist) and update it as
   each injection is touched. Any mixin whose target method changes during migration is a
   checkpoint failure.
5. **Fix, don't hide**, B-03/B-04 in Phase 6, each as its own commit with a before/after log line.
6. **Never widen the mixin package** — the scan registers everything in it (§03.3).
7. **HUD/UI mixins** (`MixinGuiIngame`, `MixinGuiIngameForge`) must keep firing `Render2D` at the same
   point (after `renderTitle`) so the Forge HUD layering does not change visually.
