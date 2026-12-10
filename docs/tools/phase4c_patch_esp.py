"""Phase 4c: make the ESP outline path exception-safe and fix its framebuffer lifecycle.

- shadow / per-entity visibility flags restored by FlagGuard (audit B-15);
- outline/glow flags and the GL attribute + matrix stacks restored in a finally block;
- framebuffer cleared BEFORE use (audit R-7: the legacy code cleared after drawing, so the first
  frame sampled undefined content);
- framebuffer freed when the module is disabled instead of living for the process lifetime (R-8).
"""
import re
import sys

PATH = r"F:\Projects\zomrat\src\main\java\zomrat\clientother\module\modules\ESP.java"

NEW_BLOCK = """if (this.mode.getValue() == 3) {

                    GlStateManager.pushMatrix();

                    GlStateManager.pushAttrib();

                    final boolean previousOutline = this.outline;

                    final boolean previousGlow = this.glow;

                    try {

                        if (this.framebuffer == null
                                || this.framebuffer.framebufferWidth != mc.displayWidth
                                || this.framebuffer.framebufferHeight != mc.displayHeight) {
                            if (this.framebuffer != null) {
                                this.framebuffer.deleteFramebuffer();
                            }
                            this.framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
                        }

                        this.framebuffer.bindFramebuffer(false);

                        // Phase 4c (R-7): clear before use. The legacy code cleared after drawing, so
                        // the first frame after creation/resize sampled undefined texture content.
                        this.framebuffer.framebufferClear();

                        ((IAccessorEntityRenderer) mc.entityRenderer)
                                .callSetupCameraTransform(event.getPartialTicks(), 0);

                        this.outline = false;

                        this.glow = false;

                        this.glowShader.use();

                        // Phase 4c (B-15): these flags cannot be restored by a GL attribute stack, so
                        // they are guarded explicitly; the guard restores even on an exception.
                        try (dev.m1ckey.zombies.render.FlagGuard shadows =
                                     dev.m1ckey.zombies.render.RenderStateManager.shadowsOff(mc)) {

                            for (EntityLivingBase entity : renderedEntities) {

                                Color entityColor = this.getEntityColor(entity);

                                this.glowShader.W(entityColor);

                                try (dev.m1ckey.zombies.render.FlagGuard visible =
                                             dev.m1ckey.zombies.render.RenderStateManager.visible(entity)) {

                                    mc.getRenderManager().renderEntityStatic(
                                            entity, event.getPartialTicks(), true);

                                }

                            }

                        } finally {

                            this.glowShader.stop();

                        }

                        mc.entityRenderer.disableLightmap();

                        mc.entityRenderer.setupOverlayRendering();

                        mc.getFramebuffer().bindFramebuffer(false);

                        this.outlineRenderer.use();

                        RenderUtil.drawFramebuffer(this.framebuffer);

                        this.outlineRenderer.stop();

                        mc.getFramebuffer().bindFramebuffer(false);

                    } finally {

                        this.outline = previousOutline;

                        this.glow = previousGlow;

                        GlStateManager.popAttrib();

                        GlStateManager.popMatrix();

                    }

                }

                """

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

pattern = (r"if \(this\.mode\.getValue\(\) == 3\) \{[\s\S]*?GlStateManager\.popMatrix\(\);\s*\}\s*"
           r"(?=if \(this\.mode\.getValue\(\) == 1 \|\| this\.healthBar\.getValue\(\) == 1\))")
matches = list(re.finditer(pattern, text))
if len(matches) != 1:
    print(f"FAIL outline block: {len(matches)} matches")
    sys.exit(1)
text = text[:matches[0].start()] + NEW_BLOCK + text[matches[0].end():]
print("ok   outline block -> guarded, clear-before-use, FBO handled")

# Free the framebuffer when the module is disabled.
anchor = "public ESP() {\n\n        super(\"ESP\", false);\n\n    }"
if anchor not in text:
    print("FAIL: ESP constructor anchor not found")
    sys.exit(1)
replacement = anchor + """

    /** Phase 4c (R-8): the outline target is released on disable instead of living forever. */
    @Override
    public void onDisabled() {

        super.onDisabled();

        if (this.framebuffer != null) {

            this.framebuffer.deleteFramebuffer();

            this.framebuffer = null;

        }

    }"""
text = text.replace(anchor, replacement, 1)
print("ok   onDisabled releases the framebuffer")

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("done")
