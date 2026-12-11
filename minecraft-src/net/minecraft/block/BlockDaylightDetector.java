/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDaylightDetector;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDaylightDetector
extends BlockContainer {
    public static final PropertyInteger POWER = PropertyInteger.create("power", 0, 15);
    private final boolean inverted;

    public BlockDaylightDetector(boolean bl) {
        super(Material.wood);
        this.inverted = bl;
        this.setDefaultState(this.blockState.getBaseState().withProperty(POWER, 0));
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.375f, 1.0f);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.setHardness(0.2f);
        this.setStepSound(soundTypeWood);
        this.setUnlocalizedName("daylightDetector");
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.375f, 1.0f);
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return iBlockState.getValue(POWER);
    }

    public void updatePower(World world, BlockPos blockPos) {
        if (world.provider.getHasNoSky()) {
            return;
        }
        IBlockState iBlockState = world.getBlockState(blockPos);
        int \u26032 = world.getLightFor(EnumSkyBlock.SKY, blockPos) - world.getSkylightSubtracted();
        float \u26033 = world.getCelestialAngleRadians(1.0f);
        float \u26034 = \u26033 < (float)Math.PI ? 0.0f : (float)Math.PI * 2;
        \u26033 += (\u26034 - \u26033) * 0.2f;
        \u26032 = Math.round((float)\u26032 * MathHelper.cos(\u26033));
        \u26032 = MathHelper.clamp_int(\u26032, 0, 15);
        if (this.inverted) {
            \u26032 = 15 - \u26032;
        }
        if (iBlockState.getValue(POWER) != \u26032) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWER, \u26032), 3);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (entityPlayer.isAllowEdit()) {
            if (world.isRemote) {
                return true;
            }
            if (this.inverted) {
                world.setBlockState(blockPos, Blocks.daylight_detector.getDefaultState().withProperty(POWER, iBlockState.getValue(POWER)), 4);
                Blocks.daylight_detector.updatePower(world, blockPos);
            } else {
                world.setBlockState(blockPos, Blocks.daylight_detector_inverted.getDefaultState().withProperty(POWER, iBlockState.getValue(POWER)), 4);
                Blocks.daylight_detector_inverted.updatePower(world, blockPos);
            }
            return true;
        }
        return super.onBlockActivated(world, blockPos, iBlockState, entityPlayer, enumFacing, f, f2, f3);
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Item.getItemFromBlock(Blocks.daylight_detector);
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Item.getItemFromBlock(Blocks.daylight_detector);
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityDaylightDetector();
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(POWER, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(POWER);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, POWER);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        if (!this.inverted) {
            super.getSubBlocks(item, creativeTabs, list);
        }
    }
}

