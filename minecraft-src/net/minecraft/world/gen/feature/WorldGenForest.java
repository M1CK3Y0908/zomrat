/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenForest
extends WorldGenAbstractTree {
    private static final IBlockState field_181629_a = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.BIRCH);
    private static final IBlockState field_181630_b = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.BIRCH).withProperty(BlockOldLeaf.CHECK_DECAY, false);
    private boolean useExtraRandomHeight;

    public WorldGenForest(boolean bl, boolean bl2) {
        super(bl);
        this.useExtraRandomHeight = bl2;
    }

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        int n;
        World world2;
        int n2 = random.nextInt(3) + 5;
        if (this.useExtraRandomHeight) {
            n2 += random.nextInt(7);
        }
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n2 + 1 > 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n2; ++\u2603) {
            n = 1;
            if (\u2603 == blockPos.getY()) {
                n = 0;
            }
            if (\u2603 >= blockPos.getY() + 1 + n2 - 2) {
                n = 2;
            }
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = blockPos.getX() - n; i <= blockPos.getX() + n && \u26032; ++i) {
                for (\u2603 = blockPos.getZ() - n; \u2603 <= blockPos.getZ() + n && \u26032; ++\u2603) {
                    if (\u2603 >= 0 && \u2603 < 256) {
                        if (this.func_150523_a(world2.getBlockState(mutableBlockPos.set(i, \u2603, \u2603)).getBlock())) continue;
                        \u26032 = false;
                        continue;
                    }
                    \u26032 = false;
                }
            }
        }
        if (!\u26032) {
            return false;
        }
        Block \u26033 = world2.getBlockState(blockPos.down()).getBlock();
        if (\u26033 != Blocks.grass && \u26033 != Blocks.dirt && \u26033 != Blocks.farmland || blockPos.getY() >= 256 - n2 - 1) {
            return false;
        }
        this.func_175921_a(world2, blockPos.down());
        for (n = blockPos.getY() - 3 + n2; n <= blockPos.getY() + n2; ++n) {
            \u2603 = n - (blockPos.getY() + n2);
            i = 1 - \u2603 / 2;
            for (\u2603 = blockPos.getX() - i; \u2603 <= blockPos.getX() + i; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                for (\u2603 = blockPos.getZ() - i; \u2603 <= blockPos.getZ() + i; ++\u2603) {
                    \u2603 = \u2603 - blockPos.getZ();
                    if (Math.abs(\u2603) == i && Math.abs(\u2603) == i && (random.nextInt(2) == 0 || \u2603 == 0) || (\u2603 = world2.getBlockState(\u2603 = new BlockPos(\u2603, n, \u2603)).getBlock()).getMaterial() != Material.air && \u2603.getMaterial() != Material.leaves) continue;
                    this.setBlockAndNotifyAdequately(world2, \u2603, field_181630_b);
                }
            }
        }
        for (n = 0; n < n2; ++n) {
            Block block = world2.getBlockState(blockPos.up(n)).getBlock();
            if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves) continue;
            this.setBlockAndNotifyAdequately(world2, blockPos.up(n), field_181629_a);
        }
        return true;
    }
}

