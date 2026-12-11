/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockStaticLiquid
extends BlockLiquid {
    protected BlockStaticLiquid(Material material) {
        super(material);
        this.setTickRandomly(false);
        if (material == Material.lava) {
            this.setTickRandomly(true);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!this.checkForMixing(world, blockPos, iBlockState)) {
            this.updateLiquid(world, blockPos, iBlockState);
        }
    }

    private void updateLiquid(World world, BlockPos blockPos, IBlockState iBlockState) {
        BlockDynamicLiquid blockDynamicLiquid = BlockStaticLiquid.getFlowingBlock(this.blockMaterial);
        world.setBlockState(blockPos, blockDynamicLiquid.getDefaultState().withProperty(LEVEL, iBlockState.getValue(LEVEL)), 2);
        world.scheduleUpdate(blockPos, blockDynamicLiquid, this.tickRate(world));
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (this.blockMaterial != Material.lava) {
            return;
        }
        if (!world.getGameRules().getBoolean("doFireTick")) {
            return;
        }
        int n = random.nextInt(3);
        if (n > 0) {
            BlockPos blockPos2 = blockPos;
            for (int i = 0; i < n; ++i) {
                blockPos2 = blockPos2.add(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                Block \u26032 = world.getBlockState(blockPos2).getBlock();
                if (\u26032.blockMaterial == Material.air) {
                    if (!this.isSurroundingBlockFlammable(world, blockPos2)) continue;
                    world.setBlockState(blockPos2, Blocks.fire.getDefaultState());
                    return;
                }
                if (!\u26032.blockMaterial.blocksMovement()) continue;
                return;
            }
        } else {
            for (int i = 0; i < 3; ++i) {
                BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (!world.isAirBlock(blockPos3.up()) || !this.getCanBlockBurn(world, blockPos3)) continue;
                world.setBlockState(blockPos3.up(), Blocks.fire.getDefaultState());
            }
        }
    }

    protected boolean isSurroundingBlockFlammable(World world, BlockPos blockPos) {
        for (EnumFacing enumFacing : EnumFacing.values()) {
            if (!this.getCanBlockBurn(world, blockPos.offset(enumFacing))) continue;
            return true;
        }
        return false;
    }

    private boolean getCanBlockBurn(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).getBlock().getMaterial().getCanBurn();
    }
}

