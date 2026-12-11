/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public abstract class WorldGenHugeTrees
extends WorldGenAbstractTree {
    protected final int baseHeight;
    protected final IBlockState woodMetadata;
    protected final IBlockState leavesMetadata;
    protected int extraRandomHeight;

    public WorldGenHugeTrees(boolean bl, int n, int n2, IBlockState iBlockState, IBlockState iBlockState2) {
        super(bl);
        this.baseHeight = n;
        this.extraRandomHeight = n2;
        this.woodMetadata = iBlockState;
        this.leavesMetadata = iBlockState2;
    }

    protected int func_150533_a(Random random) {
        int n = random.nextInt(3) + this.baseHeight;
        if (this.extraRandomHeight > 1) {
            n += random.nextInt(this.extraRandomHeight);
        }
        return n;
    }

    private boolean func_175926_c(World world, BlockPos blockPos, int n) {
        boolean bl = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n + 1 > 256) {
            return false;
        }
        for (int i = 0; i <= 1 + n; ++i) {
            \u2603 = 2;
            if (i == 0) {
                \u2603 = 1;
            } else if (i >= 1 + n - 2) {
                \u2603 = 2;
            }
            for (\u2603 = -\u2603; \u2603 <= \u2603 && bl; ++\u2603) {
                for (\u2603 = -\u2603; \u2603 <= \u2603 && bl; ++\u2603) {
                    if (blockPos.getY() + i >= 0 && blockPos.getY() + i < 256 && this.func_150523_a(world.getBlockState(blockPos.add(\u2603, i, \u2603)).getBlock())) continue;
                    bl = false;
                }
            }
        }
        return bl;
    }

    private boolean func_175927_a(BlockPos blockPos, World world) {
        BlockPos blockPos2 = blockPos.down();
        Block \u26032 = world.getBlockState(blockPos2).getBlock();
        if (\u26032 != Blocks.grass && \u26032 != Blocks.dirt || blockPos.getY() < 2) {
            return false;
        }
        this.func_175921_a(world, blockPos2);
        this.func_175921_a(world, blockPos2.east());
        this.func_175921_a(world, blockPos2.south());
        this.func_175921_a(world, blockPos2.south().east());
        return true;
    }

    protected boolean func_175929_a(World world, Random random, BlockPos blockPos, int n) {
        return this.func_175926_c(world, blockPos, n) && this.func_175927_a(blockPos, world);
    }

    protected void func_175925_a(World world, BlockPos blockPos, int n) {
        \u2603 = n * n;
        for (\u2603 = -n; \u2603 <= n + 1; ++\u2603) {
            for (\u2603 = -n; \u2603 <= n + 1; ++\u2603) {
                \u2603 = \u2603 - 1;
                \u2603 = \u2603 - 1;
                if (\u2603 * \u2603 + \u2603 * \u2603 > \u2603 && \u2603 * \u2603 + \u2603 * \u2603 > \u2603 && \u2603 * \u2603 + \u2603 * \u2603 > \u2603 && \u2603 * \u2603 + \u2603 * \u2603 > \u2603 || (\u2603 = world.getBlockState(\u2603 = blockPos.add(\u2603, 0, \u2603)).getBlock().getMaterial()) != Material.air && \u2603 != Material.leaves) continue;
                this.setBlockAndNotifyAdequately(world, \u2603, this.leavesMetadata);
            }
        }
    }

    protected void func_175928_b(World world, BlockPos blockPos, int n) {
        \u2603 = n * n;
        for (\u2603 = -n; \u2603 <= n; ++\u2603) {
            for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                if (\u2603 * \u2603 + \u2603 * \u2603 > \u2603 || (\u2603 = world.getBlockState(\u2603 = blockPos.add(\u2603, 0, \u2603)).getBlock().getMaterial()) != Material.air && \u2603 != Material.leaves) continue;
                this.setBlockAndNotifyAdequately(world, \u2603, this.leavesMetadata);
            }
        }
    }
}

