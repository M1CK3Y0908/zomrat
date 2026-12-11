/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeColorHelper {
    private static final ColorResolver GRASS_COLOR = new ColorResolver(){

        @Override
        public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
            return biomeGenBase.getGrassColorAtPos(blockPos);
        }
    };
    private static final ColorResolver FOLIAGE_COLOR = new ColorResolver(){

        @Override
        public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
            return biomeGenBase.getFoliageColorAtPos(blockPos);
        }
    };
    private static final ColorResolver WATER_COLOR_MULTIPLIER = new ColorResolver(){

        @Override
        public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
            return biomeGenBase.waterColorMultiplier;
        }
    };

    private static int getColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos, ColorResolver colorResolver) {
        int n = 0;
        \u2603 = 0;
        \u2603 = 0;
        for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(blockPos.add(-1, 0, -1), blockPos.add(1, 0, 1))) {
            int n2 = colorResolver.getColorAtPos(iBlockAccess.getBiomeGenForCoords(mutableBlockPos), mutableBlockPos);
            n += (n2 & 0xFF0000) >> 16;
            \u2603 += (n2 & 0xFF00) >> 8;
            \u2603 += n2 & 0xFF;
        }
        return (n / 9 & 0xFF) << 16 | (\u2603 / 9 & 0xFF) << 8 | \u2603 / 9 & 0xFF;
    }

    public static int getGrassColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BiomeColorHelper.getColorAtPos(iBlockAccess, blockPos, GRASS_COLOR);
    }

    public static int getFoliageColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BiomeColorHelper.getColorAtPos(iBlockAccess, blockPos, FOLIAGE_COLOR);
    }

    public static int getWaterColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BiomeColorHelper.getColorAtPos(iBlockAccess, blockPos, WATER_COLOR_MULTIPLIER);
    }

    static interface ColorResolver {
        public int getColorAtPos(BiomeGenBase var1, BlockPos var2);
    }
}

