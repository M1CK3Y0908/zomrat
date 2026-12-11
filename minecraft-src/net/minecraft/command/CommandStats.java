/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class CommandStats
extends CommandBase {
    @Override
    public String getCommandName() {
        return "stats";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.stats.usage";
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        CommandResultStats \u26035;
        int \u26033;
        boolean \u26032;
        if (stringArray2.length < 1) {
            throw new WrongUsageException("commands.stats.usage", new Object[0]);
        }
        if (stringArray2[0].equals("entity")) {
            \u26032 = false;
        } else {
            String[] stringArray2;
            if (!stringArray2[0].equals("block")) throw new WrongUsageException("commands.stats.usage", new Object[0]);
            \u26032 = true;
        }
        if (\u26032) {
            if (stringArray2.length < 5) {
                throw new WrongUsageException("commands.stats.block.usage", new Object[0]);
            }
            \u26033 = 4;
        } else {
            if (stringArray2.length < 3) {
                throw new WrongUsageException("commands.stats.entity.usage", new Object[0]);
            }
            \u26033 = 2;
        }
        String string = stringArray2[\u26033++];
        if ("set".equals(string)) {
            if (stringArray2.length < \u26033 + 3) {
                if (\u26033 != 5) throw new WrongUsageException("commands.stats.entity.set.usage", new Object[0]);
                throw new WrongUsageException("commands.stats.block.set.usage", new Object[0]);
            }
        } else {
            if (!"clear".equals(string)) throw new WrongUsageException("commands.stats.usage", new Object[0]);
            if (stringArray2.length < \u26033 + 1) {
                if (\u26033 != 5) throw new WrongUsageException("commands.stats.entity.clear.usage", new Object[0]);
                throw new WrongUsageException("commands.stats.block.clear.usage", new Object[0]);
            }
        }
        if ((\u2603 = CommandResultStats.Type.getTypeByName(stringArray2[\u26033++])) == null) {
            throw new CommandException("commands.stats.failed", new Object[0]);
        }
        World \u26034 = iCommandSender.getEntityWorld();
        if (\u26032) {
            Object object = CommandStats.parseBlockPos(iCommandSender, stringArray2, 1, false);
            object2 = \u26034.getTileEntity((BlockPos)object);
            if (object2 == null) {
                throw new CommandException("commands.stats.noCompatibleBlock", ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
            }
            if (object2 instanceof TileEntityCommandBlock) {
                \u26035 = ((TileEntityCommandBlock)object2).getCommandResultStats();
            } else {
                Object object2;
                if (!(object2 instanceof TileEntitySign)) throw new CommandException("commands.stats.noCompatibleBlock", ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
                \u26035 = ((TileEntitySign)object2).getStats();
            }
        } else {
            object = CommandStats.getEntity(iCommandSender, stringArray2[1]);
            \u26035 = ((Entity)object).getCommandStats();
        }
        if ("set".equals(string)) {
            object = stringArray2[\u26033++];
            object2 = stringArray2[\u26033];
            if (((String)object).length() == 0 || ((String)object2).length() == 0) {
                throw new CommandException("commands.stats.failed", new Object[0]);
            }
            CommandResultStats.setScoreBoardStat(\u26035, \u2603, (String)object, (String)object2);
            CommandStats.notifyOperators(iCommandSender, (ICommand)this, "commands.stats.success", \u2603.getTypeName(), object2, object);
        } else if ("clear".equals(string)) {
            CommandResultStats.setScoreBoardStat(\u26035, \u2603, null, null);
            CommandStats.notifyOperators(iCommandSender, (ICommand)this, "commands.stats.cleared", \u2603.getTypeName());
        }
        if (!\u26032) return;
        object = CommandStats.parseBlockPos(iCommandSender, stringArray2, 1, false);
        object2 = \u26034.getTileEntity((BlockPos)object);
        ((TileEntity)object2).markDirty();
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandStats.getListOfStringsMatchingLastWord(stringArray, "entity", "block");
        }
        if (stringArray.length == 2 && stringArray[0].equals("entity")) {
            return CommandStats.getListOfStringsMatchingLastWord(stringArray, this.func_175776_d());
        }
        if (stringArray.length >= 2 && stringArray.length <= 4 && stringArray[0].equals("block")) {
            return CommandStats.func_175771_a(stringArray, 1, blockPos);
        }
        if (stringArray.length == 3 && stringArray[0].equals("entity") || stringArray.length == 5 && stringArray[0].equals("block")) {
            return CommandStats.getListOfStringsMatchingLastWord(stringArray, "set", "clear");
        }
        if (stringArray.length == 4 && stringArray[0].equals("entity") || stringArray.length == 6 && stringArray[0].equals("block")) {
            return CommandStats.getListOfStringsMatchingLastWord(stringArray, CommandResultStats.Type.getTypeNames());
        }
        if (stringArray.length == 6 && stringArray[0].equals("entity") || stringArray.length == 8 && stringArray[0].equals("block")) {
            return CommandStats.getListOfStringsMatchingLastWord(stringArray, this.func_175777_e());
        }
        return null;
    }

    protected String[] func_175776_d() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    protected List<String> func_175777_e() {
        Collection<ScoreObjective> collection = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard().getScoreObjectives();
        ArrayList \u26032 = Lists.newArrayList();
        for (ScoreObjective scoreObjective : collection) {
            if (scoreObjective.getCriteria().isReadOnly()) continue;
            \u26032.add(scoreObjective.getName());
        }
        return \u26032;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return stringArray.length > 0 && stringArray[0].equals("entity") && n == 1;
    }
}

