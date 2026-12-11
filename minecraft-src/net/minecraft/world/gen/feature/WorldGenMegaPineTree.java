/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenHugeTrees;

public class WorldGenMegaPineTree
extends WorldGenHugeTrees {
    private static final IBlockState field_181633_e = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
    private static final IBlockState field_181634_f = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);
    private static final IBlockState field_181635_g = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.PODZOL);
    private boolean useBaseHeight;

    public WorldGenMegaPineTree(boolean bl, boolean bl2) {
        super(bl, 13, 15, field_181633_e, field_181634_f);
        this.useBaseHeight = bl2;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        int n = this.func_150533_a(random);
        if (!this.func_175929_a(world, random, blockPos, n)) {
            return false;
        }
        this.func_150541_c(world, blockPos.getX(), blockPos.getZ(), blockPos.getY() + n, 0, random);
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            Block block = world.getBlockState(blockPos.up(\u2603)).getBlock();
            if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                this.setBlockAndNotifyAdequately(world, blockPos.up(\u2603), this.woodMetadata);
            }
            if (\u2603 >= n - 1) continue;
            block = world.getBlockState(blockPos.add(1, \u2603, 0)).getBlock();
            if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                this.setBlockAndNotifyAdequately(world, blockPos.add(1, \u2603, 0), this.woodMetadata);
            }
            if ((block = world.getBlockState(blockPos.add(1, \u2603, 1)).getBlock()).getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                this.setBlockAndNotifyAdequately(world, blockPos.add(1, \u2603, 1), this.woodMetadata);
            }
            if ((block = world.getBlockState(blockPos.add(0, \u2603, 1)).getBlock()).getMaterial() != Material.air && block.getMaterial() != Material.leaves) continue;
            this.setBlockAndNotifyAdequately(world, blockPos.add(0, \u2603, 1), this.woodMetadata);
        }
        return true;
    }

    private void func_150541_c(World world, int n, int n2, int n3, int n4, Random random) {
        int n5 = random.nextInt(5) + (this.useBaseHeight ? this.baseHeight : 3);
        \u2603 = 0;
        for (\u2603 = n3 - n5; \u2603 <= n3; ++\u2603) {
            \u2603 = n3 - \u2603;
            \u2603 = n4 + MathHelper.floor_float((float)\u2603 / (float)n5 * 3.5f);
            this.func_175925_a(world, new BlockPos(n, \u2603, n2), \u2603 + (\u2603 > 0 && \u2603 == \u2603 && (\u2603 & 1) == 0 ? 1 : 0));
            \u2603 = \u2603;
        }
    }

    @Override
    public void func_180711_a(World world, Random random, BlockPos blockPos) {
        this.func_175933_b(world, blockPos.west().north());
        this.func_175933_b(world, blockPos.east(2).north());
        this.func_175933_b(world, blockPos.west().south(2));
        this.func_175933_b(world, blockPos.east(2).south(2));
        for (int i = 0; i < 5; ++i) {
            \u2603 = random.nextInt(64);
            \u2603 = \u2603 % 8;
            \u2603 = \u2603 / 8;
            if (\u2603 != 0 && \u2603 != 7 && \u2603 != 0 && \u2603 != 7) continue;
            this.func_175933_b(world, blockPos.add(-3 + \u2603, 0, -3 + \u2603));
        }
    }

    private void func_175933_b(World world, BlockPos blockPos) {
        for (int i = -2; i <= 2; ++i) {
            for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                if (Math.abs(i) == 2 && Math.abs(\u2603) == 2) continue;
                this.func_175934_c(world, blockPos.add(i, 0, \u2603));
            }
        }
    }

    private void func_175934_c(World world, BlockPos blockPos) {
        for (int i = 2; i >= -3; --i) {
            BlockPos blockPos2 = blockPos.up(i);
            Block \u26032 = world.getBlockState(blockPos2).getBlock();
            if (\u26032 == Blocks.grass || \u26032 == Blocks.dirt) {
                this.setBlockAndNotifyAdequately(world, blockPos2, field_181635_g);
                break;
            }
            if (\u26032.getMaterial() != Material.air && i < 0) break;
        }
    }
}

