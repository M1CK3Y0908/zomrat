/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;

public class CommandTestForBlock
extends CommandBase {
    @Override
    public String getCommandName() {
        return "testforblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.testforblock.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 4) {
            throw new WrongUsageException("commands.testforblock.usage", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandTestForBlock.parseBlockPos(iCommandSender, stringArray, 0, false);
        Block \u26032 = Block.getBlockFromName(stringArray[3]);
        if (\u26032 == null) {
            throw new NumberInvalidException("commands.setblock.notFound", stringArray[3]);
        }
        int \u26033 = -1;
        if (stringArray.length >= 5) {
            \u26033 = CommandTestForBlock.parseInt(stringArray[4], -1, 15);
        }
        if (!(\u2603 = iCommandSender.getEntityWorld()).isBlockLoaded(blockPos)) {
            throw new CommandException("commands.testforblock.outOfWorld", new Object[0]);
        }
        NBTTagCompound \u26034 = new NBTTagCompound();
        boolean \u26035 = false;
        if (stringArray.length >= 6 && \u26032.hasTileEntity()) {
            Object object = CommandTestForBlock.getChatComponentFromNthArg(iCommandSender, stringArray, 5).getUnformattedText();
            try {
                \u26034 = JsonToNBT.getTagFromJson((String)object);
                \u26035 = true;
            }
            catch (NBTException \u26036) {
                throw new CommandException("commands.setblock.tagError", \u26036.getMessage());
            }
        }
        if ((\u2603 = (object = \u2603.getBlockState(blockPos)).getBlock()) != \u26032) {
            throw new CommandException("commands.testforblock.failed.tile", blockPos.getX(), blockPos.getY(), blockPos.getZ(), \u2603.getLocalizedName(), \u26032.getLocalizedName());
        }
        if (\u26033 > -1 && (\u2603 = object.getBlock().getMetaFromState((IBlockState)object)) != \u26033) {
            throw new CommandException("commands.testforblock.failed.data", blockPos.getX(), blockPos.getY(), blockPos.getZ(), \u2603, \u26033);
        }
        if (\u26035) {
            TileEntity \u26037 = \u2603.getTileEntity(blockPos);
            if (\u26037 == null) {
                throw new CommandException("commands.testforblock.failed.tileEntity", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }
            NBTTagCompound \u26038 = new NBTTagCompound();
            \u26037.writeToNBT(\u26038);
            if (!NBTUtil.func_181123_a(\u26034, \u26038, true)) {
                throw new CommandException("commands.testforblock.failed.nbt", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
        CommandTestForBlock.notifyOperators(iCommandSender, (ICommand)this, "commands.testforblock.success", blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandTestForBlock.func_175771_a(stringArray, 0, blockPos);
        }
        if (stringArray.length == 4) {
            return CommandTestForBlock.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        return null;
    }
}

