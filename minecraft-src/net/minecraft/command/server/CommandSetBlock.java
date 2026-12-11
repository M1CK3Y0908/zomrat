/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;

public class CommandSetBlock
extends CommandBase {
    @Override
    public String getCommandName() {
        return "setblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.setblock.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 4) {
            throw new WrongUsageException("commands.setblock.usage", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandSetBlock.parseBlockPos(iCommandSender, stringArray, 0, false);
        Block \u26032 = CommandBase.getBlockByText(iCommandSender, stringArray[3]);
        int \u26033 = 0;
        if (stringArray.length >= 5) {
            \u26033 = CommandSetBlock.parseInt(stringArray[4], 0, 15);
        }
        if (!(\u2603 = iCommandSender.getEntityWorld()).isBlockLoaded(blockPos)) {
            throw new CommandException("commands.setblock.outOfWorld", new Object[0]);
        }
        NBTTagCompound \u26034 = new NBTTagCompound();
        boolean \u26035 = false;
        if (stringArray.length >= 7 && \u26032.hasTileEntity()) {
            Object object = CommandSetBlock.getChatComponentFromNthArg(iCommandSender, stringArray, 6).getUnformattedText();
            try {
                \u26034 = JsonToNBT.getTagFromJson((String)object);
                \u26035 = true;
            }
            catch (NBTException \u26036) {
                throw new CommandException("commands.setblock.tagError", \u26036.getMessage());
            }
        }
        if (stringArray.length >= 6) {
            if (stringArray[5].equals("destroy")) {
                \u2603.destroyBlock(blockPos, true);
                if (\u26032 == Blocks.air) {
                    CommandSetBlock.notifyOperators(iCommandSender, (ICommand)this, "commands.setblock.success", new Object[0]);
                    return;
                }
            } else if (stringArray[5].equals("keep") && !\u2603.isAirBlock(blockPos)) {
                throw new CommandException("commands.setblock.noChange", new Object[0]);
            }
        }
        if ((object = \u2603.getTileEntity(blockPos)) != null) {
            if (object instanceof IInventory) {
                ((IInventory)object).clear();
            }
            \u2603.setBlockState(blockPos, Blocks.air.getDefaultState(), \u26032 == Blocks.air ? 2 : 4);
        }
        if (!\u2603.setBlockState(blockPos, \u2603 = \u26032.getStateFromMeta(\u26033), 2)) {
            throw new CommandException("commands.setblock.noChange", new Object[0]);
        }
        if (\u26035 && (\u2603 = \u2603.getTileEntity(blockPos)) != null) {
            \u26034.setInteger("x", blockPos.getX());
            \u26034.setInteger("y", blockPos.getY());
            \u26034.setInteger("z", blockPos.getZ());
            \u2603.readFromNBT(\u26034);
        }
        \u2603.notifyNeighborsRespectDebug(blockPos, \u2603.getBlock());
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
        CommandSetBlock.notifyOperators(iCommandSender, (ICommand)this, "commands.setblock.success", new Object[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandSetBlock.func_175771_a(stringArray, 0, blockPos);
        }
        if (stringArray.length == 4) {
            return CommandSetBlock.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        if (stringArray.length == 6) {
            return CommandSetBlock.getListOfStringsMatchingLastWord(stringArray, "replace", "destroy", "keep");
        }
        return null;
    }
}

