/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.WeightedRandom;

public class EnchantmentHelper {
    private static final Random enchantmentRand = new Random();
    private static final ModifierDamage enchantmentModifierDamage = new ModifierDamage();
    private static final ModifierLiving enchantmentModifierLiving = new ModifierLiving();
    private static final HurtIterator ENCHANTMENT_ITERATOR_HURT = new HurtIterator();
    private static final DamageIterator ENCHANTMENT_ITERATOR_DAMAGE = new DamageIterator();

    public static int getEnchantmentLevel(int n, ItemStack itemStack) {
        if (itemStack == null) {
            return 0;
        }
        NBTTagList nBTTagList = itemStack.getEnchantmentTagList();
        if (nBTTagList == null) {
            return 0;
        }
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            short s = nBTTagList.getCompoundTagAt(i).getShort("id");
            \u2603 = nBTTagList.getCompoundTagAt(i).getShort("lvl");
            if (s != n) continue;
            return \u2603;
        }
        return 0;
    }

    public static Map<Integer, Integer> getEnchantments(ItemStack itemStack) {
        LinkedHashMap linkedHashMap = Maps.newLinkedHashMap();
        NBTTagList nBTTagList = \u2603 = itemStack.getItem() == Items.enchanted_book ? Items.enchanted_book.getEnchantments(itemStack) : itemStack.getEnchantmentTagList();
        if (\u2603 != null) {
            for (int i = 0; i < \u2603.tagCount(); ++i) {
                short s = \u2603.getCompoundTagAt(i).getShort("id");
                \u2603 = \u2603.getCompoundTagAt(i).getShort("lvl");
                linkedHashMap.put(Integer.valueOf(s), Integer.valueOf(\u2603));
            }
        }
        return linkedHashMap;
    }

    public static void setEnchantments(Map<Integer, Integer> map, ItemStack itemStack) {
        NBTTagList nBTTagList = new NBTTagList();
        for (int n : map.keySet()) {
            Enchantment enchantment = Enchantment.getEnchantmentById(n);
            if (enchantment == null) continue;
            NBTTagCompound \u26032 = new NBTTagCompound();
            \u26032.setShort("id", (short)n);
            \u26032.setShort("lvl", (short)map.get(n).intValue());
            nBTTagList.appendTag(\u26032);
            if (itemStack.getItem() != Items.enchanted_book) continue;
            Items.enchanted_book.addEnchantment(itemStack, new EnchantmentData(enchantment, map.get(n)));
        }
        if (nBTTagList.tagCount() > 0) {
            if (itemStack.getItem() != Items.enchanted_book) {
                itemStack.setTagInfo("ench", nBTTagList);
            }
        } else if (itemStack.hasTagCompound()) {
            itemStack.getTagCompound().removeTag("ench");
        }
    }

    public static int getMaxEnchantmentLevel(int n, ItemStack[] itemStackArray) {
        if (itemStackArray == null) {
            return 0;
        }
        int n2 = 0;
        for (ItemStack itemStack : itemStackArray) {
            int n3 = EnchantmentHelper.getEnchantmentLevel(n, itemStack);
            if (n3 <= n2) continue;
            n2 = n3;
        }
        return n2;
    }

    private static void applyEnchantmentModifier(IModifier iModifier, ItemStack itemStack) {
        if (itemStack == null) {
            return;
        }
        NBTTagList nBTTagList = itemStack.getEnchantmentTagList();
        if (nBTTagList == null) {
            return;
        }
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            short s = nBTTagList.getCompoundTagAt(i).getShort("id");
            \u2603 = nBTTagList.getCompoundTagAt(i).getShort("lvl");
            if (Enchantment.getEnchantmentById(s) == null) continue;
            iModifier.calculateModifier(Enchantment.getEnchantmentById(s), \u2603);
        }
    }

    private static void applyEnchantmentModifierArray(IModifier iModifier, ItemStack[] itemStackArray) {
        for (ItemStack itemStack : itemStackArray) {
            EnchantmentHelper.applyEnchantmentModifier(iModifier, itemStack);
        }
    }

    public static int getEnchantmentModifierDamage(ItemStack[] itemStackArray, DamageSource damageSource) {
        EnchantmentHelper.enchantmentModifierDamage.damageModifier = 0;
        EnchantmentHelper.enchantmentModifierDamage.source = damageSource;
        EnchantmentHelper.applyEnchantmentModifierArray(enchantmentModifierDamage, itemStackArray);
        if (EnchantmentHelper.enchantmentModifierDamage.damageModifier > 25) {
            EnchantmentHelper.enchantmentModifierDamage.damageModifier = 25;
        } else if (EnchantmentHelper.enchantmentModifierDamage.damageModifier < 0) {
            EnchantmentHelper.enchantmentModifierDamage.damageModifier = 0;
        }
        return (EnchantmentHelper.enchantmentModifierDamage.damageModifier + 1 >> 1) + enchantmentRand.nextInt((EnchantmentHelper.enchantmentModifierDamage.damageModifier >> 1) + 1);
    }

    public static float getModifierForCreature(ItemStack itemStack, EnumCreatureAttribute enumCreatureAttribute) {
        EnchantmentHelper.enchantmentModifierLiving.livingModifier = 0.0f;
        EnchantmentHelper.enchantmentModifierLiving.entityLiving = enumCreatureAttribute;
        EnchantmentHelper.applyEnchantmentModifier(enchantmentModifierLiving, itemStack);
        return EnchantmentHelper.enchantmentModifierLiving.livingModifier;
    }

    public static void applyThornEnchantments(EntityLivingBase entityLivingBase, Entity entity) {
        EnchantmentHelper.ENCHANTMENT_ITERATOR_HURT.attacker = entity;
        EnchantmentHelper.ENCHANTMENT_ITERATOR_HURT.user = entityLivingBase;
        if (entityLivingBase != null) {
            EnchantmentHelper.applyEnchantmentModifierArray(ENCHANTMENT_ITERATOR_HURT, entityLivingBase.getInventory());
        }
        if (entity instanceof EntityPlayer) {
            EnchantmentHelper.applyEnchantmentModifier(ENCHANTMENT_ITERATOR_HURT, entityLivingBase.getHeldItem());
        }
    }

    public static void applyArthropodEnchantments(EntityLivingBase entityLivingBase, Entity entity) {
        EnchantmentHelper.ENCHANTMENT_ITERATOR_DAMAGE.user = entityLivingBase;
        EnchantmentHelper.ENCHANTMENT_ITERATOR_DAMAGE.target = entity;
        if (entityLivingBase != null) {
            EnchantmentHelper.applyEnchantmentModifierArray(ENCHANTMENT_ITERATOR_DAMAGE, entityLivingBase.getInventory());
        }
        if (entityLivingBase instanceof EntityPlayer) {
            EnchantmentHelper.applyEnchantmentModifier(ENCHANTMENT_ITERATOR_DAMAGE, entityLivingBase.getHeldItem());
        }
    }

    public static int getKnockbackModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback.effectId, entityLivingBase.getHeldItem());
    }

    public static int getFireAspectModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, entityLivingBase.getHeldItem());
    }

    public static int getRespiration(Entity entity) {
        return EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.respiration.effectId, entity.getInventory());
    }

    public static int getDepthStriderModifier(Entity entity) {
        return EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.depthStrider.effectId, entity.getInventory());
    }

    public static int getEfficiencyModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, entityLivingBase.getHeldItem());
    }

    public static boolean getSilkTouchModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, entityLivingBase.getHeldItem()) > 0;
    }

    public static int getFortuneModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, entityLivingBase.getHeldItem());
    }

    public static int getLuckOfSeaModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.luckOfTheSea.effectId, entityLivingBase.getHeldItem());
    }

    public static int getLureModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.lure.effectId, entityLivingBase.getHeldItem());
    }

    public static int getLootingModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantment.looting.effectId, entityLivingBase.getHeldItem());
    }

    public static boolean getAquaAffinityModifier(EntityLivingBase entityLivingBase) {
        return EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.aquaAffinity.effectId, entityLivingBase.getInventory()) > 0;
    }

    public static ItemStack getEnchantedItem(Enchantment enchantment, EntityLivingBase entityLivingBase) {
        for (ItemStack itemStack : entityLivingBase.getInventory()) {
            if (itemStack == null || EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, itemStack) <= 0) continue;
            return itemStack;
        }
        return null;
    }

    public static int calcItemStackEnchantability(Random random2, int n, int n22, ItemStack itemStack) {
        Random random2;
        Item item = itemStack.getItem();
        int \u26032 = item.getItemEnchantability();
        if (\u26032 <= 0) {
            return 0;
        }
        if (n22 > 15) {
            int n22 = 15;
        }
        int \u26033 = random2.nextInt(8) + 1 + (n22 >> 1) + random2.nextInt(n22 + 1);
        if (n == 0) {
            return Math.max(\u26033 / 3, 1);
        }
        if (n == 1) {
            return \u26033 * 2 / 3 + 1;
        }
        return Math.max(\u26033, n22 * 2);
    }

    public static ItemStack addRandomEnchantment(Random random, ItemStack itemStack2, int n) {
        ItemStack itemStack2;
        List<EnchantmentData> list = EnchantmentHelper.buildEnchantmentList(random, itemStack2, n);
        boolean bl = \u2603 = itemStack2.getItem() == Items.book;
        if (\u2603) {
            itemStack2.setItem(Items.enchanted_book);
        }
        if (list != null) {
            for (EnchantmentData enchantmentData : list) {
                if (\u2603) {
                    Items.enchanted_book.addEnchantment(itemStack2, enchantmentData);
                    continue;
                }
                itemStack2.addEnchantment(enchantmentData.enchantmentobj, enchantmentData.enchantmentLevel);
            }
        }
        return itemStack2;
    }

    public static List<EnchantmentData> buildEnchantmentList(Random random2, ItemStack itemStack, int n) {
        Item item = itemStack.getItem();
        int \u26032 = item.getItemEnchantability();
        if (\u26032 <= 0) {
            return null;
        }
        \u26032 /= 2;
        int \u26033 = (\u26032 = 1 + random2.nextInt((\u26032 >> 1) + 1) + random2.nextInt((\u26032 >> 1) + 1)) + n;
        int \u26034 = (int)((float)\u26033 * (1.0f + (\u2603 = (random2.nextFloat() + random2.nextFloat() - 1.0f) * 0.15f)) + 0.5f);
        if (\u26034 < 1) {
            \u26034 = 1;
        }
        ArrayList \u26035 = null;
        Map<Integer, EnchantmentData> \u26036 = EnchantmentHelper.mapEnchantmentData(\u26034, itemStack);
        if (\u26036 != null && !\u26036.isEmpty() && (\u2603 = WeightedRandom.getRandomItem(random2, \u26036.values())) != null) {
            \u26035 = Lists.newArrayList();
            \u26035.add(\u2603);
            for (int i = \u26034; random2.nextInt(50) <= i; i >>= 1) {
                Random random2;
                Object \u26038;
                Iterator<Integer> iterator = \u26036.keySet().iterator();
                while (iterator.hasNext()) {
                    \u26038 = iterator.next();
                    boolean \u26037 = true;
                    for (EnchantmentData enchantmentData : \u26035) {
                        if (enchantmentData.enchantmentobj.canApplyTogether(Enchantment.getEnchantmentById((Integer)\u26038))) continue;
                        \u26037 = false;
                        break;
                    }
                    if (\u26037) continue;
                    iterator.remove();
                }
                if (\u26036.isEmpty()) continue;
                \u26038 = WeightedRandom.getRandomItem(random2, \u26036.values());
                \u26035.add(\u26038);
            }
        }
        return \u26035;
    }

    public static Map<Integer, EnchantmentData> mapEnchantmentData(int n, ItemStack itemStack) {
        Item item = itemStack.getItem();
        HashMap \u26032 = null;
        boolean \u26033 = itemStack.getItem() == Items.book;
        for (Enchantment enchantment : Enchantment.enchantmentsBookList) {
            if (enchantment == null || !enchantment.type.canEnchantItem(item) && !\u26033) continue;
            for (int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); ++i) {
                if (n < enchantment.getMinEnchantability(i) || n > enchantment.getMaxEnchantability(i)) continue;
                if (\u26032 == null) {
                    \u26032 = Maps.newHashMap();
                }
                \u26032.put(enchantment.effectId, new EnchantmentData(enchantment, i));
            }
        }
        return \u26032;
    }

    static final class DamageIterator
    implements IModifier {
        public EntityLivingBase user;
        public Entity target;

        private DamageIterator() {
        }

        @Override
        public void calculateModifier(Enchantment enchantment, int n) {
            enchantment.onEntityDamaged(this.user, this.target, n);
        }
    }

    static final class HurtIterator
    implements IModifier {
        public EntityLivingBase user;
        public Entity attacker;

        private HurtIterator() {
        }

        @Override
        public void calculateModifier(Enchantment enchantment, int n) {
            enchantment.onUserHurt(this.user, this.attacker, n);
        }
    }

    static final class ModifierLiving
    implements IModifier {
        public float livingModifier;
        public EnumCreatureAttribute entityLiving;

        private ModifierLiving() {
        }

        @Override
        public void calculateModifier(Enchantment enchantment, int n) {
            this.livingModifier += enchantment.calcDamageByCreature(n, this.entityLiving);
        }
    }

    static final class ModifierDamage
    implements IModifier {
        public int damageModifier;
        public DamageSource source;

        private ModifierDamage() {
        }

        @Override
        public void calculateModifier(Enchantment enchantment, int n) {
            this.damageModifier += enchantment.calcModifierDamage(n, this.source);
        }
    }

    static interface IModifier {
        public void calculateModifier(Enchantment var1, int var2);
    }
}

