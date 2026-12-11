/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenTaiga1
extends WorldGenAbstractTree {
    private static final IBlockState field_181636_a = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
    private static final IBlockState field_181637_b = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);

    public WorldGenTaiga1() {
        super(false);
    }

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        int n;
        World world2;
        int n2 = random.nextInt(5) + 7;
        \u2603 = n2 - random.nextInt(2) - 3;
        \u2603 = n2 - \u2603;
        \u2603 = 1 + random.nextInt(\u2603 + 1);
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n2 + 1 > 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n2 && \u26032; ++\u2603) {
            \u26034 = 1;
            \u26034 = \u2603 - blockPos.getY() < \u2603 ? 0 : \u2603;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = blockPos.getX() - \u26034; i <= blockPos.getX() + \u26034 && \u26032; ++i) {
                for (\u2603 = blockPos.getZ() - \u26034; \u2603 <= blockPos.getZ() + \u26034 && \u26032; ++\u2603) {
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
        if (\u26033 != Blocks.grass && \u26033 != Blocks.dirt || blockPos.getY() >= 256 - n2 - 1) {
            return false;
        }
        this.func_175921_a(world2, blockPos.down());
        int \u26034 = 0;
        for (n = blockPos.getY() + n2; n >= blockPos.getY() + \u2603; --n) {
            for (i = blockPos.getX() - \u26034; i <= blockPos.getX() + \u26034; ++i) {
                \u2603 = i - blockPos.getX();
                for (\u2603 = blockPos.getZ() - \u26034; \u2603 <= blockPos.getZ() + \u26034; ++\u2603) {
                    \u2603 = \u2603 - blockPos.getZ();
                    if (Math.abs(\u2603) == \u26034 && Math.abs(\u2603) == \u26034 && \u26034 > 0 || world2.getBlockState(\u2603 = new BlockPos(i, n, \u2603)).getBlock().isFullBlock()) continue;
                    this.setBlockAndNotifyAdequately(world2, \u2603, field_181637_b);
                }
            }
            if (\u26034 >= 1 && n == blockPos.getY() + \u2603 + 1) {
                --\u26034;
                continue;
            }
            if (\u26034 >= \u2603) continue;
            ++\u26034;
        }
        for (n = 0; n < n2 - 1; ++n) {
            Block block = world2.getBlockState(blockPos.up(n)).getBlock();
            if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves) continue;
            this.setBlockAndNotifyAdequately(world2, blockPos.up(n), field_181636_a);
        }
        return true;
    }
}

