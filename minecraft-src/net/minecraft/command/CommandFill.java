/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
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
import net.minecraft.world.World;

public class CommandFill
extends CommandBase {
    @Override
    public String getCommandName() {
        return "fill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.fill.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        Object object;
        if (stringArray2.length < 7) {
            throw new WrongUsageException("commands.fill.usage", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandFill.parseBlockPos(iCommandSender, stringArray2, 0, false);
        \u2603 = CommandFill.parseBlockPos(iCommandSender, stringArray2, 3, false);
        Block \u26032 = CommandBase.getBlockByText(iCommandSender, stringArray2[6]);
        int \u26033 = 0;
        if (stringArray2.length >= 8) {
            \u26033 = CommandFill.parseInt(stringArray2[7], 0, 15);
        }
        \u2603 = new BlockPos(Math.min(blockPos.getX(), \u2603.getX()), Math.min(blockPos.getY(), \u2603.getY()), Math.min(blockPos.getZ(), \u2603.getZ()));
        \u2603 = new BlockPos(Math.max(blockPos.getX(), \u2603.getX()), Math.max(blockPos.getY(), \u2603.getY()), Math.max(blockPos.getZ(), \u2603.getZ()));
        int \u26034 = (\u2603.getX() - \u2603.getX() + 1) * (\u2603.getY() - \u2603.getY() + 1) * (\u2603.getZ() - \u2603.getZ() + 1);
        if (\u26034 > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", \u26034, 32768);
        }
        if (\u2603.getY() < 0 || \u2603.getY() >= 256) {
            throw new CommandException("commands.fill.outOfWorld", new Object[0]);
        }
        World \u26035 = iCommandSender.getEntityWorld();
        for (int i = \u2603.getZ(); i < \u2603.getZ() + 16; i += 16) {
            for (\u26036 = \u2603.getX(); \u26036 < \u2603.getX() + 16; \u26036 += 16) {
                if (\u26035.isBlockLoaded(new BlockPos(\u26036, \u2603.getY() - \u2603.getY(), i))) continue;
                throw new CommandException("commands.fill.outOfWorld", new Object[0]);
            }
        }
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        int \u26036 = 0;
        if (stringArray2.length >= 10 && \u26032.hasTileEntity()) {
            object = CommandFill.getChatComponentFromNthArg(iCommandSender, stringArray2, 9).getUnformattedText();
            try {
                nBTTagCompound = JsonToNBT.getTagFromJson((String)object);
                \u26036 = 1;
            }
            catch (NBTException nBTException) {
                throw new CommandException("commands.fill.tagError", nBTException.getMessage());
            }
        }
        object = Lists.newArrayList();
        \u26034 = 0;
        for (int i = \u2603.getZ(); i <= \u2603.getZ(); ++i) {
            for (\u2603 = \u2603.getY(); \u2603 <= \u2603.getY(); ++\u2603) {
                for (\u2603 = \u2603.getX(); \u2603 <= \u2603.getX(); ++\u2603) {
                    IBlockState \u26037;
                    BlockPos blockPos2 = new BlockPos(\u2603, \u2603, i);
                    if (stringArray2.length >= 9) {
                        if (stringArray2[8].equals("outline") || stringArray2[8].equals("hollow")) {
                            if (\u2603 != \u2603.getX() && \u2603 != \u2603.getX() && \u2603 != \u2603.getY() && \u2603 != \u2603.getY() && i != \u2603.getZ() && i != \u2603.getZ()) {
                                if (!stringArray2[8].equals("hollow")) continue;
                                \u26035.setBlockState(blockPos2, Blocks.air.getDefaultState(), 2);
                                object.add(blockPos2);
                                continue;
                            }
                        } else if (stringArray2[8].equals("destroy")) {
                            \u26035.destroyBlock(blockPos2, true);
                        } else if (stringArray2[8].equals("keep")) {
                            if (!\u26035.isAirBlock(blockPos2)) {
                                continue;
                            }
                        } else if (stringArray2[8].equals("replace") && !\u26032.hasTileEntity()) {
                            String[] stringArray2;
                            if (stringArray2.length > 9) {
                                Object object2 = CommandBase.getBlockByText(iCommandSender, stringArray2[9]);
                                if (\u26035.getBlockState(blockPos2).getBlock() != object2) continue;
                            }
                            if (stringArray2.length > 10) {
                                int n = CommandBase.parseInt(stringArray2[10]);
                                \u26037 = \u26035.getBlockState(blockPos2);
                                if (\u26037.getBlock().getMetaFromState(\u26037) != n) continue;
                            }
                        }
                    }
                    if ((object2 = \u26035.getTileEntity(blockPos2)) != null) {
                        if (object2 instanceof IInventory) {
                            ((IInventory)object2).clear();
                        }
                        \u26035.setBlockState(blockPos2, Blocks.barrier.getDefaultState(), \u26032 == Blocks.barrier ? 2 : 4);
                    }
                    if (!\u26035.setBlockState(blockPos2, \u26037 = \u26032.getStateFromMeta(\u26033), 2)) continue;
                    object.add(blockPos2);
                    ++\u26034;
                    if (\u26036 == 0 || (\u2603 = \u26035.getTileEntity(blockPos2)) == null) continue;
                    nBTTagCompound.setInteger("x", blockPos2.getX());
                    nBTTagCompound.setInteger("y", blockPos2.getY());
                    nBTTagCompound.setInteger("z", blockPos2.getZ());
                    \u2603.readFromNBT(nBTTagCompound);
                }
            }
        }
        Iterator iterator = object.iterator();
        while (iterator.hasNext()) {
            BlockPos blockPos3 = (BlockPos)iterator.next();
            Block \u26038 = \u26035.getBlockState(blockPos3).getBlock();
            \u26035.notifyNeighborsRespectDebug(blockPos3, \u26038);
        }
        if (\u26034 <= 0) {
            throw new CommandException("commands.fill.failed", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, \u26034);
        CommandFill.notifyOperators(iCommandSender, (ICommand)this, "commands.fill.success", \u26034);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandFill.func_175771_a(stringArray, 0, blockPos);
        }
        if (stringArray.length > 3 && stringArray.length <= 6) {
            return CommandFill.func_175771_a(stringArray, 3, blockPos);
        }
        if (stringArray.length == 7) {
            return CommandFill.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        if (stringArray.length == 9) {
            return CommandFill.getListOfStringsMatchingLastWord(stringArray, "replace", "destroy", "keep", "hollow", "outline");
        }
        if (stringArray.length == 10 && "replace".equals(stringArray[8])) {
            return CommandFill.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        return null;
    }
}

