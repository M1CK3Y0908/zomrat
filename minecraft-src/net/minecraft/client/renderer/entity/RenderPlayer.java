/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerArrow;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerDeadmau5Head;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Score;
import net.minecraft.util.ResourceLocation;

public class RenderPlayer
extends RendererLivingEntity<AbstractClientPlayer> {
    private boolean smallArms;

    public RenderPlayer(RenderManager renderManager) {
        this(renderManager, false);
    }

    public RenderPlayer(RenderManager renderManager, boolean bl) {
        super(renderManager, new ModelPlayer(0.0f, bl), 0.5f);
        this.smallArms = bl;
        this.addLayer(new LayerBipedArmor(this));
        this.addLayer(new LayerHeldItem(this));
        this.addLayer(new LayerArrow(this));
        this.addLayer(new LayerDeadmau5Head(this));
        this.addLayer(new LayerCape(this));
        this.addLayer(new LayerCustomHead(this.getMainModel().bipedHead));
    }

    @Override
    public ModelPlayer getMainModel() {
        return (ModelPlayer)super.getMainModel();
    }

    @Override
    public void doRender(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3, float f, float f2) {
        if (abstractClientPlayer.isUser() && this.renderManager.livingPlayer != abstractClientPlayer) {
            return;
        }
        double d4 = d2;
        if (abstractClientPlayer.isSneaking() && !(abstractClientPlayer instanceof EntityPlayerSP)) {
            d4 -= 0.125;
        }
        this.setModelVisibilities(abstractClientPlayer);
        super.doRender(abstractClientPlayer, d, d4, d3, f, f2);
    }

    private void setModelVisibilities(AbstractClientPlayer abstractClientPlayer) {
        ModelPlayer modelPlayer = this.getMainModel();
        if (abstractClientPlayer.isSpectator()) {
            modelPlayer.setInvisible(false);
            modelPlayer.bipedHead.showModel = true;
            modelPlayer.bipedHeadwear.showModel = true;
        } else {
            ItemStack itemStack = abstractClientPlayer.inventory.getCurrentItem();
            modelPlayer.setInvisible(true);
            modelPlayer.bipedHeadwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.HAT);
            modelPlayer.bipedBodyWear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.JACKET);
            modelPlayer.bipedLeftLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_PANTS_LEG);
            modelPlayer.bipedRightLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_PANTS_LEG);
            modelPlayer.bipedLeftArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_SLEEVE);
            modelPlayer.bipedRightArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_SLEEVE);
            modelPlayer.heldItemLeft = 0;
            modelPlayer.aimedBow = false;
            modelPlayer.isSneak = abstractClientPlayer.isSneaking();
            if (itemStack == null) {
                modelPlayer.heldItemRight = 0;
            } else {
                modelPlayer.heldItemRight = 1;
                if (abstractClientPlayer.getItemInUseCount() > 0) {
                    EnumAction enumAction = itemStack.getItemUseAction();
                    if (enumAction == EnumAction.BLOCK) {
                        modelPlayer.heldItemRight = 3;
                    } else if (enumAction == EnumAction.BOW) {
                        modelPlayer.aimedBow = true;
                    }
                }
            }
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractClientPlayer abstractClientPlayer) {
        return abstractClientPlayer.getLocationSkin();
    }

    @Override
    public void transformHeldFull3DItemLayer() {
        GlStateManager.translate(0.0f, 0.1875f, 0.0f);
    }

    @Override
    protected void preRenderCallback(AbstractClientPlayer abstractClientPlayer, float f) {
        \u2603 = 0.9375f;
        GlStateManager.scale(\u2603, \u2603, \u2603);
    }

    @Override
    protected void renderOffsetLivingLabel(AbstractClientPlayer abstractClientPlayer2, double d, double d2, double d3, String string, float f, double d4) {
        AbstractClientPlayer abstractClientPlayer2;
        if (d4 < 100.0 && (\u2603 = (\u2603 = abstractClientPlayer2.getWorldScoreboard()).getObjectiveInDisplaySlot(2)) != null) {
            Score score = \u2603.getValueFromObjective(abstractClientPlayer2.getName(), \u2603);
            this.renderLivingLabel(abstractClientPlayer2, score.getScorePoints() + " " + \u2603.getDisplayName(), d, d2, d3, 64);
            d2 += (double)((float)this.getFontRendererFromRenderManager().FONT_HEIGHT * 1.15f * f);
        }
        super.renderOffsetLivingLabel(abstractClientPlayer2, d, d2, d3, string, f, d4);
    }

    public void renderRightArm(AbstractClientPlayer abstractClientPlayer) {
        float f = 1.0f;
        GlStateManager.color(f, f, f);
        ModelPlayer \u26032 = this.getMainModel();
        this.setModelVisibilities(abstractClientPlayer);
        \u26032.swingProgress = 0.0f;
        \u26032.isSneak = false;
        \u26032.setRotationAngles(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f, abstractClientPlayer);
        \u26032.renderRightArm();
    }

    public void renderLeftArm(AbstractClientPlayer abstractClientPlayer) {
        float f = 1.0f;
        GlStateManager.color(f, f, f);
        ModelPlayer \u26032 = this.getMainModel();
        this.setModelVisibilities(abstractClientPlayer);
        \u26032.isSneak = false;
        \u26032.swingProgress = 0.0f;
        \u26032.setRotationAngles(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f, abstractClientPlayer);
        \u26032.renderLeftArm();
    }

    @Override
    protected void renderLivingAt(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3) {
        if (abstractClientPlayer.isEntityAlive() && abstractClientPlayer.isPlayerSleeping()) {
            super.renderLivingAt(abstractClientPlayer, d + (double)abstractClientPlayer.renderOffsetX, d2 + (double)abstractClientPlayer.renderOffsetY, d3 + (double)abstractClientPlayer.renderOffsetZ);
        } else {
            super.renderLivingAt(abstractClientPlayer, d, d2, d3);
        }
    }

    @Override
    protected void rotateCorpse(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3) {
        if (abstractClientPlayer.isEntityAlive() && abstractClientPlayer.isPlayerSleeping()) {
            GlStateManager.rotate(abstractClientPlayer.getBedOrientationInDegrees(), 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(this.getDeathMaxRotation(abstractClientPlayer), 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(270.0f, 0.0f, 1.0f, 0.0f);
        } else {
            super.rotateCorpse(abstractClientPlayer, f, f2, f3);
        }
    }

    @Override
    public /* synthetic */ ModelBase getMainModel() {
        return this.getMainModel();
    }
}

