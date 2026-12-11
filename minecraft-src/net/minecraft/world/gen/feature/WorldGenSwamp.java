/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenSwamp
extends WorldGenAbstractTree {
    private static final IBlockState field_181648_a = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.OAK);
    private static final IBlockState field_181649_b = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.OAK).withProperty(BlockOldLeaf.CHECK_DECAY, false);

    public WorldGenSwamp() {
        super(false);
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos2) {
        int n;
        int n2 = random.nextInt(4) + 5;
        while (world.getBlockState(blockPos2.down()).getBlock().getMaterial() == Material.water) {
            BlockPos blockPos2 = blockPos2.down();
        }
        boolean bl = true;
        if (blockPos2.getY() < 1 || blockPos2.getY() + n2 + 1 > 256) {
            return false;
        }
        for (int i = blockPos2.getY(); i <= blockPos2.getY() + 1 + n2; ++i) {
            n = 1;
            if (i == blockPos2.getY()) {
                n = 0;
            }
            if (i >= blockPos2.getY() + 1 + n2 - 2) {
                n = 3;
            }
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int j = blockPos2.getX() - n; j <= blockPos2.getX() + n && bl; ++j) {
                for (\u2603 = blockPos2.getZ() - n; \u2603 <= blockPos2.getZ() + n && bl; ++\u2603) {
                    if (i >= 0 && i < 256) {
                        Block block = world.getBlockState(mutableBlockPos.set(j, i, \u2603)).getBlock();
                        if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) continue;
                        if (block == Blocks.water || block == Blocks.flowing_water) {
                            if (i <= blockPos2.getY()) continue;
                            bl = false;
                            continue;
                        }
                        bl = false;
                        continue;
                    }
                    bl = false;
                }
            }
        }
        if (!bl) {
            return false;
        }
        Block \u26032 = world.getBlockState(blockPos2.down()).getBlock();
        if (\u26032 != Blocks.grass && \u26032 != Blocks.dirt || blockPos2.getY() >= 256 - n2 - 1) {
            return false;
        }
        this.func_175921_a(world, blockPos2.down());
        for (n = blockPos2.getY() - 3 + n2; n <= blockPos2.getY() + n2; ++n) {
            \u2603 = n - (blockPos2.getY() + n2);
            j = 2 - \u2603 / 2;
            for (\u2603 = blockPos2.getX() - j; \u2603 <= blockPos2.getX() + j; ++\u2603) {
                \u2603 = \u2603 - blockPos2.getX();
                for (\u2603 = blockPos2.getZ() - j; \u2603 <= blockPos2.getZ() + j; ++\u2603) {
                    \u2603 = \u2603 - blockPos2.getZ();
                    if (Math.abs(\u2603) == j && Math.abs(\u2603) == j && (random.nextInt(2) == 0 || \u2603 == 0) || world.getBlockState(\u2603 = new BlockPos(\u2603, n, \u2603)).getBlock().isFullBlock()) continue;
                    this.setBlockAndNotifyAdequately(world, \u2603, field_181649_b);
                }
            }
        }
        for (n = 0; n < n2; ++n) {
            Block block = world.getBlockState(blockPos2.up(n)).getBlock();
            if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves && block != Blocks.flowing_water && block != Blocks.water) continue;
            this.setBlockAndNotifyAdequately(world, blockPos2.up(n), field_181648_a);
        }
        for (n = blockPos2.getY() - 3 + n2; n <= blockPos2.getY() + n2; ++n) {
            \u2603 = n - (blockPos2.getY() + n2);
            j = 2 - \u2603 / 2;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = blockPos2.getX() - j; i <= blockPos2.getX() + j; ++i) {
                for (\u2603 = blockPos2.getZ() - j; \u2603 <= blockPos2.getZ() + j; ++\u2603) {
                    mutableBlockPos.set(i, n, \u2603);
                    if (world.getBlockState(mutableBlockPos).getBlock().getMaterial() != Material.leaves) continue;
                    BlockPos blockPos3 = mutableBlockPos.west();
                    \u2603 = mutableBlockPos.east();
                    \u2603 = mutableBlockPos.north();
                    \u2603 = mutableBlockPos.south();
                    if (random.nextInt(4) == 0 && world.getBlockState(blockPos3).getBlock().getMaterial() == Material.air) {
                        this.func_181647_a(world, blockPos3, BlockVine.EAST);
                    }
                    if (random.nextInt(4) == 0 && world.getBlockState(\u2603).getBlock().getMaterial() == Material.air) {
                        this.func_181647_a(world, \u2603, BlockVine.WEST);
                    }
                    if (random.nextInt(4) == 0 && world.getBlockState(\u2603).getBlock().getMaterial() == Material.air) {
                        this.func_181647_a(world, \u2603, BlockVine.SOUTH);
                    }
                    if (random.nextInt(4) != 0 || world.getBlockState(\u2603).getBlock().getMaterial() != Material.air) continue;
                    this.func_181647_a(world, \u2603, BlockVine.NORTH);
                }
            }
        }
        return true;
    }

    private void func_181647_a(World world, BlockPos \u260322, PropertyBool propertyBool) {
        IBlockState iBlockState = Blocks.vine.getDefaultState().withProperty(propertyBool, true);
        this.setBlockAndNotifyAdequately(world, \u260322, iBlockState);
        BlockPos \u260322 = \u260322.down();
        for (int i = 4; world.getBlockState(\u260322).getBlock().getMaterial() == Material.air && i > 0; --i) {
            this.setBlockAndNotifyAdequately(world, \u260322, iBlockState);
            \u260322 = \u260322.down();
        }
    }
}

