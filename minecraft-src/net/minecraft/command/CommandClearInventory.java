/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandClearInventory
extends CommandBase {
    @Override
    public String getCommandName() {
        return "clear";
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.clear.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        String[] stringArray2;
        EntityPlayerMP entityPlayerMP = stringArray2.length == 0 ? CommandClearInventory.getCommandSenderAsPlayer(iCommandSender) : CommandClearInventory.getPlayer(iCommandSender, stringArray2[0]);
        Item \u26032 = stringArray2.length >= 2 ? CommandClearInventory.getItemByText(iCommandSender, stringArray2[1]) : null;
        int \u26033 = stringArray2.length >= 3 ? CommandClearInventory.parseInt(stringArray2[2], -1) : -1;
        int \u26034 = stringArray2.length >= 4 ? CommandClearInventory.parseInt(stringArray2[3], -1) : -1;
        NBTTagCompound \u26035 = null;
        if (stringArray2.length >= 5) {
            try {
                \u26035 = JsonToNBT.getTagFromJson(CommandClearInventory.buildString(stringArray2, 4));
            }
            catch (NBTException nBTException) {
                throw new CommandException("commands.clear.tagError", nBTException.getMessage());
            }
        }
        if (stringArray2.length >= 2 && \u26032 == null) {
            throw new CommandException("commands.clear.failure", entityPlayerMP.getName());
        }
        int \u26036 = entityPlayerMP.inventory.clearMatchingItems(\u26032, \u26033, \u26034, \u26035);
        entityPlayerMP.inventoryContainer.detectAndSendChanges();
        if (!entityPlayerMP.capabilities.isCreativeMode) {
            entityPlayerMP.updateHeldItem();
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, \u26036);
        if (\u26036 == 0) {
            throw new CommandException("commands.clear.failure", entityPlayerMP.getName());
        }
        if (\u26034 == 0) {
            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.clear.testing", entityPlayerMP.getName(), \u26036));
        } else {
            CommandClearInventory.notifyOperators(iCommandSender, (ICommand)this, "commands.clear.success", entityPlayerMP.getName(), \u26036);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandClearInventory.getListOfStringsMatchingLastWord(stringArray, this.func_147209_d());
        }
        if (stringArray.length == 2) {
            return CommandClearInventory.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys());
        }
        return null;
    }

    protected String[] func_147209_d() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

