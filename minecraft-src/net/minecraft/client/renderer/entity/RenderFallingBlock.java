/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class RenderFallingBlock
extends Render<EntityFallingBlock> {
    public RenderFallingBlock(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 0.5f;
    }

    @Override
    public void doRender(EntityFallingBlock entityFallingBlock, double d, double d2, double d3, float f, float f2) {
        if (entityFallingBlock.getBlock() == null) {
            return;
        }
        this.bindTexture(TextureMap.locationBlocksTexture);
        IBlockState iBlockState = entityFallingBlock.getBlock();
        Block \u26032 = iBlockState.getBlock();
        BlockPos \u26033 = new BlockPos(entityFallingBlock);
        World \u26034 = entityFallingBlock.getWorldObj();
        if (iBlockState == \u26034.getBlockState(\u26033) || \u26032.getRenderType() == -1) {
            return;
        }
        if (\u26032.getRenderType() != 3) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        GlStateManager.disableLighting();
        Tessellator \u26035 = Tessellator.getInstance();
        WorldRenderer \u26036 = \u26035.getWorldRenderer();
        \u26036.begin(7, DefaultVertexFormats.BLOCK);
        int \u26037 = \u26033.getX();
        int \u26038 = \u26033.getY();
        int \u26039 = \u26033.getZ();
        \u26036.setTranslation((float)(-\u26037) - 0.5f, -\u26038, (float)(-\u26039) - 0.5f);
        BlockRendererDispatcher \u260310 = Minecraft.getMinecraft().getBlockRendererDispatcher();
        IBakedModel \u260311 = \u260310.getModelFromBlockState(iBlockState, \u26034, null);
        \u260310.getBlockModelRenderer().renderModel(\u26034, \u260311, iBlockState, \u26033, \u26036, false);
        \u26036.setTranslation(0.0, 0.0, 0.0);
        \u26035.draw();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        super.doRender(entityFallingBlock, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFallingBlock entityFallingBlock) {
        return TextureMap.locationBlocksTexture;
    }
}

