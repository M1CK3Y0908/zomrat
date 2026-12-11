/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;

public class CommandEntityData
extends CommandBase {
    @Override
    public String getCommandName() {
        return "entitydata";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.entitydata.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.entitydata.usage", new Object[0]);
        }
        Entity entity = CommandEntityData.getEntity(iCommandSender, stringArray[0]);
        if (entity instanceof EntityPlayer) {
            throw new CommandException("commands.entitydata.noPlayers", entity.getDisplayName());
        }
        NBTTagCompound \u26032 = new NBTTagCompound();
        entity.writeToNBT(\u26032);
        NBTTagCompound \u26033 = (NBTTagCompound)\u26032.copy();
        try {
            NBTTagCompound nBTTagCompound = JsonToNBT.getTagFromJson(CommandEntityData.getChatComponentFromNthArg(iCommandSender, stringArray, 1).getUnformattedText());
        }
        catch (NBTException nBTException) {
            throw new CommandException("commands.entitydata.tagError", nBTException.getMessage());
        }
        nBTTagCompound.removeTag("UUIDMost");
        nBTTagCompound.removeTag("UUIDLeast");
        \u26032.merge(nBTTagCompound);
        if (\u26032.equals(\u26033)) {
            throw new CommandException("commands.entitydata.failed", \u26032.toString());
        }
        entity.readFromNBT(\u26032);
        CommandEntityData.notifyOperators(iCommandSender, (ICommand)this, "commands.entitydata.success", \u26032.toString());
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

