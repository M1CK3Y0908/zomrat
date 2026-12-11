/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class EnchantmentProtection
extends Enchantment {
    private static final String[] protectionName = new String[]{"all", "fire", "fall", "explosion", "projectile"};
    private static final int[] baseEnchantability = new int[]{1, 10, 5, 5, 3};
    private static final int[] levelEnchantability = new int[]{11, 8, 6, 8, 6};
    private static final int[] thresholdEnchantability = new int[]{20, 12, 10, 12, 15};
    public final int protectionType;

    public EnchantmentProtection(int n, ResourceLocation resourceLocation, int n2, int n3) {
        super(n, resourceLocation, n2, EnumEnchantmentType.ARMOR);
        this.protectionType = n3;
        if (n3 == 2) {
            this.type = EnumEnchantmentType.ARMOR_FEET;
        }
    }

    @Override
    public int getMinEnchantability(int n) {
        return baseEnchantability[this.protectionType] + (n - 1) * levelEnchantability[this.protectionType];
    }

    @Override
    public int getMaxEnchantability(int n) {
        return this.getMinEnchantability(n) + thresholdEnchantability[this.protectionType];
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int calcModifierDamage(int n, DamageSource damageSource) {
        if (damageSource.canHarmInCreative()) {
            return 0;
        }
        float f = (float)(6 + n * n) / 3.0f;
        if (this.protectionType == 0) {
            return MathHelper.floor_float(f * 0.75f);
        }
        if (this.protectionType == 1 && damageSource.isFireDamage()) {
            return MathHelper.floor_float(f * 1.25f);
        }
        if (this.protectionType == 2 && damageSource == DamageSource.fall) {
            return MathHelper.floor_float(f * 2.5f);
        }
        if (this.protectionType == 3 && damageSource.isExplosion()) {
            return MathHelper.floor_float(f * 1.5f);
        }
        if (this.protectionType == 4 && damageSource.isProjectile()) {
            return MathHelper.floor_float(f * 1.5f);
        }
        return 0;
    }

    @Override
    public String getName() {
        return "enchantment.protect." + protectionName[this.protectionType];
    }

    @Override
    public boolean canApplyTogether(Enchantment enchantment2) {
        Enchantment enchantment2;
        if (enchantment2 instanceof EnchantmentProtection) {
            EnchantmentProtection enchantmentProtection = (EnchantmentProtection)enchantment2;
            if (enchantmentProtection.protectionType == this.protectionType) {
                return false;
            }
            return this.protectionType == 2 || enchantmentProtection.protectionType == 2;
        }
        return super.canApplyTogether(enchantment2);
    }

    public static int getFireTimeForEntity(Entity entity, int n) {
        \u2603 = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.fireProtection.effectId, entity.getInventory());
        if (\u2603 > 0) {
            n -= MathHelper.floor_float((float)n * ((float)\u2603 * 0.15f));
        }
        return n;
    }

    public static double func_92092_a(Entity entity, double d) {
        int n = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.blastProtection.effectId, entity.getInventory());
        if (n > 0) {
            d -= (double)MathHelper.floor_double(d * (double)((float)n * 0.15f));
        }
        return d;
    }
}

