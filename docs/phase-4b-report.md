# Phase 4b — ESP projection migration (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What changed in `ESP.java`

| Change | Before | After |
|---|---|---|
| Camera transform in the 2D path | `callSetupCameraTransform` **inside** the per-entity loop | **once per pass**, before the loop |
| Matrix capture | 24 `glGet*` per entity (inside `RenderUtil.projectToScreen`) | **one** `ProjectionManager.beginPass` per pass |
| Screen rectangle | `Vector4d` + 2 AABB + `Vector3d[8]`… per entity | reused `ScreenBounds` + `float[4]`; zero allocation per entity |
| Overlay switch | `setupOverlayRendering` **inside** the loop | **once per pass** |
| 3D visibility | tested twice per entity (`shouldRenderEntity` + inline re-test) | **once per entity** (the inline re-test was provably redundant) |

The projection itself is the same arithmetic: interpolated position, `expand(0.1)` box, camera-relative
coordinates, the `0 <= z < 1` clip rule, and the legacy window→GUI conversion
(`win / scaleFactor`, Y flipped via `Display.getHeight()`).

**Deliberately preserved quirk:** the legacy 2D path also scales the matrix by
`scaleFactor / scaleFactor²`. That scale looks redundant next to the division by `scaleFactor`, but it
is part of the shipped rendering and removing it would change the visuals; it is untouched.

## 2. Operation counts (static, per frame with N entities)

| Work | Before | After |
|---|---|---|
| `callSetupCameraTransform` | N | 1 |
| `setupOverlayRendering` | N | 1 |
| `glGetFloat` / `glGetInteger` | 24·N | 3 |
| Frustum tests (3D path) | 2·N | N |
| Objects allocated by projection | ~20·N | 0 |

These are counts read from the code, not timings. In-game frame times still need the Phase 8
measurement; no FPS claim is made.

## 3. Evidence

```
java dev.m1ckey.zombies.test.EspProjectionParityTest   -> 22/22, exit 0
all nine suites                                        -> 372 assertions, exit 0
gradlew compileJava --offline                          -> BUILD SUCCESSFUL
```

The parity test compares `ProjectionManager.projectBounds` against an **independent double-precision
reference** written in the test (textbook `gluProject` + the legacy corner enumeration and clip rule)
for five boxes: fully visible, straddling the camera, behind the camera, straddling the near plane,
and far away. It pins visibility agreement, projected-corner count, and the rectangle bounds.

**Tolerance note:** the production path is float (it mirrors what OpenGL returns) while the reference
is double. The first run failed at ~12,000 px and ~41,000 px by 0.0015 px and 0.005 px — a relative
error of ~1e-7, i.e. float precision, not a logic error. The tolerance is therefore absolute 1e-3 px
plus 1e-6 of the magnitude, and the reason is recorded here rather than quietly loosened.

## 4. What is *not* verified here

- **No in-game visual check.** This environment has no Minecraft client, so P4-4 (screenshot parity)
  is still open. The numerical parity above proves the math, not the pixels: a wrong matrix epoch or a
  wrong place to call `beginPass` would only show up on screen.
- The OUTLINE path still restores shadows/visibility by hand (the `FlagGuard` wiring is Phase 4c,
  together with the FBO lifecycle), and `FrustumPlanes` is not yet used by ESP (visibility still goes
  through `RenderUtil.isInViewFrustum`, which is correct but allocates one AABB per test).
- `RenderUtil.projectToScreen` is now unused by ESP but still present; it is deleted in Phase 7.

## 5. Checkpoint status

| Checkpoint | Status |
|---|---|
| P4-1 projection parity | **pass numerically** (22 fixtures); in-game screenshots pending |
| P4-2 GL query counter | code now performs 3 per pass; in-game counter confirmation pending |
| P4-3 frustum parity | unchanged implementation (legacy `Frustum` still used); duplicate test removed |
| P4-4 visual regression | **pending owner run** |
| P4-5 state leak | mechanism tested (Phase 4a); ESP outline wiring is 4c |

## 6. Next (Phase 4c)

1. Wire `RenderStateManager`/`FlagGuard` into the ESP outline path (shadows, per-entity visibility) and
   move the FBO lifecycle to "allocate when enabled, free on disable, clear before use".
2. Switch ESP visibility to `FrustumPlanes` via the manager (removes the last AABB per test).
3. Then the screenshot gate and the blur/menu work (Phase 6).
