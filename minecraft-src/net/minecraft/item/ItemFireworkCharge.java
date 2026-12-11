/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.util.StatCollector;

public class ItemFireworkCharge
extends Item {
    @Override
    public int getColorFromItemStack(ItemStack itemStack2, int n) {
        ItemStack itemStack2;
        if (n == 1) {
            NBTBase nBTBase = ItemFireworkCharge.getExplosionTag(itemStack2, "Colors");
            if (nBTBase instanceof NBTTagIntArray) {
                NBTTagIntArray nBTTagIntArray = (NBTTagIntArray)nBTBase;
                int[] \u26032 = nBTTagIntArray.getIntArray();
                if (\u26032.length == 1) {
                    return \u26032[0];
                }
                int \u26033 = 0;
                int \u26034 = 0;
                int \u26035 = 0;
                for (int n2 : \u26032) {
                    \u26033 += (n2 & 0xFF0000) >> 16;
                    \u26034 += (n2 & 0xFF00) >> 8;
                    \u26035 += (n2 & 0xFF) >> 0;
                }
                return (\u26033 /= \u26032.length) << 16 | (\u26034 /= \u26032.length) << 8 | (\u26035 /= \u26032.length);
            }
            return 0x8A8A8A;
        }
        return super.getColorFromItemStack(itemStack2, n);
    }

    public static NBTBase getExplosionTag(ItemStack itemStack, String string) {
        if (itemStack.hasTagCompound() && (\u2603 = itemStack.getTagCompound().getCompoundTag("Explosion")) != null) {
            return \u2603.getTag(string);
        }
        return null;
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean bl) {
        if (itemStack.hasTagCompound() && (\u2603 = itemStack.getTagCompound().getCompoundTag("Explosion")) != null) {
            ItemFireworkCharge.addExplosionInfo(\u2603, list);
        }
    }

    /*
     * WARNING - void declaration
     */
    public static void addExplosionInfo(NBTTagCompound nBTTagCompound, List<String> list2) {
        boolean bl;
        boolean bl2;
        int[] nArray;
        byte by = nBTTagCompound.getByte("Type");
        if (by >= 0 && by <= 4) {
            list2.add(StatCollector.translateToLocal("item.fireworksCharge.type." + by).trim());
        } else {
            list2.add(StatCollector.translateToLocal("item.fireworksCharge.type").trim());
        }
        int[] \u26032 = nBTTagCompound.getIntArray("Colors");
        if (\u26032.length > 0) {
            boolean bl22 = true;
            String \u26033 = "";
            for (int n2 : \u26032) {
                if (!bl22) {
                    \u26033 = \u26033 + ", ";
                }
                bl22 = false;
                boolean \u26034 = false;
                for (int n = 0; n < ItemDye.dyeColors.length; ++n) {
                    if (n2 != ItemDye.dyeColors[n]) continue;
                    \u26034 = true;
                    \u26033 = \u26033 + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(n).getUnlocalizedName());
                    break;
                }
                if (\u26034) continue;
                \u26033 = \u26033 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
            list2.add(\u26033);
        }
        if ((nArray = nBTTagCompound.getIntArray("FadeColors")).length > 0) {
            void var6_11;
            boolean bl3 = true;
            String string = StatCollector.translateToLocal("item.fireworksCharge.fadeTo") + " ";
            for (int n : nArray) {
                if (!bl3) {
                    String string2 = (String)var6_11 + ", ";
                }
                bl3 = false;
                boolean bl4 = false;
                for (int i = 0; i < 16; ++i) {
                    if (n != ItemDye.dyeColors[i]) continue;
                    bl4 = true;
                    String string3 = (String)var6_11 + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(i).getUnlocalizedName());
                    break;
                }
                if (bl4) continue;
                String string4 = (String)var6_11 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
            list2.add((String)var6_11);
        }
        if (bl2 = nBTTagCompound.getBoolean("Trail")) {
            list2.add(StatCollector.translateToLocal("item.fireworksCharge.trail"));
        }
        if (bl = nBTTagCompound.getBoolean("Flicker")) {
            list2.add(StatCollector.translateToLocal("item.fireworksCharge.flicker"));
        }
    }
}

