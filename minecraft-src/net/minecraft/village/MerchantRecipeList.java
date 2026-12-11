/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.village;

import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.PacketBuffer;
import net.minecraft.village.MerchantRecipe;

public class MerchantRecipeList
extends ArrayList<MerchantRecipe> {
    public MerchantRecipeList() {
    }

    public MerchantRecipeList(NBTTagCompound nBTTagCompound) {
        this.readRecipiesFromTags(nBTTagCompound);
    }

    public MerchantRecipe canRecipeBeUsed(ItemStack itemStack, ItemStack itemStack2, int n) {
        if (n > 0 && n < this.size()) {
            MerchantRecipe merchantRecipe = (MerchantRecipe)this.get(n);
            if (this.func_181078_a(itemStack, merchantRecipe.getItemToBuy()) && (itemStack2 == null && !merchantRecipe.hasSecondItemToBuy() || merchantRecipe.hasSecondItemToBuy() && this.func_181078_a(itemStack2, merchantRecipe.getSecondItemToBuy())) && itemStack.stackSize >= merchantRecipe.getItemToBuy().stackSize && (!merchantRecipe.hasSecondItemToBuy() || itemStack2.stackSize >= merchantRecipe.getSecondItemToBuy().stackSize)) {
                return merchantRecipe;
            }
            return null;
        }
        for (int i = 0; i < this.size(); ++i) {
            MerchantRecipe merchantRecipe = (MerchantRecipe)this.get(i);
            if (!this.func_181078_a(itemStack, merchantRecipe.getItemToBuy()) || itemStack.stackSize < merchantRecipe.getItemToBuy().stackSize || (merchantRecipe.hasSecondItemToBuy() || itemStack2 != null) && (!merchantRecipe.hasSecondItemToBuy() || !this.func_181078_a(itemStack2, merchantRecipe.getSecondItemToBuy()) || itemStack2.stackSize < merchantRecipe.getSecondItemToBuy().stackSize)) continue;
            return merchantRecipe;
        }
        return null;
    }

    private boolean func_181078_a(ItemStack itemStack, ItemStack itemStack2) {
        return ItemStack.areItemsEqual(itemStack, itemStack2) && (!itemStack2.hasTagCompound() || itemStack.hasTagCompound() && NBTUtil.func_181123_a(itemStack2.getTagCompound(), itemStack.getTagCompound(), false));
    }

    public void writeToBuf(PacketBuffer packetBuffer) {
        packetBuffer.writeByte((byte)(this.size() & 0xFF));
        for (int i = 0; i < this.size(); ++i) {
            MerchantRecipe merchantRecipe = (MerchantRecipe)this.get(i);
            packetBuffer.writeItemStackToBuffer(merchantRecipe.getItemToBuy());
            packetBuffer.writeItemStackToBuffer(merchantRecipe.getItemToSell());
            ItemStack \u26032 = merchantRecipe.getSecondItemToBuy();
            packetBuffer.writeBoolean(\u26032 != null);
            if (\u26032 != null) {
                packetBuffer.writeItemStackToBuffer(\u26032);
            }
            packetBuffer.writeBoolean(merchantRecipe.isRecipeDisabled());
            packetBuffer.writeInt(merchantRecipe.getToolUses());
            packetBuffer.writeInt(merchantRecipe.getMaxTradeUses());
        }
    }

    public static MerchantRecipeList readFromBuf(PacketBuffer packetBuffer) throws IOException {
        MerchantRecipeList merchantRecipeList = new MerchantRecipeList();
        int \u26032 = packetBuffer.readByte() & 0xFF;
        for (int i = 0; i < \u26032; ++i) {
            ItemStack itemStack = packetBuffer.readItemStackFromBuffer();
            \u2603 = packetBuffer.readItemStackFromBuffer();
            \u2603 = null;
            if (packetBuffer.readBoolean()) {
                \u2603 = packetBuffer.readItemStackFromBuffer();
            }
            boolean \u26033 = packetBuffer.readBoolean();
            int \u26034 = packetBuffer.readInt();
            int \u26035 = packetBuffer.readInt();
            MerchantRecipe \u26036 = new MerchantRecipe(itemStack, \u2603, \u2603, \u26034, \u26035);
            if (\u26033) {
                \u26036.compensateToolUses();
            }
            merchantRecipeList.add(\u26036);
        }
        return merchantRecipeList;
    }

    public void readRecipiesFromTags(NBTTagCompound nBTTagCompound) {
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Recipes", 10);
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            this.add(new MerchantRecipe(nBTTagCompound2));
        }
    }

    public NBTTagCompound getRecipiesAsTags() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        NBTTagList \u26032 = new NBTTagList();
        for (int i = 0; i < this.size(); ++i) {
            MerchantRecipe merchantRecipe = (MerchantRecipe)this.get(i);
            \u26032.appendTag(merchantRecipe.writeToTags());
        }
        nBTTagCompound.setTag("Recipes", \u26032);
        return nBTTagCompound;
    }
}

