/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Iterators
 *  com.google.common.collect.Lists
 */
package net.minecraft.command.server;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;

public class CommandAchievement
extends CommandBase {
    @Override
    public String getCommandName() {
        return "achievement";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.achievement.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.achievement.usage", new Object[0]);
        }
        final StatBase statBase = StatList.getOneShotStat(stringArray[1]);
        if (statBase == null && !stringArray[1].equals("*")) {
            throw new CommandException("commands.achievement.unknownAchievement", stringArray[1]);
        }
        final EntityPlayerMP \u26032 = stringArray.length >= 3 ? CommandAchievement.getPlayer(iCommandSender2, stringArray[2]) : CommandAchievement.getCommandSenderAsPlayer(iCommandSender2);
        boolean \u26033 = stringArray[0].equalsIgnoreCase("give");
        boolean \u26034 = stringArray[0].equalsIgnoreCase("take");
        if (!\u26033 && !\u26034) {
            return;
        }
        if (statBase == null) {
            ICommandSender iCommandSender2;
            if (\u26033) {
                for (Achievement achievement : AchievementList.achievementList) {
                    \u26032.triggerAchievement(achievement);
                }
                CommandAchievement.notifyOperators(iCommandSender2, (ICommand)this, "commands.achievement.give.success.all", \u26032.getName());
            } else if (\u26034) {
                for (Achievement achievement : Lists.reverse(AchievementList.achievementList)) {
                    \u26032.func_175145_a(achievement);
                }
                CommandAchievement.notifyOperators(iCommandSender2, (ICommand)this, "commands.achievement.take.success.all", \u26032.getName());
            }
            return;
        }
        if (statBase instanceof Achievement) {
            Achievement achievement = (Achievement)statBase;
            if (\u26033) {
                if (\u26032.getStatFile().hasAchievementUnlocked(achievement)) {
                    throw new CommandException("commands.achievement.alreadyHave", \u26032.getName(), statBase.createChatComponent());
                }
                ArrayList arrayList = Lists.newArrayList();
                while (achievement.parentAchievement != null && !\u26032.getStatFile().hasAchievementUnlocked(achievement.parentAchievement)) {
                    arrayList.add(achievement.parentAchievement);
                    achievement = achievement.parentAchievement;
                }
                for (Achievement \u26035 : Lists.reverse((List)arrayList)) {
                    \u26032.triggerAchievement(\u26035);
                }
            } else if (\u26034) {
                if (!\u26032.getStatFile().hasAchievementUnlocked(achievement)) {
                    throw new CommandException("commands.achievement.dontHave", \u26032.getName(), statBase.createChatComponent());
                }
                \u2603 = Lists.newArrayList((Iterator)Iterators.filter(AchievementList.achievementList.iterator(), (Predicate)new Predicate<Achievement>(){

                    public boolean apply(Achievement achievement) {
                        return \u26032.getStatFile().hasAchievementUnlocked(achievement) && achievement != statBase;
                    }

                    public /* synthetic */ boolean apply(Object object) {
                        return this.apply((Achievement)object);
                    }
                }));
                \u2603 = Lists.newArrayList((Iterable)\u2603);
                Iterator iterator = \u2603.iterator();
                while (iterator.hasNext()) {
                    Achievement achievement2 = achievement3 = (Achievement)iterator.next();
                    boolean \u26036 = false;
                    while (achievement2 != null) {
                        if (achievement2 == statBase) {
                            \u26036 = true;
                        }
                        achievement2 = achievement2.parentAchievement;
                    }
                    if (\u26036) continue;
                    achievement2 = achievement3;
                    while (achievement2 != null) {
                        \u2603.remove(achievement3);
                        achievement2 = achievement2.parentAchievement;
                    }
                }
                for (Achievement achievement3 : \u2603) {
                    \u26032.func_175145_a(achievement3);
                }
            }
        }
        if (\u26033) {
            \u26032.triggerAchievement(statBase);
            CommandAchievement.notifyOperators(iCommandSender2, (ICommand)this, "commands.achievement.give.success.one", \u26032.getName(), statBase.createChatComponent());
        } else if (\u26034) {
            \u26032.func_175145_a(statBase);
            CommandAchievement.notifyOperators(iCommandSender2, (ICommand)this, "commands.achievement.take.success.one", statBase.createChatComponent(), \u26032.getName());
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray2, BlockPos blockPos) {
        String[] stringArray2;
        if (stringArray2.length == 1) {
            return CommandAchievement.getListOfStringsMatchingLastWord(stringArray2, "give", "take");
        }
        if (stringArray2.length == 2) {
            ArrayList arrayList = Lists.newArrayList();
            for (StatBase statBase : StatList.allStats) {
                arrayList.add(statBase.statId);
            }
            return CommandAchievement.getListOfStringsMatchingLastWord(stringArray2, arrayList);
        }
        if (stringArray2.length == 3) {
            return CommandAchievement.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 2;
    }
}

