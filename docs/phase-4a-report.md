# Phase 4a — Rendering math core (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Delivered

| File | Purpose |
|---|---|
| `render/ProjectionContext` | immutable matrices + viewport + camera for one pass; `Buffer` variant for allocation-free capture |
| `render/ProjectionMath` | `gluProject` arithmetic (eye transform, clip, perspective divide, viewport map) and column-major matrix multiply |
| `render/FrustumPlanes` | Gribb-Hartmann extraction from `projection × modelview`; primitive-bounds AABB test in camera space |
| `render/ScreenBounds` | reusable projection result (union rect + depth range + clip accounting) |
| `render/ProjectionManager` | capture-once-per-pass, `project`, `projectBounds`, `isVisible`; injectable `MatrixSource` |
| `render/GlMatrixSource` | OpenGL capture through three preallocated direct buffers |
| `render/BooleanFlag`, `render/FlagGuard`, `render/RenderStateManager` | exception-safe save/restore for Java-side flags (shadows, entity visibility) plus GL attrib push/pop |
| `test/RenderMathTest`, `test/RenderStateTest` | 50 + 11 fixtures |

## 2. What this fixes (targets for 4b)

| Finding | Legacy | New |
|---|---|---|
| F-03 | 24 `glGet*` per entity (3 per corner × 8) and 11–20 allocations | **1 capture per pass**; `project` uses primitives and caller-owned arrays; `projectBounds` allocates nothing |
| F-04 | `AxisAlignedBB.expand()` per frustum test, and the test ran twice per entity | primitive bounds, one test per entity per pass (`ProjectionManager.isVisible`) |
| B-15 | ESP outline restored entity visibility/shadows only on the normal path | `FlagGuard` restores on close, verified with an exception-path fixture |

## 3. Evidence

```
java dev.m1ckey.zombies.test.RenderMathTest   -> 50/50, exit 0
java dev.m1ckey.zombies.test.RenderStateTest  -> 11/11, exit 0
gradlew compileJava --offline                 -> BUILD SUCCESSFUL
```

Projection fixtures cover: identity mapping (origin → screen centre, corners, depth 0/0.25/0.5/1),
viewport offsets, degenerate `w == 0`, the legacy clip rule (`0 <= z < 1`, near inclusive, far
exclusive), and bounds union. Frustum fixtures cover: identity cube (±x/±y/±z culling, boundary
straddling), camera-shifted tests, and a real perspective matrix (in front / behind / inside the near
plane / beyond the far plane / far off-axis). Manager fixtures cover: capture once per epoch,
recapture on a new epoch, camera translation, failure without a context, and bounds/visibility
agreement.

## 4. Honest limits of the parity evidence

The legacy path cannot be compared numerically here: `GLU.gluProject` and `Frustum` need an OpenGL
context and the Minecraft classpath, which a headless suite does not have. The equivalence argument is
therefore:

1. `ProjectionMath` implements the documented `gluProject` arithmetic (eye transform → clip →
   perspective divide → viewport map), verified analytically;
2. `FrustumPlanes` implements the same Gribb-Hartmann extraction `ClippingHelperImpl.init()` uses, and
   tests in camera space exactly like `Frustum.isBoxInFrustum` (which subtracts the frustum position);
3. **final visual parity still requires in-game screenshot comparison** (checkpoint P4-4) — that is the
   next phase's gate, not something this report can claim.

## 5. Two bugs found in my own code during development

1. **Plane extraction index swap** — the first implementation used
   `CLIP[12 + row] + sign * CLIP[column * 4 + row]`, mixing the w-row offset with the axis row, which
   produced wrong planes (4 frustum fixtures failed). Fixed to the column-major form
   `CLIP[c*4 + 3] + sign * CLIP[c*4 + axis]`.
2. **Final-field initialisation** — the no-arg `ProjectionContext` constructor left the camera
   coordinates uninitialised (compile error). Both are recorded because they show the fixtures caught
   real errors rather than being written to match the implementation.

## 6. Checkpoint status

| Checkpoint | Status |
|---|---|
| P4-1 projection parity | **analytic pass** (see §4); in-game screenshot parity pending |
| P4-2 GL queries per entity in ESP 2D | infrastructure ready (`captureCount`); **0 per entity once 4b lands** |
| P4-3 frustum parity | guarded by the same analytic argument; pending in-game |
| P4-5 state leak test | **pass** for the flag mechanism (`FlagGuard`, exception path) |
| P4-4/P4-6/P4-7 | not started (ESP migration / FBO / blur) |

## 7. Next (Phase 4b)

Migrate ESP's 2D path to `ProjectionManager` + `ScreenBounds` (hoisting the per-entity
`callSetupCameraTransform`/`setupOverlayRendering` out of the loop), then the 3D/outline paths with
`RenderStateManager` guards, and add the in-game screenshot comparison gate.
