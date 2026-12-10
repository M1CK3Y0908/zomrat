"""Phase 4d (corrected): frustum-based ESP filtering.

Uses captured match groups instead of backreference escapes - the previous script wrote literal "\\1"
into the source, which was reverted.
"""
import re
import sys

PATH = r"F:\Projects\zomrat\src\main\java\zomrat\clientother\module\modules\ESP.java"


def patch(pattern, build, label, expect=1):
    with open(PATH, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, re.S))
    if len(matches) != expect:
        print(f"FAIL {label}: {len(matches)} matches (expected {expect})")
        sys.exit(1)
    match = matches[0]
    text = text[:match.start()] + build(match) + text[match.end():]
    with open(PATH, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    print(f"ok   {label}")


# 1. candidate filter no longer tests the frustum
patch(
    r"if \(!entity\.ignoreFrustumCheck && !zomrat\.clientvisual\.render\.RenderUtil\.isInViewFrustum\(entity\.getEntityBoundingBox\(\), 0\.1F\)\) return false;",
    lambda m: ("// Phase 4d (F-04): visibility is decided by isVisibleInProjection() from the captured\n"
               "        // pass, not here - this filter runs before drawing and must stay allocation free."),
    "shouldRenderEntity: frustum test removed",
)

# 2. helpers before getEntityColor
patch(
    r"private Color getEntityColor\(EntityLivingBase entity\) \{",
    lambda m: ("""/**
     * Phase 4d (F-04): captures the pass matrices once so the candidate filter and the projection use
     * the same snapshot.
     *
     * @param establishCamera true in the HUD phase, where the world camera transform must be rebuilt;
     *                        false inside the world pass, where it is already live
     */
    private void beginProjectionPass(float partialTicks, boolean establishCamera) {
        if (establishCamera) {
            ((IAccessorEntityRenderer) mc.entityRenderer).callSetupCameraTransform(partialTicks, 0);
        }
        this.projection.beginPass(++this.passEpoch,
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ());
    }

    /** Visibility from the captured frustum planes; allocates nothing (no AxisAlignedBB copy). */
    private boolean isVisibleInProjection(EntityLivingBase entity) {
        if (entity.ignoreFrustumCheck) {
            return true;
        }
        net.minecraft.util.AxisAlignedBB box = entity.getEntityBoundingBox();
        return this.projection.isVisible(box.minX - 0.1D, box.minY - 0.1D, box.minZ - 0.1D,
                box.maxX + 0.1D, box.maxY + 0.1D, box.maxZ + 0.1D);
    }

    private Color getEntityColor(EntityLivingBase entity) {"""),
    "helpers: beginProjectionPass + isVisibleInProjection",
)

# 3. 2D handler: capture before filtering
patch(
    r"(if \(this\.isEnabled\(\) && \(this\.mode\.getValue\(\) == 1 \|\| this\.mode\.getValue\(\) == 3 \|\| this\.healthBar\.getValue\(\) == 1\)\) \{\n)",
    lambda m: (m.group(1)
               + "\n            // Phase 4d (F-04): capture before filtering so visibility needs no allocation.\n"
               + "            this.beginProjectionPass(event.getPartialTicks(), true);\n"),
    "2D handler: capture before filtering",
)

# 4. 2D handler: filter visible entities after collecting
patch(
    r"(\.collect\(Collectors\.toList\(\)\);[^\n]*\n)",
    lambda m: (m.group(1)
               + "\n            // Phase 4d (F-04): one primitive-bounds test per entity against the pass.\n"
               + "            renderedEntities.removeIf(entity -> !this.isVisibleInProjection(entity));\n"),
    "2D handler: filter visible entities",
)

# 5. 2D draw block: reuse the captured pass (no second capture, no camera rebuild)
patch(
    r"// Phase 4b \(F-02/F-03\):[\s\S]*?mc\.entityRenderer\.setupOverlayRendering\(\);",
    lambda m: ("// Phase 4b/4d: the pass was captured before filtering; only the GUI projection is\n"
               "        // switched here.\n"
               "        mc.entityRenderer.setupOverlayRendering();"),
    "2D draw block: reuse the captured pass",
)

# 6. 3D handler: capture (matrices already live)
patch(
    r"(RenderUtil\.enableRenderState\(\);\n)",
    lambda m: (m.group(1)
               + "\n            // Phase 4d: world matrices are already live inside the world pass.\n"
               + "            this.beginProjectionPass(event.getPartialTicks(), false);\n"),
    "3D handler: capture without rebuilding the camera",
)

# 7. 3D handler: same visibility test, no duplicate
patch(
    r"(\.map\(e -> \(EntityLivingBase\)e\)\n)",
    lambda m: (m.group(1)
               + "                .filter(this::isVisibleInProjection)\n"),
    "3D handler: apply the visibility filter",
)
print("done")
