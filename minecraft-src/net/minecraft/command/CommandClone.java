/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandClone
extends CommandBase {
    @Override
    public String getCommandName() {
        return "clone";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.clone.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 9) {
            throw new WrongUsageException("commands.clone.usage", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandClone.parseBlockPos(iCommandSender, stringArray, 0, false);
        BlockPos blockPos2 = CommandClone.parseBlockPos(iCommandSender, stringArray, 3, false);
        \u2603 = CommandClone.parseBlockPos(iCommandSender, stringArray, 6, false);
        StructureBoundingBox \u26032 = new StructureBoundingBox(blockPos, blockPos2);
        StructureBoundingBox \u26033 = new StructureBoundingBox(\u2603, \u2603.add(\u26032.func_175896_b()));
        int \u26034 = \u26032.getXSize() * \u26032.getYSize() * \u26032.getZSize();
        if (\u26034 > 32768) {
            throw new CommandException("commands.clone.tooManyBlocks", \u26034, 32768);
        }
        boolean \u26035 = false;
        Block \u26036 = null;
        int \u26037 = -1;
        if ((stringArray.length < 11 || !stringArray[10].equals("force") && !stringArray[10].equals("move")) && \u26032.intersectsWith(\u26033)) {
            throw new CommandException("commands.clone.noOverlap", new Object[0]);
        }
        if (stringArray.length >= 11 && stringArray[10].equals("move")) {
            \u26035 = true;
        }
        if (\u26032.minY < 0 || \u26032.maxY >= 256 || \u26033.minY < 0 || \u26033.maxY >= 256) {
            throw new CommandException("commands.clone.outOfWorld", new Object[0]);
        }
        World \u26038 = iCommandSender.getEntityWorld();
        if (!\u26038.isAreaLoaded(\u26032) || !\u26038.isAreaLoaded(\u26033)) {
            throw new CommandException("commands.clone.outOfWorld", new Object[0]);
        }
        boolean \u26039 = false;
        if (stringArray.length >= 10) {
            if (stringArray[9].equals("masked")) {
                \u26039 = true;
            } else if (stringArray[9].equals("filtered")) {
                if (stringArray.length < 12) {
                    throw new WrongUsageException("commands.clone.usage", new Object[0]);
                }
                \u26036 = CommandClone.getBlockByText(iCommandSender, stringArray[11]);
                if (stringArray.length >= 13) {
                    \u26037 = CommandClone.parseInt(stringArray[12], 0, 15);
                }
            }
        }
        ArrayList \u260310 = Lists.newArrayList();
        ArrayList \u260311 = Lists.newArrayList();
        ArrayList \u260312 = Lists.newArrayList();
        LinkedList \u260313 = Lists.newLinkedList();
        \u2603 = new BlockPos(\u26033.minX - \u26032.minX, \u26033.minY - \u26032.minY, \u26033.minZ - \u26032.minZ);
        for (int i = \u26032.minZ; i <= \u26032.maxZ; ++i) {
            for (int j = \u26032.minY; j <= \u26032.maxY; ++j) {
                for (\u2603 = \u26032.minX; \u2603 <= \u26032.maxX; ++\u2603) {
                    BlockPos \u260318 = new BlockPos(\u2603, j, i);
                    BlockPos blockPos3 = \u260318.add(\u2603);
                    IBlockState \u260315 = \u26038.getBlockState(\u260318);
                    if (\u26039 && \u260315.getBlock() == Blocks.air || \u26036 != null && (\u260315.getBlock() != \u26036 || \u26037 >= 0 && \u260315.getBlock().getMetaFromState(\u260315) != \u26037)) continue;
                    TileEntity \u260316 = \u26038.getTileEntity(\u260318);
                    if (\u260316 != null) {
                        NBTTagCompound nBTTagCompound = new NBTTagCompound();
                        \u260316.writeToNBT(nBTTagCompound);
                        \u260311.add(new StaticCloneData(blockPos3, \u260315, nBTTagCompound));
                        \u260313.addLast(\u260318);
                        continue;
                    }
                    if (\u260315.getBlock().isFullBlock() || \u260315.getBlock().isFullCube()) {
                        \u260310.add(new StaticCloneData(blockPos3, \u260315, null));
                        \u260313.addLast(\u260318);
                        continue;
                    }
                    \u260312.add(new StaticCloneData(blockPos3, \u260315, null));
                    \u260313.addFirst(\u260318);
                }
            }
        }
        if (\u26035) {
            for (BlockPos blockPos22 : \u260313) {
                TileEntity tileEntity = \u26038.getTileEntity(blockPos22);
                if (tileEntity instanceof IInventory) {
                    ((IInventory)((Object)tileEntity)).clear();
                }
                \u26038.setBlockState(blockPos22, Blocks.barrier.getDefaultState(), 2);
            }
            for (BlockPos blockPos3 : \u260313) {
                \u26038.setBlockState(blockPos3, Blocks.air.getDefaultState(), 3);
            }
        }
        ArrayList arrayList = Lists.newArrayList();
        arrayList.addAll(\u260310);
        arrayList.addAll(\u260311);
        arrayList.addAll(\u260312);
        List \u260317 = Lists.reverse((List)arrayList);
        for (Object object : \u260317) {
            TileEntity tileEntity = \u26038.getTileEntity(((StaticCloneData)object).pos);
            if (tileEntity instanceof IInventory) {
                ((IInventory)((Object)tileEntity)).clear();
            }
            \u26038.setBlockState(((StaticCloneData)object).pos, Blocks.barrier.getDefaultState(), 2);
        }
        \u26034 = 0;
        for (Object object : arrayList) {
            if (!\u26038.setBlockState(((StaticCloneData)object).pos, ((StaticCloneData)object).blockState, 2)) continue;
            ++\u26034;
        }
        for (Object object : \u260311) {
            TileEntity tileEntity = \u26038.getTileEntity(((StaticCloneData)object).pos);
            if (((StaticCloneData)object).compound != null && tileEntity != null) {
                ((StaticCloneData)object).compound.setInteger("x", ((StaticCloneData)object).pos.getX());
                ((StaticCloneData)object).compound.setInteger("y", ((StaticCloneData)object).pos.getY());
                ((StaticCloneData)object).compound.setInteger("z", ((StaticCloneData)object).pos.getZ());
                tileEntity.readFromNBT(((StaticCloneData)object).compound);
                tileEntity.markDirty();
            }
            \u26038.setBlockState(((StaticCloneData)object).pos, ((StaticCloneData)object).blockState, 2);
        }
        for (Object object : \u260317) {
            \u26038.notifyNeighborsRespectDebug(((StaticCloneData)object).pos, ((StaticCloneData)object).blockState.getBlock());
        }
        List<NextTickListEntry> list = \u26038.func_175712_a(\u26032, false);
        if (list != null) {
            for (NextTickListEntry nextTickListEntry : list) {
                if (!\u26032.isVecInside(nextTickListEntry.position)) continue;
                BlockPos blockPos4 = nextTickListEntry.position.add(\u2603);
                \u26038.scheduleBlockUpdate(blockPos4, nextTickListEntry.getBlock(), (int)(nextTickListEntry.scheduledTime - \u26038.getWorldInfo().getWorldTotalTime()), nextTickListEntry.priority);
            }
        }
        if (\u26034 <= 0) {
            throw new CommandException("commands.clone.failed", new Object[0]);
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, \u26034);
        CommandClone.notifyOperators(iCommandSender, (ICommand)this, "commands.clone.success", \u26034);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandClone.func_175771_a(stringArray, 0, blockPos);
        }
        if (stringArray.length > 3 && stringArray.length <= 6) {
            return CommandClone.func_175771_a(stringArray, 3, blockPos);
        }
        if (stringArray.length > 6 && stringArray.length <= 9) {
            return CommandClone.func_175771_a(stringArray, 6, blockPos);
        }
        if (stringArray.length == 10) {
            return CommandClone.getListOfStringsMatchingLastWord(stringArray, "replace", "masked", "filtered");
        }
        if (stringArray.length == 11) {
            return CommandClone.getListOfStringsMatchingLastWord(stringArray, "normal", "force", "move");
        }
        if (stringArray.length == 12 && "filtered".equals(stringArray[9])) {
            return CommandClone.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        return null;
    }

    static class StaticCloneData {
        public final BlockPos pos;
        public final IBlockState blockState;
        public final NBTTagCompound compound;

        public StaticCloneData(BlockPos blockPos, IBlockState iBlockState, NBTTagCompound nBTTagCompound) {
            this.pos = blockPos;
            this.blockState = iBlockState;
            this.compound = nBTTagCompound;
        }
    }
}

