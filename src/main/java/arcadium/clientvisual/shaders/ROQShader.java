package arcadium.clientvisual.shaders;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.awt.Color;

public class ROQShader {
    private static int programId = -1;

    private static void init() {
        if (programId == -1) {
            programId = ShaderUtil.createProgram("roq.frag", "vertex.vsh");
        }
    }

    public static void draw(float x, float y, float width, float height, float radius, float borderSize, Color color) {
        if (width <= 0 || height <= 0) return;
        init();
        if (programId == -1) return;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.disableTexture2D();

        GL20.glUseProgram(programId);

        ShaderUtil.uniform2f(programId, "u_size", width, height);
        ShaderUtil.uniform1f(programId, "u_radius", radius);
        ShaderUtil.uniform1f(programId, "u_border_size", borderSize);
        ShaderUtil.uniform4f(programId, "u_color", color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);

        ShaderUtil.drawQuad(x, y, width, height);

        GL20.glUseProgram(0);
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
