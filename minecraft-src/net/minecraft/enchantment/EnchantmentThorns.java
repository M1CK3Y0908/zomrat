/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

public class EnchantmentThorns
extends Enchantment {
    public EnchantmentThorns(int n, ResourceLocation resourceLocation, int n2) {
        super(n, resourceLocation, n2, EnumEnchantmentType.ARMOR_TORSO);
        this.setName("thorns");
    }

    @Override
    public int getMinEnchantability(int n) {
        return 10 + 20 * (n - 1);
    }

    @Override
    public int getMaxEnchantability(int n) {
        return super.getMinEnchantability(n) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean canApply(ItemStack itemStack) {
        if (itemStack.getItem() instanceof ItemArmor) {
            return true;
        }
        return super.canApply(itemStack);
    }

    @Override
    public void onUserHurt(EntityLivingBase entityLivingBase, Entity entity, int n) {
        Random random = entityLivingBase.getRNG();
        ItemStack \u26032 = EnchantmentHelper.getEnchantedItem(Enchantment.thorns, entityLivingBase);
        if (EnchantmentThorns.func_92094_a(n, random)) {
            if (entity != null) {
                entity.attackEntityFrom(DamageSource.causeThornsDamage(entityLivingBase), EnchantmentThorns.func_92095_b(n, random));
                entity.playSound("damage.thorns", 0.5f, 1.0f);
            }
            if (\u26032 != null) {
                \u26032.damageItem(3, entityLivingBase);
            }
        } else if (\u26032 != null) {
            \u26032.damageItem(1, entityLivingBase);
        }
    }

    public static boolean func_92094_a(int n, Random random) {
        if (n <= 0) {
            return false;
        }
        return random.nextFloat() < 0.15f * (float)n;
    }

    public static int func_92095_b(int n, Random random) {
        if (n > 10) {
            return n - 10;
        }
        return 1 + random.nextInt(4);
    }
}

