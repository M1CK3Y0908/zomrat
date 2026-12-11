/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemPotion
extends Item {
    private Map<Integer, List<PotionEffect>> effectCache = Maps.newHashMap();
    private static final Map<List<PotionEffect>, Integer> SUB_ITEMS_CACHE = Maps.newLinkedHashMap();

    public ItemPotion() {
        this.setMaxStackSize(1);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabBrewing);
    }

    public List<PotionEffect> getEffects(ItemStack itemStack) {
        if (!itemStack.hasTagCompound() || !itemStack.getTagCompound().hasKey("CustomPotionEffects", 9)) {
            List<PotionEffect> list = this.effectCache.get(itemStack.getMetadata());
            if (list == null) {
                list = PotionHelper.getPotionEffects(itemStack.getMetadata(), false);
                this.effectCache.put(itemStack.getMetadata(), list);
            }
            return list;
        }
        ArrayList arrayList = Lists.newArrayList();
        NBTTagList \u26032 = itemStack.getTagCompound().getTagList("CustomPotionEffects", 10);
        for (int i = 0; i < \u26032.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound = \u26032.getCompoundTagAt(i);
            PotionEffect \u26033 = PotionEffect.readCustomPotionEffectFromNBT(nBTTagCompound);
            if (\u26033 == null) continue;
            arrayList.add(\u26033);
        }
        return arrayList;
    }

    public List<PotionEffect> getEffects(int n) {
        List<PotionEffect> list = this.effectCache.get(n);
        if (list == null) {
            list = PotionHelper.getPotionEffects(n, false);
            this.effectCache.put(n, list);
        }
        return list;
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack itemStack, World world, EntityPlayer entityPlayer2) {
        EntityPlayer entityPlayer2;
        if (!entityPlayer2.capabilities.isCreativeMode) {
            --itemStack.stackSize;
        }
        if (!world.isRemote && (\u2603 = this.getEffects(itemStack)) != null) {
            for (PotionEffect potionEffect : \u2603) {
                entityPlayer2.addPotionEffect(new PotionEffect(potionEffect));
            }
        }
        entityPlayer2.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
        if (!entityPlayer2.capabilities.isCreativeMode) {
            if (itemStack.stackSize <= 0) {
                return new ItemStack(Items.glass_bottle);
            }
            entityPlayer2.inventory.addItemStackToInventory(new ItemStack(Items.glass_bottle));
        }
        return itemStack;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemStack) {
        return EnumAction.DRINK;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        if (ItemPotion.isSplash(itemStack.getMetadata())) {
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack.stackSize;
            }
            world.playSoundAtEntity(entityPlayer, "random.bow", 0.5f, 0.4f / (itemRand.nextFloat() * 0.4f + 0.8f));
            if (!world.isRemote) {
                world.spawnEntityInWorld(new EntityPotion(world, (EntityLivingBase)entityPlayer, itemStack));
            }
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
            return itemStack;
        }
        entityPlayer.setItemInUse(itemStack, this.getMaxItemUseDuration(itemStack));
        return itemStack;
    }

    public static boolean isSplash(int n) {
        return (n & 0x4000) != 0;
    }

    public int getColorFromDamage(int n) {
        return PotionHelper.getLiquidColor(n, false);
    }

    @Override
    public int getColorFromItemStack(ItemStack itemStack, int n) {
        if (n > 0) {
            return 0xFFFFFF;
        }
        return this.getColorFromDamage(itemStack.getMetadata());
    }

    public boolean isEffectInstant(int n) {
        List<PotionEffect> list = this.getEffects(n);
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (PotionEffect potionEffect : list) {
            if (!Potion.potionTypes[potionEffect.getPotionID()].isInstant()) continue;
            return true;
        }
        return false;
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack) {
        if (itemStack.getMetadata() == 0) {
            return StatCollector.translateToLocal("item.emptyPotion.name").trim();
        }
        String string = "";
        if (ItemPotion.isSplash(itemStack.getMetadata())) {
            string = StatCollector.translateToLocal("potion.prefix.grenade").trim() + " ";
        }
        if ((\u2603 = Items.potionitem.getEffects(itemStack)) != null && !\u2603.isEmpty()) {
            \u2603 = \u2603.get(0).getEffectName();
            \u2603 = \u2603 + ".postfix";
            return string + StatCollector.translateToLocal(\u2603).trim();
        }
        \u2603 = PotionHelper.getPotionPrefix(itemStack.getMetadata());
        return StatCollector.translateToLocal(\u2603).trim() + " " + super.getItemStackDisplayName(itemStack);
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list3, boolean bl) {
        Object object;
        if (itemStack.getMetadata() == 0) {
            return;
        }
        List<PotionEffect> list2 = Items.potionitem.getEffects(itemStack);
        HashMultimap \u26032 = HashMultimap.create();
        if (list2 != null && !list2.isEmpty()) {
            for (PotionEffect potionEffect : list2) {
                object = StatCollector.translateToLocal(potionEffect.getEffectName()).trim();
                Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
                Map<IAttribute, AttributeModifier> \u26033 = potion.getAttributeModifierMap();
                if (\u26033 != null && \u26033.size() > 0) {
                    for (Map.Entry<IAttribute, AttributeModifier> entry : \u26033.entrySet()) {
                        AttributeModifier attributeModifier = entry.getValue();
                        AttributeModifier attributeModifier2 = new AttributeModifier(attributeModifier.getName(), potion.getAttributeModifierAmount(potionEffect.getAmplifier(), attributeModifier), attributeModifier.getOperation());
                        \u26032.put((Object)entry.getKey().getAttributeUnlocalizedName(), (Object)attributeModifier2);
                    }
                }
                if (potionEffect.getAmplifier() > 0) {
                    object = (String)object + " " + StatCollector.translateToLocal("potion.potency." + potionEffect.getAmplifier()).trim();
                }
                if (potionEffect.getDuration() > 20) {
                    object = (String)object + " (" + Potion.getDurationString(potionEffect) + ")";
                }
                if (potion.isBadEffect()) {
                    list3.add((Object)((Object)EnumChatFormatting.RED) + (String)object);
                    continue;
                }
                list3.add((Object)((Object)EnumChatFormatting.GRAY) + (String)object);
            }
        } else {
            String iterator = StatCollector.translateToLocal("potion.empty").trim();
            list3.add((Object)((Object)EnumChatFormatting.GRAY) + iterator);
        }
        if (!\u26032.isEmpty()) {
            list3.add("");
            list3.add((Object)((Object)EnumChatFormatting.DARK_PURPLE) + StatCollector.translateToLocal("potion.effects.whenDrank"));
            for (Map.Entry entry : \u26032.entries()) {
                object = (AttributeModifier)entry.getValue();
                double d = ((AttributeModifier)object).getAmount();
                double \u26034 = ((AttributeModifier)object).getOperation() == 1 || ((AttributeModifier)object).getOperation() == 2 ? ((AttributeModifier)object).getAmount() * 100.0 : ((AttributeModifier)object).getAmount();
                if (d > 0.0) {
                    list3.add((Object)((Object)EnumChatFormatting.BLUE) + StatCollector.translateToLocalFormatted("attribute.modifier.plus." + ((AttributeModifier)object).getOperation(), ItemStack.DECIMALFORMAT.format(\u26034), StatCollector.translateToLocal("attribute.name." + (String)entry.getKey())));
                    continue;
                }
                if (!(d < 0.0)) continue;
                list3.add((Object)((Object)EnumChatFormatting.RED) + StatCollector.translateToLocalFormatted("attribute.modifier.take." + ((AttributeModifier)object).getOperation(), ItemStack.DECIMALFORMAT.format(\u26034 *= -1.0), StatCollector.translateToLocal("attribute.name." + (String)entry.getKey())));
            }
        }
    }

    @Override
    public boolean hasEffect(ItemStack itemStack) {
        List<PotionEffect> list = this.getEffects(itemStack);
        return list != null && !list.isEmpty();
    }

    @Override
    public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        super.getSubItems(item, creativeTabs, list);
        if (SUB_ITEMS_CACHE.isEmpty()) {
            for (int i = 0; i <= 15; ++i) {
                for (n = 0; n <= 1; ++n) {
                    \u2603 = i;
                    \u2603 = n == 0 ? (\u2603 |= 0x2000) : (\u2603 |= 0x4000);
                    for (\u2603 = 0; \u2603 <= 2; ++\u2603) {
                        \u2603 = \u2603;
                        if (\u2603 != 0) {
                            if (\u2603 == 1) {
                                \u2603 |= 0x20;
                            } else if (\u2603 == 2) {
                                \u2603 |= 0x40;
                            }
                        }
                        if ((\u2603 = PotionHelper.getPotionEffects(\u2603, false)) == null || \u2603.isEmpty()) continue;
                        SUB_ITEMS_CACHE.put(\u2603, \u2603);
                    }
                }
            }
        }
        for (int n : SUB_ITEMS_CACHE.values()) {
            list.add(new ItemStack(item, 1, n));
        }
    }
}

