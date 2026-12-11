/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenTrees
extends WorldGenAbstractTree {
    private static final IBlockState field_181653_a = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.OAK);
    private static final IBlockState field_181654_b = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.OAK).withProperty(BlockLeaves.CHECK_DECAY, false);
    private final int minTreeHeight;
    private final boolean vinesGrow;
    private final IBlockState metaWood;
    private final IBlockState metaLeaves;

    public WorldGenTrees(boolean bl) {
        this(bl, 4, field_181653_a, field_181654_b, false);
    }

    public WorldGenTrees(boolean bl, int n, IBlockState iBlockState, IBlockState iBlockState2, boolean bl2) {
        super(bl);
        this.minTreeHeight = n;
        this.metaWood = iBlockState;
        this.metaLeaves = iBlockState2;
        this.vinesGrow = bl2;
    }

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        World world2;
        int n;
        int n2 = random.nextInt(3) + this.minTreeHeight;
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n2 + 1 > 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n2; ++\u2603) {
            \u26034 = 1;
            if (\u2603 == blockPos.getY()) {
                \u26034 = 0;
            }
            if (\u2603 >= blockPos.getY() + 1 + n2 - 2) {
                \u26034 = 2;
            }
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (n = blockPos.getX() - \u26034; n <= blockPos.getX() + \u26034 && \u26032; ++n) {
                for (\u2603 = blockPos.getZ() - \u26034; \u2603 <= blockPos.getZ() + \u26034 && \u26032; ++\u2603) {
                    if (\u2603 >= 0 && \u2603 < 256) {
                        if (this.func_150523_a(world2.getBlockState(mutableBlockPos.set(n, \u2603, \u2603)).getBlock())) continue;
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
        int \u26034 = 3;
        int \u26035 = 0;
        for (n = blockPos.getY() - \u26034 + n2; n <= blockPos.getY() + n2; ++n) {
            \u2603 = n - (blockPos.getY() + n2);
            \u2603 = \u26035 + 1 - \u2603 / 2;
            for (\u2603 = blockPos.getX() - \u2603; \u2603 <= blockPos.getX() + \u2603; ++\u2603) {
                i = \u2603 - blockPos.getX();
                for (\u2603 = blockPos.getZ() - \u2603; \u2603 <= blockPos.getZ() + \u2603; ++\u2603) {
                    \u2603 = \u2603 - blockPos.getZ();
                    if (Math.abs(i) == \u2603 && Math.abs(\u2603) == \u2603 && (random.nextInt(2) == 0 || \u2603 == 0) || ((Block)(\u26036 = world2.getBlockState(\u2603 = new BlockPos(\u2603, n, \u2603)).getBlock())).getMaterial() != Material.air && ((Block)\u26036).getMaterial() != Material.leaves && ((Block)\u26036).getMaterial() != Material.vine) continue;
                    this.setBlockAndNotifyAdequately(world2, \u2603, this.metaLeaves);
                }
            }
        }
        for (n = 0; n < n2; ++n) {
            Block block = world2.getBlockState(blockPos.up(n)).getBlock();
            if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves && block.getMaterial() != Material.vine) continue;
            this.setBlockAndNotifyAdequately(world2, blockPos.up(n), this.metaWood);
            if (!this.vinesGrow || n <= 0) continue;
            if (random.nextInt(3) > 0 && world2.isAirBlock(blockPos.add(-1, n, 0))) {
                this.func_181651_a(world2, blockPos.add(-1, n, 0), BlockVine.EAST);
            }
            if (random.nextInt(3) > 0 && world2.isAirBlock(blockPos.add(1, n, 0))) {
                this.func_181651_a(world2, blockPos.add(1, n, 0), BlockVine.WEST);
            }
            if (random.nextInt(3) > 0 && world2.isAirBlock(blockPos.add(0, n, -1))) {
                this.func_181651_a(world2, blockPos.add(0, n, -1), BlockVine.SOUTH);
            }
            if (random.nextInt(3) <= 0 || !world2.isAirBlock(blockPos.add(0, n, 1))) continue;
            this.func_181651_a(world2, blockPos.add(0, n, 1), BlockVine.NORTH);
        }
        if (this.vinesGrow) {
            for (n = blockPos.getY() - 3 + n2; n <= blockPos.getY() + n2; ++n) {
                \u2603 = n - (blockPos.getY() + n2);
                \u2603 = 2 - \u2603 / 2;
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for (int i = blockPos.getX() - \u2603; i <= blockPos.getX() + \u2603; ++i) {
                    for (\u2603 = blockPos.getZ() - \u2603; \u2603 <= blockPos.getZ() + \u2603; ++\u2603) {
                        mutableBlockPos.set(i, n, \u2603);
                        if (world2.getBlockState(mutableBlockPos).getBlock().getMaterial() != Material.leaves) continue;
                        BlockPos blockPos2 = mutableBlockPos.west();
                        \u2603 = mutableBlockPos.east();
                        Object \u26036 = mutableBlockPos.north();
                        \u2603 = mutableBlockPos.south();
                        if (random.nextInt(4) == 0 && world2.getBlockState(blockPos2).getBlock().getMaterial() == Material.air) {
                            this.func_181650_b(world2, blockPos2, BlockVine.EAST);
                        }
                        if (random.nextInt(4) == 0 && world2.getBlockState(\u2603).getBlock().getMaterial() == Material.air) {
                            this.func_181650_b(world2, \u2603, BlockVine.WEST);
                        }
                        if (random.nextInt(4) == 0 && world2.getBlockState((BlockPos)\u26036).getBlock().getMaterial() == Material.air) {
                            this.func_181650_b(world2, (BlockPos)\u26036, BlockVine.SOUTH);
                        }
                        if (random.nextInt(4) != 0 || world2.getBlockState(\u2603).getBlock().getMaterial() != Material.air) continue;
                        this.func_181650_b(world2, \u2603, BlockVine.NORTH);
                    }
                }
            }
            if (random.nextInt(5) == 0 && n2 > 5) {
                for (n = 0; n < 2; ++n) {
                    for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                        if (random.nextInt(4 - n) != 0) continue;
                        \u2603 = enumFacing.getOpposite();
                        this.func_181652_a(world2, random.nextInt(3), blockPos.add(\u2603.getFrontOffsetX(), n2 - 5 + n, \u2603.getFrontOffsetZ()), enumFacing);
                    }
                }
            }
        }
        return true;
    }

    private void func_181652_a(World world, int n, BlockPos blockPos, EnumFacing enumFacing) {
        this.setBlockAndNotifyAdequately(world, blockPos, Blocks.cocoa.getDefaultState().withProperty(BlockCocoa.AGE, n).withProperty(BlockCocoa.FACING, enumFacing));
    }

    private void func_181651_a(World world, BlockPos blockPos, PropertyBool propertyBool) {
        this.setBlockAndNotifyAdequately(world, blockPos, Blocks.vine.getDefaultState().withProperty(propertyBool, true));
    }

    private void func_181650_b(World world, BlockPos blockPos2, PropertyBool propertyBool) {
        this.func_181651_a(world, blockPos2, propertyBool);
        BlockPos blockPos2 = blockPos2.down();
        for (int i = 4; world.getBlockState(blockPos2).getBlock().getMaterial() == Material.air && i > 0; --i) {
            this.func_181651_a(world, blockPos2, propertyBool);
            blockPos2 = blockPos2.down();
        }
    }
}

