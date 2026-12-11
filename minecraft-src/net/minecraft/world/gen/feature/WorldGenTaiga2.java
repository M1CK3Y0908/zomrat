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

public class WorldGenTaiga2
extends WorldGenAbstractTree {
    private static final IBlockState field_181645_a = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
    private static final IBlockState field_181646_b = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);

    public WorldGenTaiga2(boolean bl) {
        super(bl);
    }

    @Override
    public boolean generate(World world2, Random random2, BlockPos blockPos) {
        Random random2;
        int \u26037;
        World world2;
        int \u26036;
        int n = random2.nextInt(4) + 6;
        \u2603 = 1 + random2.nextInt(2);
        \u2603 = n - \u2603;
        \u2603 = 2 + random2.nextInt(2);
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n + 1 > 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n && \u26032; ++\u2603) {
            \u26034 = 1;
            \u26034 = \u2603 - blockPos.getY() < \u2603 ? 0 : \u2603;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (\u26036 = blockPos.getX() - \u26034; \u26036 <= blockPos.getX() + \u26034 && \u26032; ++\u26036) {
                for (\u26037 = blockPos.getZ() - \u26034; \u26037 <= blockPos.getZ() + \u26034 && \u26032; ++\u26037) {
                    if (\u2603 >= 0 && \u2603 < 256) {
                        Block block = world2.getBlockState(mutableBlockPos.set(\u26036, \u2603, \u26037)).getBlock();
                        if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) continue;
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
        if (\u26033 != Blocks.grass && \u26033 != Blocks.dirt && \u26033 != Blocks.farmland || blockPos.getY() >= 256 - n - 1) {
            return false;
        }
        this.func_175921_a(world2, blockPos.down());
        int \u26034 = random2.nextInt(2);
        int \u26035 = 1;
        \u26036 = 0;
        for (\u26037 = 0; \u26037 <= \u2603; ++\u26037) {
            \u2603 = blockPos.getY() + n - \u26037;
            for (\u2603 = blockPos.getX() - \u26034; \u2603 <= blockPos.getX() + \u26034; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                for (\u2603 = blockPos.getZ() - \u26034; \u2603 <= blockPos.getZ() + \u26034; ++\u2603) {
                    \u2603 = \u2603 - blockPos.getZ();
                    if (Math.abs(\u2603) == \u26034 && Math.abs(\u2603) == \u26034 && \u26034 > 0 || world2.getBlockState(\u2603 = new BlockPos(\u2603, \u2603, \u2603)).getBlock().isFullBlock()) continue;
                    this.setBlockAndNotifyAdequately(world2, \u2603, field_181646_b);
                }
            }
            if (\u26034 >= \u26035) {
                \u26034 = \u26036;
                \u26036 = 1;
                if (++\u26035 <= \u2603) continue;
                \u26035 = \u2603;
                continue;
            }
            ++\u26034;
        }
        \u26037 = random2.nextInt(3);
        for (int i = 0; i < n - \u26037; ++i) {
            Block block = world2.getBlockState(blockPos.up(i)).getBlock();
            if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves) continue;
            this.setBlockAndNotifyAdequately(world2, blockPos.up(i), field_181645_a);
        }
        return true;
    }
}

