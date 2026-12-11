/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 */
package net.minecraft.item;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.world.World;

public class ItemArmor
extends Item {
    private static final int[] maxDamageArray = new int[]{11, 16, 15, 13};
    public static final String[] EMPTY_SLOT_NAMES = new String[]{"minecraft:items/empty_armor_slot_helmet", "minecraft:items/empty_armor_slot_chestplate", "minecraft:items/empty_armor_slot_leggings", "minecraft:items/empty_armor_slot_boots"};
    private static final IBehaviorDispenseItem dispenserBehavior = new BehaviorDefaultDispenseItem(){

        @Override
        protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
            BlockPos blockPos = iBlockSource.getBlockPos().offset(BlockDispenser.getFacing(iBlockSource.getBlockMetadata()));
            int \u26032 = blockPos.getX();
            int \u26033 = blockPos.getY();
            int \u26034 = blockPos.getZ();
            AxisAlignedBB \u26035 = new AxisAlignedBB(\u26032, \u26033, \u26034, \u26032 + 1, \u26033 + 1, \u26034 + 1);
            List<EntityLivingBase> \u26036 = iBlockSource.getWorld().getEntitiesWithinAABB(EntityLivingBase.class, \u26035, Predicates.and(EntitySelectors.NOT_SPECTATING, (Predicate)new EntitySelectors.ArmoredMob(itemStack)));
            if (\u26036.size() > 0) {
                EntityLivingBase entityLivingBase = \u26036.get(0);
                int \u26037 = entityLivingBase instanceof EntityPlayer ? 1 : 0;
                int \u26038 = EntityLiving.getArmorPosition(itemStack);
                ItemStack \u26039 = itemStack.copy();
                \u26039.stackSize = 1;
                entityLivingBase.setCurrentItemOrArmor(\u26038 - \u26037, \u26039);
                if (entityLivingBase instanceof EntityLiving) {
                    ((EntityLiving)entityLivingBase).setEquipmentDropChance(\u26038, 2.0f);
                }
                --itemStack.stackSize;
                return itemStack;
            }
            return super.dispenseStack(iBlockSource, itemStack);
        }
    };
    public final int armorType;
    public final int damageReduceAmount;
    public final int renderIndex;
    private final ArmorMaterial material;

    public ItemArmor(ArmorMaterial armorMaterial, int n, int n2) {
        this.material = armorMaterial;
        this.armorType = n2;
        this.renderIndex = n;
        this.damageReduceAmount = armorMaterial.getDamageReductionAmount(n2);
        this.setMaxDamage(armorMaterial.getDurability(n2));
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserBehavior);
    }

    @Override
    public int getColorFromItemStack(ItemStack itemStack, int n) {
        if (n > 0) {
            return 0xFFFFFF;
        }
        \u2603 = this.getColor(itemStack);
        if (\u2603 < 0) {
            \u2603 = 0xFFFFFF;
        }
        return \u2603;
    }

    @Override
    public int getItemEnchantability() {
        return this.material.getEnchantability();
    }

    public ArmorMaterial getArmorMaterial() {
        return this.material;
    }

    public boolean hasColor(ItemStack itemStack) {
        if (this.material != ArmorMaterial.LEATHER) {
            return false;
        }
        if (!itemStack.hasTagCompound()) {
            return false;
        }
        if (!itemStack.getTagCompound().hasKey("display", 10)) {
            return false;
        }
        return itemStack.getTagCompound().getCompoundTag("display").hasKey("color", 3);
    }

    public int getColor(ItemStack itemStack) {
        if (this.material != ArmorMaterial.LEATHER) {
            return -1;
        }
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
        if (nBTTagCompound != null && (\u2603 = nBTTagCompound.getCompoundTag("display")) != null && \u2603.hasKey("color", 3)) {
            return \u2603.getInteger("color");
        }
        return 10511680;
    }

    public void removeColor(ItemStack itemStack) {
        if (this.material != ArmorMaterial.LEATHER) {
            return;
        }
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
        if (nBTTagCompound == null) {
            return;
        }
        \u2603 = nBTTagCompound.getCompoundTag("display");
        if (\u2603.hasKey("color")) {
            \u2603.removeTag("color");
        }
    }

    public void setColor(ItemStack itemStack, int n) {
        if (this.material != ArmorMaterial.LEATHER) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
        if (nBTTagCompound == null) {
            nBTTagCompound = new NBTTagCompound();
            itemStack.setTagCompound(nBTTagCompound);
        }
        \u2603 = nBTTagCompound.getCompoundTag("display");
        if (!nBTTagCompound.hasKey("display", 10)) {
            nBTTagCompound.setTag("display", \u2603);
        }
        \u2603.setInteger("color", n);
    }

    @Override
    public boolean getIsRepairable(ItemStack itemStack, ItemStack itemStack2) {
        if (this.material.getRepairItem() == itemStack2.getItem()) {
            return true;
        }
        return super.getIsRepairable(itemStack, itemStack2);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        int n = EntityLiving.getArmorPosition(itemStack) - 1;
        ItemStack \u26032 = entityPlayer.getCurrentArmor(n);
        if (\u26032 == null) {
            entityPlayer.setCurrentItemOrArmor(n, itemStack.copy());
            itemStack.stackSize = 0;
        }
        return itemStack;
    }

    public static enum ArmorMaterial {
        LEATHER("leather", 5, new int[]{1, 3, 2, 1}, 15),
        CHAIN("chainmail", 15, new int[]{2, 5, 4, 1}, 12),
        IRON("iron", 15, new int[]{2, 6, 5, 2}, 9),
        GOLD("gold", 7, new int[]{2, 5, 3, 1}, 25),
        DIAMOND("diamond", 33, new int[]{3, 8, 6, 3}, 10);

        private final String name;
        private final int maxDamageFactor;
        private final int[] damageReductionAmountArray;
        private final int enchantability;

        private ArmorMaterial(String string2, int n2, int[] nArray, int n3) {
            this.name = string2;
            this.maxDamageFactor = n2;
            this.damageReductionAmountArray = nArray;
            this.enchantability = n3;
        }

        public int getDurability(int n) {
            return maxDamageArray[n] * this.maxDamageFactor;
        }

        public int getDamageReductionAmount(int n) {
            return this.damageReductionAmountArray[n];
        }

        public int getEnchantability() {
            return this.enchantability;
        }

        public Item getRepairItem() {
            if (this == LEATHER) {
                return Items.leather;
            }
            if (this == CHAIN) {
                return Items.iron_ingot;
            }
            if (this == GOLD) {
                return Items.gold_ingot;
            }
            if (this == IRON) {
                return Items.iron_ingot;
            }
            if (this == DIAMOND) {
                return Items.diamond;
            }
            return null;
        }

        public String getName() {
            return this.name;
        }
    }
}

