/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class RenderItemFrame
extends Render<EntityItemFrame> {
    private static final ResourceLocation mapBackgroundTextures = new ResourceLocation("textures/map/map_background.png");
    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModelResourceLocation itemFrameModel = new ModelResourceLocation("item_frame", "normal");
    private final ModelResourceLocation mapModel = new ModelResourceLocation("item_frame", "map");
    private RenderItem itemRenderer;

    public RenderItemFrame(RenderManager renderManager, RenderItem renderItem) {
        super(renderManager);
        this.itemRenderer = renderItem;
    }

    @Override
    public void doRender(EntityItemFrame entityItemFrame, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        BlockPos blockPos = entityItemFrame.getHangingPosition();
        double \u26032 = (double)blockPos.getX() - entityItemFrame.posX + d;
        double \u26033 = (double)blockPos.getY() - entityItemFrame.posY + d2;
        double \u26034 = (double)blockPos.getZ() - entityItemFrame.posZ + d3;
        GlStateManager.translate(\u26032 + 0.5, \u26033 + 0.5, \u26034 + 0.5);
        GlStateManager.rotate(180.0f - entityItemFrame.rotationYaw, 0.0f, 1.0f, 0.0f);
        this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
        BlockRendererDispatcher \u26035 = this.mc.getBlockRendererDispatcher();
        ModelManager \u26036 = \u26035.getBlockModelShapes().getModelManager();
        IBakedModel \u26037 = entityItemFrame.getDisplayedItem() != null && entityItemFrame.getDisplayedItem().getItem() == Items.filled_map ? \u26036.getModel(this.mapModel) : \u26036.getModel(this.itemFrameModel);
        GlStateManager.pushMatrix();
        GlStateManager.translate(-0.5f, -0.5f, -0.5f);
        \u26035.getBlockModelRenderer().renderModelBrightnessColor(\u26037, 1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.popMatrix();
        GlStateManager.translate(0.0f, 0.0f, 0.4375f);
        this.renderItem(entityItemFrame);
        GlStateManager.popMatrix();
        this.renderName(entityItemFrame, d + (double)((float)entityItemFrame.facingDirection.getFrontOffsetX() * 0.3f), d2 - 0.25, d3 + (double)((float)entityItemFrame.facingDirection.getFrontOffsetZ() * 0.3f));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityItemFrame entityItemFrame) {
        return null;
    }

    private void renderItem(EntityItemFrame entityItemFrame) {
        ItemStack itemStack = entityItemFrame.getDisplayedItem();
        if (itemStack == null) {
            return;
        }
        EntityItem \u26032 = new EntityItem(entityItemFrame.worldObj, 0.0, 0.0, 0.0, itemStack);
        Item \u26033 = \u26032.getEntityItem().getItem();
        \u26032.getEntityItem().stackSize = 1;
        \u26032.hoverStart = 0.0f;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        int \u26034 = entityItemFrame.getRotation();
        if (\u26033 == Items.filled_map) {
            \u26034 = \u26034 % 4 * 2;
        }
        GlStateManager.rotate((float)\u26034 * 360.0f / 8.0f, 0.0f, 0.0f, 1.0f);
        if (\u26033 == Items.filled_map) {
            this.renderManager.renderEngine.bindTexture(mapBackgroundTextures);
            GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
            float f = 0.0078125f;
            GlStateManager.scale(f, f, f);
            GlStateManager.translate(-64.0f, -64.0f, 0.0f);
            MapData \u26035 = Items.filled_map.getMapData(\u26032.getEntityItem(), entityItemFrame.worldObj);
            GlStateManager.translate(0.0f, 0.0f, -1.0f);
            if (\u26035 != null) {
                this.mc.entityRenderer.getMapItemRenderer().renderMap(\u26035, true);
            }
        } else {
            TextureAtlasSprite \u26036 = null;
            if (\u26033 == Items.compass) {
                \u26036 = this.mc.getTextureMapBlocks().getAtlasSprite(TextureCompass.locationSprite);
                this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                if (\u26036 instanceof TextureCompass) {
                    TextureCompass textureCompass = (TextureCompass)\u26036;
                    double \u26037 = textureCompass.currentAngle;
                    double \u26038 = textureCompass.angleDelta;
                    textureCompass.currentAngle = 0.0;
                    textureCompass.angleDelta = 0.0;
                    textureCompass.updateCompass(entityItemFrame.worldObj, entityItemFrame.posX, entityItemFrame.posZ, MathHelper.wrapAngleTo180_float(180 + entityItemFrame.facingDirection.getHorizontalIndex() * 90), false, true);
                    textureCompass.currentAngle = \u26037;
                    textureCompass.angleDelta = \u26038;
                } else {
                    \u26036 = null;
                }
            }
            GlStateManager.scale(0.5f, 0.5f, 0.5f);
            if (!this.itemRenderer.shouldRenderItemIn3D(\u26032.getEntityItem()) || \u26033 instanceof ItemSkull) {
                GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
            }
            GlStateManager.pushAttrib();
            RenderHelper.enableStandardItemLighting();
            this.itemRenderer.renderItem(\u26032.getEntityItem(), ItemCameraTransforms.TransformType.FIXED);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popAttrib();
            if (\u26036 != null && \u26036.getFrameCount() > 0) {
                \u26036.updateAnimation();
            }
        }
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    @Override
    protected void renderName(EntityItemFrame entityItemFrame, double d, double d2, double d3) {
        if (Minecraft.isGuiEnabled() && entityItemFrame.getDisplayedItem() != null && entityItemFrame.getDisplayedItem().hasDisplayName() && this.renderManager.pointedEntity == entityItemFrame) {
            float f = 1.6f;
            \u2603 = 0.016666668f * f;
            double \u26032 = entityItemFrame.getDistanceSqToEntity(this.renderManager.livingPlayer);
            float f2 = \u2603 = entityItemFrame.isSneaking() ? 32.0f : 64.0f;
            if (\u26032 < (double)(\u2603 * \u2603)) {
                String string = entityItemFrame.getDisplayedItem().getDisplayName();
                if (entityItemFrame.isSneaking()) {
                    FontRenderer fontRenderer = this.getFontRendererFromRenderManager();
                    GlStateManager.pushMatrix();
                    GlStateManager.translate((float)d + 0.0f, (float)d2 + entityItemFrame.height + 0.5f, (float)d3);
                    GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.rotate(-this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
                    GlStateManager.rotate(this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
                    GlStateManager.scale(-\u2603, -\u2603, \u2603);
                    GlStateManager.disableLighting();
                    GlStateManager.translate(0.0f, 0.25f / \u2603, 0.0f);
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(770, 771);
                    Tessellator \u26033 = Tessellator.getInstance();
                    WorldRenderer \u26034 = \u26033.getWorldRenderer();
                    int \u26035 = fontRenderer.getStringWidth(string) / 2;
                    GlStateManager.disableTexture2D();
                    \u26034.begin(7, DefaultVertexFormats.POSITION_COLOR);
                    \u26034.pos(-\u26035 - 1, -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
                    \u26034.pos(-\u26035 - 1, 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
                    \u26034.pos(\u26035 + 1, 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
                    \u26034.pos(\u26035 + 1, -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
                    \u26033.draw();
                    GlStateManager.enableTexture2D();
                    GlStateManager.depthMask(true);
                    fontRenderer.drawString(string, -fontRenderer.getStringWidth(string) / 2, 0, 0x20FFFFFF);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                    GlStateManager.popMatrix();
                } else {
                    this.renderLivingLabel(entityItemFrame, string, d, d2, d3, 64);
                }
            }
        }
    }
}

