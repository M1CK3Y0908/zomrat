/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 */
package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStem
extends BlockBush
implements IGrowable {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);
    public static final PropertyDirection FACING = PropertyDirection.create("facing", new Predicate<EnumFacing>(){

        public boolean apply(EnumFacing enumFacing) {
            return enumFacing != EnumFacing.DOWN;
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((EnumFacing)object);
        }
    });
    private final Block crop;

    protected BlockStem(Block block) {
        this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0).withProperty(FACING, EnumFacing.UP));
        this.crop = block;
        this.setTickRandomly(true);
        float f = 0.125f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, 0.25f, 0.5f + f);
        this.setCreativeTab(null);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState2 = iBlockState2.withProperty(FACING, EnumFacing.UP);
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            if (iBlockAccess.getBlockState(blockPos.offset(enumFacing)).getBlock() != this.crop) continue;
            iBlockState2 = iBlockState2.withProperty(FACING, enumFacing);
            break;
        }
        return iBlockState2;
    }

    @Override
    protected boolean canPlaceBlockOn(Block block) {
        return block == Blocks.farmland;
    }

    @Override
    public void updateTick(World world, BlockPos blockPos2, IBlockState iBlockState2, Random random) {
        super.updateTick(world, blockPos2, iBlockState2, random);
        if (world.getLightFromNeighbors(blockPos2.up()) < 9) {
            return;
        }
        float f = BlockCrops.getGrowthChance(this, world, blockPos2);
        if (random.nextInt((int)(25.0f / f) + 1) == 0) {
            int n = iBlockState2.getValue(AGE);
            if (n < 7) {
                IBlockState iBlockState2 = iBlockState2.withProperty(AGE, n + 1);
                world.setBlockState(blockPos2, iBlockState2, 2);
            } else {
                BlockPos blockPos2;
                for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                    if (world.getBlockState(blockPos2.offset(enumFacing)).getBlock() != this.crop) continue;
                    return;
                }
                blockPos2 = blockPos2.offset(EnumFacing.Plane.HORIZONTAL.random(random));
                Block \u26032 = world.getBlockState(blockPos2.down()).getBlock();
                if (world.getBlockState((BlockPos)blockPos2).getBlock().blockMaterial == Material.air && (\u26032 == Blocks.farmland || \u26032 == Blocks.dirt || \u26032 == Blocks.grass)) {
                    world.setBlockState(blockPos2, this.crop.getDefaultState());
                }
            }
        }
    }

    public void growStem(World world, BlockPos blockPos, IBlockState iBlockState) {
        int n = iBlockState.getValue(AGE) + MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
        world.setBlockState(blockPos, iBlockState.withProperty(AGE, Math.min(7, n)), 2);
    }

    @Override
    public int getRenderColor(IBlockState iBlockState) {
        if (iBlockState.getBlock() != this) {
            return super.getRenderColor(iBlockState);
        }
        int n = iBlockState.getValue(AGE);
        \u2603 = n * 32;
        \u2603 = 255 - n * 8;
        \u2603 = n * 4;
        return \u2603 << 16 | \u2603 << 8 | \u2603;
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        return this.getRenderColor(iBlockAccess.getBlockState(blockPos));
    }

    @Override
    public void setBlockBoundsForItemRender() {
        float f = 0.125f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, 0.25f, 0.5f + f);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.maxY = (float)(iBlockAccess.getBlockState(blockPos).getValue(AGE) * 2 + 2) / 16.0f;
        float f = 0.125f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, (float)this.maxY, 0.5f + f);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, n);
        if (world.isRemote) {
            return;
        }
        Item item = this.getSeedItem();
        if (item == null) {
            return;
        }
        int \u26032 = iBlockState.getValue(AGE);
        for (int i = 0; i < 3; ++i) {
            if (world.rand.nextInt(15) > \u26032) continue;
            BlockStem.spawnAsEntity(world, blockPos, new ItemStack(item));
        }
    }

    protected Item getSeedItem() {
        if (this.crop == Blocks.pumpkin) {
            return Items.pumpkin_seeds;
        }
        if (this.crop == Blocks.melon_block) {
            return Items.melon_seeds;
        }
        return null;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return null;
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        Item item = this.getSeedItem();
        return item != null ? item : null;
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        return iBlockState.getValue(AGE) != 7;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        this.growStem(world, blockPos, iBlockState);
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
        return new BlockState(this, AGE, FACING);
    }
}

