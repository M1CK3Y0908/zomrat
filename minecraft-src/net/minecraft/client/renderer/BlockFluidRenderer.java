/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockFluidRenderer {
    private TextureAtlasSprite[] atlasSpritesLava = new TextureAtlasSprite[2];
    private TextureAtlasSprite[] atlasSpritesWater = new TextureAtlasSprite[2];

    public BlockFluidRenderer() {
        this.initAtlasSprites();
    }

    protected void initAtlasSprites() {
        TextureMap textureMap = Minecraft.getMinecraft().getTextureMapBlocks();
        this.atlasSpritesLava[0] = textureMap.getAtlasSprite("minecraft:blocks/lava_still");
        this.atlasSpritesLava[1] = textureMap.getAtlasSprite("minecraft:blocks/lava_flow");
        this.atlasSpritesWater[0] = textureMap.getAtlasSprite("minecraft:blocks/water_still");
        this.atlasSpritesWater[1] = textureMap.getAtlasSprite("minecraft:blocks/water_flow");
    }

    public boolean renderFluid(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer) {
        float \u260330;
        float \u260331;
        float \u260324;
        TextureAtlasSprite \u260339;
        BlockLiquid blockLiquid = (BlockLiquid)iBlockState.getBlock();
        blockLiquid.setBlockBoundsBasedOnState(iBlockAccess, blockPos);
        TextureAtlasSprite[] \u26032 = blockLiquid.getMaterial() == Material.lava ? this.atlasSpritesLava : this.atlasSpritesWater;
        int \u26033 = blockLiquid.colorMultiplier(iBlockAccess, blockPos);
        float \u26034 = (float)(\u26033 >> 16 & 0xFF) / 255.0f;
        float \u26035 = (float)(\u26033 >> 8 & 0xFF) / 255.0f;
        float \u26036 = (float)(\u26033 & 0xFF) / 255.0f;
        boolean \u26037 = blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.up(), EnumFacing.UP);
        boolean \u26038 = blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.down(), EnumFacing.DOWN);
        boolean[] \u26039 = new boolean[]{blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.north(), EnumFacing.NORTH), blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.south(), EnumFacing.SOUTH), blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.west(), EnumFacing.WEST), blockLiquid.shouldSideBeRendered(iBlockAccess, blockPos.east(), EnumFacing.EAST)};
        if (!(\u26037 || \u26038 || \u26039[0] || \u26039[1] || \u26039[2] || \u26039[3])) {
            return false;
        }
        boolean \u260310 = false;
        float \u260311 = 0.5f;
        float \u260312 = 1.0f;
        float \u260313 = 0.8f;
        float \u260314 = 0.6f;
        Material \u260315 = blockLiquid.getMaterial();
        float \u260316 = this.getFluidHeight(iBlockAccess, blockPos, \u260315);
        float \u260317 = this.getFluidHeight(iBlockAccess, blockPos.south(), \u260315);
        float \u260318 = this.getFluidHeight(iBlockAccess, blockPos.east().south(), \u260315);
        float \u260319 = this.getFluidHeight(iBlockAccess, blockPos.east(), \u260315);
        double \u260320 = blockPos.getX();
        double \u260321 = blockPos.getY();
        double \u260322 = blockPos.getZ();
        float \u260323 = 0.001f;
        if (\u26037) {
            \u260310 = true;
            \u260339 = \u26032[0];
            \u260324 = (float)BlockLiquid.getFlowDirection(iBlockAccess, blockPos, \u260315);
            if (\u260324 > -999.0f) {
                \u260339 = \u26032[1];
            }
            \u260316 -= \u260323;
            \u260317 -= \u260323;
            \u260318 -= \u260323;
            \u260319 -= \u260323;
            if (\u260324 < -999.0f) {
                \u260331 = \u260339.getInterpolatedU(0.0);
                \u2603 = \u260339.getInterpolatedV(0.0);
                \u260332 = \u260331;
                \u2603 = \u260339.getInterpolatedV(16.0);
                \u260333 = \u260339.getInterpolatedU(16.0);
                \u2603 = \u2603;
                \u2603 = \u260333;
                \u2603 = \u2603;
            } else {
                float f = MathHelper.sin(\u260324) * 0.25f;
                \u2603 = MathHelper.cos(\u260324) * 0.25f;
                \u2603 = 8.0f;
                \u260331 = \u260339.getInterpolatedU(8.0f + (-\u2603 - f) * 16.0f);
                \u2603 = \u260339.getInterpolatedV(8.0f + (-\u2603 + f) * 16.0f);
                \u260332 = \u260339.getInterpolatedU(8.0f + (-\u2603 + f) * 16.0f);
                \u2603 = \u260339.getInterpolatedV(8.0f + (\u2603 + f) * 16.0f);
                \u260333 = \u260339.getInterpolatedU(8.0f + (\u2603 + f) * 16.0f);
                \u2603 = \u260339.getInterpolatedV(8.0f + (\u2603 - f) * 16.0f);
                \u2603 = \u260339.getInterpolatedU(8.0f + (\u2603 - f) * 16.0f);
                \u2603 = \u260339.getInterpolatedV(8.0f + (-\u2603 - f) * 16.0f);
            }
            int \u260325 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, blockPos);
            int \u260326 = \u260325 >> 16 & 0xFFFF;
            int \u260327 = \u260325 & 0xFFFF;
            float \u260328 = \u260312 * \u26034;
            float \u260329 = \u260312 * \u26035;
            \u260330 = \u260312 * \u26036;
            worldRenderer.pos(\u260320 + 0.0, \u260321 + (double)\u260316, \u260322 + 0.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260331, \u2603).lightmap(\u260326, \u260327).endVertex();
            worldRenderer.pos(\u260320 + 0.0, \u260321 + (double)\u260317, \u260322 + 1.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260332, \u2603).lightmap(\u260326, \u260327).endVertex();
            worldRenderer.pos(\u260320 + 1.0, \u260321 + (double)\u260318, \u260322 + 1.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260333, \u2603).lightmap(\u260326, \u260327).endVertex();
            worldRenderer.pos(\u260320 + 1.0, \u260321 + (double)\u260319, \u260322 + 0.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u2603, \u2603).lightmap(\u260326, \u260327).endVertex();
            if (blockLiquid.shouldRenderSides(iBlockAccess, blockPos.up())) {
                worldRenderer.pos(\u260320 + 0.0, \u260321 + (double)\u260316, \u260322 + 0.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260331, \u2603).lightmap(\u260326, \u260327).endVertex();
                worldRenderer.pos(\u260320 + 1.0, \u260321 + (double)\u260319, \u260322 + 0.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u2603, \u2603).lightmap(\u260326, \u260327).endVertex();
                worldRenderer.pos(\u260320 + 1.0, \u260321 + (double)\u260318, \u260322 + 1.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260333, \u2603).lightmap(\u260326, \u260327).endVertex();
                worldRenderer.pos(\u260320 + 0.0, \u260321 + (double)\u260317, \u260322 + 1.0).color(\u260328, \u260329, \u260330, 1.0f).tex(\u260332, \u2603).lightmap(\u260326, \u260327).endVertex();
            }
        }
        if (\u26038) {
            \u260324 = \u26032[0].getMinU();
            \u260331 = \u26032[0].getMaxU();
            float \u260332 = \u26032[0].getMinV();
            float \u260333 = \u26032[0].getMaxV();
            int \u260334 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, blockPos.down());
            int \u260335 = \u260334 >> 16 & 0xFFFF;
            int \u260336 = \u260334 & 0xFFFF;
            worldRenderer.pos(\u260320, \u260321, \u260322 + 1.0).color(\u260311, \u260311, \u260311, 1.0f).tex(\u260324, \u260333).lightmap(\u260335, \u260336).endVertex();
            worldRenderer.pos(\u260320, \u260321, \u260322).color(\u260311, \u260311, \u260311, 1.0f).tex(\u260324, \u260332).lightmap(\u260335, \u260336).endVertex();
            worldRenderer.pos(\u260320 + 1.0, \u260321, \u260322).color(\u260311, \u260311, \u260311, 1.0f).tex(\u260331, \u260332).lightmap(\u260335, \u260336).endVertex();
            worldRenderer.pos(\u260320 + 1.0, \u260321, \u260322 + 1.0).color(\u260311, \u260311, \u260311, 1.0f).tex(\u260331, \u260333).lightmap(\u260335, \u260336).endVertex();
            \u260310 = true;
        }
        for (int \u260337 = 0; \u260337 < 4; ++\u260337) {
            double \u260343;
            double \u260342;
            double \u260341;
            double \u260340;
            int n = 0;
            \u2603 = 0;
            if (\u260337 == 0) {
                --\u2603;
            }
            if (\u260337 == 1) {
                ++\u2603;
            }
            if (\u260337 == 2) {
                --n;
            }
            if (\u260337 == 3) {
                ++n;
            }
            BlockPos \u260338 = blockPos.add(n, 0, \u2603);
            \u260339 = \u26032[1];
            if (!\u26039[\u260337]) continue;
            if (\u260337 == 0) {
                float f = \u260316;
                \u2603 = \u260319;
                \u260340 = \u260320;
                \u260341 = \u260320 + 1.0;
                \u260342 = \u260322 + (double)\u260323;
                \u260343 = \u260322 + (double)\u260323;
            } else if (\u260337 == 1) {
                f = \u260318;
                \u2603 = \u260317;
                \u260340 = \u260320 + 1.0;
                \u260341 = \u260320;
                \u260342 = \u260322 + 1.0 - (double)\u260323;
                \u260343 = \u260322 + 1.0 - (double)\u260323;
            } else if (\u260337 == 2) {
                f = \u260317;
                \u2603 = \u260316;
                \u260340 = \u260320 + (double)\u260323;
                \u260341 = \u260320 + (double)\u260323;
                \u260342 = \u260322 + 1.0;
                \u260343 = \u260322;
            } else {
                f = \u260319;
                \u2603 = \u260318;
                \u260340 = \u260320 + 1.0 - (double)\u260323;
                \u260341 = \u260320 + 1.0 - (double)\u260323;
                \u260342 = \u260322;
                \u260343 = \u260322 + 1.0;
            }
            \u260310 = true;
            \u260330 = \u260339.getInterpolatedU(0.0);
            \u2603 = \u260339.getInterpolatedU(8.0);
            \u2603 = \u260339.getInterpolatedV((1.0f - f) * 16.0f * 0.5f);
            \u2603 = \u260339.getInterpolatedV((1.0f - \u2603) * 16.0f * 0.5f);
            \u2603 = \u260339.getInterpolatedV(8.0);
            int n2 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, \u260338);
            \u2603 = n2 >> 16 & 0xFFFF;
            \u2603 = n2 & 0xFFFF;
            float \u260344 = \u260337 < 2 ? \u260313 : \u260314;
            float \u260345 = \u260312 * \u260344 * \u26034;
            float \u260346 = \u260312 * \u260344 * \u26035;
            float \u260347 = \u260312 * \u260344 * \u26036;
            worldRenderer.pos(\u260340, \u260321 + (double)f, \u260342).color(\u260345, \u260346, \u260347, 1.0f).tex(\u260330, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260341, \u260321 + (double)\u2603, \u260343).color(\u260345, \u260346, \u260347, 1.0f).tex(\u2603, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260341, \u260321 + 0.0, \u260343).color(\u260345, \u260346, \u260347, 1.0f).tex(\u2603, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260340, \u260321 + 0.0, \u260342).color(\u260345, \u260346, \u260347, 1.0f).tex(\u260330, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260340, \u260321 + 0.0, \u260342).color(\u260345, \u260346, \u260347, 1.0f).tex(\u260330, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260341, \u260321 + 0.0, \u260343).color(\u260345, \u260346, \u260347, 1.0f).tex(\u2603, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260341, \u260321 + (double)\u2603, \u260343).color(\u260345, \u260346, \u260347, 1.0f).tex(\u2603, \u2603).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u260340, \u260321 + (double)f, \u260342).color(\u260345, \u260346, \u260347, 1.0f).tex(\u260330, \u2603).lightmap(\u2603, \u2603).endVertex();
        }
        return \u260310;
    }

    private float getFluidHeight(IBlockAccess iBlockAccess, BlockPos blockPos, Material material) {
        int n = 0;
        float \u26032 = 0.0f;
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            BlockPos blockPos2 = blockPos.add(-(\u2603 & 1), 0, -(\u2603 >> 1 & 1));
            if (iBlockAccess.getBlockState(blockPos2.up()).getBlock().getMaterial() == material) {
                return 1.0f;
            }
            IBlockState \u26033 = iBlockAccess.getBlockState(blockPos2);
            Material \u26034 = \u26033.getBlock().getMaterial();
            if (\u26034 == material) {
                int n2 = \u26033.getValue(BlockLiquid.LEVEL);
                if (n2 >= 8 || n2 == 0) {
                    \u26032 += BlockLiquid.getLiquidHeightPercent(n2) * 10.0f;
                    n += 10;
                }
                \u26032 += BlockLiquid.getLiquidHeightPercent(n2);
                ++n;
                continue;
            }
            if (\u26034.isSolid()) continue;
            \u26032 += 1.0f;
            ++n;
        }
        return 1.0f - \u26032 / (float)n;
    }
}

