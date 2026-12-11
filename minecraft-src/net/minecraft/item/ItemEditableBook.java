/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

public class ItemEditableBook
extends Item {
    public ItemEditableBook() {
        this.setMaxStackSize(1);
    }

    public static boolean validBookTagContents(NBTTagCompound nBTTagCompound) {
        if (!ItemWritableBook.isNBTValid(nBTTagCompound)) {
            return false;
        }
        if (!nBTTagCompound.hasKey("title", 8)) {
            return false;
        }
        String string = nBTTagCompound.getString("title");
        if (string == null || string.length() > 32) {
            return false;
        }
        return nBTTagCompound.hasKey("author", 8);
    }

    public static int getGeneration(ItemStack itemStack) {
        return itemStack.getTagCompound().getInteger("generation");
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack) {
        if (itemStack.hasTagCompound() && !StringUtils.isNullOrEmpty(\u2603 = (\u2603 = itemStack.getTagCompound()).getString("title"))) {
            return \u2603;
        }
        return super.getItemStackDisplayName(itemStack);
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean bl) {
        if (itemStack.hasTagCompound()) {
            NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
            String \u26032 = nBTTagCompound.getString("author");
            if (!StringUtils.isNullOrEmpty(\u26032)) {
                list.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocalFormatted("book.byAuthor", \u26032));
            }
            list.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocal("book.generation." + nBTTagCompound.getInteger("generation")));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        if (!world.isRemote) {
            this.resolveContents(itemStack, entityPlayer);
        }
        entityPlayer.displayGUIBook(itemStack);
        entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
        return itemStack;
    }

    private void resolveContents(ItemStack itemStack, EntityPlayer entityPlayer) {
        if (itemStack == null || itemStack.getTagCompound() == null) {
            return;
        }
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
        if (nBTTagCompound.getBoolean("resolved")) {
            return;
        }
        nBTTagCompound.setBoolean("resolved", true);
        if (!ItemEditableBook.validBookTagContents(nBTTagCompound)) {
            return;
        }
        NBTTagList \u26032 = nBTTagCompound.getTagList("pages", 8);
        for (int i = 0; i < \u26032.tagCount(); ++i) {
            IChatComponent iChatComponent;
            String string = \u26032.getStringTagAt(i);
            try {
                iChatComponent = IChatComponent.Serializer.jsonToComponent(string);
                iChatComponent = ChatComponentProcessor.processComponent(entityPlayer, iChatComponent, entityPlayer);
            }
            catch (Exception exception) {
                iChatComponent = new ChatComponentText(string);
            }
            \u26032.set(i, new NBTTagString(IChatComponent.Serializer.componentToJson(iChatComponent)));
        }
        nBTTagCompound.setTag("pages", \u26032);
        if (entityPlayer instanceof EntityPlayerMP && entityPlayer.getCurrentEquippedItem() == itemStack) {
            Slot slot = entityPlayer.openContainer.getSlotFromInventory(entityPlayer.inventory, entityPlayer.inventory.currentItem);
            ((EntityPlayerMP)entityPlayer).playerNetServerHandler.sendPacket(new S2FPacketSetSlot(0, slot.slotNumber, itemStack));
        }
    }

    @Override
    public boolean hasEffect(ItemStack itemStack) {
        return true;
    }
}

