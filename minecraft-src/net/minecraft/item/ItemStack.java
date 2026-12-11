/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Multimap
 */
package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public final class ItemStack {
    public static final DecimalFormat DECIMALFORMAT = new DecimalFormat("#.###");
    public int stackSize;
    public int animationsToGo;
    private Item item;
    private NBTTagCompound stackTagCompound;
    private int itemDamage;
    private EntityItemFrame itemFrame;
    private Block canDestroyCacheBlock = null;
    private boolean canDestroyCacheResult = false;
    private Block canPlaceOnCacheBlock = null;
    private boolean canPlaceOnCacheResult = false;

    public ItemStack(Block block) {
        this(block, 1);
    }

    public ItemStack(Block block, int n) {
        this(block, n, 0);
    }

    public ItemStack(Block block, int n, int n2) {
        this(Item.getItemFromBlock(block), n, n2);
    }

    public ItemStack(Item item) {
        this(item, 1);
    }

    public ItemStack(Item item, int n) {
        this(item, n, 0);
    }

    public ItemStack(Item item, int n, int n2) {
        this.item = item;
        this.stackSize = n;
        this.itemDamage = n2;
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
    }

    public static ItemStack loadItemStackFromNBT(NBTTagCompound nBTTagCompound) {
        ItemStack itemStack = new ItemStack();
        itemStack.readFromNBT(nBTTagCompound);
        return itemStack.getItem() != null ? itemStack : null;
    }

    private ItemStack() {
    }

    public ItemStack splitStack(int n) {
        ItemStack itemStack = new ItemStack(this.item, n, this.itemDamage);
        if (this.stackTagCompound != null) {
            itemStack.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
        }
        this.stackSize -= n;
        return itemStack;
    }

    public Item getItem() {
        return this.item;
    }

    public boolean onItemUse(EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        boolean bl = this.getItem().onItemUse(this, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
        return bl;
    }

    public float getStrVsBlock(Block block) {
        return this.getItem().getStrVsBlock(this, block);
    }

    public ItemStack useItemRightClick(World world, EntityPlayer entityPlayer) {
        return this.getItem().onItemRightClick(this, world, entityPlayer);
    }

    public ItemStack onItemUseFinish(World world, EntityPlayer entityPlayer) {
        return this.getItem().onItemUseFinish(this, world, entityPlayer);
    }

    public NBTTagCompound writeToNBT(NBTTagCompound nBTTagCompound) {
        ResourceLocation resourceLocation = Item.itemRegistry.getNameForObject(this.item);
        nBTTagCompound.setString("id", resourceLocation == null ? "minecraft:air" : resourceLocation.toString());
        nBTTagCompound.setByte("Count", (byte)this.stackSize);
        nBTTagCompound.setShort("Damage", (short)this.itemDamage);
        if (this.stackTagCompound != null) {
            nBTTagCompound.setTag("tag", this.stackTagCompound);
        }
        return nBTTagCompound;
    }

    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        this.item = nBTTagCompound.hasKey("id", 8) ? Item.getByNameOrId(nBTTagCompound.getString("id")) : Item.getItemById(nBTTagCompound.getShort("id"));
        this.stackSize = nBTTagCompound.getByte("Count");
        this.itemDamage = nBTTagCompound.getShort("Damage");
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
        if (nBTTagCompound.hasKey("tag", 10)) {
            this.stackTagCompound = nBTTagCompound.getCompoundTag("tag");
            if (this.item != null) {
                this.item.updateItemStackNBT(this.stackTagCompound);
            }
        }
    }

    public int getMaxStackSize() {
        return this.getItem().getItemStackLimit();
    }

    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isItemStackDamageable() || !this.isItemDamaged());
    }

    public boolean isItemStackDamageable() {
        if (this.item == null) {
            return false;
        }
        if (this.item.getMaxDamage() <= 0) {
            return false;
        }
        return !this.hasTagCompound() || !this.getTagCompound().getBoolean("Unbreakable");
    }

    public boolean getHasSubtypes() {
        return this.item.getHasSubtypes();
    }

    public boolean isItemDamaged() {
        return this.isItemStackDamageable() && this.itemDamage > 0;
    }

    public int getItemDamage() {
        return this.itemDamage;
    }

    public int getMetadata() {
        return this.itemDamage;
    }

    public void setItemDamage(int n) {
        this.itemDamage = n;
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
    }

    public int getMaxDamage() {
        return this.item.getMaxDamage();
    }

    public boolean attemptDamageItem(int n2, Random random) {
        int n2;
        if (!this.isItemStackDamageable()) {
            return false;
        }
        if (n2 > 0) {
            int n3 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, this);
            \u2603 = 0;
            for (\u2603 = 0; n3 > 0 && \u2603 < n2; ++\u2603) {
                if (!EnchantmentDurability.negateDamage(this, n3, random)) continue;
                ++\u2603;
            }
            if ((n2 -= \u2603) <= 0) {
                return false;
            }
        }
        this.itemDamage += n2;
        return this.itemDamage > this.getMaxDamage();
    }

    public void damageItem(int n, EntityLivingBase entityLivingBase) {
        if (entityLivingBase instanceof EntityPlayer && ((EntityPlayer)entityLivingBase).capabilities.isCreativeMode) {
            return;
        }
        if (!this.isItemStackDamageable()) {
            return;
        }
        if (this.attemptDamageItem(n, entityLivingBase.getRNG())) {
            entityLivingBase.renderBrokenItemStack(this);
            --this.stackSize;
            if (entityLivingBase instanceof EntityPlayer) {
                EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
                entityPlayer.triggerAchievement(StatList.objectBreakStats[Item.getIdFromItem(this.item)]);
                if (this.stackSize == 0 && this.getItem() instanceof ItemBow) {
                    entityPlayer.destroyCurrentEquippedItem();
                }
            }
            if (this.stackSize < 0) {
                this.stackSize = 0;
            }
            this.itemDamage = 0;
        }
    }

    public void hitEntity(EntityLivingBase entityLivingBase, EntityPlayer entityPlayer) {
        boolean bl = this.item.hitEntity(this, entityLivingBase, entityPlayer);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
    }

    public void onBlockDestroyed(World world, Block block, BlockPos blockPos, EntityPlayer entityPlayer) {
        boolean bl = this.item.onBlockDestroyed(this, world, block, blockPos, entityPlayer);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
    }

    public boolean canHarvestBlock(Block block) {
        return this.item.canHarvestBlock(block);
    }

    public boolean interactWithEntity(EntityPlayer entityPlayer, EntityLivingBase entityLivingBase) {
        return this.item.itemInteractionForEntity(this, entityPlayer, entityLivingBase);
    }

    public ItemStack copy() {
        ItemStack itemStack = new ItemStack(this.item, this.stackSize, this.itemDamage);
        if (this.stackTagCompound != null) {
            itemStack.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
        }
        return itemStack;
    }

    public static boolean areItemStackTagsEqual(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == null && itemStack2 == null) {
            return true;
        }
        if (itemStack == null || itemStack2 == null) {
            return false;
        }
        if (itemStack.stackTagCompound == null && itemStack2.stackTagCompound != null) {
            return false;
        }
        return itemStack.stackTagCompound == null || itemStack.stackTagCompound.equals(itemStack2.stackTagCompound);
    }

    public static boolean areItemStacksEqual(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == null && itemStack2 == null) {
            return true;
        }
        if (itemStack == null || itemStack2 == null) {
            return false;
        }
        return itemStack.isItemStackEqual(itemStack2);
    }

    private boolean isItemStackEqual(ItemStack itemStack) {
        if (this.stackSize != itemStack.stackSize) {
            return false;
        }
        if (this.item != itemStack.item) {
            return false;
        }
        if (this.itemDamage != itemStack.itemDamage) {
            return false;
        }
        if (this.stackTagCompound == null && itemStack.stackTagCompound != null) {
            return false;
        }
        return this.stackTagCompound == null || this.stackTagCompound.equals(itemStack.stackTagCompound);
    }

    public static boolean areItemsEqual(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == null && itemStack2 == null) {
            return true;
        }
        if (itemStack != null && itemStack2 != null) {
            return itemStack.isItemEqual(itemStack2);
        }
        return false;
    }

    public boolean isItemEqual(ItemStack itemStack) {
        return itemStack != null && this.item == itemStack.item && this.itemDamage == itemStack.itemDamage;
    }

    public String getUnlocalizedName() {
        return this.item.getUnlocalizedName(this);
    }

    public static ItemStack copyItemStack(ItemStack itemStack) {
        return itemStack == null ? null : itemStack.copy();
    }

    public String toString() {
        return this.stackSize + "x" + this.item.getUnlocalizedName() + "@" + this.itemDamage;
    }

    public void updateAnimation(World world, Entity entity, int n, boolean bl) {
        if (this.animationsToGo > 0) {
            --this.animationsToGo;
        }
        this.item.onUpdate(this, world, entity, n, bl);
    }

    public void onCrafting(World world, EntityPlayer entityPlayer, int n) {
        entityPlayer.addStat(StatList.objectCraftStats[Item.getIdFromItem(this.item)], n);
        this.item.onCreated(this, world, entityPlayer);
    }

    public boolean getIsItemStackEqual(ItemStack itemStack) {
        return this.isItemStackEqual(itemStack);
    }

    public int getMaxItemUseDuration() {
        return this.getItem().getMaxItemUseDuration(this);
    }

    public EnumAction getItemUseAction() {
        return this.getItem().getItemUseAction(this);
    }

    public void onPlayerStoppedUsing(World world, EntityPlayer entityPlayer, int n) {
        this.getItem().onPlayerStoppedUsing(this, world, entityPlayer, n);
    }

    public boolean hasTagCompound() {
        return this.stackTagCompound != null;
    }

    public NBTTagCompound getTagCompound() {
        return this.stackTagCompound;
    }

    public NBTTagCompound getSubCompound(String string2, boolean bl) {
        String string2;
        if (this.stackTagCompound == null || !this.stackTagCompound.hasKey(string2, 10)) {
            if (bl) {
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                this.setTagInfo(string2, nBTTagCompound);
                return nBTTagCompound;
            }
            return null;
        }
        return this.stackTagCompound.getCompoundTag(string2);
    }

    public NBTTagList getEnchantmentTagList() {
        if (this.stackTagCompound == null) {
            return null;
        }
        return this.stackTagCompound.getTagList("ench", 10);
    }

    public void setTagCompound(NBTTagCompound nBTTagCompound) {
        this.stackTagCompound = nBTTagCompound;
    }

    public String getDisplayName() {
        String string = this.getItem().getItemStackDisplayName(this);
        if (this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10) && (\u2603 = this.stackTagCompound.getCompoundTag("display")).hasKey("Name", 8)) {
            string = \u2603.getString("Name");
        }
        return string;
    }

    public ItemStack setStackDisplayName(String string) {
        if (this.stackTagCompound == null) {
            this.stackTagCompound = new NBTTagCompound();
        }
        if (!this.stackTagCompound.hasKey("display", 10)) {
            this.stackTagCompound.setTag("display", new NBTTagCompound());
        }
        this.stackTagCompound.getCompoundTag("display").setString("Name", string);
        return this;
    }

    public void clearCustomName() {
        if (this.stackTagCompound == null) {
            return;
        }
        if (!this.stackTagCompound.hasKey("display", 10)) {
            return;
        }
        NBTTagCompound nBTTagCompound = this.stackTagCompound.getCompoundTag("display");
        nBTTagCompound.removeTag("Name");
        if (nBTTagCompound.hasNoTags()) {
            this.stackTagCompound.removeTag("display");
            if (this.stackTagCompound.hasNoTags()) {
                this.setTagCompound(null);
            }
        }
    }

    public boolean hasDisplayName() {
        if (this.stackTagCompound == null) {
            return false;
        }
        if (!this.stackTagCompound.hasKey("display", 10)) {
            return false;
        }
        return this.stackTagCompound.getCompoundTag("display").hasKey("Name", 8);
    }

    public List<String> getTooltip(EntityPlayer entityPlayer, boolean bl2) {
        boolean bl2;
        Multimap<String, AttributeModifier> multimap;
        ArrayList arrayList = Lists.newArrayList();
        String \u26032 = this.getDisplayName();
        if (this.hasDisplayName()) {
            \u26032 = (Object)((Object)EnumChatFormatting.ITALIC) + \u26032;
        }
        \u26032 = \u26032 + (Object)((Object)EnumChatFormatting.RESET);
        if (bl2) {
            String string = "";
            if (\u26032.length() > 0) {
                \u26032 = \u26032 + " (";
                string = ")";
            }
            int \u26033 = Item.getIdFromItem(this.item);
            \u26032 = this.getHasSubtypes() ? \u26032 + String.format("#%04d/%d%s", \u26033, this.itemDamage, string) : \u26032 + String.format("#%04d%s", \u26033, string);
        } else if (!this.hasDisplayName() && this.item == Items.filled_map) {
            \u26032 = \u26032 + " #" + this.itemDamage;
        }
        arrayList.add(\u26032);
        int n = 0;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("HideFlags", 99)) {
            n = this.stackTagCompound.getInteger("HideFlags");
        }
        if ((n & 0x20) == 0) {
            this.item.addInformation(this, entityPlayer, arrayList, bl2);
        }
        if (this.hasTagCompound()) {
            if ((n & 1) == 0 && (\u2603 = this.getEnchantmentTagList()) != null) {
                for (\u2603 = 0; \u2603 < \u2603.tagCount(); ++\u2603) {
                    i = \u2603.getCompoundTagAt(\u2603).getShort("id");
                    short s = \u2603.getCompoundTagAt(\u2603).getShort("lvl");
                    if (Enchantment.getEnchantmentById(i) == null) continue;
                    arrayList.add(Enchantment.getEnchantmentById(i).getTranslatedName(s));
                }
            }
            if (this.stackTagCompound.hasKey("display", 10)) {
                NBTTagCompound nBTTagCompound = this.stackTagCompound.getCompoundTag("display");
                if (nBTTagCompound.hasKey("color", 3)) {
                    if (bl2) {
                        arrayList.add("Color: #" + Integer.toHexString(nBTTagCompound.getInteger("color")).toUpperCase());
                    } else {
                        arrayList.add((Object)((Object)EnumChatFormatting.ITALIC) + StatCollector.translateToLocal("item.dyed"));
                    }
                }
                if (nBTTagCompound.getTagId("Lore") == 9 && (\u2603 = nBTTagCompound.getTagList("Lore", 8)).tagCount() > 0) {
                    for (int i = 0; i < \u2603.tagCount(); ++i) {
                        arrayList.add((Object)((Object)EnumChatFormatting.DARK_PURPLE) + "" + (Object)((Object)EnumChatFormatting.ITALIC) + \u2603.getStringTagAt(i));
                    }
                }
            }
        }
        if (!(multimap = this.getAttributeModifiers()).isEmpty() && (n & 2) == 0) {
            arrayList.add("");
            for (Map.Entry entry : multimap.entries()) {
                AttributeModifier attributeModifier = (AttributeModifier)entry.getValue();
                double \u26034 = attributeModifier.getAmount();
                if (attributeModifier.getID() == Item.itemModifierUUID) {
                    \u26034 += (double)EnchantmentHelper.getModifierForCreature(this, EnumCreatureAttribute.UNDEFINED);
                }
                double \u26035 = attributeModifier.getOperation() == 1 || attributeModifier.getOperation() == 2 ? \u26034 * 100.0 : \u26034;
                if (\u26034 > 0.0) {
                    arrayList.add((Object)((Object)EnumChatFormatting.BLUE) + StatCollector.translateToLocalFormatted("attribute.modifier.plus." + attributeModifier.getOperation(), DECIMALFORMAT.format(\u26035), StatCollector.translateToLocal("attribute.name." + (String)entry.getKey())));
                    continue;
                }
                if (!(\u26034 < 0.0)) continue;
                arrayList.add((Object)((Object)EnumChatFormatting.RED) + StatCollector.translateToLocalFormatted("attribute.modifier.take." + attributeModifier.getOperation(), DECIMALFORMAT.format(\u26035 *= -1.0), StatCollector.translateToLocal("attribute.name." + (String)entry.getKey())));
            }
        }
        if (this.hasTagCompound() && this.getTagCompound().getBoolean("Unbreakable") && (n & 4) == 0) {
            arrayList.add((Object)((Object)EnumChatFormatting.BLUE) + StatCollector.translateToLocal("item.unbreakable"));
        }
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanDestroy", 9) && (n & 8) == 0 && (\u2603 = this.stackTagCompound.getTagList("CanDestroy", 8)).tagCount() > 0) {
            arrayList.add("");
            arrayList.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocal("item.canBreak"));
            for (int i = 0; i < \u2603.tagCount(); ++i) {
                Block block = Block.getBlockFromName(\u2603.getStringTagAt(i));
                if (block != null) {
                    arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + block.getLocalizedName());
                    continue;
                }
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "missingno");
            }
        }
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanPlaceOn", 9) && (n & 0x10) == 0 && (\u2603 = this.stackTagCompound.getTagList("CanPlaceOn", 8)).tagCount() > 0) {
            arrayList.add("");
            arrayList.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocal("item.canPlace"));
            for (\u2603 = 0; \u2603 < \u2603.tagCount(); ++\u2603) {
                Block block = Block.getBlockFromName(\u2603.getStringTagAt(\u2603));
                if (block != null) {
                    arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + block.getLocalizedName());
                    continue;
                }
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "missingno");
            }
        }
        if (bl2) {
            if (this.isItemDamaged()) {
                arrayList.add("Durability: " + (this.getMaxDamage() - this.getItemDamage()) + " / " + this.getMaxDamage());
            }
            arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + Item.itemRegistry.getNameForObject(this.item).toString());
            if (this.hasTagCompound()) {
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "NBT: " + this.getTagCompound().getKeySet().size() + " tag(s)");
            }
        }
        return arrayList;
    }

    public boolean hasEffect() {
        return this.getItem().hasEffect(this);
    }

    public EnumRarity getRarity() {
        return this.getItem().getRarity(this);
    }

    public boolean isItemEnchantable() {
        if (!this.getItem().isItemTool(this)) {
            return false;
        }
        return !this.isItemEnchanted();
    }

    public void addEnchantment(Enchantment enchantment, int n) {
        if (this.stackTagCompound == null) {
            this.setTagCompound(new NBTTagCompound());
        }
        if (!this.stackTagCompound.hasKey("ench", 9)) {
            this.stackTagCompound.setTag("ench", new NBTTagList());
        }
        NBTTagList nBTTagList = this.stackTagCompound.getTagList("ench", 10);
        NBTTagCompound \u26032 = new NBTTagCompound();
        \u26032.setShort("id", (short)enchantment.effectId);
        \u26032.setShort("lvl", (byte)n);
        nBTTagList.appendTag(\u26032);
    }

    public boolean isItemEnchanted() {
        return this.stackTagCompound != null && this.stackTagCompound.hasKey("ench", 9);
    }

    public void setTagInfo(String string, NBTBase nBTBase) {
        if (this.stackTagCompound == null) {
            this.setTagCompound(new NBTTagCompound());
        }
        this.stackTagCompound.setTag(string, nBTBase);
    }

    public boolean canEditBlocks() {
        return this.getItem().canItemEditBlocks();
    }

    public boolean isOnItemFrame() {
        return this.itemFrame != null;
    }

    public void setItemFrame(EntityItemFrame entityItemFrame) {
        this.itemFrame = entityItemFrame;
    }

    public EntityItemFrame getItemFrame() {
        return this.itemFrame;
    }

    public int getRepairCost() {
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("RepairCost", 3)) {
            return this.stackTagCompound.getInteger("RepairCost");
        }
        return 0;
    }

    public void setRepairCost(int n) {
        if (!this.hasTagCompound()) {
            this.stackTagCompound = new NBTTagCompound();
        }
        this.stackTagCompound.setInteger("RepairCost", n);
    }

    public Multimap<String, AttributeModifier> getAttributeModifiers() {
        HashMultimap hashMultimap;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("AttributeModifiers", 9)) {
            hashMultimap = HashMultimap.create();
            NBTTagList \u26032 = this.stackTagCompound.getTagList("AttributeModifiers", 10);
            for (int i = 0; i < \u26032.tagCount(); ++i) {
                NBTTagCompound nBTTagCompound = \u26032.getCompoundTagAt(i);
                AttributeModifier \u26033 = SharedMonsterAttributes.readAttributeModifierFromNBT(nBTTagCompound);
                if (\u26033 == null || \u26033.getID().getLeastSignificantBits() == 0L || \u26033.getID().getMostSignificantBits() == 0L) continue;
                hashMultimap.put((Object)nBTTagCompound.getString("AttributeName"), (Object)\u26033);
            }
        } else {
            hashMultimap = this.getItem().getItemAttributeModifiers();
        }
        return hashMultimap;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public IChatComponent getChatComponent() {
        ChatComponentText chatComponentText = new ChatComponentText(this.getDisplayName());
        if (this.hasDisplayName()) {
            chatComponentText.getChatStyle().setItalic(true);
        }
        IChatComponent \u26032 = new ChatComponentText("[").appendSibling(chatComponentText).appendText("]");
        if (this.item != null) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            this.writeToNBT(nBTTagCompound);
            \u26032.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new ChatComponentText(nBTTagCompound.toString())));
            \u26032.getChatStyle().setColor(this.getRarity().rarityColor);
        }
        return \u26032;
    }

    public boolean canDestroy(Block block) {
        if (block == this.canDestroyCacheBlock) {
            return this.canDestroyCacheResult;
        }
        this.canDestroyCacheBlock = block;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanDestroy", 9)) {
            NBTTagList nBTTagList = this.stackTagCompound.getTagList("CanDestroy", 8);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                Block block2 = Block.getBlockFromName(nBTTagList.getStringTagAt(i));
                if (block2 != block) continue;
                this.canDestroyCacheResult = true;
                return true;
            }
        }
        this.canDestroyCacheResult = false;
        return false;
    }

    public boolean canPlaceOn(Block block) {
        if (block == this.canPlaceOnCacheBlock) {
            return this.canPlaceOnCacheResult;
        }
        this.canPlaceOnCacheBlock = block;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanPlaceOn", 9)) {
            NBTTagList nBTTagList = this.stackTagCompound.getTagList("CanPlaceOn", 8);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                Block block2 = Block.getBlockFromName(nBTTagList.getStringTagAt(i));
                if (block2 != block) continue;
                this.canPlaceOnCacheResult = true;
                return true;
            }
        }
        this.canPlaceOnCacheResult = false;
        return false;
    }
}

