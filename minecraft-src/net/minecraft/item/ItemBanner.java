/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemBanner
extends ItemBlock {
    public ItemBanner() {
        super(Blocks.standing_banner);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack2, EntityPlayer entityPlayer, World world2, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        ItemStack itemStack2;
        if (enumFacing == EnumFacing.DOWN) {
            return false;
        }
        if (!world2.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
            return false;
        }
        if (!entityPlayer.canPlayerEdit(blockPos = blockPos.offset(enumFacing), enumFacing, itemStack2)) {
            return false;
        }
        if (!Blocks.standing_banner.canPlaceBlockAt(world2, blockPos)) {
            return false;
        }
        if (world2.isRemote) {
            return true;
        }
        if (enumFacing == EnumFacing.UP) {
            int n = MathHelper.floor_double((double)((entityPlayer.rotationYaw + 180.0f) * 16.0f / 360.0f) + 0.5) & 0xF;
            world2.setBlockState(blockPos, Blocks.standing_banner.getDefaultState().withProperty(BlockStandingSign.ROTATION, n), 3);
        } else {
            World world2;
            world2.setBlockState(blockPos, Blocks.wall_banner.getDefaultState().withProperty(BlockWallSign.FACING, enumFacing), 3);
        }
        --itemStack2.stackSize;
        TileEntity \u26032 = world2.getTileEntity(blockPos);
        if (\u26032 instanceof TileEntityBanner) {
            ((TileEntityBanner)\u26032).setItemValues(itemStack2);
        }
        return true;
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack) {
        String string = "item.banner.";
        EnumDyeColor \u26032 = this.getBaseColor(itemStack);
        string = string + \u26032.getUnlocalizedName() + ".name";
        return StatCollector.translateToLocal(string);
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean bl) {
        NBTTagCompound nBTTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
        if (nBTTagCompound == null || !nBTTagCompound.hasKey("Patterns")) {
            return;
        }
        NBTTagList \u26032 = nBTTagCompound.getTagList("Patterns", 10);
        for (int i = 0; i < \u26032.tagCount() && i < 6; ++i) {
            NBTTagCompound nBTTagCompound2 = \u26032.getCompoundTagAt(i);
            EnumDyeColor \u26033 = EnumDyeColor.byDyeDamage(nBTTagCompound2.getInteger("Color"));
            TileEntityBanner.EnumBannerPattern \u26034 = TileEntityBanner.EnumBannerPattern.getPatternByID(nBTTagCompound2.getString("Pattern"));
            if (\u26034 == null) continue;
            list.add(StatCollector.translateToLocal("item.banner." + \u26034.getPatternName() + "." + \u26033.getUnlocalizedName()));
        }
    }

    @Override
    public int getColorFromItemStack(ItemStack itemStack, int n) {
        if (n == 0) {
            return 0xFFFFFF;
        }
        EnumDyeColor enumDyeColor = this.getBaseColor(itemStack);
        return enumDyeColor.getMapColor().colorValue;
    }

    @Override
    public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (EnumDyeColor enumDyeColor : EnumDyeColor.values()) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            TileEntityBanner.setBaseColorAndPatterns(nBTTagCompound, enumDyeColor.getDyeDamage(), null);
            \u2603 = new NBTTagCompound();
            \u2603.setTag("BlockEntityTag", nBTTagCompound);
            ItemStack \u26032 = new ItemStack(item, 1, enumDyeColor.getDyeDamage());
            \u26032.setTagCompound(\u2603);
            list.add(\u26032);
        }
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return CreativeTabs.tabDecorations;
    }

    private EnumDyeColor getBaseColor(ItemStack itemStack) {
        NBTTagCompound nBTTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
        EnumDyeColor \u26032 = null;
        \u26032 = nBTTagCompound != null && nBTTagCompound.hasKey("Base") ? EnumDyeColor.byDyeDamage(nBTTagCompound.getInteger("Base")) : EnumDyeColor.byDyeDamage(itemStack.getMetadata());
        return \u26032;
    }
}

