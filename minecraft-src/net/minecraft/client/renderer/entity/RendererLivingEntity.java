/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.entity;

import com.google.common.collect.Lists;
import java.nio.FloatBuffer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public abstract class RendererLivingEntity<T extends EntityLivingBase>
extends Render<T> {
    private static final Logger logger = LogManager.getLogger();
    private static final DynamicTexture textureBrightness = new DynamicTexture(16, 16);
    protected ModelBase mainModel;
    protected FloatBuffer brightnessBuffer = GLAllocation.createDirectFloatBuffer(4);
    protected List<LayerRenderer<T>> layerRenderers = Lists.newArrayList();
    protected boolean renderOutlines = false;

    public RendererLivingEntity(RenderManager renderManager, ModelBase modelBase, float f) {
        super(renderManager);
        this.mainModel = modelBase;
        this.shadowSize = f;
    }

    protected <V extends EntityLivingBase, U extends LayerRenderer<V>> boolean addLayer(U u) {
        return this.layerRenderers.add(u);
    }

    protected <V extends EntityLivingBase, U extends LayerRenderer<V>> boolean removeLayer(U u) {
        return this.layerRenderers.remove(u);
    }

    public ModelBase getMainModel() {
        return this.mainModel;
    }

    protected float interpolateRotation(float f, float f2, float f3) {
        for (\u2603 = f2 - f; \u2603 < -180.0f; \u2603 += 360.0f) {
        }
        while (\u2603 >= 180.0f) {
            \u2603 -= 360.0f;
        }
        return f + f3 * \u2603;
    }

    public void transformHeldFull3DItemLayer() {
    }

    @Override
    public void doRender(T t2, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        this.mainModel.swingProgress = this.getSwingProgress(t2, f2);
        this.mainModel.isRiding = ((Entity)t2).isRiding();
        this.mainModel.isChild = ((EntityLivingBase)t2).isChild();
        try {
            float \u26034;
            float \u26033;
            float \u26032;
            \u26032 = this.interpolateRotation(((EntityLivingBase)t2).prevRenderYawOffset, ((EntityLivingBase)t2).renderYawOffset, f2);
            \u2603 = this.interpolateRotation(((EntityLivingBase)t2).prevRotationYawHead, ((EntityLivingBase)t2).rotationYawHead, f2);
            \u26033 = \u2603 - \u26032;
            if (((Entity)t2).isRiding() && ((EntityLivingBase)t2).ridingEntity instanceof EntityLivingBase) {
                EntityLivingBase entityLivingBase = (EntityLivingBase)((EntityLivingBase)t2).ridingEntity;
                \u26032 = this.interpolateRotation(entityLivingBase.prevRenderYawOffset, entityLivingBase.renderYawOffset, f2);
                \u26033 = \u2603 - \u26032;
                \u26034 = MathHelper.wrapAngleTo180_float(\u26033);
                if (\u26034 < -85.0f) {
                    \u26034 = -85.0f;
                }
                if (\u26034 >= 85.0f) {
                    \u26034 = 85.0f;
                }
                \u26032 = \u2603 - \u26034;
                if (\u26034 * \u26034 > 2500.0f) {
                    \u26032 += \u26034 * 0.2f;
                }
            }
            float f3 = ((EntityLivingBase)t2).prevRotationPitch + (((EntityLivingBase)t2).rotationPitch - ((EntityLivingBase)t2).prevRotationPitch) * f2;
            this.renderLivingAt(t2, d, d2, d3);
            \u26034 = this.handleRotationFloat(t2, f2);
            this.rotateCorpse(t2, \u26034, \u26032, f2);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(-1.0f, -1.0f, 1.0f);
            this.preRenderCallback(t2, f2);
            \u2603 = 0.0625f;
            GlStateManager.translate(0.0f, -1.5078125f, 0.0f);
            \u2603 = ((EntityLivingBase)t2).prevLimbSwingAmount + (((EntityLivingBase)t2).limbSwingAmount - ((EntityLivingBase)t2).prevLimbSwingAmount) * f2;
            \u2603 = ((EntityLivingBase)t2).limbSwing - ((EntityLivingBase)t2).limbSwingAmount * (1.0f - f2);
            if (((EntityLivingBase)t2).isChild()) {
                \u2603 *= 3.0f;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            GlStateManager.enableAlpha();
            this.mainModel.setLivingAnimations((EntityLivingBase)t2, \u2603, \u2603, f2);
            this.mainModel.setRotationAngles(\u2603, \u2603, \u26034, \u26033, f3, 0.0625f, (Entity)t2);
            if (this.renderOutlines) {
                boolean bl = this.setScoreTeamColor(t2);
                this.renderModel(t2, \u2603, \u2603, \u26034, \u26033, f3, 0.0625f);
                if (bl) {
                    this.unsetScoreTeamColor();
                }
            } else {
                T t2;
                boolean \u26035 = this.setDoRenderBrightness(t2, f2);
                this.renderModel(t2, \u2603, \u2603, \u26034, \u26033, f3, 0.0625f);
                if (\u26035) {
                    this.unsetBrightness();
                }
                GlStateManager.depthMask(true);
                if (!(t2 instanceof EntityPlayer) || !((EntityPlayer)t2).isSpectator()) {
                    this.renderLayers(t2, \u2603, \u2603, f2, \u26034, \u26033, f3, 0.0625f);
                }
            }
            GlStateManager.disableRescaleNormal();
        }
        catch (Exception exception) {
            logger.error("Couldn't render entity", (Throwable)exception);
        }
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        if (!this.renderOutlines) {
            super.doRender(t2, d, d2, d3, f, f2);
        }
    }

    protected boolean setScoreTeamColor(T t) {
        int n = 0xFFFFFF;
        if (t instanceof EntityPlayer && (\u2603 = (ScorePlayerTeam)((EntityLivingBase)t).getTeam()) != null && (\u2603 = FontRenderer.getFormatFromString(\u2603.getColorPrefix())).length() >= 2) {
            n = this.getFontRendererFromRenderManager().getColorCode(\u2603.charAt(1));
        }
        float \u26032 = (float)(n >> 16 & 0xFF) / 255.0f;
        float \u26033 = (float)(n >> 8 & 0xFF) / 255.0f;
        float \u26034 = (float)(n & 0xFF) / 255.0f;
        GlStateManager.disableLighting();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.color(\u26032, \u26033, \u26034, 1.0f);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        return true;
    }

    protected void unsetScoreTeamColor() {
        GlStateManager.enableLighting();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    protected void renderModel(T t, float f, float f2, float f3, float f4, float f5, float f6) {
        boolean bl = !((Entity)t).isInvisible();
        boolean bl2 = \u2603 = !bl && !((Entity)t).isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer);
        if (bl || \u2603) {
            if (!this.bindEntityTexture(t)) {
                return;
            }
            if (\u2603) {
                GlStateManager.pushMatrix();
                GlStateManager.color(1.0f, 1.0f, 1.0f, 0.15f);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.alphaFunc(516, 0.003921569f);
            }
            this.mainModel.render((Entity)t, f, f2, f3, f4, f5, f6);
            if (\u2603) {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1f);
                GlStateManager.popMatrix();
                GlStateManager.depthMask(true);
            }
        }
    }

    protected boolean setDoRenderBrightness(T t, float f) {
        return this.setBrightness(t, f, true);
    }

    protected boolean setBrightness(T t, float f, boolean bl) {
        float f2 = ((Entity)t).getBrightness(f);
        int \u26032 = this.getColorMultiplier(t, f2, f);
        boolean \u26033 = (\u26032 >> 24 & 0xFF) > 0;
        boolean bl2 = \u2603 = ((EntityLivingBase)t).hurtTime > 0 || ((EntityLivingBase)t).deathTime > 0;
        if (\u26033 || \u2603) {
            if (!\u26033 && !bl) {
                return false;
            }
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
            GlStateManager.enableTexture2D();
            GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)8448);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)OpenGlHelper.defaultTexUnit);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.GL_PRIMARY_COLOR);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)7681);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)OpenGlHelper.defaultTexUnit);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
            GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            GlStateManager.enableTexture2D();
            GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)OpenGlHelper.GL_INTERPOLATE);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)OpenGlHelper.GL_CONSTANT);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.GL_PREVIOUS);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE2_RGB, (int)OpenGlHelper.GL_CONSTANT);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND2_RGB, (int)770);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)7681);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)OpenGlHelper.GL_PREVIOUS);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
            this.brightnessBuffer.position(0);
            if (\u2603) {
                this.brightnessBuffer.put(1.0f);
                this.brightnessBuffer.put(0.0f);
                this.brightnessBuffer.put(0.0f);
                this.brightnessBuffer.put(0.3f);
            } else {
                \u2603 = (float)(\u26032 >> 24 & 0xFF) / 255.0f;
                \u2603 = (float)(\u26032 >> 16 & 0xFF) / 255.0f;
                \u2603 = (float)(\u26032 >> 8 & 0xFF) / 255.0f;
                \u2603 = (float)(\u26032 & 0xFF) / 255.0f;
                this.brightnessBuffer.put(\u2603);
                this.brightnessBuffer.put(\u2603);
                this.brightnessBuffer.put(\u2603);
                this.brightnessBuffer.put(1.0f - \u2603);
            }
            this.brightnessBuffer.flip();
            GL11.glTexEnv((int)8960, (int)8705, (FloatBuffer)this.brightnessBuffer);
            GlStateManager.setActiveTexture(OpenGlHelper.GL_TEXTURE2);
            GlStateManager.enableTexture2D();
            GlStateManager.bindTexture(textureBrightness.getGlTextureId());
            GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)8448);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)OpenGlHelper.GL_PREVIOUS);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.lightmapTexUnit);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)7681);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)OpenGlHelper.GL_PREVIOUS);
            GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
            return true;
        }
        return false;
    }

    protected void unsetBrightness() {
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.enableTexture2D();
        GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)OpenGlHelper.defaultTexUnit);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.GL_PRIMARY_COLOR);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)OpenGlHelper.defaultTexUnit);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_ALPHA, (int)OpenGlHelper.GL_PRIMARY_COLOR);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_ALPHA, (int)770);
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)5890);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.GL_PREVIOUS);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)5890);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.setActiveTexture(OpenGlHelper.GL_TEXTURE2);
        GlStateManager.disableTexture2D();
        GlStateManager.bindTexture(0);
        GL11.glTexEnvi((int)8960, (int)8704, (int)OpenGlHelper.GL_COMBINE);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_RGB, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND1_RGB, (int)768);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_RGB, (int)5890);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE1_RGB, (int)OpenGlHelper.GL_PREVIOUS);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_COMBINE_ALPHA, (int)8448);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_OPERAND0_ALPHA, (int)770);
        GL11.glTexEnvi((int)8960, (int)OpenGlHelper.GL_SOURCE0_ALPHA, (int)5890);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    protected void renderLivingAt(T t, double d, double d2, double d3) {
        GlStateManager.translate((float)d, (float)d2, (float)d3);
    }

    protected void rotateCorpse(T t, float f, float f2, float f3) {
        GlStateManager.rotate(180.0f - f2, 0.0f, 1.0f, 0.0f);
        if (((EntityLivingBase)t).deathTime > 0) {
            \u2603 = ((float)((EntityLivingBase)t).deathTime + f3 - 1.0f) / 20.0f * 1.6f;
            if ((\u2603 = MathHelper.sqrt_float(\u2603)) > 1.0f) {
                \u2603 = 1.0f;
            }
            GlStateManager.rotate(\u2603 * this.getDeathMaxRotation(t), 0.0f, 0.0f, 1.0f);
        } else {
            String string = EnumChatFormatting.getTextWithoutFormattingCodes(((Entity)t).getName());
            if (string != null && (string.equals("Dinnerbone") || string.equals("Grumm")) && (!(t instanceof EntityPlayer) || ((EntityPlayer)t).isWearing(EnumPlayerModelParts.CAPE))) {
                GlStateManager.translate(0.0f, ((EntityLivingBase)t).height + 0.1f, 0.0f);
                GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
            }
        }
    }

    protected float getSwingProgress(T t, float f) {
        return ((EntityLivingBase)t).getSwingProgress(f);
    }

    protected float handleRotationFloat(T t, float f) {
        return (float)((EntityLivingBase)t).ticksExisted + f;
    }

    protected void renderLayers(T t, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        for (LayerRenderer<T> layerRenderer : this.layerRenderers) {
            boolean bl = this.setBrightness(t, f3, layerRenderer.shouldCombineTextures());
            layerRenderer.doRenderLayer(t, f, f2, f3, f4, f5, f6, f7);
            if (!bl) continue;
            this.unsetBrightness();
        }
    }

    protected float getDeathMaxRotation(T t) {
        return 90.0f;
    }

    protected int getColorMultiplier(T t, float f, float f2) {
        return 0;
    }

    protected void preRenderCallback(T t, float f) {
    }

    @Override
    public void renderName(T t, double d, double d2, double d3) {
        if (!this.canRenderName(t)) {
            return;
        }
        \u2603 = ((Entity)t).getDistanceSqToEntity(this.renderManager.livingPlayer);
        float f = \u2603 = ((Entity)t).isSneaking() ? 32.0f : 64.0f;
        if (\u2603 >= (double)(\u2603 * \u2603)) {
            return;
        }
        String string = ((Entity)t).getDisplayName().getFormattedText();
        float \u26032 = 0.02666667f;
        GlStateManager.alphaFunc(516, 0.1f);
        if (((Entity)t).isSneaking()) {
            FontRenderer fontRenderer = this.getFontRendererFromRenderManager();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)d, (float)d2 + ((EntityLivingBase)t).height + 0.5f - (((EntityLivingBase)t).isChild() ? ((EntityLivingBase)t).height / 2.0f : 0.0f), (float)d3);
            GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
            GlStateManager.rotate(-this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
            GlStateManager.scale(-0.02666667f, -0.02666667f, 0.02666667f);
            GlStateManager.translate(0.0f, 9.374999f, 0.0f);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.disableTexture2D();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            int \u26033 = fontRenderer.getStringWidth(string) / 2;
            Tessellator \u26034 = Tessellator.getInstance();
            WorldRenderer \u26035 = \u26034.getWorldRenderer();
            \u26035.begin(7, DefaultVertexFormats.POSITION_COLOR);
            \u26035.pos(-\u26033 - 1, -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
            \u26035.pos(-\u26033 - 1, 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
            \u26035.pos(\u26033 + 1, 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
            \u26035.pos(\u26033 + 1, -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
            \u26034.draw();
            GlStateManager.enableTexture2D();
            GlStateManager.depthMask(true);
            fontRenderer.drawString(string, -fontRenderer.getStringWidth(string) / 2, 0, 0x20FFFFFF);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.popMatrix();
        } else {
            this.renderOffsetLivingLabel(t, d, d2 - (((EntityLivingBase)t).isChild() ? (double)(((EntityLivingBase)t).height / 2.0f) : 0.0), d3, string, 0.02666667f, \u2603);
        }
    }

    @Override
    protected boolean canRenderName(T t2) {
        T t2;
        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
        if (t2 instanceof EntityPlayer && t2 != entityPlayerSP) {
            Team team = ((EntityLivingBase)t2).getTeam();
            \u2603 = entityPlayerSP.getTeam();
            if (team != null) {
                Team.EnumVisible enumVisible = team.getNameTagVisibility();
                switch (enumVisible) {
                    case ALWAYS: {
                        return true;
                    }
                    case NEVER: {
                        return false;
                    }
                    case HIDE_FOR_OTHER_TEAMS: {
                        return \u2603 == null || team.isSameTeam(\u2603);
                    }
                    case HIDE_FOR_OWN_TEAM: {
                        return \u2603 == null || !team.isSameTeam(\u2603);
                    }
                }
                return true;
            }
        }
        return Minecraft.isGuiEnabled() && t2 != this.renderManager.livingPlayer && !((Entity)t2).isInvisibleToPlayer(entityPlayerSP) && ((EntityLivingBase)t2).riddenByEntity == null;
    }

    public void setRenderOutlines(boolean bl) {
        this.renderOutlines = bl;
    }

    @Override
    protected /* synthetic */ boolean canRenderName(Entity entity) {
        return this.canRenderName((T)((EntityLivingBase)entity));
    }

    @Override
    public /* synthetic */ void renderName(Entity entity, double d, double d2, double d3) {
        this.renderName((T)((EntityLivingBase)entity), d, d2, d3);
    }

    static {
        int[] nArray = textureBrightness.getTextureData();
        for (int i = 0; i < 256; ++i) {
            nArray[i] = -1;
        }
        textureBrightness.updateDynamicTexture();
    }
}

