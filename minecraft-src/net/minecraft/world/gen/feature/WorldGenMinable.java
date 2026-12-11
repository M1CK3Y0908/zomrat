/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 */
package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenMinable
extends WorldGenerator {
    private final IBlockState oreBlock;
    private final int numberOfBlocks;
    private final Predicate<IBlockState> predicate;

    public WorldGenMinable(IBlockState iBlockState, int n) {
        this(iBlockState, n, BlockHelper.forBlock(Blocks.stone));
    }

    public WorldGenMinable(IBlockState iBlockState, int n, Predicate<IBlockState> predicate) {
        this.oreBlock = iBlockState;
        this.numberOfBlocks = n;
        this.predicate = predicate;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        float f = random.nextFloat() * (float)Math.PI;
        double \u26032 = (float)(blockPos.getX() + 8) + MathHelper.sin(f) * (float)this.numberOfBlocks / 8.0f;
        double \u26033 = (float)(blockPos.getX() + 8) - MathHelper.sin(f) * (float)this.numberOfBlocks / 8.0f;
        double \u26034 = (float)(blockPos.getZ() + 8) + MathHelper.cos(f) * (float)this.numberOfBlocks / 8.0f;
        double \u26035 = (float)(blockPos.getZ() + 8) - MathHelper.cos(f) * (float)this.numberOfBlocks / 8.0f;
        double \u26036 = blockPos.getY() + random.nextInt(3) - 2;
        double \u26037 = blockPos.getY() + random.nextInt(3) - 2;
        for (int i = 0; i < this.numberOfBlocks; ++i) {
            float f2 = (float)i / (float)this.numberOfBlocks;
            double \u26038 = \u26032 + (\u26033 - \u26032) * (double)f2;
            double \u26039 = \u26036 + (\u26037 - \u26036) * (double)f2;
            double \u260310 = \u26034 + (\u26035 - \u26034) * (double)f2;
            double \u260311 = random.nextDouble() * (double)this.numberOfBlocks / 16.0;
            double \u260312 = (double)(MathHelper.sin((float)Math.PI * f2) + 1.0f) * \u260311 + 1.0;
            double \u260313 = (double)(MathHelper.sin((float)Math.PI * f2) + 1.0f) * \u260311 + 1.0;
            int \u260314 = MathHelper.floor_double(\u26038 - \u260312 / 2.0);
            int \u260315 = MathHelper.floor_double(\u26039 - \u260313 / 2.0);
            int \u260316 = MathHelper.floor_double(\u260310 - \u260312 / 2.0);
            int \u260317 = MathHelper.floor_double(\u26038 + \u260312 / 2.0);
            int \u260318 = MathHelper.floor_double(\u26039 + \u260313 / 2.0);
            int \u260319 = MathHelper.floor_double(\u260310 + \u260312 / 2.0);
            for (int j = \u260314; j <= \u260317; ++j) {
                double d = ((double)j + 0.5 - \u26038) / (\u260312 / 2.0);
                if (!(d * d < 1.0)) continue;
                for (int k = \u260315; k <= \u260318; ++k) {
                    double d2 = ((double)k + 0.5 - \u26039) / (\u260313 / 2.0);
                    if (!(d * d + d2 * d2 < 1.0)) continue;
                    for (int i2 = \u260316; i2 <= \u260319; ++i2) {
                        double d3 = ((double)i2 + 0.5 - \u260310) / (\u260312 / 2.0);
                        if (!(d * d + d2 * d2 + d3 * d3 < 1.0) || !this.predicate.apply((Object)world.getBlockState(\u2603 = new BlockPos(j, k, i2)))) continue;
                        world.setBlockState(\u2603, this.oreBlock, 2);
                    }
                }
            }
        }
        return true;
    }
}

