/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandTrigger
extends CommandBase {
    @Override
    public String getCommandName() {
        return "trigger";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.trigger.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray2) throws CommandException {
        String[] stringArray2;
        Object \u26032;
        EntityPlayerMP entityPlayerMP;
        if (stringArray2.length < 3) {
            throw new WrongUsageException("commands.trigger.usage", new Object[0]);
        }
        if (iCommandSender2 instanceof EntityPlayerMP) {
            entityPlayerMP = (EntityPlayerMP)iCommandSender2;
        } else {
            ICommandSender iCommandSender2;
            \u26032 = iCommandSender2.getCommandSenderEntity();
            if (\u26032 instanceof EntityPlayerMP) {
                entityPlayerMP = (EntityPlayerMP)\u26032;
            } else {
                throw new CommandException("commands.trigger.invalidPlayer", new Object[0]);
            }
        }
        \u26032 = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
        ScoreObjective \u26033 = ((Scoreboard)\u26032).getObjective(stringArray2[0]);
        if (\u26033 == null || \u26033.getCriteria() != IScoreObjectiveCriteria.TRIGGER) {
            throw new CommandException("commands.trigger.invalidObjective", stringArray2[0]);
        }
        int \u26034 = CommandTrigger.parseInt(stringArray2[2]);
        if (!((Scoreboard)\u26032).entityHasObjective(entityPlayerMP.getName(), \u26033)) {
            throw new CommandException("commands.trigger.invalidObjective", stringArray2[0]);
        }
        Score \u26035 = ((Scoreboard)\u26032).getValueFromObjective(entityPlayerMP.getName(), \u26033);
        if (\u26035.isLocked()) {
            throw new CommandException("commands.trigger.disabled", stringArray2[0]);
        }
        if ("set".equals(stringArray2[1])) {
            \u26035.setScorePoints(\u26034);
        } else if ("add".equals(stringArray2[1])) {
            \u26035.increseScore(\u26034);
        } else {
            throw new CommandException("commands.trigger.invalidMode", stringArray2[1]);
        }
        \u26035.setLocked(true);
        if (entityPlayerMP.theItemInWorldManager.isCreative()) {
            CommandTrigger.notifyOperators(iCommandSender2, (ICommand)this, "commands.trigger.success", stringArray2[0], stringArray2[1], stringArray2[2]);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray2, BlockPos blockPos) {
        String[] stringArray2;
        if (stringArray2.length == 1) {
            Scoreboard scoreboard = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
            ArrayList \u26032 = Lists.newArrayList();
            for (ScoreObjective scoreObjective : scoreboard.getScoreObjectives()) {
                if (scoreObjective.getCriteria() != IScoreObjectiveCriteria.TRIGGER) continue;
                \u26032.add(scoreObjective.getName());
            }
            return CommandTrigger.getListOfStringsMatchingLastWord(stringArray2, \u26032.toArray(new String[\u26032.size()]));
        }
        if (stringArray2.length == 2) {
            return CommandTrigger.getListOfStringsMatchingLastWord(stringArray2, "add", "set");
        }
        return null;
    }
}

