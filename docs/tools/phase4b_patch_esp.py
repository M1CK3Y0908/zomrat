"""Phase 4b: migrate ESP's 2D projection to ProjectionManager and remove the duplicate frustum test.

Behaviour-preserving by construction:
- one camera transform + one matrix capture per pass instead of one per entity (F-02/F-03);
- the same window->GUI conversion the legacy code used (divide by scale factor, flip Y);
- the same 0.1 box expansion and partial-tick interpolation;
- the inline frustum test is dropped because shouldRenderEntity() already performed exactly it.
"""
import re
import sys

PATH = r"F:\Projects\zomrat\src\main\java\zomrat\clientother\module\modules\ESP.java"


def patch(pattern, replacement, label, flags=re.S):
    with open(PATH, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, flags))
    if len(matches) != 1:
        print(f"FAIL {label}: {len(matches)} matches")
        sys.exit(1)
    text = text[:matches[0].start()] + replacement + text[matches[0].end():]
    with open(PATH, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    print(f"ok   {label}")


# 1. fields: projection manager + reusable bounds (after the framebuffer field)
patch(
    r"private Framebuffer framebuffer = null;",
    """private Framebuffer framebuffer = null;

    // Phase 4b: matrices are captured once per render pass; projecting N entities allocates nothing.
    private final dev.m1ckey.zombies.render.ProjectionManager projection =
            new dev.m1ckey.zombies.render.ProjectionManager(
                    new dev.m1ckey.zombies.render.GlMatrixSource());

    private final dev.m1ckey.zombies.render.ScreenBounds screenBounds =
            new dev.m1ckey.zombies.render.ScreenBounds();

    private final float[] screenRect = new float[4];

    private int passEpoch;""",
    "fields for ProjectionManager",
)

# 2. hoist the camera transform + capture out of the loop
patch(
    r"""for \(EntityLivingBase entity : renderedEntities\) \{\s*
([\s\S]{0,120}?)\(\(IAccessorEntityRenderer\) mc\.entityRenderer\)\.callSetupCameraTransform\(event\.getPartialTicks\(\), 0\);\s*
([\s\S]{0,120}?)Vector4d screenPosition = RenderUtil\.projectToScreen\(entity, scaleFactor\);\s*
([\s\S]{0,120}?)mc\.entityRenderer\.setupOverlayRendering\(\);\s*
([\s\S]{0,120}?)if \(screenPosition != null\) \{\s*
([\s\S]{0,120}?)float x = \(float\) screenPosition\.x;\s*
([\s\S]{0,120}?)float y = \(float\) screenPosition\.y;\s*
([\s\S]{0,120}?)float z = \(float\) screenPosition\.z;\s*
([\s\S]{0,120}?)float w = \(float\) screenPosition\.w;""",
    """// Phase 4b (F-02/F-03): one camera transform and one matrix capture per pass, not per entity.
        ((IAccessorEntityRenderer) mc.entityRenderer).callSetupCameraTransform(event.getPartialTicks(), 0);

        this.projection.beginPass(++this.passEpoch,
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ());

        mc.entityRenderer.setupOverlayRendering();

        for (EntityLivingBase entity : renderedEntities) {

            if (this.projectEntity(entity, event.getPartialTicks(), scaleFactor)) {

                float x = this.screenRect[0];

                float y = this.screenRect[1];

                float z = this.screenRect[2];

                float w = this.screenRect[3];""",
    "2D loop -> per-pass projection",
)

# 3. the 3D path re-tested visibility that the filter already enforced
patch(
    r"if \(entity\.ignoreFrustumCheck \|\| RenderUtil\.isInViewFrustum\(entity\.getEntityBoundingBox\(\), 0\.1F\)\) \{",
    """{

                    // Phase 4b (F-01/F-04): shouldRenderEntity() already applied exactly this test.""",
    "remove duplicate frustum test in the 3D path",
)

# 4. the projection helper (inserted before the 3D handler)
patch(
    r"@EventTarget\s*\n\s*public void onRender\(Render3DEvent event\) \{",
    """/**
     * Projects the entity's interpolated bounding box once and converts it to the same GUI-space
     * rectangle the legacy code produced ({@code win / scaleFactor}, Y flipped).
     *
     * @return false when no corner is inside the depth range
     */
    private boolean projectEntity(EntityLivingBase entity, float partialTicks, double scaleFactor) {
        double posX = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, partialTicks);
        double posY = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, partialTicks);
        double posZ = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, partialTicks);
        net.minecraft.util.AxisAlignedBB box = entity.getEntityBoundingBox()
                .expand(0.1F, 0.1F, 0.1F)
                .offset(posX - entity.posX, posY - entity.posY, posZ - entity.posZ);
        this.projection.projectBounds(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                this.screenBounds);
        if (!this.screenBounds.isVisible()) {
            return false;
        }
        double displayHeight = org.lwjgl.opengl.Display.getHeight();
        this.screenRect[0] = (float) (this.screenBounds.minX() / scaleFactor);
        this.screenRect[1] = (float) ((displayHeight - this.screenBounds.maxY()) / scaleFactor);
        this.screenRect[2] = (float) (this.screenBounds.maxX() / scaleFactor);
        this.screenRect[3] = (float) ((displayHeight - this.screenBounds.minY()) / scaleFactor);
        return true;
    }

    @EventTarget

    public void onRender(Render3DEvent event) {""",
    "projection helper",
)
print("done")
