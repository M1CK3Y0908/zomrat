/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemSkull
extends Item {
    private static final String[] skullTypes = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};

    public ItemSkull() {
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack2, EntityPlayer entityPlayer2, World world, BlockPos blockPos2, EnumFacing enumFacing, float f, float f2, float f3) {
        EntityPlayer entityPlayer2;
        if (enumFacing == EnumFacing.DOWN) {
            return false;
        }
        IBlockState iBlockState = world.getBlockState(blockPos2);
        Block \u26032 = iBlockState.getBlock();
        boolean \u26033 = \u26032.isReplaceable(world, blockPos2);
        if (!\u26033) {
            if (!world.getBlockState(blockPos2).getBlock().getMaterial().isSolid()) {
                return false;
            }
            BlockPos blockPos2 = blockPos2.offset(enumFacing);
        }
        if (!entityPlayer2.canPlayerEdit(blockPos2, enumFacing, itemStack2)) {
            return false;
        }
        if (!Blocks.skull.canPlaceBlockAt(world, blockPos2)) {
            return false;
        }
        if (!world.isRemote) {
            ItemStack itemStack2;
            world.setBlockState(blockPos2, Blocks.skull.getDefaultState().withProperty(BlockSkull.FACING, enumFacing), 3);
            int n = 0;
            if (enumFacing == EnumFacing.UP) {
                n = MathHelper.floor_double((double)(entityPlayer2.rotationYaw * 16.0f / 360.0f) + 0.5) & 0xF;
            }
            if ((\u2603 = world.getTileEntity(blockPos2)) instanceof TileEntitySkull) {
                TileEntitySkull tileEntitySkull = (TileEntitySkull)\u2603;
                if (itemStack2.getMetadata() == 3) {
                    GameProfile gameProfile = null;
                    if (itemStack2.hasTagCompound()) {
                        NBTTagCompound nBTTagCompound = itemStack2.getTagCompound();
                        if (nBTTagCompound.hasKey("SkullOwner", 10)) {
                            gameProfile = NBTUtil.readGameProfileFromNBT(nBTTagCompound.getCompoundTag("SkullOwner"));
                        } else if (nBTTagCompound.hasKey("SkullOwner", 8) && nBTTagCompound.getString("SkullOwner").length() > 0) {
                            gameProfile = new GameProfile(null, nBTTagCompound.getString("SkullOwner"));
                        }
                    }
                    tileEntitySkull.setPlayerProfile(gameProfile);
                } else {
                    tileEntitySkull.setType(itemStack2.getMetadata());
                }
                tileEntitySkull.setSkullRotation(n);
                Blocks.skull.checkWitherSpawn(world, blockPos2, tileEntitySkull);
            }
            --itemStack2.stackSize;
        }
        return true;
    }

    @Override
    public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (int i = 0; i < skullTypes.length; ++i) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public int getMetadata(int n) {
        return n;
    }

    @Override
    public String getUnlocalizedName(ItemStack itemStack) {
        int n = itemStack.getMetadata();
        if (n < 0 || n >= skullTypes.length) {
            n = 0;
        }
        return super.getUnlocalizedName() + "." + skullTypes[n];
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack) {
        if (itemStack.getMetadata() == 3 && itemStack.hasTagCompound()) {
            if (itemStack.getTagCompound().hasKey("SkullOwner", 8)) {
                return StatCollector.translateToLocalFormatted("item.skull.player.name", itemStack.getTagCompound().getString("SkullOwner"));
            }
            if (itemStack.getTagCompound().hasKey("SkullOwner", 10) && (\u2603 = itemStack.getTagCompound().getCompoundTag("SkullOwner")).hasKey("Name", 8)) {
                return StatCollector.translateToLocalFormatted("item.skull.player.name", \u2603.getString("Name"));
            }
        }
        return super.getItemStackDisplayName(itemStack);
    }

    @Override
    public boolean updateItemStackNBT(NBTTagCompound nBTTagCompound) {
        super.updateItemStackNBT(nBTTagCompound);
        if (nBTTagCompound.hasKey("SkullOwner", 8) && nBTTagCompound.getString("SkullOwner").length() > 0) {
            GameProfile gameProfile = new GameProfile(null, nBTTagCompound.getString("SkullOwner"));
            gameProfile = TileEntitySkull.updateGameprofile(gameProfile);
            nBTTagCompound.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), gameProfile));
            return true;
        }
        return false;
    }
}

