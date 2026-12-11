/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockJukebox
extends BlockContainer {
    public static final PropertyBool HAS_RECORD = PropertyBool.create("has_record");

    protected BlockJukebox() {
        super(Material.wood, MapColor.dirtColor);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HAS_RECORD, false));
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState2, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (iBlockState2.getValue(HAS_RECORD).booleanValue()) {
            this.dropRecord(world, blockPos, iBlockState2);
            IBlockState iBlockState2 = iBlockState2.withProperty(HAS_RECORD, false);
            world.setBlockState(blockPos, iBlockState2, 2);
            return true;
        }
        return false;
    }

    public void insertRecord(World world, BlockPos blockPos, IBlockState iBlockState, ItemStack itemStack) {
        if (world.isRemote) {
            return;
        }
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (!(tileEntity instanceof TileEntityJukebox)) {
            return;
        }
        ((TileEntityJukebox)tileEntity).setRecord(new ItemStack(itemStack.getItem(), 1, itemStack.getMetadata()));
        world.setBlockState(blockPos, iBlockState.withProperty(HAS_RECORD, true), 2);
    }

    private void dropRecord(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (world.isRemote) {
            return;
        }
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (!(tileEntity instanceof TileEntityJukebox)) {
            return;
        }
        TileEntityJukebox \u26032 = (TileEntityJukebox)tileEntity;
        ItemStack \u26033 = \u26032.getRecord();
        if (\u26033 == null) {
            return;
        }
        world.playAuxSFX(1005, blockPos, 0);
        world.playRecord(blockPos, null);
        \u26032.setRecord(null);
        float \u26034 = 0.7f;
        double \u26035 = (double)(world.rand.nextFloat() * \u26034) + (double)(1.0f - \u26034) * 0.5;
        double \u26036 = (double)(world.rand.nextFloat() * \u26034) + (double)(1.0f - \u26034) * 0.2 + 0.6;
        double \u26037 = (double)(world.rand.nextFloat() * \u26034) + (double)(1.0f - \u26034) * 0.5;
        ItemStack \u26038 = \u26033.copy();
        EntityItem \u26039 = new EntityItem(world, (double)blockPos.getX() + \u26035, (double)blockPos.getY() + \u26036, (double)blockPos.getZ() + \u26037, \u26038);
        \u26039.setDefaultPickupDelay();
        world.spawnEntityInWorld(\u26039);
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.dropRecord(world, blockPos, iBlockState);
        super.breakBlock(world, blockPos, iBlockState);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        if (world.isRemote) {
            return;
        }
        super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityJukebox();
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, BlockPos blockPos) {
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityJukebox && (\u2603 = ((TileEntityJukebox)tileEntity).getRecord()) != null) {
            return Item.getIdFromItem(\u2603.getItem()) + 1 - Item.getIdFromItem(Items.record_13);
        }
        return 0;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(HAS_RECORD, n > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(HAS_RECORD) != false ? 1 : 0;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, HAS_RECORD);
    }

    public static class TileEntityJukebox
    extends TileEntity {
        private ItemStack record;

        @Override
        public void readFromNBT(NBTTagCompound nBTTagCompound) {
            super.readFromNBT(nBTTagCompound);
            if (nBTTagCompound.hasKey("RecordItem", 10)) {
                this.setRecord(ItemStack.loadItemStackFromNBT(nBTTagCompound.getCompoundTag("RecordItem")));
            } else if (nBTTagCompound.getInteger("Record") > 0) {
                this.setRecord(new ItemStack(Item.getItemById(nBTTagCompound.getInteger("Record")), 1, 0));
            }
        }

        @Override
        public void writeToNBT(NBTTagCompound nBTTagCompound) {
            super.writeToNBT(nBTTagCompound);
            if (this.getRecord() != null) {
                nBTTagCompound.setTag("RecordItem", this.getRecord().writeToNBT(new NBTTagCompound()));
            }
        }

        public ItemStack getRecord() {
            return this.record;
        }

        public void setRecord(ItemStack itemStack) {
            this.record = itemStack;
            this.markDirty();
        }
    }
}

