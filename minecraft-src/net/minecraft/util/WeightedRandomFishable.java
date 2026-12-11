/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;

public class WeightedRandomFishable
extends WeightedRandom.Item {
    private final ItemStack returnStack;
    private float maxDamagePercent;
    private boolean enchantable;

    public WeightedRandomFishable(ItemStack itemStack, int n) {
        super(n);
        this.returnStack = itemStack;
    }

    public ItemStack getItemStack(Random random2) {
        ItemStack itemStack = this.returnStack.copy();
        if (this.maxDamagePercent > 0.0f) {
            int n = (int)(this.maxDamagePercent * (float)this.returnStack.getMaxDamage());
            \u2603 = itemStack.getMaxDamage() - random2.nextInt(random2.nextInt(n) + 1);
            if (\u2603 > n) {
                \u2603 = n;
            }
            if (\u2603 < 1) {
                \u2603 = 1;
            }
            itemStack.setItemDamage(\u2603);
        }
        if (this.enchantable) {
            Random random2;
            EnchantmentHelper.addRandomEnchantment(random2, itemStack, 30);
        }
        return itemStack;
    }

    public WeightedRandomFishable setMaxDamagePercent(float f) {
        this.maxDamagePercent = f;
        return this;
    }

    public WeightedRandomFishable setEnchantable() {
        this.enchantable = true;
        return this;
    }
}

