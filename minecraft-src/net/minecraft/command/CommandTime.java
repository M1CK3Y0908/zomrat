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
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;

public class CommandTime
extends CommandBase {
    @Override
    public String getCommandName() {
        return "time";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.time.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        if (stringArray2.length > 1) {
            String[] stringArray2;
            if (stringArray2[0].equals("set")) {
                int n = stringArray2[1].equals("day") ? 1000 : (stringArray2[1].equals("night") ? 13000 : CommandTime.parseInt(stringArray2[1], 0));
                this.setTime(iCommandSender, n);
                CommandTime.notifyOperators(iCommandSender, (ICommand)this, "commands.time.set", n);
                return;
            }
            if (stringArray2[0].equals("add")) {
                int n = CommandTime.parseInt(stringArray2[1], 0);
                this.addTime(iCommandSender, n);
                CommandTime.notifyOperators(iCommandSender, (ICommand)this, "commands.time.added", n);
                return;
            }
            if (stringArray2[0].equals("query")) {
                if (stringArray2[1].equals("daytime")) {
                    int n = (int)(iCommandSender.getEntityWorld().getWorldTime() % Integer.MAX_VALUE);
                    iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, n);
                    CommandTime.notifyOperators(iCommandSender, (ICommand)this, "commands.time.query", n);
                    return;
                }
                if (stringArray2[1].equals("gametime")) {
                    int n = (int)(iCommandSender.getEntityWorld().getTotalWorldTime() % Integer.MAX_VALUE);
                    iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, n);
                    CommandTime.notifyOperators(iCommandSender, (ICommand)this, "commands.time.query", n);
                    return;
                }
            }
        }
        throw new WrongUsageException("commands.time.usage", new Object[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandTime.getListOfStringsMatchingLastWord(stringArray, "set", "add", "query");
        }
        if (stringArray.length == 2 && stringArray[0].equals("set")) {
            return CommandTime.getListOfStringsMatchingLastWord(stringArray, "day", "night");
        }
        if (stringArray.length == 2 && stringArray[0].equals("query")) {
            return CommandTime.getListOfStringsMatchingLastWord(stringArray, "daytime", "gametime");
        }
        return null;
    }

    protected void setTime(ICommandSender iCommandSender, int n) {
        for (\u2603 = 0; \u2603 < MinecraftServer.getServer().worldServers.length; ++\u2603) {
            MinecraftServer.getServer().worldServers[\u2603].setWorldTime(n);
        }
    }

    protected void addTime(ICommandSender iCommandSender, int n) {
        for (\u2603 = 0; \u2603 < MinecraftServer.getServer().worldServers.length; ++\u2603) {
            WorldServer worldServer = MinecraftServer.getServer().worldServers[\u2603];
            worldServer.setWorldTime(worldServer.getWorldTime() + (long)n);
        }
    }
}

