/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.lwjgl.util.vector.Matrix4f
 */
package net.minecraft.client.shader;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderManager;
import org.lwjgl.util.vector.Matrix4f;

public class Shader {
    private final ShaderManager manager;
    public final Framebuffer framebufferIn;
    public final Framebuffer framebufferOut;
    private final List<Object> listAuxFramebuffers = Lists.newArrayList();
    private final List<String> listAuxNames = Lists.newArrayList();
    private final List<Integer> listAuxWidths = Lists.newArrayList();
    private final List<Integer> listAuxHeights = Lists.newArrayList();
    private Matrix4f projectionMatrix;

    public Shader(IResourceManager iResourceManager, String string, Framebuffer framebuffer, Framebuffer framebuffer2) throws IOException {
        this.manager = new ShaderManager(iResourceManager, string);
        this.framebufferIn = framebuffer;
        this.framebufferOut = framebuffer2;
    }

    public void deleteShader() {
        this.manager.deleteShader();
    }

    public void addAuxFramebuffer(String string, Object object, int n, int n2) {
        this.listAuxNames.add(this.listAuxNames.size(), string);
        this.listAuxFramebuffers.add(this.listAuxFramebuffers.size(), object);
        this.listAuxWidths.add(this.listAuxWidths.size(), n);
        this.listAuxHeights.add(this.listAuxHeights.size(), n2);
    }

    private void preLoadShader() {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableAlpha();
        GlStateManager.disableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableColorMaterial();
        GlStateManager.enableTexture2D();
        GlStateManager.bindTexture(0);
    }

    public void setProjectionMatrix(Matrix4f matrix4f) {
        this.projectionMatrix = matrix4f;
    }

    public void loadShader(float f) {
        float f2;
        this.preLoadShader();
        this.framebufferIn.unbindFramebuffer();
        f2 = this.framebufferOut.framebufferTextureWidth;
        \u2603 = this.framebufferOut.framebufferTextureHeight;
        GlStateManager.viewport(0, 0, (int)f2, (int)\u2603);
        this.manager.addSamplerTexture("DiffuseSampler", this.framebufferIn);
        for (int i = 0; i < this.listAuxFramebuffers.size(); ++i) {
            this.manager.addSamplerTexture(this.listAuxNames.get(i), this.listAuxFramebuffers.get(i));
            this.manager.getShaderUniformOrDefault("AuxSize" + i).set(this.listAuxWidths.get(i).intValue(), this.listAuxHeights.get(i).intValue());
        }
        this.manager.getShaderUniformOrDefault("ProjMat").set(this.projectionMatrix);
        this.manager.getShaderUniformOrDefault("InSize").set(this.framebufferIn.framebufferTextureWidth, this.framebufferIn.framebufferTextureHeight);
        this.manager.getShaderUniformOrDefault("OutSize").set(f2, \u2603);
        this.manager.getShaderUniformOrDefault("Time").set(f);
        Minecraft \u26032 = Minecraft.getMinecraft();
        this.manager.getShaderUniformOrDefault("ScreenSize").set(\u26032.displayWidth, \u26032.displayHeight);
        this.manager.useShader();
        this.framebufferOut.framebufferClear();
        this.framebufferOut.bindFramebuffer(false);
        GlStateManager.depthMask(false);
        GlStateManager.colorMask(true, true, true, true);
        Tessellator \u26033 = Tessellator.getInstance();
        WorldRenderer \u26034 = \u26033.getWorldRenderer();
        \u26034.begin(7, DefaultVertexFormats.POSITION_COLOR);
        \u26034.pos(0.0, \u2603, 500.0).color(255, 255, 255, 255).endVertex();
        \u26034.pos(f2, \u2603, 500.0).color(255, 255, 255, 255).endVertex();
        \u26034.pos(f2, 0.0, 500.0).color(255, 255, 255, 255).endVertex();
        \u26034.pos(0.0, 0.0, 500.0).color(255, 255, 255, 255).endVertex();
        \u26033.draw();
        GlStateManager.depthMask(true);
        GlStateManager.colorMask(true, true, true, true);
        this.manager.endShader();
        this.framebufferOut.unbindFramebuffer();
        this.framebufferIn.unbindFramebufferTexture();
        for (Object object : this.listAuxFramebuffers) {
            if (!(object instanceof Framebuffer)) continue;
            ((Framebuffer)object).unbindFramebufferTexture();
        }
    }

    public ShaderManager getShaderManager() {
        return this.manager;
    }
}

