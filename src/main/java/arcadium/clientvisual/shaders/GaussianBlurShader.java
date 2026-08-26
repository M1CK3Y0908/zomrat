package arcadium.clientvisual.shaders;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

import java.nio.FloatBuffer;

public class GaussianBlurShader {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static int programId = -1;
    private static Framebuffer inputFramebuffer;
    private static Framebuffer outputFramebuffer;
    private static GaussianKernel kernel = new GaussianKernel(0);

    private static void checkFBO() {
        if (inputFramebuffer == null || inputFramebuffer.framebufferWidth != mc.displayWidth || inputFramebuffer.framebufferHeight != mc.displayHeight) {
            if (inputFramebuffer != null) inputFramebuffer.deleteFramebuffer();
            if (outputFramebuffer != null) outputFramebuffer.deleteFramebuffer();
            inputFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
            outputFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
            inputFramebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
            outputFramebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    private static void init() {
        if (programId == -1) {
            programId = ShaderUtil.createProgram("blur.frag", "vertex.vsh");
        }
    }

    public static void renderBlur(float radius, float compression, Runnable renderMask) {
        if (!Display.isVisible() || renderMask == null) return;
        init();
        if (programId == -1) return;
        checkFBO();

        int rad = Math.max(1, (int) radius);
        boolean isMac = System.getProperty("os.name").toLowerCase().contains("mac");
        int otherTextureUnit = isMac ? 2 : 16;
        int glOtherTexture = isMac ? GL13.GL_TEXTURE2 : GL13.GL_TEXTURE16;

        // 1. 抓取需模糊区域的遮罩 (Mask)
        inputFramebuffer.framebufferClear();
        inputFramebuffer.bindFramebuffer(true);
        mc.entityRenderer.setupOverlayRendering();
        renderMask.run();

        // 2. 第一 Pass：水平模糊 (Horizontal Pass)
        outputFramebuffer.framebufferClear();
        outputFramebuffer.bindFramebuffer(true);
        mc.entityRenderer.setupOverlayRendering();
        GL20.glUseProgram(programId);

        if (kernel.getSize() != rad) {
            kernel = new GaussianKernel(rad);
            kernel.compute();
            FloatBuffer fb = BufferUtils.createFloatBuffer(rad);
            fb.put(kernel.getKernel());
            fb.flip();
            ShaderUtil.uniform1f(programId, "u_radius", (float) rad);
            ShaderUtil.uniformFB(programId, "u_kernel", fb);
            ShaderUtil.uniform1i(programId, "u_diffuse_sampler", 0);
            ShaderUtil.uniform1i(programId, "u_other_sampler", otherTextureUnit);
        }

        ShaderUtil.uniform2f(programId, "u_texel_size", 1.0F / mc.displayWidth, 1.0F / mc.displayHeight);
        ShaderUtil.uniform2f(programId, "u_direction", compression, 0.0F);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.0F);

        mc.getFramebuffer().bindFramebufferTexture();
        ShaderUtil.drawFullScreenQuad();

        // 3. 第二 Pass：垂直模糊并混合回主缓冲 (Vertical Pass)
        mc.getFramebuffer().bindFramebuffer(true);
        mc.entityRenderer.setupOverlayRendering();
        ShaderUtil.uniform2f(programId, "u_direction", 0.0F, compression);

        outputFramebuffer.bindFramebufferTexture();
        GL13.glActiveTexture(glOtherTexture);
        inputFramebuffer.bindFramebufferTexture();
        GL13.glActiveTexture(GL13.GL_TEXTURE0);

        ShaderUtil.drawFullScreenQuad();

        // 4. 重置与恢复状态，彻底防止 OpenGL 纹理与着色器状态污染
        GL13.glActiveTexture(glOtherTexture);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        GL20.glUseProgram(0);

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        mc.entityRenderer.setupOverlayRendering();
    }
}
