# 07 — Rendering pipeline audit

Scope: `clientvisual/render/RenderUtil.java` (1,203 lines physical / 682 counted), `ESP.java`,
`clientvisual/shaders/**` (9 files), `clientvisual/ui/nlmenu/BackdropBlur.java`, `font/**`,
`MixinEntityRenderer`, `MixinGuiIngameForge`.

Cost statements are **static counts**; no FPS or GPU timing is claimed (§11 explains why).

## 7.1 Render event topology

| Event | Injected at | Frequency | Consequence |
|---|---|---|---|
| `Render3DEvent` | `MixinEntityRenderer.renderWorldPass`, before the `renderHand` field read (`:125-134`) | once per world pass (≈ once per frame) | all 3D ESP/lines run inside the world pass, with the world's GL state |
| `Render2DEvent` | `MixinGuiIngameForge.renderGameOverlay`, after `renderTitle` (`:20-30`) | once per frame | HUD/2D ESP run in GUI space, texture/blend state from GUI rendering |
| `RenderLivingEvent` | `MixinRendererLivingEntity.doRender` HEAD/RETURN | **per living entity per frame** | 3 listeners × every rendered entity |
| `ResizeEvent` | `MixinMinecraft.updateFramebufferSize` RETURN | on window change | ESP reallocates its FBO here (§7.5) |

`Render3DEvent` fires **inside** the world pass, so GL state at entry is world-render state, not a
neutral state. Every consumer must save/restore; none do (§7.6).

## 7.2 `projectToScreen` — the single most expensive function in the client

`RenderUtil.java:466-492`:

```java
public static Vector4d projectToScreen(Entity entity, double screenScale) {
    double d3 = lerpDouble(entity.posX, entity.lastTickPosX, timer().renderPartialTicks);
    double d4 = ...; double d5 = ...;
    AxisAlignedBB box = entity.getEntityBoundingBox().expand(0.1f,0.1f,0.1f)
                              .offset(d3 - entity.posX, d4 - entity.posY, d5 - entity.posZ);
    for (Vector3d corner : new Vector3d[]{ /* 8 fresh corners */ }) {
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelViewBuffer);     // per corner
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projectionBuffer);  // per corner
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewportBuffer);           // per corner
        if (!GLU.gluProject(...)) continue;
        corner = new Vector3d(vectorBuffer.get(0)/screenScale,
                              (Display.getHeight() - vectorBuffer.get(1))/screenScale,
                              vectorBuffer.get(2));
        if (!(corner.z >= 0.0) || !(corner.z < 1.0)) continue;
        ...
    }
    return vector4d;
}
```

| Metric | Count | Note |
|---|---|---|
| `glGetFloat` / `glGetInteger` calls per invocation | **24** | 3 × 8 corners, all loop-invariant |
| `AxisAlignedBB` allocations | 2 | `expand` then `offset`, both return new boxes |
| `Vector3d[]` array + corner objects | 1 + 8 | fresh array and 8 fresh `Vector3d` |
| Re-projected `Vector3d` (line 480) | 0–8 | one per corner that survives clipping |
| `Vector4d` | 0–1 | first valid corner |
| **Objects per invocation** | **11–20** | plus 3 `renderPartialTicks` getter chains |
| `RenderManager.getRenderPosX/Y/Z` calls | 8 per invocation (inside loop) | constant during a pass |

`GLU.gluProject` itself does **not** allocate (LWJGL 2.9.4 uses static scratch arrays — verified by
bytecode), but those static arrays make it **non-reentrant**; it is only safe because all calls
happen on the render thread.

Each `glGet*` is a synchronous driver round-trip. The API-level cost is therefore 24 synchronous
queries per entity, where **3 would suffice** and **0 are needed if the matrices are captured once
per pass**.

**Call frequency.** The only caller is ESP's 2D path:

```java
for (EntityLivingBase entity : renderedEntities) {                      // ESP.java:149
    ((IAccessorEntityRenderer) mc.entityRenderer)
        .callSetupCameraTransform(event.getPartialTicks(), 0);          // :150  ← per entity!
    Vector4d screenPosition = RenderUtil.projectToScreen(entity, scaleFactor);  // :151
    mc.entityRenderer.setupOverlayRendering();                          // :152  ← per entity!
    ...
}
```

So per frame, for `N` rendered entities: `24·N` GL queries, `11–20·N` allocations, and `2·N`
**full camera/overlay transform rebuilds**. `callSetupCameraTransform` recomputes projection and
modelview (including bobbing and hurt-cam), which is far more expensive than the projection itself.
This is finding **F-02**, and it is not mentioned in the brief.

**Required replacement** (Phase 4, `ProjectionManager`):

1. Capture modelview, projection and viewport **once per render pass**, right after the camera
   transform is established (the same place vanilla calls `ClippingHelperImpl.getInstance()`).
2. Store them in a `ProjectionContext` with the pass's `partialTicks` and viewport, and a dirty flag.
3. Project the 8 corners using `float`/`double` locals and a shared `float[4]` scratch — no
   `Vector3d`, no array, no AABB: compute the expanded box bounds arithmetically
   (`minX - 0.1`, …) and interpolate positions once per entity.
4. Hoist `callSetupCameraTransform`/`setupOverlayRendering` out of the entity loop.
5. Share projected bounds between consumers via `EntityRenderBounds` (screen rect + depth), so 2D
   ESP, health bars and name tags project each entity once.

Preserved exactly: partial-tick interpolation, the `z >= 0 && z < 1` clip test, the
`(Display.getHeight() - y) / screenScale` mapping, and min/max accumulation.

## 7.3 `isInViewFrustum` — the brief's premise is wrong

```java
public static boolean isInViewFrustum(AxisAlignedBB bb, double expand) {     // :494-497
    cameraFrustum.setPosition(mc.getRenderViewEntity().posX, ...posY, ...posZ);
    return cameraFrustum.isBoundingBoxInFrustum(bb.expand(expand, expand, expand));
}
```

Bytecode of 1.8.9 `Frustum.setPosition` (disassembled from the Forge merged jar):

```
0: aload_0   1: dload_1   2: putfield xPosition
5: aload_0   6: dload_3   7: putfield yPosition
10: aload_0  11: dload 5  13: putfield zPosition
16: return
```

It is **three field writes**. There is **no `updateFrustum` method in 1.8.9's `Frustum`**; the six
planes are rebuilt only inside `ClippingHelperImpl.init()`, which vanilla calls once per world pass
via `ClippingHelperImpl.getInstance()` (`EntityRenderer` calls it before constructing the pass
frustum). `mc.getRenderViewEntity()` is dereferenced 3× per call and is **not null-checked**.

Therefore the real costs are:

| Cost | Count |
|---|---|
| `AxisAlignedBB` allocation (`expand`) | 1 per call |
| Plane tests (6 planes, min/max) | 1 per call |
| `getRenderViewEntity()` calls | 3 per call |
| **Duplicate invocation per entity per frame in ESP** | 2 (`ESP.java:63` inside the filter, `ESP.java:188` again) |

Four call sites: `ESP:63`, `ESP:188`, `DownedESP:30`, `NameTags:228`.

**Required replacement** (`FrustumManager`): one `Frustum` per pass, camera position set once,
`isVisible(minX,minY,minZ,maxX,maxY,maxZ)` taking **primitive bounds** (no AABB), result cached per
entity per pass, and the duplicate test removed. Keep the `ignoreFrustumCheck` bypass.

## 7.4 ESP — three code paths, all with defects

`shouldRenderEntity` (`ESP.java:60-72`) does: `deathTime` check → `getDistanceToEntity > 512` →
**frustum test** → 18-way `instanceof` chain. It is called from both handlers.

| Mode | Path | Per-entity work |
|---|---|---|
| `1` (2D), `3` (OUTLINE) + `healthBar 1` | `onRender(Render2DEvent)` `:98-178` | stream + `shouldRenderEntity`; mode 3 re-renders every entity into an FBO; 2D path does camera setup + 24 GL queries + overlay setup per entity |
| `2` (3D), `4` (FAKECORNER), `5` (FAKE2D) | `onRender(Render3DEvent)` `:180-226` | **second** stream over `loadedEntityList`, `shouldRenderEntity` again, **second frustum test**, 5 AABBs/entity, 1 Tessellator draw + 3 immediate draws per entity |

Confirmed defects:

| ID | Defect | Evidence |
|---|---|---|
| F-01 | Entity list streamed twice per frame; `shouldRenderEntity` + frustum test run twice | `ESP.java:101,184` and `:63,188` |
| F-02 | Camera transform + overlay rendering inside the per-entity loop | `ESP.java:150,152` |
| F-03 | 24 GL queries + 11–20 allocations per entity | `RenderUtil.java:474-489` |
| B-15 | `entity.setInvisible(false)` restored **without try/finally**; `entityShadows`, `outline`, `glow` flags likewise; FBO left bound on exception | `ESP.java:115-131` |
| R-7 | Outline FBO cleared **after** use, so the first frame after creation/resize samples undefined content | `ESP.java:138` |
| R-8 | Outline FBO allocated on startup/resize even when ESP is **disabled**, never deleted on disable | `ESP.java:90-96` |
| R-9 | `new Framebuffer(..., false)` → no depth, so the silhouette pass cannot self-occlude | `ESP.java:95,111` |
| R-10 | `enableRenderState`/`disableRenderState` restore a **hard-coded** state, not the entry state, with no `try/finally` | `RenderUtil.java:499-514`; `ESP.java:144,174,183,224` |
| R-11 | `getEntityColor` always returns `Color.RED`; the per-entity colour uniform is constant | `ESP.java:74-76` |
| R-12 | `new ScaledResolution(mc)` allocated per frame | `ESP.java:145` |

## 7.5 Framebuffer inventory

| Owner | Targets | Lifecycle | Verdict |
|---|---|---|---|
| `ESP` outline | 1 × (display W×H, **no depth**) | created on `ResizeEvent` or first use; **never deleted** on disable/unload; cleared after use | **broken** (§7.4) |
| `GaussianBlurShader` | 2 × (display W×H, depth) | lazily created, recreated only on resize, never freed | **dead code** (no call sites) |
| `BloomShader` | 2 × (display W×H) | same | **dead code** |
| `BackdropBlur` | 5 targets: SCENE, MASK, 3 mips | created once, resized on dimension change, freed on menu close and on failure, completeness-checked | **the only correct lifecycle** |
| `Minecraft` main FBO | — | vanilla | re-bound explicitly after ESP; correct but not exception-safe |

No FBO is allocated per frame anywhere. Steady-state FBO cost is bind/viewport/clear traffic.

`Framebuffer.framebufferClear()` internally **unbinds to FBO 0**; ESP relies on re-binding
afterwards (`ESP.java:139`) instead of restoring the previous binding — acceptable in the HUD phase,
wrong anywhere else.

## 7.6 GL state discipline — the systemic issue

| Site | Mutated without restore | Exception-safe? |
|---|---|---|
| `ESP` outline (`:107-142`) | framebuffer, `entityShadows`, per-entity `invisible`, `outline`, `glow`, lightmap, overlay | **no** |
| `ESP` 3D (`:183-224`) | blend, texture, cull, alpha, depth | **no** |
| `RenderUtil.drawFilledBox` / boxes | `lineWidth` forced to 2.0 after, smoothing disabled | no |
| `RenderUtil.drawLine3D` | `viewBobbing` (restored immediately), matrix stack | no |
| `RenderUtil.drawFramebuffer` | texture binding via `GlStateManager`; caller's binding not restored | no |
| `Shader.stop()` | `glUseProgram(0)` — previous program **never restored** | no |
| `GaussianBlurShader` / `BloomShader` | FBO, viewport, active texture unit 16 | **no `try/finally`** (dead code, but the pattern would ship) |
| `StringCache.renderString` | `disableBlend()` on entry, `enableBlend()` on exit — per string | no |
| `FontAtlas` | raw `glBindTexture` behind a static cache | manual invalidation |
| `BackdropBlur` | FBO, viewport, program, texture unit, blend, depth/cull/alpha/fog, scissor, colour mask, blend equation | **yes** — `glPushAttrib(ALL)` + `try/finally` + `State.restore()` |
| `Draw.beginFrame/endFrame` | blend, depth, alpha, lighting, cull, shade, texenv | **yes** — `glPushAttrib`/`glPopAttrib` (but excludes `VIEWPORT/DEPTH/SCISSOR/STENCIL` bits) |

**Rule for Phase 4** (spec §17.14): every temporary mutation goes through `RenderStateManager.with(...)`
which snapshots the affected bits, applies, and restores in `finally` — including the Java-side
flags (`entityShadows`, `entity.setInvisible`, `outline`, `glow`), which GL attrib stacks cannot cover.

## 7.7 Blur — what is actually expensive

`BackdropBlur.prepare()` per menu frame:

| Work | Count |
|---|---|
| `glCopyTexSubImage2D` of the full window | 1 (7.9 MiB at 1080p) |
| Downsample passes | 3 (½, ¼, ⅛) |
| Upsample passes | 3 (⅛→¼→½→full) |
| Full-screen immediate-mode quads | 6 |
| Static texel reads at 1920×1080 (5-tap down, 9-tap up) | ≈ 28 M |
| `State` objects / GL queries | 1 object, 5 `glGet*` |
| Allocations | `State` only; programs compiled once; targets reused |

`BackdropBlur.surface()` per **surface** (1–4 per menu frame: shell + optional popup, tooltip,
toast):

| Work | Count |
|---|---|
| **Full-resolution MASK clear** | 1 |
| Mask render (`Draw.round`) | 2 `glDrawArrays` |
| Fullscreen glass quad | 1 (2 texture reads/pixel + `discard`) |
| `State` object with 5 GL queries + `glPushAttrib(GL_ALL)` | 1 |
| `Draw.invalidateState()` | 2 |
| Framebuffer binds + viewport changes | 2 + 2 |

So the brief's premise ("multilevel downsampling and upsampling per menu frame") is **partly
right**: the pyramid runs once per frame, not per surface. The per-surface cost — a **full-screen
clear** for each panel — scales with panel count and is the better target.

Optimisation plan (Phase 6, menu-only, must not touch gameplay rendering):

1. **Scissor the MASK clear to the surface rect** (or accumulate all surface masks in one pass and
   clear once per frame). Removes 1 full-screen clear per extra surface.
2. **Configurable quality**: pyramid depth (3/2/1), scene capture resolution (full/half), and an
   "off" mode. `MenuSettings.blur` already exists; add a quality setting with identical defaults.
3. **Reuse one `State`** for `prepare` + all `surface` calls per frame (one snapshot instead of 1+S),
   and replace `glPushAttrib(GL_ALL)` with the specific bits used.
4. **Skip the whole chain** when `reveal == 0` (already gated) and when the screen is not visible.
5. Keep the existing `failedWidth/Height` fallback and completeness check — they are good.

## 7.8 Shaders

| Fact | Evidence |
|---|---|
| Programs are compiled **once** at construction/lazy init, never per frame | `ESP.java:51-52`, `Shader.java:25-36`, `BackdropBlur.java:224` |
| `Shader` does **no** status checking or info logging; on failure `programId = -1` and `use()` still calls `glUseProgram(-1)` | `Shader.java:17-36,105-112` |
| Uniform locations are cached in the base `Shader` (`HashMap<String,Integer>`), read via `getUniformLocationCached` → **NPE if the uniform was optimised out** | `Shader.java:43-49`; `GlowShader.java:36-44` |
| `ShaderUtil` has **no cache**: every uniform write does a `glGetUniformLocation` string lookup | `ShaderUtil.java:100-123` |
| `ShaderUtil.createProgram` leaks program/shader objects on failure | `ShaderUtil.java:29-41` |
| `RQShader`/`ROQShader` keep `programId == -1` on failure → **recompile every draw** | `RQShader.java:13-17` |
| `RQShader`, `ROQShader`, `GaussianBlurShader`, `BloomShader` have **zero call sites** (dead) | grep |
| `OutlineShader` is a fixed **25-tap (5×5) full-screen** neighbourhood loop, radius hard-coded 2.0 | `OutlineShader.java:17-24,99` |
| `GlowShader`/`OutlineShader` texture units are assumed to be unit 0; nothing binds a white texture | `GlowShader` / §7.4 |

Only `GlowShader` + `OutlineShader` are live (ESP OUTLINE). The other four shader classes are dead
code that should be deleted rather than migrated, unless a feature is planned for them — deleting
dead code is not "removing functionality", and it removes two latent per-frame compile storms.

## 7.9 Font rendering

| Stack | Cache | Steady-state allocation | Risk |
|---|---|---|---|
| Neverlose UI `FontAtlas` | `HashMap<Integer,Glyph>` by code point, atlas 2048²/3072² | **zero per draw**; upload only on new glyph (4 `glTexSubImage2D` for mips) | **cap 441 glyphs (2048²) / 1024 (3072²)** → CJK menus silently render `?` for glyphs beyond the cap (`FontAtlas.java:190`) |
| Module `UFontRenderer`/`StringCache`/`GlyphCache` | `WeakHashMap` string cache with digit-folded keys | low on hit; miss allocates `Key`,`Entry`,`char[]`,`Glyph[]` | glyph-atlas texture **leaked** on overflow/reset (`GlyphCache.java:188-193,259-273`); `disableBlend`/`enableBlend` per string |

`FontManager.getFont(int)` allocates a `String[2]` on **every call** (`FontManager.java:75-99`), and
`RenderUtil.drawOutlinedString` calls it per string — a per-text-draw allocation in HUD paths (F-19).

## 7.10 Main-menu disk I/O per frame

`MixinGuiMainMenu.java:79` injects into `drawScreen` at RETURN and calls
`AccountManager.load()` (`:90`), which walks a directory and parses JSON. **Every main-menu frame
performs file system I/O.** This is F-14 and the highest-severity *user-visible* performance defect
found outside gameplay. Fix in Phase 6 by caching with a dirty flag / doing it on screen open.

## 7.11 Target architecture (Phase 4)

```
dev.m1ckey.zombies.render
├── RenderManager.java        pass lifecycle, event entry points
├── RenderPipeline.java       ordered stages: world → entities → overlays → HUD
├── RenderContext.java        per-pass partialTicks, viewport, scale, projection epoch
├── ProjectionManager.java    matrices captured once per pass; project(bounds) -> ScreenRect
├── FrustumManager.java       primitive-bounds visibility, cached per pass
├── EntityRenderManager.java  shared per-entity screen bounds and visibility
├── RenderStateManager.java   snapshot/restore incl. Java-side flags
├── BufferManager.java        Tessellator batching, reusable buffers
├── framebuffer/              pooled FBOs with explicit lifecycle
├── shaders/                  ShaderManager: compile-once, validated, uniform cache
├── RenderUtils.java / ColorUtils.java / AnimationUtils.java
```

Order of work and checkpoints are in [`12-migration-roadmap.md`](12-migration-roadmap.md); the
validation rules are:

| Checkpoint | Test | Pass criteria |
|---|---|---|
| P4-1 | Projection parity harness: project 1,000 synthetic boxes with old vs new math | Max screen-coordinate delta ≤ 0.01 px; identical clip decisions |
| P4-2 | GL query count instrumentation | `glGet*` during ESP 2D = **0** per entity (was 24) |
| P4-3 | Frustum parity | Identical visibility decisions on the same frame data |
| P4-4 | ESP visual regression: screenshot diff per mode (NONE/2D/3D/OUTLINE/FAKECORNER/FAKE2D) | Pixel-identical at fixed camera/entity set, except documented fixes |
| P4-5 | State leak test: enable/disable ESP OUTLINE, then assert `entityShadows`, entity `invisible`, bound FBO, depth/cull/blend, and shader program equal the pre-call values | Exact equality |
| P4-6 | FBO lifecycle test | Allocated only when ESP enabled; deleted on disable; no `glGetError` |
| P4-7 | Blur quality/off modes | Menu looks correct at each quality; gameplay frame path untouched (verified by disabling menu) |
