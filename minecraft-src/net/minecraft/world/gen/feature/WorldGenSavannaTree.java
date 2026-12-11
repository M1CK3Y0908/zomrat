/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockNewLeaf;
import net.minecraft.block.BlockNewLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenSavannaTree
extends WorldGenAbstractTree {
    private static final IBlockState field_181643_a = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks.EnumType.ACACIA);
    private static final IBlockState field_181644_b = Blocks.leaves2.getDefaultState().withProperty(BlockNewLeaf.VARIANT, BlockPlanks.EnumType.ACACIA).withProperty(BlockLeaves.CHECK_DECAY, false);

    public WorldGenSavannaTree(boolean bl) {
        super(bl);
    }

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        int n;
        World world2;
        int \u26036;
        int n2 = random.nextInt(3) + random.nextInt(3) + 5;
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n2 + 1 > 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n2; ++\u2603) {
            \u2603 = 1;
            if (\u2603 == blockPos.getY()) {
                \u2603 = 0;
            }
            if (\u2603 >= blockPos.getY() + 1 + n2 - 2) {
                \u2603 = 2;
            }
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (\u26036 = blockPos.getX() - \u2603; \u26036 <= blockPos.getX() + \u2603 && \u26032; ++\u26036) {
                for (\u26037 = blockPos.getZ() - \u2603; \u26037 <= blockPos.getZ() + \u2603 && \u26032; ++\u26037) {
                    if (\u2603 >= 0 && \u2603 < 256) {
                        if (this.func_150523_a(world2.getBlockState(mutableBlockPos.set(\u26036, \u2603, \u26037)).getBlock())) continue;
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
        EnumFacing \u26034 = EnumFacing.Plane.HORIZONTAL.random(random);
        int \u26035 = n2 - random.nextInt(4) - 1;
        \u26036 = 3 - random.nextInt(3);
        int \u26037 = blockPos.getX();
        int \u26038 = blockPos.getZ();
        int \u26039 = 0;
        for (int i = 0; i < n2; ++i) {
            n = blockPos.getY() + i;
            if (i >= \u26035 && \u26036 > 0) {
                \u26037 += \u26034.getFrontOffsetX();
                \u26038 += \u26034.getFrontOffsetZ();
                --\u26036;
            }
            if ((\u2603 = world2.getBlockState(\u2603 = new BlockPos(\u26037, n, \u26038)).getBlock().getMaterial()) != Material.air && \u2603 != Material.leaves) continue;
            this.func_181642_b(world2, \u2603);
            \u26039 = n;
        }
        Object \u260310 = new BlockPos(\u26037, \u26039, \u26038);
        for (n = -3; n <= 3; ++n) {
            for (\u2603 = -3; \u2603 <= 3; ++\u2603) {
                if (Math.abs(n) == 3 && Math.abs(\u2603) == 3) continue;
                this.func_175924_b(world2, ((BlockPos)\u260310).add(n, 0, \u2603));
            }
        }
        \u260310 = ((BlockPos)\u260310).up();
        for (n = -1; n <= 1; ++n) {
            for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                this.func_175924_b(world2, ((BlockPos)\u260310).add(n, 0, \u2603));
            }
        }
        this.func_175924_b(world2, ((BlockPos)\u260310).east(2));
        this.func_175924_b(world2, ((BlockPos)\u260310).west(2));
        this.func_175924_b(world2, ((BlockPos)\u260310).south(2));
        this.func_175924_b(world2, ((BlockPos)\u260310).north(2));
        \u26037 = blockPos.getX();
        \u26038 = blockPos.getZ();
        \u260310 = EnumFacing.Plane.HORIZONTAL.random(random);
        if (\u260310 != \u26034) {
            n = \u26035 - random.nextInt(2) - 1;
            \u2603 = 1 + random.nextInt(3);
            \u26039 = 0;
            for (\u2603 = n; \u2603 < n2 && \u2603 > 0; ++\u2603, --\u2603) {
                if (\u2603 < 1) continue;
                \u260312 = blockPos.getY() + \u2603;
                BlockPos blockPos2 = new BlockPos(\u26037 += ((EnumFacing)\u260310).getFrontOffsetX(), \u260312, \u26038 += ((EnumFacing)\u260310).getFrontOffsetZ());
                Material \u260311 = world2.getBlockState(blockPos2).getBlock().getMaterial();
                if (\u260311 != Material.air && \u260311 != Material.leaves) continue;
                this.func_181642_b(world2, blockPos2);
                \u26039 = \u260312;
            }
            if (\u26039 > 0) {
                BlockPos blockPos3;
                int \u260312;
                blockPos3 = new BlockPos(\u26037, \u26039, \u26038);
                for (\u260312 = -2; \u260312 <= 2; ++\u260312) {
                    for (int i = -2; i <= 2; ++i) {
                        if (Math.abs(\u260312) == 2 && Math.abs(i) == 2) continue;
                        this.func_175924_b(world2, blockPos3.add(\u260312, 0, i));
                    }
                }
                blockPos3 = blockPos3.up();
                for (\u260312 = -1; \u260312 <= 1; ++\u260312) {
                    for (int i = -1; i <= 1; ++i) {
                        this.func_175924_b(world2, blockPos3.add(\u260312, 0, i));
                    }
                }
            }
        }
        return true;
    }

    private void func_181642_b(World world, BlockPos blockPos) {
        this.setBlockAndNotifyAdequately(world, blockPos, field_181643_a);
    }

    private void func_175924_b(World world, BlockPos blockPos) {
        Material material = world.getBlockState(blockPos).getBlock().getMaterial();
        if (material == Material.air || material == Material.leaves) {
            this.setBlockAndNotifyAdequately(world, blockPos, field_181644_b);
        }
    }
}

