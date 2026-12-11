/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandCompare
extends CommandBase {
    @Override
    public String getCommandName() {
        return "testforblocks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.compare.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        if (stringArray.length < 9) {
            throw new WrongUsageException("commands.compare.usage", new Object[0]);
        }
        iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
        BlockPos blockPos = CommandCompare.parseBlockPos(iCommandSender2, stringArray, 0, false);
        \u2603 = CommandCompare.parseBlockPos(iCommandSender2, stringArray, 3, false);
        \u2603 = CommandCompare.parseBlockPos(iCommandSender2, stringArray, 6, false);
        StructureBoundingBox \u26032 = new StructureBoundingBox(blockPos, \u2603);
        StructureBoundingBox \u26033 = new StructureBoundingBox(\u2603, \u2603.add(\u26032.func_175896_b()));
        int \u26034 = \u26032.getXSize() * \u26032.getYSize() * \u26032.getZSize();
        if (\u26034 > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", \u26034, 524288);
        }
        if (\u26032.minY < 0 || \u26032.maxY >= 256 || \u26033.minY < 0 || \u26033.maxY >= 256) {
            throw new CommandException("commands.compare.outOfWorld", new Object[0]);
        }
        World \u26035 = iCommandSender2.getEntityWorld();
        if (!\u26035.isAreaLoaded(\u26032) || !\u26035.isAreaLoaded(\u26033)) {
            throw new CommandException("commands.compare.outOfWorld", new Object[0]);
        }
        boolean \u26036 = false;
        if (stringArray.length > 9 && stringArray[9].equals("masked")) {
            \u26036 = true;
        }
        \u26034 = 0;
        \u2603 = new BlockPos(\u26033.minX - \u26032.minX, \u26033.minY - \u26032.minY, \u26033.minZ - \u26032.minZ);
        BlockPos.MutableBlockPos \u26037 = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos \u26038 = new BlockPos.MutableBlockPos();
        for (int i = \u26032.minZ; i <= \u26032.maxZ; ++i) {
            for (\u2603 = \u26032.minY; \u2603 <= \u26032.maxY; ++\u2603) {
                for (\u2603 = \u26032.minX; \u2603 <= \u26032.maxX; ++\u2603) {
                    \u26037.set(\u2603, \u2603, i);
                    \u26038.set(\u2603 + \u2603.getX(), \u2603 + \u2603.getY(), i + \u2603.getZ());
                    boolean bl = false;
                    IBlockState \u26039 = \u26035.getBlockState(\u26037);
                    if (\u26036 && \u26039.getBlock() == Blocks.air) continue;
                    if (\u26039 == \u26035.getBlockState(\u26038)) {
                        TileEntity tileEntity = \u26035.getTileEntity(\u26037);
                        \u2603 = \u26035.getTileEntity(\u26038);
                        if (tileEntity != null && \u2603 != null) {
                            NBTTagCompound nBTTagCompound = new NBTTagCompound();
                            tileEntity.writeToNBT(nBTTagCompound);
                            nBTTagCompound.removeTag("x");
                            nBTTagCompound.removeTag("y");
                            nBTTagCompound.removeTag("z");
                            \u2603 = new NBTTagCompound();
                            \u2603.writeToNBT(\u2603);
                            \u2603.removeTag("x");
                            \u2603.removeTag("y");
                            \u2603.removeTag("z");
                            if (!nBTTagCompound.equals(\u2603)) {
                                bl = true;
                            }
                        } else if (tileEntity != null) {
                            bl = true;
                        }
                    } else {
                        bl = true;
                    }
                    ++\u26034;
                    if (!bl) continue;
                    throw new CommandException("commands.compare.failed", new Object[0]);
                }
            }
        }
        iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, \u26034);
        CommandCompare.notifyOperators(iCommandSender2, (ICommand)this, "commands.compare.success", \u26034);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandCompare.func_175771_a(stringArray, 0, blockPos);
        }
        if (stringArray.length > 3 && stringArray.length <= 6) {
            return CommandCompare.func_175771_a(stringArray, 3, blockPos);
        }
        if (stringArray.length > 6 && stringArray.length <= 9) {
            return CommandCompare.func_175771_a(stringArray, 6, blockPos);
        }
        if (stringArray.length == 10) {
            return CommandCompare.getListOfStringsMatchingLastWord(stringArray, "masked", "all");
        }
        return null;
    }
}

