/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class TileEntityPistonRenderer
extends TileEntitySpecialRenderer<TileEntityPiston> {
    private final BlockRendererDispatcher blockRenderer = Minecraft.getMinecraft().getBlockRendererDispatcher();

    @Override
    public void renderTileEntityAt(TileEntityPiston tileEntityPiston, double d, double d2, double d3, float f, int n) {
        BlockPos blockPos = tileEntityPiston.getPos();
        IBlockState \u26032 = tileEntityPiston.getPistonState();
        Block \u26033 = \u26032.getBlock();
        if (\u26033.getMaterial() == Material.air || tileEntityPiston.getProgress(f) >= 1.0f) {
            return;
        }
        Tessellator \u26034 = Tessellator.getInstance();
        WorldRenderer \u26035 = \u26034.getWorldRenderer();
        this.bindTexture(TextureMap.locationBlocksTexture);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableBlend();
        GlStateManager.disableCull();
        if (Minecraft.isAmbientOcclusionEnabled()) {
            GlStateManager.shadeModel(7425);
        } else {
            GlStateManager.shadeModel(7424);
        }
        \u26035.begin(7, DefaultVertexFormats.BLOCK);
        \u26035.setTranslation((float)d - (float)blockPos.getX() + tileEntityPiston.getOffsetX(f), (float)d2 - (float)blockPos.getY() + tileEntityPiston.getOffsetY(f), (float)d3 - (float)blockPos.getZ() + tileEntityPiston.getOffsetZ(f));
        World \u26036 = this.getWorld();
        if (\u26033 == Blocks.piston_head && tileEntityPiston.getProgress(f) < 0.5f) {
            \u26032 = \u26032.withProperty(BlockPistonExtension.SHORT, true);
            this.blockRenderer.getBlockModelRenderer().renderModel(\u26036, this.blockRenderer.getModelFromBlockState(\u26032, \u26036, blockPos), \u26032, blockPos, \u26035, true);
        } else if (tileEntityPiston.shouldPistonHeadBeRendered() && !tileEntityPiston.isExtending()) {
            BlockPistonExtension.EnumPistonType enumPistonType = \u26033 == Blocks.sticky_piston ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT;
            IBlockState \u26037 = Blocks.piston_head.getDefaultState().withProperty(BlockPistonExtension.TYPE, enumPistonType).withProperty(BlockPistonExtension.FACING, \u26032.getValue(BlockPistonBase.FACING));
            \u26037 = \u26037.withProperty(BlockPistonExtension.SHORT, tileEntityPiston.getProgress(f) >= 0.5f);
            this.blockRenderer.getBlockModelRenderer().renderModel(\u26036, this.blockRenderer.getModelFromBlockState(\u26037, \u26036, blockPos), \u26037, blockPos, \u26035, true);
            \u26035.setTranslation((float)d - (float)blockPos.getX(), (float)d2 - (float)blockPos.getY(), (float)d3 - (float)blockPos.getZ());
            \u26032.withProperty(BlockPistonBase.EXTENDED, true);
            this.blockRenderer.getBlockModelRenderer().renderModel(\u26036, this.blockRenderer.getModelFromBlockState(\u26032, \u26036, blockPos), \u26032, blockPos, \u26035, true);
        } else {
            this.blockRenderer.getBlockModelRenderer().renderModel(\u26036, this.blockRenderer.getModelFromBlockState(\u26032, \u26036, blockPos), \u26032, blockPos, \u26035, false);
        }
        \u26035.setTranslation(0.0, 0.0, 0.0);
        \u26034.draw();
        RenderHelper.enableStandardItemLighting();
    }
}

