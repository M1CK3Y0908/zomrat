/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.enchantment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

public enum EnumEnchantmentType {
    ALL,
    ARMOR,
    ARMOR_FEET,
    ARMOR_LEGS,
    ARMOR_TORSO,
    ARMOR_HEAD,
    WEAPON,
    DIGGER,
    FISHING_ROD,
    BREAKABLE,
    BOW;


    public boolean canEnchantItem(Item item2) {
        Item item2;
        if (this == ALL) {
            return true;
        }
        if (this == BREAKABLE && item2.isDamageable()) {
            return true;
        }
        if (item2 instanceof ItemArmor) {
            if (this == ARMOR) {
                return true;
            }
            ItemArmor itemArmor = (ItemArmor)item2;
            if (itemArmor.armorType == 0) {
                return this == ARMOR_HEAD;
            }
            if (itemArmor.armorType == 2) {
                return this == ARMOR_LEGS;
            }
            if (itemArmor.armorType == 1) {
                return this == ARMOR_TORSO;
            }
            if (itemArmor.armorType == 3) {
                return this == ARMOR_FEET;
            }
            return false;
        }
        if (item2 instanceof ItemSword) {
            return this == WEAPON;
        }
        if (item2 instanceof ItemTool) {
            return this == DIGGER;
        }
        if (item2 instanceof ItemBow) {
            return this == BOW;
        }
        if (item2 instanceof ItemFishingRod) {
            return this == FISHING_ROD;
        }
        return false;
    }
}

