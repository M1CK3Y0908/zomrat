/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandTestFor
extends CommandBase {
    @Override
    public String getCommandName() {
        return "testfor";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.testfor.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        if (stringArray.length < 1) {
            throw new WrongUsageException("commands.testfor.usage", new Object[0]);
        }
        Entity entity = CommandTestFor.getEntity(iCommandSender2, stringArray[0]);
        NBTTagCompound \u26032 = null;
        if (stringArray.length >= 2) {
            try {
                \u26032 = JsonToNBT.getTagFromJson(CommandTestFor.buildString(stringArray, 1));
            }
            catch (NBTException nBTException) {
                throw new CommandException("commands.testfor.tagError", nBTException.getMessage());
            }
        }
        if (\u26032 != null) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            entity.writeToNBT(nBTTagCompound);
            if (!NBTUtil.func_181123_a(\u26032, nBTTagCompound, true)) {
                throw new CommandException("commands.testfor.failure", entity.getName());
            }
        }
        CommandTestFor.notifyOperators(iCommandSender2, (ICommand)this, "commands.testfor.success", entity.getName());
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandTestFor.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }
}

