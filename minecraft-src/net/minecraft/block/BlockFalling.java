/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockFalling
extends Block {
    public static boolean fallInstantly;

    public BlockFalling() {
        super(Material.sand);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public BlockFalling(Material material) {
        super(material);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        world.scheduleUpdate(blockPos, this, this.tickRate(world));
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        world.scheduleUpdate(blockPos, this, this.tickRate(world));
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!world.isRemote) {
            this.checkFallable(world, blockPos);
        }
    }

    private void checkFallable(World world2, BlockPos blockPos) {
        World world2;
        if (!BlockFalling.canFallInto(world2, blockPos.down()) || blockPos.getY() < 0) {
            return;
        }
        int n = 32;
        if (fallInstantly || !world2.isAreaLoaded(blockPos.add(-n, -n, -n), blockPos.add(n, n, n))) {
            world2.setBlockToAir(blockPos);
            BlockPos blockPos2 = blockPos.down();
            while (BlockFalling.canFallInto(world2, blockPos2) && blockPos2.getY() > 0) {
                blockPos2 = blockPos2.down();
            }
            if (blockPos2.getY() > 0) {
                world2.setBlockState(blockPos2.up(), this.getDefaultState());
            }
        } else if (!world2.isRemote) {
            EntityFallingBlock entityFallingBlock = new EntityFallingBlock(world2, (double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5, world2.getBlockState(blockPos));
            this.onStartFalling(entityFallingBlock);
            world2.spawnEntityInWorld(entityFallingBlock);
        }
    }

    protected void onStartFalling(EntityFallingBlock entityFallingBlock) {
    }

    @Override
    public int tickRate(World world) {
        return 2;
    }

    public static boolean canFallInto(World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos).getBlock();
        Material \u26032 = block.blockMaterial;
        return block == Blocks.fire || \u26032 == Material.air || \u26032 == Material.water || \u26032 == Material.lava;
    }

    public void onEndFalling(World world, BlockPos blockPos) {
    }
}

