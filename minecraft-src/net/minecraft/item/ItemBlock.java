/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemBlock
extends Item {
    protected final Block block;

    public ItemBlock(Block block) {
        this.block = block;
    }

    @Override
    public ItemBlock setUnlocalizedName(String string) {
        super.setUnlocalizedName(string);
        return this;
    }

    @Override
    public boolean onItemUse(ItemStack itemStack2, EntityPlayer entityPlayer, World world, BlockPos blockPos2, EnumFacing enumFacing, float f, float f2, float f3) {
        ItemStack itemStack2;
        IBlockState iBlockState = world.getBlockState(blockPos2);
        Block \u26032 = iBlockState.getBlock();
        if (!\u26032.isReplaceable(world, blockPos2)) {
            BlockPos blockPos2 = blockPos2.offset(enumFacing);
        }
        if (itemStack2.stackSize == 0) {
            return false;
        }
        if (!entityPlayer.canPlayerEdit(blockPos2, enumFacing, itemStack2)) {
            return false;
        }
        if (world.canBlockBePlaced(this.block, blockPos2, false, enumFacing, null, itemStack2)) {
            int n = this.getMetadata(itemStack2.getMetadata());
            IBlockState \u26033 = this.block.onBlockPlaced(world, blockPos2, enumFacing, f, f2, f3, n, entityPlayer);
            if (world.setBlockState(blockPos2, \u26033, 3)) {
                \u26033 = world.getBlockState(blockPos2);
                if (\u26033.getBlock() == this.block) {
                    ItemBlock.setTileEntityNBT(world, entityPlayer, blockPos2, itemStack2);
                    this.block.onBlockPlacedBy(world, blockPos2, \u26033, entityPlayer, itemStack2);
                }
                world.playSoundEffect((float)blockPos2.getX() + 0.5f, (float)blockPos2.getY() + 0.5f, (float)blockPos2.getZ() + 0.5f, this.block.stepSound.getPlaceSound(), (this.block.stepSound.getVolume() + 1.0f) / 2.0f, this.block.stepSound.getFrequency() * 0.8f);
                --itemStack2.stackSize;
            }
            return true;
        }
        return false;
    }

    public static boolean setTileEntityNBT(World world, EntityPlayer entityPlayer, BlockPos blockPos, ItemStack itemStack) {
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        if (minecraftServer == null) {
            return false;
        }
        if (itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("BlockEntityTag", 10) && (\u2603 = world.getTileEntity(blockPos)) != null) {
            if (!world.isRemote && \u2603.func_183000_F() && !minecraftServer.getConfigurationManager().canSendCommands(entityPlayer.getGameProfile())) {
                return false;
            }
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            \u2603 = (NBTTagCompound)nBTTagCompound.copy();
            \u2603.writeToNBT(nBTTagCompound);
            \u2603 = (NBTTagCompound)itemStack.getTagCompound().getTag("BlockEntityTag");
            nBTTagCompound.merge(\u2603);
            nBTTagCompound.setInteger("x", blockPos.getX());
            nBTTagCompound.setInteger("y", blockPos.getY());
            nBTTagCompound.setInteger("z", blockPos.getZ());
            if (!nBTTagCompound.equals(\u2603)) {
                \u2603.readFromNBT(nBTTagCompound);
                \u2603.markDirty();
                return true;
            }
        }
        return false;
    }

    public boolean canPlaceBlockOnSide(World world2, BlockPos blockPos2, EnumFacing enumFacing2, EntityPlayer entityPlayer, ItemStack itemStack) {
        World world2;
        Block block = world2.getBlockState(blockPos2).getBlock();
        if (block == Blocks.snow_layer) {
            EnumFacing enumFacing2 = EnumFacing.UP;
        } else if (!block.isReplaceable(world2, blockPos2)) {
            BlockPos blockPos2 = blockPos2.offset(enumFacing2);
        }
        return world2.canBlockBePlaced(this.block, blockPos2, false, enumFacing2, null, itemStack);
    }

    @Override
    public String getUnlocalizedName(ItemStack itemStack) {
        return this.block.getUnlocalizedName();
    }

    @Override
    public String getUnlocalizedName() {
        return this.block.getUnlocalizedName();
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return this.block.getCreativeTabToDisplayOn();
    }

    @Override
    public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        this.block.getSubBlocks(item, creativeTabs, list);
    }

    public Block getBlock() {
        return this.block;
    }

    @Override
    public /* synthetic */ Item setUnlocalizedName(String string) {
        return this.setUnlocalizedName(string);
    }
}

