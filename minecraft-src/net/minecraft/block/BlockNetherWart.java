/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockNetherWart
extends BlockBush {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 3);

    protected BlockNetherWart() {
        super(Material.plants, MapColor.redColor);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
        this.setTickRandomly(true);
        float f = 0.5f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, 0.25f, 0.5f + f);
        this.setCreativeTab(null);
    }

    @Override
    protected boolean canPlaceBlockOn(Block block) {
        return block == Blocks.soul_sand;
    }

    @Override
    public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
        return this.canPlaceBlockOn(world.getBlockState(blockPos.down()).getBlock());
    }

    @Override
    public void updateTick(World world2, BlockPos blockPos, IBlockState iBlockState2, Random random) {
        World world2;
        int n = iBlockState2.getValue(AGE);
        if (n < 3 && random.nextInt(10) == 0) {
            IBlockState iBlockState2 = iBlockState2.withProperty(AGE, n + 1);
            world2.setBlockState(blockPos, iBlockState2, 2);
        }
        super.updateTick(world2, blockPos, iBlockState2, random);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        if (world.isRemote) {
            return;
        }
        \u2603 = 1;
        if (iBlockState.getValue(AGE) >= 3) {
            \u2603 = 2 + world.rand.nextInt(3);
            if (n > 0) {
                \u2603 += world.rand.nextInt(n + 1);
            }
        }
        for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
            BlockNetherWart.spawnAsEntity(world, blockPos, new ItemStack(Items.nether_wart));
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Items.nether_wart;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(AGE, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(AGE);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, AGE);
    }
}

