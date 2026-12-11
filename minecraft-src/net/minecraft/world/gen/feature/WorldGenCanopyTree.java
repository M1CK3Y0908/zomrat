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

public class WorldGenCanopyTree
extends WorldGenAbstractTree {
    private static final IBlockState field_181640_a = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks.EnumType.DARK_OAK);
    private static final IBlockState field_181641_b = Blocks.leaves2.getDefaultState().withProperty(BlockNewLeaf.VARIANT, BlockPlanks.EnumType.DARK_OAK).withProperty(BlockLeaves.CHECK_DECAY, false);

    public WorldGenCanopyTree(boolean bl) {
        super(bl);
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        int n = random.nextInt(3) + random.nextInt(2) + 6;
        \u2603 = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        if (\u2603 < 1 || \u2603 + n + 1 >= 256) {
            return false;
        }
        BlockPos \u26032 = blockPos.down();
        Block \u26033 = world.getBlockState(\u26032).getBlock();
        if (\u26033 != Blocks.grass && \u26033 != Blocks.dirt) {
            return false;
        }
        if (!this.func_181638_a(world, blockPos, n)) {
            return false;
        }
        this.func_175921_a(world, \u26032);
        this.func_175921_a(world, \u26032.east());
        this.func_175921_a(world, \u26032.south());
        this.func_175921_a(world, \u26032.south().east());
        EnumFacing \u26034 = EnumFacing.Plane.HORIZONTAL.random(random);
        \u2603 = n - random.nextInt(4);
        \u2603 = 2 - random.nextInt(3);
        \u2603 = \u2603;
        \u2603 = \u2603;
        \u2603 = \u2603 + n - 1;
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            if (\u2603 >= \u2603 && \u2603 > 0) {
                \u2603 += \u26034.getFrontOffsetX();
                \u2603 += \u26034.getFrontOffsetZ();
                --\u2603;
            }
            if ((\u2603 = world.getBlockState(\u2603 = new BlockPos(\u2603, \u2603 = \u2603 + \u2603, \u2603)).getBlock().getMaterial()) != Material.air && \u2603 != Material.leaves) continue;
            this.func_181639_b(world, \u2603);
            this.func_181639_b(world, \u2603.east());
            this.func_181639_b(world, \u2603.south());
            this.func_181639_b(world, \u2603.east().south());
        }
        for (\u2603 = -2; \u2603 <= 0; ++\u2603) {
            for (\u2603 = -2; \u2603 <= 0; ++\u2603) {
                \u2603 = -1;
                this.func_150526_a(world, \u2603 + \u2603, \u2603 + \u2603, \u2603 + \u2603);
                this.func_150526_a(world, 1 + \u2603 - \u2603, \u2603 + \u2603, \u2603 + \u2603);
                this.func_150526_a(world, \u2603 + \u2603, \u2603 + \u2603, 1 + \u2603 - \u2603);
                this.func_150526_a(world, 1 + \u2603 - \u2603, \u2603 + \u2603, 1 + \u2603 - \u2603);
                if (\u2603 <= -2 && \u2603 <= -1 || \u2603 == -1 && \u2603 == -2) continue;
                \u2603 = 1;
                this.func_150526_a(world, \u2603 + \u2603, \u2603 + \u2603, \u2603 + \u2603);
                this.func_150526_a(world, 1 + \u2603 - \u2603, \u2603 + \u2603, \u2603 + \u2603);
                this.func_150526_a(world, \u2603 + \u2603, \u2603 + \u2603, 1 + \u2603 - \u2603);
                this.func_150526_a(world, 1 + \u2603 - \u2603, \u2603 + \u2603, 1 + \u2603 - \u2603);
            }
        }
        if (random.nextBoolean()) {
            this.func_150526_a(world, \u2603, \u2603 + 2, \u2603);
            this.func_150526_a(world, \u2603 + 1, \u2603 + 2, \u2603);
            this.func_150526_a(world, \u2603 + 1, \u2603 + 2, \u2603 + 1);
            this.func_150526_a(world, \u2603, \u2603 + 2, \u2603 + 1);
        }
        for (\u2603 = -3; \u2603 <= 4; ++\u2603) {
            for (\u2603 = -3; \u2603 <= 4; ++\u2603) {
                if (\u2603 == -3 && \u2603 == -3 || \u2603 == -3 && \u2603 == 4 || \u2603 == 4 && \u2603 == -3 || \u2603 == 4 && \u2603 == 4 || Math.abs(\u2603) >= 3 && Math.abs(\u2603) >= 3) continue;
                this.func_150526_a(world, \u2603 + \u2603, \u2603, \u2603 + \u2603);
            }
        }
        for (\u2603 = -1; \u2603 <= 2; ++\u2603) {
            for (\u2603 = -1; \u2603 <= 2; ++\u2603) {
                if (\u2603 >= 0 && \u2603 <= 1 && \u2603 >= 0 && \u2603 <= 1 || random.nextInt(3) > 0) continue;
                \u2603 = random.nextInt(3) + 2;
                for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                    this.func_181639_b(world, new BlockPos(\u2603 + \u2603, \u2603 - \u2603 - 1, \u2603 + \u2603));
                }
                for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                    for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                        this.func_150526_a(world, \u2603 + \u2603 + \u2603, \u2603, \u2603 + \u2603 + \u2603);
                    }
                }
                for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                    for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                        if (Math.abs(\u2603) == 2 && Math.abs(\u2603) == 2) continue;
                        this.func_150526_a(world, \u2603 + \u2603 + \u2603, \u2603 - 1, \u2603 + \u2603 + \u2603);
                    }
                }
            }
        }
        return true;
    }

    private boolean func_181638_a(World world, BlockPos blockPos, int n) {
        \u2603 = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= n + 1; ++i) {
            \u2603 = 1;
            if (i == 0) {
                \u2603 = 0;
            }
            if (i >= n - 1) {
                \u2603 = 2;
            }
            for (\u2603 = -\u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = -\u2603; \u2603 <= \u2603; ++\u2603) {
                    if (this.func_150523_a(world.getBlockState(mutableBlockPos.set(\u2603 + \u2603, \u2603 + i, \u2603 + \u2603)).getBlock())) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private void func_181639_b(World world, BlockPos blockPos) {
        if (this.func_150523_a(world.getBlockState(blockPos).getBlock())) {
            this.setBlockAndNotifyAdequately(world, blockPos, field_181640_a);
        }
    }

    private void func_150526_a(World world, int n, int n2, int n3) {
        BlockPos blockPos = new BlockPos(n, n2, n3);
        Block \u26032 = world.getBlockState(blockPos).getBlock();
        if (\u26032.getMaterial() == Material.air) {
            this.setBlockAndNotifyAdequately(world, blockPos, field_181641_b);
        }
    }
}

