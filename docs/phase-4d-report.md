# Phase 4d — Frustum-based ESP filtering (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What changed

| Item | Before (4c) | After (4d) |
|---|---|---|
| Where visibility is decided | `shouldRenderEntity()`, using `RenderUtil.isInViewFrustum` | `isVisibleInProjection()`, using the captured `FrustumPlanes` |
| Allocation per visibility test | 1 `AxisAlignedBB` (`expand(0.1)`) | **none** (primitive bounds) |
| Legacy frustum helper in ESP | 1 call per candidate per pass | **0 calls** |
| Capture point (2D) | after the filter | **before** the filter, once |
| Capture point (3D) | none (relied on the filter's helper) | once, without rebuilding the camera (matrices are already live in the world pass) |
| Capture entry point | inline in the 2D block | single `beginProjectionPass(partialTicks, establishCamera)` helper |

The 2D and 3D paths now share one filter shape:

```
candidate filter (type / death / distance) -> map -> isVisibleInProjection -> render
```

## 2. One behavioural nuance, stated explicitly

The legacy helper tested against vanilla's `Frustum`, whose camera position is
**`mc.getRenderViewEntity()` (not interpolated)**, while my `FrustumPlanes` uses the
**render manager's `renderPos` (interpolated)** — it has to, because the projection matrices were
captured with that same camera, and using one camera for both keeps projection and culling consistent.

Consequence: at a frustum boundary, an entity a few centimetres either side of the plane can flip
visibility relative to the old code. The `0.1` block expansion — preserved — is larger than the
interpolation delta, so this is a boundary-case difference, not a visible-pop difference in normal play.
It is recorded here because "identical" would be an overstatement.

## 3. A mistake I made and how it was caught

The first patch script used backreference syntax (`\\1`) inside **manual string slicing**
(`text[:start] + replacement + text[end:]`) instead of regex substitution, so the literal characters
`\1` were written into `ESP.java`; the compiler rejected them (`illegal character: '\'`).

Recovery: `git checkout -- ESP.java` (the file was clean at HEAD), verified `BUILD SUCCESSFUL`, then
redid the patch with captured match groups. The reverted state was never committed, so the history stays
clean — but it is recorded because it is exactly why each step is committed separately.

A second, smaller issue: the 3D capture anchor matched both `enableRenderState()` sites, so the script
aborted mid-way (leaving the 3D path without visibility). That partial state was completed with a
handler-anchored pattern before anything was committed; the verification counts below confirm the final
shape.

## 4. Verification

```
sed-style counts in ESP.java:
  isInViewFrustum(           0     (was 1)
  projectToScreen(           0
  callSetupCameraTransform(  2     (helper + outline pass)
  projection.beginPass(      1
  beginProjectionPass        3     (declaration + 2 call sites)
  isVisibleInProjection      4     (declaration + 2 uses + comment)

ten suites: 383 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
```

`SourceHygieneTest` grew to **11 guards**, now also asserting that the legacy frustum helper is gone from
ESP and that the single capture entry point exists, so a future edit cannot quietly reintroduce the
per-test allocation.

## 5. What is still unverified

- **In-game visual parity (P4-4)** remains pending: no client here. The numerical projection parity
  (22 fixtures) and the structural guards are the evidence available headlessly.
- The 2D handler still calls `callSetupCameraTransform` once per frame even when no entity is visible —
  one call instead of N, but not zero.
- `RenderUtil.isInViewFrustum` / `projectToScreen` are still used by `NameTags`/`DownedESP` and are
  deleted in Phase 7.

## 6. Next

1. **Phase 6b**: blur quality setting, scissored MASK clear, `GuiConfig`/`Config` duplication.
2. Or **Phase 5** (module migration) if the UI work should wait for the owner's screenshot pass; the
   module framework already exists and the migration is mostly mechanical.
