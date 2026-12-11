/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockDynamicLiquid
extends BlockLiquid {
    int adjacentSourceBlocks;

    protected BlockDynamicLiquid(Material material) {
        super(material);
    }

    private void placeStaticBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        world.setBlockState(blockPos, BlockDynamicLiquid.getStaticBlock(this.blockMaterial).getDefaultState().withProperty(LEVEL, iBlockState.getValue(LEVEL)), 2);
    }

    @Override
    public void updateTick(World world2, BlockPos blockPos, IBlockState iBlockState3, Random random) {
        World world2;
        int n = iBlockState3.getValue(LEVEL);
        \u2603 = 1;
        if (this.blockMaterial == Material.lava && !world2.provider.doesWaterVaporize()) {
            \u2603 = 2;
        }
        \u2603 = this.tickRate(world2);
        if (n > 0) {
            int n2;
            n2 = -100;
            this.adjacentSourceBlocks = 0;
            for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                n2 = this.checkAdjacentBlock(world2, blockPos.offset(enumFacing), n2);
            }
            n3 = n2 + \u2603;
            if (n3 >= 8 || n2 < 0) {
                n3 = -1;
            }
            if (this.getLevel(world2, blockPos.up()) >= 0) {
                \u2603 = this.getLevel(world2, blockPos.up());
                n3 = \u2603 >= 8 ? \u2603 : \u2603 + 8;
            }
            if (this.adjacentSourceBlocks >= 2 && this.blockMaterial == Material.water) {
                int n3;
                IBlockState iBlockState2 = world2.getBlockState(blockPos.down());
                if (iBlockState2.getBlock().getMaterial().isSolid()) {
                    n3 = 0;
                } else if (iBlockState2.getBlock().getMaterial() == this.blockMaterial && iBlockState2.getValue(LEVEL) == 0) {
                    n3 = 0;
                }
            }
            if (this.blockMaterial == Material.lava && n < 8 && n3 < 8 && n3 > n && random.nextInt(4) != 0) {
                \u2603 *= 4;
            }
            if (n3 == n) {
                this.placeStaticBlock(world2, blockPos, iBlockState3);
            } else {
                n = n3;
                if (n < 0) {
                    world2.setBlockToAir(blockPos);
                } else {
                    IBlockState iBlockState3 = iBlockState3.withProperty(LEVEL, n);
                    world2.setBlockState(blockPos, iBlockState3, 2);
                    world2.scheduleUpdate(blockPos, this, \u2603);
                    world2.notifyNeighborsOfStateChange(blockPos, this);
                }
            }
        } else {
            this.placeStaticBlock(world2, blockPos, iBlockState3);
        }
        IBlockState \u26032 = world2.getBlockState(blockPos.down());
        if (this.canFlowInto(world2, blockPos.down(), \u26032)) {
            if (this.blockMaterial == Material.lava && world2.getBlockState(blockPos.down()).getBlock().getMaterial() == Material.water) {
                world2.setBlockState(blockPos.down(), Blocks.stone.getDefaultState());
                this.triggerMixEffects(world2, blockPos.down());
                return;
            }
            if (n >= 8) {
                this.tryFlowInto(world2, blockPos.down(), \u26032, n);
            } else {
                this.tryFlowInto(world2, blockPos.down(), \u26032, n + 8);
            }
        } else if (n >= 0 && (n == 0 || this.isBlocked(world2, blockPos.down(), \u26032))) {
            Set<EnumFacing> set = this.getPossibleFlowDirections(world2, blockPos);
            int \u26033 = n + \u2603;
            if (n >= 8) {
                \u26033 = 1;
            }
            if (\u26033 >= 8) {
                return;
            }
            for (EnumFacing enumFacing : set) {
                this.tryFlowInto(world2, blockPos.offset(enumFacing), world2.getBlockState(blockPos.offset(enumFacing)), \u26033);
            }
        }
    }

    private void tryFlowInto(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
        if (this.canFlowInto(world, blockPos, iBlockState)) {
            if (iBlockState.getBlock() != Blocks.air) {
                if (this.blockMaterial == Material.lava) {
                    this.triggerMixEffects(world, blockPos);
                } else {
                    iBlockState.getBlock().dropBlockAsItem(world, blockPos, iBlockState, 0);
                }
            }
            world.setBlockState(blockPos, this.getDefaultState().withProperty(LEVEL, n), 3);
        }
    }

    private int func_176374_a(World world, BlockPos blockPos, int n3, EnumFacing enumFacing) {
        int n2 = 1000;
        for (EnumFacing enumFacing2 : EnumFacing.Plane.HORIZONTAL) {
            int n3;
            if (enumFacing2 == enumFacing || this.isBlocked(world, \u2603 = blockPos.offset(enumFacing2), \u2603 = world.getBlockState(\u2603)) || \u2603.getBlock().getMaterial() == this.blockMaterial && \u2603.getValue(LEVEL) <= 0) continue;
            if (this.isBlocked(world, \u2603.down(), \u2603)) {
                if (n3 >= 4 || (\u2603 = this.func_176374_a(world, \u2603, n3 + 1, enumFacing2.getOpposite())) >= n2) continue;
                n2 = \u2603;
                continue;
            }
            return n3;
        }
        return n2;
    }

    private Set<EnumFacing> getPossibleFlowDirections(World world, BlockPos blockPos) {
        int \u26034 = 1000;
        EnumSet<EnumFacing> \u26032 = EnumSet.noneOf(EnumFacing.class);
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (this.isBlocked(world, blockPos2, \u2603 = world.getBlockState(blockPos2)) || \u2603.getBlock().getMaterial() == this.blockMaterial && \u2603.getValue(LEVEL) <= 0) continue;
            int \u26033 = this.isBlocked(world, blockPos2.down(), world.getBlockState(blockPos2.down())) ? this.func_176374_a(world, blockPos2, 1, enumFacing.getOpposite()) : 0;
            if (\u26033 < \u26034) {
                \u26032.clear();
            }
            if (\u26033 > \u26034) continue;
            \u26032.add(enumFacing);
            \u26034 = \u26033;
        }
        return \u26032;
    }

    private boolean isBlocked(World world, BlockPos blockPos, IBlockState iBlockState) {
        Block block = world.getBlockState(blockPos).getBlock();
        if (block instanceof BlockDoor || block == Blocks.standing_sign || block == Blocks.ladder || block == Blocks.reeds) {
            return true;
        }
        if (block.blockMaterial == Material.portal) {
            return true;
        }
        return block.blockMaterial.blocksMovement();
    }

    protected int checkAdjacentBlock(World world, BlockPos blockPos, int n) {
        \u2603 = this.getLevel(world, blockPos);
        if (\u2603 < 0) {
            return n;
        }
        if (\u2603 == 0) {
            ++this.adjacentSourceBlocks;
        }
        if (\u2603 >= 8) {
            \u2603 = 0;
        }
        return n < 0 || \u2603 < n ? \u2603 : n;
    }

    private boolean canFlowInto(World world, BlockPos blockPos, IBlockState iBlockState) {
        Material material = iBlockState.getBlock().getMaterial();
        return material != this.blockMaterial && material != Material.lava && !this.isBlocked(world, blockPos, iBlockState);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!this.checkForMixing(world, blockPos, iBlockState)) {
            world.scheduleUpdate(blockPos, this, this.tickRate(world));
        }
    }
}

