/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class ItemRenderer {
    private static final ResourceLocation RES_MAP_BACKGROUND = new ResourceLocation("textures/map/map_background.png");
    private static final ResourceLocation RES_UNDERWATER_OVERLAY = new ResourceLocation("textures/misc/underwater.png");
    private final Minecraft mc;
    private ItemStack itemToRender;
    private float equippedProgress;
    private float prevEquippedProgress;
    private final RenderManager renderManager;
    private final RenderItem itemRenderer;
    private int equippedItemSlot = -1;

    public ItemRenderer(Minecraft minecraft) {
        this.mc = minecraft;
        this.renderManager = minecraft.getRenderManager();
        this.itemRenderer = minecraft.getRenderItem();
    }

    public void renderItem(EntityLivingBase entityLivingBase, ItemStack itemStack, ItemCameraTransforms.TransformType transformType) {
        if (itemStack == null) {
            return;
        }
        Item item = itemStack.getItem();
        Block \u26032 = Block.getBlockFromItem(item);
        GlStateManager.pushMatrix();
        if (this.itemRenderer.shouldRenderItemIn3D(itemStack)) {
            GlStateManager.scale(2.0f, 2.0f, 2.0f);
            if (this.isBlockTranslucent(\u26032)) {
                GlStateManager.depthMask(false);
            }
        }
        this.itemRenderer.renderItemModelForEntity(itemStack, entityLivingBase, transformType);
        if (this.isBlockTranslucent(\u26032)) {
            GlStateManager.depthMask(true);
        }
        GlStateManager.popMatrix();
    }

    private boolean isBlockTranslucent(Block block) {
        return block != null && block.getBlockLayer() == EnumWorldBlockLayer.TRANSLUCENT;
    }

    private void rotateArroundXAndY(float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(f2, 0.0f, 1.0f, 0.0f);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    private void setLightMapFromPlayer(AbstractClientPlayer abstractClientPlayer) {
        int n = this.mc.theWorld.getCombinedLight(new BlockPos(abstractClientPlayer.posX, abstractClientPlayer.posY + (double)abstractClientPlayer.getEyeHeight(), abstractClientPlayer.posZ), 0);
        float \u26032 = n & 0xFFFF;
        float \u26033 = n >> 16;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, \u26032, \u26033);
    }

    private void rotateWithPlayerRotations(EntityPlayerSP entityPlayerSP, float f) {
        \u2603 = entityPlayerSP.prevRenderArmPitch + (entityPlayerSP.renderArmPitch - entityPlayerSP.prevRenderArmPitch) * f;
        \u2603 = entityPlayerSP.prevRenderArmYaw + (entityPlayerSP.renderArmYaw - entityPlayerSP.prevRenderArmYaw) * f;
        GlStateManager.rotate((entityPlayerSP.rotationPitch - \u2603) * 0.1f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate((entityPlayerSP.rotationYaw - \u2603) * 0.1f, 0.0f, 1.0f, 0.0f);
    }

    private float getMapAngleFromPitch(float f) {
        \u2603 = 1.0f - f / 45.0f + 0.1f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = -MathHelper.cos(\u2603 * (float)Math.PI) * 0.5f + 0.5f;
        return \u2603;
    }

    private void renderRightArm(RenderPlayer renderPlayer) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(54.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(64.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(-62.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.translate(0.25f, -0.85f, 0.75f);
        renderPlayer.renderRightArm(this.mc.thePlayer);
        GlStateManager.popMatrix();
    }

    private void renderLeftArm(RenderPlayer renderPlayer) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(92.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(45.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(41.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.translate(-0.3f, -1.1f, 0.45f);
        renderPlayer.renderLeftArm(this.mc.thePlayer);
        GlStateManager.popMatrix();
    }

    private void renderPlayerArms(AbstractClientPlayer abstractClientPlayer) {
        this.mc.getTextureManager().bindTexture(abstractClientPlayer.getLocationSkin());
        Render render = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
        RenderPlayer \u26032 = (RenderPlayer)render;
        if (!abstractClientPlayer.isInvisible()) {
            GlStateManager.disableCull();
            this.renderRightArm(\u26032);
            this.renderLeftArm(\u26032);
            GlStateManager.enableCull();
        }
    }

    private void renderItemMap(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3) {
        \u2603 = -0.4f * MathHelper.sin(MathHelper.sqrt_float(f3) * (float)Math.PI);
        \u2603 = 0.2f * MathHelper.sin(MathHelper.sqrt_float(f3) * (float)Math.PI * 2.0f);
        \u2603 = -0.2f * MathHelper.sin(f3 * (float)Math.PI);
        GlStateManager.translate(\u2603, \u2603, \u2603);
        \u2603 = this.getMapAngleFromPitch(f);
        GlStateManager.translate(0.0f, 0.04f, -0.72f);
        GlStateManager.translate(0.0f, f2 * -1.2f, 0.0f);
        GlStateManager.translate(0.0f, \u2603 * -0.5f, 0.0f);
        GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * -85.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(0.0f, 1.0f, 0.0f, 0.0f);
        this.renderPlayerArms(abstractClientPlayer);
        \u2603 = MathHelper.sin(f3 * f3 * (float)Math.PI);
        \u2603 = MathHelper.sin(MathHelper.sqrt_float(f3) * (float)Math.PI);
        GlStateManager.rotate(\u2603 * -20.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * -20.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(\u2603 * -80.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(0.38f, 0.38f, 0.38f);
        GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(0.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.translate(-1.0f, -1.0f, 0.0f);
        GlStateManager.scale(0.015625f, 0.015625f, 0.015625f);
        this.mc.getTextureManager().bindTexture(RES_MAP_BACKGROUND);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GL11.glNormal3f((float)0.0f, (float)0.0f, (float)-1.0f);
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(-7.0, 135.0, 0.0).tex(0.0, 1.0).endVertex();
        \u26032.pos(135.0, 135.0, 0.0).tex(1.0, 1.0).endVertex();
        \u26032.pos(135.0, -7.0, 0.0).tex(1.0, 0.0).endVertex();
        \u26032.pos(-7.0, -7.0, 0.0).tex(0.0, 0.0).endVertex();
        tessellator.draw();
        MapData \u26033 = Items.filled_map.getMapData(this.itemToRender, this.mc.theWorld);
        if (\u26033 != null) {
            this.mc.entityRenderer.getMapItemRenderer().renderMap(\u26033, false);
        }
    }

    private void renderPlayerArm(AbstractClientPlayer abstractClientPlayer, float f, float f2) {
        \u2603 = -0.3f * MathHelper.sin(MathHelper.sqrt_float(f2) * (float)Math.PI);
        \u2603 = 0.4f * MathHelper.sin(MathHelper.sqrt_float(f2) * (float)Math.PI * 2.0f);
        \u2603 = -0.4f * MathHelper.sin(f2 * (float)Math.PI);
        GlStateManager.translate(\u2603, \u2603, \u2603);
        GlStateManager.translate(0.64000005f, -0.6f, -0.71999997f);
        GlStateManager.translate(0.0f, f * -0.6f, 0.0f);
        GlStateManager.rotate(45.0f, 0.0f, 1.0f, 0.0f);
        \u2603 = MathHelper.sin(f2 * f2 * (float)Math.PI);
        \u2603 = MathHelper.sin(MathHelper.sqrt_float(f2) * (float)Math.PI);
        GlStateManager.rotate(\u2603 * 70.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * -20.0f, 0.0f, 0.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(abstractClientPlayer.getLocationSkin());
        GlStateManager.translate(-1.0f, 3.6f, 3.5f);
        GlStateManager.rotate(120.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(200.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(-135.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.scale(1.0f, 1.0f, 1.0f);
        GlStateManager.translate(5.6f, 0.0f, 0.0f);
        Render render = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
        GlStateManager.disableCull();
        RenderPlayer \u26032 = (RenderPlayer)render;
        \u26032.renderRightArm(this.mc.thePlayer);
        GlStateManager.enableCull();
    }

    private void doItemUsedTransformations(float f) {
        \u2603 = -0.4f * MathHelper.sin(MathHelper.sqrt_float(f) * (float)Math.PI);
        \u2603 = 0.2f * MathHelper.sin(MathHelper.sqrt_float(f) * (float)Math.PI * 2.0f);
        \u2603 = -0.2f * MathHelper.sin(f * (float)Math.PI);
        GlStateManager.translate(\u2603, \u2603, \u2603);
    }

    private void performDrinking(AbstractClientPlayer abstractClientPlayer, float f) {
        \u2603 = (float)abstractClientPlayer.getItemInUseCount() - f + 1.0f;
        \u2603 = \u2603 / (float)this.itemToRender.getMaxItemUseDuration();
        \u2603 = MathHelper.abs(MathHelper.cos(\u2603 / 4.0f * (float)Math.PI) * 0.1f);
        if (\u2603 >= 0.8f) {
            \u2603 = 0.0f;
        }
        GlStateManager.translate(0.0f, \u2603, 0.0f);
        \u2603 = 1.0f - (float)Math.pow(\u2603, 27.0);
        GlStateManager.translate(\u2603 * 0.6f, \u2603 * -0.5f, \u2603 * 0.0f);
        GlStateManager.rotate(\u2603 * 90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * 10.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(\u2603 * 30.0f, 0.0f, 0.0f, 1.0f);
    }

    private void transformFirstPersonItem(float f, float f2) {
        GlStateManager.translate(0.56f, -0.52f, -0.71999997f);
        GlStateManager.translate(0.0f, f * -0.6f, 0.0f);
        GlStateManager.rotate(45.0f, 0.0f, 1.0f, 0.0f);
        \u2603 = MathHelper.sin(f2 * f2 * (float)Math.PI);
        \u2603 = MathHelper.sin(MathHelper.sqrt_float(f2) * (float)Math.PI);
        GlStateManager.rotate(\u2603 * -20.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * -20.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(\u2603 * -80.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(0.4f, 0.4f, 0.4f);
    }

    private void doBowTransformations(float f, AbstractClientPlayer abstractClientPlayer) {
        GlStateManager.rotate(-18.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(-12.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-8.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.translate(-0.9f, 0.2f, 0.0f);
        float f2 = (float)this.itemToRender.getMaxItemUseDuration() - ((float)abstractClientPlayer.getItemInUseCount() - f + 1.0f);
        \u2603 = f2 / 20.0f;
        \u2603 = (\u2603 * \u2603 + \u2603 * 2.0f) / 3.0f;
        if (\u2603 > 1.0f) {
            \u2603 = 1.0f;
        }
        if (\u2603 > 0.1f) {
            \u2603 = MathHelper.sin((f2 - 0.1f) * 1.3f);
            \u2603 = \u2603 - 0.1f;
            \u2603 = \u2603 * \u2603;
            GlStateManager.translate(\u2603 * 0.0f, \u2603 * 0.01f, \u2603 * 0.0f);
        }
        GlStateManager.translate(\u2603 * 0.0f, \u2603 * 0.0f, \u2603 * 0.1f);
        GlStateManager.scale(1.0f, 1.0f, 1.0f + \u2603 * 0.2f);
    }

    private void doBlockTransformations() {
        GlStateManager.translate(-0.5f, 0.2f, 0.0f);
        GlStateManager.rotate(30.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-80.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(60.0f, 0.0f, 1.0f, 0.0f);
    }

    public void renderItemInFirstPerson(float f) {
        f2 = 1.0f - (this.prevEquippedProgress + (this.equippedProgress - this.prevEquippedProgress) * f);
        EntityPlayerSP entityPlayerSP = this.mc.thePlayer;
        float \u26032 = entityPlayerSP.getSwingProgress(f);
        float \u26033 = entityPlayerSP.prevRotationPitch + (entityPlayerSP.rotationPitch - entityPlayerSP.prevRotationPitch) * f;
        float \u26034 = entityPlayerSP.prevRotationYaw + (entityPlayerSP.rotationYaw - entityPlayerSP.prevRotationYaw) * f;
        this.rotateArroundXAndY(\u26033, \u26034);
        this.setLightMapFromPlayer(entityPlayerSP);
        this.rotateWithPlayerRotations(entityPlayerSP, f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        if (this.itemToRender != null) {
            if (this.itemToRender.getItem() == Items.filled_map) {
                this.renderItemMap(entityPlayerSP, \u26033, f2, \u26032);
            } else if (entityPlayerSP.getItemInUseCount() > 0) {
                EnumAction enumAction = this.itemToRender.getItemUseAction();
                switch (enumAction) {
                    case NONE: {
                        this.transformFirstPersonItem(f2, 0.0f);
                        break;
                    }
                    case EAT: 
                    case DRINK: {
                        this.performDrinking(entityPlayerSP, f);
                        this.transformFirstPersonItem(f2, 0.0f);
                        break;
                    }
                    case BLOCK: {
                        this.transformFirstPersonItem(f2, 0.0f);
                        this.doBlockTransformations();
                        break;
                    }
                    case BOW: {
                        this.transformFirstPersonItem(f2, 0.0f);
                        this.doBowTransformations(f, entityPlayerSP);
                    }
                }
            } else {
                float f2;
                this.doItemUsedTransformations(\u26032);
                this.transformFirstPersonItem(f2, \u26032);
            }
            this.renderItem(entityPlayerSP, this.itemToRender, ItemCameraTransforms.TransformType.FIRST_PERSON);
        } else if (!entityPlayerSP.isInvisible()) {
            this.renderPlayerArm(entityPlayerSP, f2, \u26032);
        }
        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
    }

    public void renderOverlays(float f) {
        GlStateManager.disableAlpha();
        if (this.mc.thePlayer.isEntityInsideOpaqueBlock()) {
            IBlockState \u26035 = this.mc.theWorld.getBlockState(new BlockPos(this.mc.thePlayer));
            EntityPlayerSP \u26032 = this.mc.thePlayer;
            for (int i = 0; i < 8; ++i) {
                double d = \u26032.posX + (double)(((float)((i >> 0) % 2) - 0.5f) * \u26032.width * 0.8f);
                \u2603 = \u26032.posY + (double)(((float)((i >> 1) % 2) - 0.5f) * 0.1f);
                \u2603 = \u26032.posZ + (double)(((float)((i >> 2) % 2) - 0.5f) * \u26032.width * 0.8f);
                BlockPos \u26033 = new BlockPos(d, \u2603 + (double)\u26032.getEyeHeight(), \u2603);
                IBlockState \u26034 = this.mc.theWorld.getBlockState(\u26033);
                if (!\u26034.getBlock().isVisuallyOpaque()) continue;
                \u26035 = \u26034;
            }
            if (\u26035.getBlock().getRenderType() != -1) {
                this.renderBlockInHand(f, this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(\u26035));
            }
        }
        if (!this.mc.thePlayer.isSpectator()) {
            if (this.mc.thePlayer.isInsideOfMaterial(Material.water)) {
                this.renderWaterOverlayTexture(f);
            }
            if (this.mc.thePlayer.isBurning()) {
                this.renderFireInFirstPerson(f);
            }
        }
        GlStateManager.enableAlpha();
    }

    private void renderBlockInHand(float f, TextureAtlasSprite textureAtlasSprite) {
        this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        float \u26033 = 0.1f;
        GlStateManager.color(0.1f, 0.1f, 0.1f, 0.5f);
        GlStateManager.pushMatrix();
        float \u26034 = -1.0f;
        float \u26035 = 1.0f;
        float \u26036 = -1.0f;
        float \u26037 = 1.0f;
        float \u26038 = -0.5f;
        float \u26039 = textureAtlasSprite.getMinU();
        float \u260310 = textureAtlasSprite.getMaxU();
        float \u260311 = textureAtlasSprite.getMinV();
        float \u260312 = textureAtlasSprite.getMaxV();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(-1.0, -1.0, -0.5).tex(\u260310, \u260312).endVertex();
        \u26032.pos(1.0, -1.0, -0.5).tex(\u26039, \u260312).endVertex();
        \u26032.pos(1.0, 1.0, -0.5).tex(\u26039, \u260311).endVertex();
        \u26032.pos(-1.0, 1.0, -0.5).tex(\u260310, \u260311).endVertex();
        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderWaterOverlayTexture(float f) {
        this.mc.getTextureManager().bindTexture(RES_UNDERWATER_OVERLAY);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        float \u26033 = this.mc.thePlayer.getBrightness(f);
        GlStateManager.color(\u26033, \u26033, \u26033, 0.5f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        float \u26034 = 4.0f;
        float \u26035 = -1.0f;
        float \u26036 = 1.0f;
        float \u26037 = -1.0f;
        float \u26038 = 1.0f;
        float \u26039 = -0.5f;
        float \u260310 = -this.mc.thePlayer.rotationYaw / 64.0f;
        float \u260311 = this.mc.thePlayer.rotationPitch / 64.0f;
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(-1.0, -1.0, -0.5).tex(4.0f + \u260310, 4.0f + \u260311).endVertex();
        \u26032.pos(1.0, -1.0, -0.5).tex(0.0f + \u260310, 4.0f + \u260311).endVertex();
        \u26032.pos(1.0, 1.0, -0.5).tex(0.0f + \u260310, 0.0f + \u260311).endVertex();
        \u26032.pos(-1.0, 1.0, -0.5).tex(4.0f + \u260310, 0.0f + \u260311).endVertex();
        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
    }

    private void renderFireInFirstPerson(float f) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 0.9f);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        float \u26033 = 1.0f;
        for (int i = 0; i < 2; ++i) {
            GlStateManager.pushMatrix();
            TextureAtlasSprite textureAtlasSprite = this.mc.getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_1");
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            float \u26034 = textureAtlasSprite.getMinU();
            float \u26035 = textureAtlasSprite.getMaxU();
            float \u26036 = textureAtlasSprite.getMinV();
            float \u26037 = textureAtlasSprite.getMaxV();
            float \u26038 = (0.0f - \u26033) / 2.0f;
            float \u26039 = \u26038 + \u26033;
            float \u260310 = 0.0f - \u26033 / 2.0f;
            float \u260311 = \u260310 + \u26033;
            float \u260312 = -0.5f;
            GlStateManager.translate((float)(-(i * 2 - 1)) * 0.24f, -0.3f, 0.0f);
            GlStateManager.rotate((float)(i * 2 - 1) * 10.0f, 0.0f, 1.0f, 0.0f);
            \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
            \u26032.pos(\u26038, \u260310, \u260312).tex(\u26035, \u26037).endVertex();
            \u26032.pos(\u26039, \u260310, \u260312).tex(\u26034, \u26037).endVertex();
            \u26032.pos(\u26039, \u260311, \u260312).tex(\u26034, \u26036).endVertex();
            \u26032.pos(\u26038, \u260311, \u260312).tex(\u26035, \u26036).endVertex();
            tessellator.draw();
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void updateEquippedItem() {
        this.prevEquippedProgress = this.equippedProgress;
        EntityPlayerSP entityPlayerSP = this.mc.thePlayer;
        ItemStack \u26032 = entityPlayerSP.inventory.getCurrentItem();
        boolean \u26033 = false;
        if (this.itemToRender != null && \u26032 != null) {
            if (!this.itemToRender.getIsItemStackEqual(\u26032)) {
                \u26033 = true;
            }
        } else {
            \u26033 = this.itemToRender != null || \u26032 != null;
        }
        float \u26034 = 0.4f;
        float \u26035 = \u26033 ? 0.0f : 1.0f;
        float \u26036 = MathHelper.clamp_float(\u26035 - this.equippedProgress, -\u26034, \u26034);
        this.equippedProgress += \u26036;
        if (this.equippedProgress < 0.1f) {
            this.itemToRender = \u26032;
            this.equippedItemSlot = entityPlayerSP.inventory.currentItem;
        }
    }

    public void resetEquippedProgress() {
        this.equippedProgress = 0.0f;
    }

    public void resetEquippedProgress2() {
        this.equippedProgress = 0.0f;
    }
}

