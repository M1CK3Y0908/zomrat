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
import net.minecraft.command.WrongUsageException;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandBlockData
extends CommandBase {
    @Override
    public String getCommandName() {
        return "blockdata";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.blockdata.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 4) {
            throw new WrongUsageException("commands.blockdata.usage", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandBlockData.parseBlockPos(iCommandSender, stringArray, 0, false);
        World \u26032 = iCommandSender.getEntityWorld();
        if (!\u26032.isBlockLoaded(blockPos)) {
            throw new CommandException("commands.blockdata.outOfWorld", new Object[0]);
        }
        TileEntity \u26033 = \u26032.getTileEntity(blockPos);
        if (\u26033 == null) {
            throw new CommandException("commands.blockdata.notValid", new Object[0]);
        }
        NBTTagCompound \u26034 = new NBTTagCompound();
        \u26033.writeToNBT(\u26034);
        NBTTagCompound \u26035 = (NBTTagCompound)\u26034.copy();
        try {
            NBTTagCompound nBTTagCompound = JsonToNBT.getTagFromJson(CommandBlockData.getChatComponentFromNthArg(iCommandSender, stringArray, 3).getUnformattedText());
        }
        catch (NBTException nBTException) {
            throw new CommandException("commands.blockdata.tagError", nBTException.getMessage());
        }
        \u26034.merge(nBTTagCompound);
        \u26034.setInteger("x", blockPos.getX());
        \u26034.setInteger("y", blockPos.getY());
        \u26034.setInteger("z", blockPos.getZ());
        if (\u26034.equals(\u26035)) {
            throw new CommandException("commands.blockdata.failed", \u26034.toString());
        }
        \u26033.readFromNBT(\u26034);
        \u26033.markDirty();
        \u26032.markBlockForUpdate(blockPos);
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
        CommandBlockData.notifyOperators(iCommandSender, (ICommand)this, "commands.blockdata.success", \u26034.toString());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandBlockData.func_175771_a(stringArray, 0, blockPos);
        }
        return null;
    }
}

