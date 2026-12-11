/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockVine;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenHugeTrees;

public class WorldGenMegaJungle
extends WorldGenHugeTrees {
    public WorldGenMegaJungle(boolean bl, int n, int n2, IBlockState iBlockState, IBlockState iBlockState2) {
        super(bl, n, n2, iBlockState, iBlockState2);
    }

    @Override
    public boolean generate(World world, Random random2, BlockPos blockPos) {
        int n = this.func_150533_a(random2);
        if (!this.func_175929_a(world, random2, blockPos, n)) {
            return false;
        }
        this.func_175930_c(world, blockPos.up(n), 2);
        for (\u2603 = blockPos.getY() + n - 2 - random2.nextInt(4); \u2603 > blockPos.getY() + n / 2; \u2603 -= 2 + random2.nextInt(4)) {
            Random random2;
            int \u26034;
            float f = random2.nextFloat() * (float)Math.PI * 2.0f;
            int \u26032 = blockPos.getX() + (int)(0.5f + MathHelper.cos(f) * 4.0f);
            int \u26033 = blockPos.getZ() + (int)(0.5f + MathHelper.sin(f) * 4.0f);
            for (\u26034 = 0; \u26034 < 5; ++\u26034) {
                \u26032 = blockPos.getX() + (int)(1.5f + MathHelper.cos(f) * (float)\u26034);
                \u26033 = blockPos.getZ() + (int)(1.5f + MathHelper.sin(f) * (float)\u26034);
                this.setBlockAndNotifyAdequately(world, new BlockPos(\u26032, \u2603 - 3 + \u26034 / 2, \u26033), this.woodMetadata);
            }
            \u26034 = 1 + random2.nextInt(2);
            int \u26035 = \u2603;
            for (int i = \u26035 - \u26034; i <= \u26035; ++i) {
                \u2603 = i - \u26035;
                this.func_175928_b(world, new BlockPos(\u26032, i, \u26033), 1 - \u2603);
            }
        }
        for (int i = 0; i < n; ++i) {
            BlockPos blockPos2 = blockPos.up(i);
            if (this.func_150523_a(world.getBlockState(blockPos2).getBlock())) {
                this.setBlockAndNotifyAdequately(world, blockPos2, this.woodMetadata);
                if (i > 0) {
                    this.func_181632_a(world, random2, blockPos2.west(), BlockVine.EAST);
                    this.func_181632_a(world, random2, blockPos2.north(), BlockVine.SOUTH);
                }
            }
            if (i >= n - 1) continue;
            \u2603 = blockPos2.east();
            if (this.func_150523_a(world.getBlockState(\u2603).getBlock())) {
                this.setBlockAndNotifyAdequately(world, \u2603, this.woodMetadata);
                if (i > 0) {
                    this.func_181632_a(world, random2, \u2603.east(), BlockVine.WEST);
                    this.func_181632_a(world, random2, \u2603.north(), BlockVine.SOUTH);
                }
            }
            if (this.func_150523_a(world.getBlockState(\u2603 = blockPos2.south().east()).getBlock())) {
                this.setBlockAndNotifyAdequately(world, \u2603, this.woodMetadata);
                if (i > 0) {
                    this.func_181632_a(world, random2, \u2603.east(), BlockVine.WEST);
                    this.func_181632_a(world, random2, \u2603.south(), BlockVine.NORTH);
                }
            }
            if (!this.func_150523_a(world.getBlockState(\u2603 = blockPos2.south()).getBlock())) continue;
            this.setBlockAndNotifyAdequately(world, \u2603, this.woodMetadata);
            if (i <= 0) continue;
            this.func_181632_a(world, random2, \u2603.west(), BlockVine.EAST);
            this.func_181632_a(world, random2, \u2603.south(), BlockVine.NORTH);
        }
        return true;
    }

    private void func_181632_a(World world, Random random, BlockPos blockPos, PropertyBool propertyBool) {
        if (random.nextInt(3) > 0 && world.isAirBlock(blockPos)) {
            this.setBlockAndNotifyAdequately(world, blockPos, Blocks.vine.getDefaultState().withProperty(propertyBool, true));
        }
    }

    private void func_175930_c(World world, BlockPos blockPos, int n) {
        \u2603 = 2;
        for (\u2603 = -\u2603; \u2603 <= 0; ++\u2603) {
            this.func_175925_a(world, blockPos.up(\u2603), n + 1 - \u2603);
        }
    }
}

