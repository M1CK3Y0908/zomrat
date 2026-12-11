/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public abstract class Render<T extends Entity> {
    private static final ResourceLocation shadowTextures = new ResourceLocation("textures/misc/shadow.png");
    protected final RenderManager renderManager;
    protected float shadowSize;
    protected float shadowOpaque = 1.0f;

    protected Render(RenderManager renderManager) {
        this.renderManager = renderManager;
    }

    public boolean shouldRender(T t, ICamera iCamera, double d, double d2, double d3) {
        AxisAlignedBB axisAlignedBB = ((Entity)t).getEntityBoundingBox();
        if (axisAlignedBB.hasNaN() || axisAlignedBB.getAverageEdgeLength() == 0.0) {
            axisAlignedBB = new AxisAlignedBB(((Entity)t).posX - 2.0, ((Entity)t).posY - 2.0, ((Entity)t).posZ - 2.0, ((Entity)t).posX + 2.0, ((Entity)t).posY + 2.0, ((Entity)t).posZ + 2.0);
        }
        return ((Entity)t).isInRangeToRender3d(d, d2, d3) && (((Entity)t).ignoreFrustumCheck || iCamera.isBoundingBoxInFrustum(axisAlignedBB));
    }

    public void doRender(T t, double d, double d2, double d3, float f, float f2) {
        this.renderName(t, d, d2, d3);
    }

    protected void renderName(T t, double d, double d2, double d3) {
        if (!this.canRenderName(t)) {
            return;
        }
        this.renderLivingLabel(t, ((Entity)t).getDisplayName().getFormattedText(), d, d2, d3, 64);
    }

    protected boolean canRenderName(T t) {
        return ((Entity)t).getAlwaysRenderNameTagForRender() && ((Entity)t).hasCustomName();
    }

    protected void renderOffsetLivingLabel(T t, double d, double d2, double d3, String string, float f, double d4) {
        this.renderLivingLabel(t, string, d, d2, d3, 64);
    }

    protected abstract ResourceLocation getEntityTexture(T var1);

    protected boolean bindEntityTexture(T t) {
        ResourceLocation resourceLocation = this.getEntityTexture(t);
        if (resourceLocation == null) {
            return false;
        }
        this.bindTexture(resourceLocation);
        return true;
    }

    public void bindTexture(ResourceLocation resourceLocation) {
        this.renderManager.renderEngine.bindTexture(resourceLocation);
    }

    private void renderEntityOnFire(Entity entity, double d, double d2, double d3, float f) {
        GlStateManager.disableLighting();
        TextureMap textureMap = Minecraft.getMinecraft().getTextureMapBlocks();
        TextureAtlasSprite \u26032 = textureMap.getAtlasSprite("minecraft:blocks/fire_layer_0");
        TextureAtlasSprite \u26033 = textureMap.getAtlasSprite("minecraft:blocks/fire_layer_1");
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        float \u26034 = entity.width * 1.4f;
        GlStateManager.scale(\u26034, \u26034, \u26034);
        Tessellator \u26035 = Tessellator.getInstance();
        WorldRenderer \u26036 = \u26035.getWorldRenderer();
        float \u26037 = 0.5f;
        float \u26038 = 0.0f;
        float \u26039 = entity.height / \u26034;
        float \u260310 = (float)(entity.posY - entity.getEntityBoundingBox().minY);
        GlStateManager.rotate(-this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.translate(0.0f, 0.0f, -0.3f + (float)((int)\u26039) * 0.02f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        float \u260311 = 0.0f;
        int \u260312 = 0;
        \u26036.begin(7, DefaultVertexFormats.POSITION_TEX);
        while (\u26039 > 0.0f) {
            TextureAtlasSprite textureAtlasSprite = \u260312 % 2 == 0 ? \u26032 : \u26033;
            this.bindTexture(TextureMap.locationBlocksTexture);
            float \u260313 = textureAtlasSprite.getMinU();
            float \u260314 = textureAtlasSprite.getMinV();
            float \u260315 = textureAtlasSprite.getMaxU();
            float \u260316 = textureAtlasSprite.getMaxV();
            if (\u260312 / 2 % 2 == 0) {
                float f2 = \u260315;
                \u260315 = \u260313;
                \u260313 = f2;
            }
            \u26036.pos(\u26037 - \u26038, 0.0f - \u260310, \u260311).tex(\u260315, \u260316).endVertex();
            \u26036.pos(-\u26037 - \u26038, 0.0f - \u260310, \u260311).tex(\u260313, \u260316).endVertex();
            \u26036.pos(-\u26037 - \u26038, 1.4f - \u260310, \u260311).tex(\u260313, \u260314).endVertex();
            \u26036.pos(\u26037 - \u26038, 1.4f - \u260310, \u260311).tex(\u260315, \u260314).endVertex();
            \u26039 -= 0.45f;
            \u260310 -= 0.45f;
            \u26037 *= 0.9f;
            \u260311 += 0.03f;
            ++\u260312;
        }
        \u26035.draw();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
    }

    private void renderShadow(Entity entity2, double d, double d2, double d3, float f, float f2) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        this.renderManager.renderEngine.bindTexture(shadowTextures);
        World world = this.getWorldFromRenderManager();
        GlStateManager.depthMask(false);
        float \u26032 = this.shadowSize;
        if (entity2 instanceof EntityLiving) {
            EntityLiving entityLiving = (EntityLiving)entity2;
            \u26032 *= entityLiving.getRenderSizeModifier();
            if (entityLiving.isChild()) {
                \u26032 *= 0.5f;
            }
        }
        double \u26033 = entity2.lastTickPosX + (entity2.posX - entity2.lastTickPosX) * (double)f2;
        double \u26034 = entity2.lastTickPosY + (entity2.posY - entity2.lastTickPosY) * (double)f2;
        double \u26035 = entity2.lastTickPosZ + (entity2.posZ - entity2.lastTickPosZ) * (double)f2;
        int \u26036 = MathHelper.floor_double(\u26033 - (double)\u26032);
        int \u26037 = MathHelper.floor_double(\u26033 + (double)\u26032);
        int \u26038 = MathHelper.floor_double(\u26034 - (double)\u26032);
        int \u26039 = MathHelper.floor_double(\u26034);
        int \u260310 = MathHelper.floor_double(\u26035 - (double)\u26032);
        int \u260311 = MathHelper.floor_double(\u26035 + (double)\u26032);
        double \u260312 = d - \u26033;
        double \u260313 = d2 - \u26034;
        double \u260314 = d3 - \u26035;
        Tessellator \u260315 = Tessellator.getInstance();
        WorldRenderer \u260316 = \u260315.getWorldRenderer();
        \u260316.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        for (BlockPos blockPos : BlockPos.getAllInBoxMutable(new BlockPos(\u26036, \u26038, \u260310), new BlockPos(\u26037, \u26039, \u260311))) {
            Block block = world.getBlockState(blockPos.down()).getBlock();
            if (block.getRenderType() == -1 || world.getLightFromNeighbors(blockPos) <= 3) continue;
            this.renderShadowBlock(block, d, d2, d3, blockPos, f, \u26032, \u260312, \u260313, \u260314);
        }
        \u260315.draw();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    private World getWorldFromRenderManager() {
        return this.renderManager.worldObj;
    }

    private void renderShadowBlock(Block block, double d, double d2, double d3, BlockPos blockPos, float f, float f2, double d4, double d5, double d6) {
        if (!block.isFullCube()) {
            return;
        }
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        double \u26033 = ((double)f - (d2 - ((double)blockPos.getY() + d5)) / 2.0) * 0.5 * (double)this.getWorldFromRenderManager().getLightBrightness(blockPos);
        if (\u26033 < 0.0) {
            return;
        }
        if (\u26033 > 1.0) {
            \u26033 = 1.0;
        }
        double \u26034 = (double)blockPos.getX() + block.getBlockBoundsMinX() + d4;
        double \u26035 = (double)blockPos.getX() + block.getBlockBoundsMaxX() + d4;
        double \u26036 = (double)blockPos.getY() + block.getBlockBoundsMinY() + d5 + 0.015625;
        double \u26037 = (double)blockPos.getZ() + block.getBlockBoundsMinZ() + d6;
        double \u26038 = (double)blockPos.getZ() + block.getBlockBoundsMaxZ() + d6;
        float \u26039 = (float)((d - \u26034) / 2.0 / (double)f2 + 0.5);
        float \u260310 = (float)((d - \u26035) / 2.0 / (double)f2 + 0.5);
        float \u260311 = (float)((d3 - \u26037) / 2.0 / (double)f2 + 0.5);
        float \u260312 = (float)((d3 - \u26038) / 2.0 / (double)f2 + 0.5);
        \u26032.pos(\u26034, \u26036, \u26037).tex(\u26039, \u260311).color(1.0f, 1.0f, 1.0f, (float)\u26033).endVertex();
        \u26032.pos(\u26034, \u26036, \u26038).tex(\u26039, \u260312).color(1.0f, 1.0f, 1.0f, (float)\u26033).endVertex();
        \u26032.pos(\u26035, \u26036, \u26038).tex(\u260310, \u260312).color(1.0f, 1.0f, 1.0f, (float)\u26033).endVertex();
        \u26032.pos(\u26035, \u26036, \u26037).tex(\u260310, \u260311).color(1.0f, 1.0f, 1.0f, (float)\u26033).endVertex();
    }

    public static void renderOffsetAABB(AxisAlignedBB axisAlignedBB, double d, double d2, double d3) {
        GlStateManager.disableTexture2D();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        \u26032.setTranslation(d, d2, d3);
        \u26032.begin(7, DefaultVertexFormats.POSITION_NORMAL);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0f, 0.0f, -1.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0f, 0.0f, -1.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0f, 0.0f, -1.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0f, 0.0f, -1.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0f, 0.0f, 1.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0f, 0.0f, 1.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0f, 0.0f, 1.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0f, 0.0f, 1.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0f, -1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(0.0f, -1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0f, -1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(0.0f, -1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(-1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(-1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(-1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(-1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).normal(1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).normal(1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).normal(1.0f, 0.0f, 0.0f).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).normal(1.0f, 0.0f, 0.0f).endVertex();
        tessellator.draw();
        \u26032.setTranslation(0.0, 0.0, 0.0);
        GlStateManager.enableTexture2D();
    }

    public void doRenderShadowAndFire(Entity entity, double d, double d2, double d3, float f, float f2) {
        if (this.renderManager.options == null) {
            return;
        }
        if (this.renderManager.options.entityShadows && this.shadowSize > 0.0f && !entity.isInvisible() && this.renderManager.isRenderShadow() && (\u2603 = (float)((1.0 - (\u2603 = this.renderManager.getDistanceToCamera(entity.posX, entity.posY, entity.posZ)) / 256.0) * (double)this.shadowOpaque)) > 0.0f) {
            this.renderShadow(entity, d, d2, d3, \u2603, f2);
        }
        if (!(!entity.canRenderOnFire() || entity instanceof EntityPlayer && ((EntityPlayer)entity).isSpectator())) {
            this.renderEntityOnFire(entity, d, d2, d3, f2);
        }
    }

    public FontRenderer getFontRendererFromRenderManager() {
        return this.renderManager.getFontRenderer();
    }

    protected void renderLivingLabel(T t, String string, double d, double d2, double d3, int n) {
        double d4 = ((Entity)t).getDistanceSqToEntity(this.renderManager.livingPlayer);
        if (d4 > (double)(n * n)) {
            return;
        }
        FontRenderer \u26032 = this.getFontRendererFromRenderManager();
        float \u26033 = 1.6f;
        float \u26034 = 0.016666668f * \u26033;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d + 0.0f, (float)d2 + ((Entity)t).height + 0.5f, (float)d3);
        GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.rotate(-this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(-\u26034, -\u26034, \u26034);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        Tessellator \u26035 = Tessellator.getInstance();
        WorldRenderer \u26036 = \u26035.getWorldRenderer();
        int \u26037 = 0;
        if (string.equals("deadmau5")) {
            \u26037 = -10;
        }
        int \u26038 = \u26032.getStringWidth(string) / 2;
        GlStateManager.disableTexture2D();
        \u26036.begin(7, DefaultVertexFormats.POSITION_COLOR);
        \u26036.pos(-\u26038 - 1, -1 + \u26037, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
        \u26036.pos(-\u26038 - 1, 8 + \u26037, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
        \u26036.pos(\u26038 + 1, 8 + \u26037, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
        \u26036.pos(\u26038 + 1, -1 + \u26037, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex();
        \u26035.draw();
        GlStateManager.enableTexture2D();
        \u26032.drawString(string, -\u26032.getStringWidth(string) / 2, \u26037, 0x20FFFFFF);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        \u26032.drawString(string, -\u26032.getStringWidth(string) / 2, \u26037, -1);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.popMatrix();
    }

    public RenderManager getRenderManager() {
        return this.renderManager;
    }
}

