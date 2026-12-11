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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandXP
extends CommandBase {
    @Override
    public String getCommandName() {
        return "xp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.xp.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length <= 0) {
            throw new WrongUsageException("commands.xp.usage", new Object[0]);
        }
        String string = stringArray[0];
        boolean bl = \u2603 = string.endsWith("l") || string.endsWith("L");
        if (\u2603 && string.length() > 1) {
            string = string.substring(0, string.length() - 1);
        }
        boolean bl2 = \u2603 = (\u2603 = CommandXP.parseInt(string)) < 0;
        if (\u2603) {
            \u2603 *= -1;
        }
        EntityPlayerMP entityPlayerMP = \u2603 = stringArray.length > 1 ? CommandXP.getPlayer(iCommandSender, stringArray[1]) : CommandXP.getCommandSenderAsPlayer(iCommandSender);
        if (\u2603) {
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u2603.experienceLevel);
            if (\u2603) {
                ((EntityPlayer)\u2603).addExperienceLevel(-\u2603);
                CommandXP.notifyOperators(iCommandSender, (ICommand)this, "commands.xp.success.negative.levels", \u2603, \u2603.getName());
            } else {
                ((EntityPlayer)\u2603).addExperienceLevel(\u2603);
                CommandXP.notifyOperators(iCommandSender, (ICommand)this, "commands.xp.success.levels", \u2603, \u2603.getName());
            }
        } else {
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u2603.experienceTotal);
            if (\u2603) {
                throw new CommandException("commands.xp.failure.widthdrawXp", new Object[0]);
            }
            \u2603.addExperience(\u2603);
            CommandXP.notifyOperators(iCommandSender, (ICommand)this, "commands.xp.success", \u2603, \u2603.getName());
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 2) {
            return CommandXP.getListOfStringsMatchingLastWord(stringArray, this.getAllUsernames());
        }
        return null;
    }

    protected String[] getAllUsernames() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 1;
    }
}

