/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

public class CommandScoreboard
extends CommandBase {
    @Override
    public String getCommandName() {
        return "scoreboard";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.scoreboard.usage";
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (this.func_175780_b(iCommandSender, stringArray)) {
            return;
        }
        if (stringArray.length < 1) {
            throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
        }
        if (stringArray[0].equalsIgnoreCase("objectives")) {
            if (stringArray.length == 1) {
                throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
            }
            if (stringArray[1].equalsIgnoreCase("list")) {
                this.listObjectives(iCommandSender);
                return;
            } else if (stringArray[1].equalsIgnoreCase("add")) {
                if (stringArray.length < 4) throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
                this.addObjective(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("remove")) {
                if (stringArray.length != 3) throw new WrongUsageException("commands.scoreboard.objectives.remove.usage", new Object[0]);
                this.removeObjective(iCommandSender, stringArray[2]);
                return;
            } else {
                if (!stringArray[1].equalsIgnoreCase("setdisplay")) throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
                if (stringArray.length != 3 && stringArray.length != 4) throw new WrongUsageException("commands.scoreboard.objectives.setdisplay.usage", new Object[0]);
                this.setObjectiveDisplay(iCommandSender, stringArray, 2);
            }
            return;
        } else if (stringArray[0].equalsIgnoreCase("players")) {
            if (stringArray.length == 1) {
                throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
            }
            if (stringArray[1].equalsIgnoreCase("list")) {
                if (stringArray.length > 3) throw new WrongUsageException("commands.scoreboard.players.list.usage", new Object[0]);
                this.listPlayers(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("add")) {
                if (stringArray.length < 5) throw new WrongUsageException("commands.scoreboard.players.add.usage", new Object[0]);
                this.setPlayer(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("remove")) {
                if (stringArray.length < 5) throw new WrongUsageException("commands.scoreboard.players.remove.usage", new Object[0]);
                this.setPlayer(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("set")) {
                if (stringArray.length < 5) throw new WrongUsageException("commands.scoreboard.players.set.usage", new Object[0]);
                this.setPlayer(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("reset")) {
                if (stringArray.length != 3 && stringArray.length != 4) throw new WrongUsageException("commands.scoreboard.players.reset.usage", new Object[0]);
                this.resetPlayers(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("enable")) {
                if (stringArray.length != 4) throw new WrongUsageException("commands.scoreboard.players.enable.usage", new Object[0]);
                this.func_175779_n(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("test")) {
                if (stringArray.length != 5 && stringArray.length != 6) throw new WrongUsageException("commands.scoreboard.players.test.usage", new Object[0]);
                this.func_175781_o(iCommandSender, stringArray, 2);
                return;
            } else {
                if (!stringArray[1].equalsIgnoreCase("operation")) throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
                if (stringArray.length != 7) throw new WrongUsageException("commands.scoreboard.players.operation.usage", new Object[0]);
                this.func_175778_p(iCommandSender, stringArray, 2);
            }
            return;
        } else {
            if (!stringArray[0].equalsIgnoreCase("teams")) throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
            if (stringArray.length == 1) {
                throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
            }
            if (stringArray[1].equalsIgnoreCase("list")) {
                if (stringArray.length > 3) throw new WrongUsageException("commands.scoreboard.teams.list.usage", new Object[0]);
                this.listTeams(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("add")) {
                if (stringArray.length < 3) throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
                this.addTeam(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("remove")) {
                if (stringArray.length != 3) throw new WrongUsageException("commands.scoreboard.teams.remove.usage", new Object[0]);
                this.removeTeam(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("empty")) {
                if (stringArray.length != 3) throw new WrongUsageException("commands.scoreboard.teams.empty.usage", new Object[0]);
                this.emptyTeam(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("join")) {
                if (stringArray.length < 4 && (stringArray.length != 3 || !(iCommandSender instanceof EntityPlayer))) throw new WrongUsageException("commands.scoreboard.teams.join.usage", new Object[0]);
                this.joinTeam(iCommandSender, stringArray, 2);
                return;
            } else if (stringArray[1].equalsIgnoreCase("leave")) {
                if (stringArray.length < 3 && !(iCommandSender instanceof EntityPlayer)) throw new WrongUsageException("commands.scoreboard.teams.leave.usage", new Object[0]);
                this.leaveTeam(iCommandSender, stringArray, 2);
                return;
            } else {
                if (!stringArray[1].equalsIgnoreCase("option")) throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
                if (stringArray.length != 4 && stringArray.length != 5) throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
                this.setTeamOption(iCommandSender, stringArray, 2);
            }
        }
    }

    private boolean func_175780_b(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        int n = -1;
        for (\u2603 = 0; \u2603 < stringArray.length; ++\u2603) {
            if (!this.isUsernameIndex(stringArray, \u2603) || !"*".equals(stringArray[\u2603])) continue;
            if (n < 0) {
                n = \u2603;
                continue;
            }
            throw new CommandException("commands.scoreboard.noMultiWildcard", new Object[0]);
        }
        if (n < 0) {
            return false;
        }
        ArrayList \u26032 = Lists.newArrayList(this.getScoreboard().getObjectiveNames());
        String \u26033 = stringArray[n];
        ArrayList \u26034 = Lists.newArrayList();
        Iterator \u26035 = \u26032.iterator();
        while (\u26035.hasNext()) {
            stringArray[n] = \u2603 = (String)\u26035.next();
            try {
                this.processCommand(iCommandSender2, stringArray);
                \u26034.add(\u2603);
            }
            catch (CommandException commandException) {
                ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(commandException.getMessage(), commandException.getErrorObjects());
                chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
                iCommandSender2.addChatMessage(chatComponentTranslation);
            }
        }
        stringArray[n] = \u26033;
        iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, \u26034.size());
        if (\u26034.size() == 0) {
            throw new WrongUsageException("commands.scoreboard.allMatchesFailed", new Object[0]);
        }
        return true;
    }

    protected Scoreboard getScoreboard() {
        return MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
    }

    protected ScoreObjective getObjective(String string, boolean bl) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScoreObjective \u26032 = scoreboard.getObjective(string);
        if (\u26032 == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", string);
        }
        if (bl && \u26032.getCriteria().isReadOnly()) {
            throw new CommandException("commands.scoreboard.objectiveReadOnly", string);
        }
        return \u26032;
    }

    protected ScorePlayerTeam getTeam(String string) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam \u26032 = scoreboard.getTeam(string);
        if (\u26032 == null) {
            throw new CommandException("commands.scoreboard.teamNotFound", string);
        }
        return \u26032;
    }

    protected void addObjective(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        String string = stringArray[n++];
        \u2603 = stringArray[n++];
        Scoreboard \u26032 = this.getScoreboard();
        IScoreObjectiveCriteria \u26033 = IScoreObjectiveCriteria.INSTANCES.get(\u2603);
        if (\u26033 == null) {
            throw new WrongUsageException("commands.scoreboard.objectives.add.wrongType", \u2603);
        }
        if (\u26032.getObjective(string) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", string);
        }
        if (string.length() > 16) {
            throw new SyntaxErrorException("commands.scoreboard.objectives.add.tooLong", string, 16);
        }
        if (string.length() == 0) {
            throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
        }
        if (stringArray.length > n) {
            \u2603 = CommandScoreboard.getChatComponentFromNthArg(iCommandSender, stringArray, n).getUnformattedText();
            if (\u2603.length() > 32) {
                throw new SyntaxErrorException("commands.scoreboard.objectives.add.displayTooLong", \u2603, 32);
            }
            if (\u2603.length() > 0) {
                \u26032.addScoreObjective(string, \u26033).setDisplayName(\u2603);
            } else {
                \u26032.addScoreObjective(string, \u26033);
            }
        } else {
            \u26032.addScoreObjective(string, \u26033);
        }
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.add.success", string);
    }

    protected void addTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        String string = stringArray[n++];
        Scoreboard \u26032 = this.getScoreboard();
        if (\u26032.getTeam(string) != null) {
            throw new CommandException("commands.scoreboard.teams.add.alreadyExists", string);
        }
        if (string.length() > 16) {
            throw new SyntaxErrorException("commands.scoreboard.teams.add.tooLong", string, 16);
        }
        if (string.length() == 0) {
            throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
        }
        if (stringArray.length > n) {
            \u2603 = CommandScoreboard.getChatComponentFromNthArg(iCommandSender, stringArray, n).getUnformattedText();
            if (\u2603.length() > 32) {
                throw new SyntaxErrorException("commands.scoreboard.teams.add.displayTooLong", \u2603, 32);
            }
            if (\u2603.length() > 0) {
                \u26032.createTeam(string).setTeamName(\u2603);
            } else {
                \u26032.createTeam(string);
            }
        } else {
            \u26032.createTeam(string);
        }
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.add.success", string);
    }

    protected void setTeamOption(ICommandSender iCommandSender2, String[] stringArray, int n) throws CommandException {
        ICommandSender iCommandSender2;
        String string;
        if ((\u2603 = this.getTeam(stringArray[n++])) == null) {
            return;
        }
        if (!((string = stringArray[n++].toLowerCase()).equalsIgnoreCase("color") || string.equalsIgnoreCase("friendlyfire") || string.equalsIgnoreCase("seeFriendlyInvisibles") || string.equalsIgnoreCase("nametagVisibility") || string.equalsIgnoreCase("deathMessageVisibility"))) {
            throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
        }
        if (stringArray.length == 4) {
            if (string.equalsIgnoreCase("color")) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false)));
            }
            if (string.equalsIgnoreCase("friendlyfire") || string.equalsIgnoreCase("seeFriendlyInvisibles")) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }
            if (string.equalsIgnoreCase("nametagVisibility") || string.equalsIgnoreCase("deathMessageVisibility")) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceString(Team.EnumVisible.func_178825_a()));
            }
            throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
        }
        String string2 = stringArray[n];
        if (string.equalsIgnoreCase("color")) {
            EnumChatFormatting enumChatFormatting = EnumChatFormatting.getValueByName(string2);
            if (enumChatFormatting == null || enumChatFormatting.isFancyStyling()) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false)));
            }
            \u2603.setChatFormat(enumChatFormatting);
            \u2603.setNamePrefix(enumChatFormatting.toString());
            \u2603.setNameSuffix(EnumChatFormatting.RESET.toString());
        } else if (string.equalsIgnoreCase("friendlyfire")) {
            if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }
            \u2603.setAllowFriendlyFire(string2.equalsIgnoreCase("true"));
        } else if (string.equalsIgnoreCase("seeFriendlyInvisibles")) {
            if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }
            \u2603.setSeeFriendlyInvisiblesEnabled(string2.equalsIgnoreCase("true"));
        } else if (string.equalsIgnoreCase("nametagVisibility")) {
            Team.EnumVisible enumVisible = Team.EnumVisible.func_178824_a(string2);
            if (enumVisible == null) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceString(Team.EnumVisible.func_178825_a()));
            }
            \u2603.setNameTagVisibility(enumVisible);
        } else if (string.equalsIgnoreCase("deathMessageVisibility")) {
            Team.EnumVisible enumVisible = Team.EnumVisible.func_178824_a(string2);
            if (enumVisible == null) {
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandScoreboard.joinNiceString(Team.EnumVisible.func_178825_a()));
            }
            \u2603.setDeathMessageVisibility(enumVisible);
        }
        CommandScoreboard.notifyOperators(iCommandSender2, (ICommand)this, "commands.scoreboard.teams.option.success", string, \u2603.getRegisteredName(), string2);
    }

    protected void removeTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam \u26032 = this.getTeam(stringArray[n]);
        if (\u26032 == null) {
            return;
        }
        scoreboard.removeTeam(\u26032);
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.remove.success", \u26032.getRegisteredName());
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    protected void listTeams(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if (stringArray.length > n) {
            ScorePlayerTeam scorePlayerTeam = this.getTeam(stringArray[n]);
            if (scorePlayerTeam == null) {
                return;
            }
            Collection<String> \u26032 = scorePlayerTeam.getMembershipCollection();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u26032.size());
            if (\u26032.size() <= 0) throw new CommandException("commands.scoreboard.teams.list.player.empty", scorePlayerTeam.getRegisteredName());
            ChatComponentTranslation \u26033 = new ChatComponentTranslation("commands.scoreboard.teams.list.player.count", \u26032.size(), scorePlayerTeam.getRegisteredName());
            \u26033.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(\u26033);
            iCommandSender.addChatMessage(new ChatComponentText(CommandScoreboard.joinNiceString(\u26032.toArray())));
            return;
        } else {
            Collection<ScorePlayerTeam> \u26034 = scoreboard.getTeams();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u26034.size());
            if (\u26034.size() <= 0) throw new CommandException("commands.scoreboard.teams.list.empty", new Object[0]);
            ChatComponentTranslation \u26035 = new ChatComponentTranslation("commands.scoreboard.teams.list.count", \u26034.size());
            \u26035.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(\u26035);
            for (ScorePlayerTeam scorePlayerTeam : \u26034) {
                iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.teams.list.entry", scorePlayerTeam.getRegisteredName(), scorePlayerTeam.getTeamName(), scorePlayerTeam.getMembershipCollection().size()));
            }
        }
    }

    protected void joinTeam(ICommandSender iCommandSender2, String[] stringArray, int n2) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String \u26032 = stringArray[n2++];
        HashSet \u26033 = Sets.newHashSet();
        HashSet \u26034 = Sets.newHashSet();
        if (iCommandSender2 instanceof EntityPlayer && n2 == stringArray.length) {
            String string = CommandScoreboard.getCommandSenderAsPlayer(iCommandSender2).getName();
            if (scoreboard.addPlayerToTeam(string, \u26032)) {
                \u26033.add(string);
            } else {
                \u26034.add(string);
            }
        } else {
            int n2;
            while (n2 < stringArray.length) {
                Object object;
                if ((\u2603 = stringArray[n2++]).startsWith("@")) {
                    object = CommandScoreboard.func_175763_c(iCommandSender2, \u2603);
                    Iterator \u26035 = object.iterator();
                    while (\u26035.hasNext()) {
                        Entity entity = (Entity)\u26035.next();
                        String \u26036 = CommandScoreboard.getEntityName(iCommandSender2, entity.getUniqueID().toString());
                        if (scoreboard.addPlayerToTeam(\u26036, \u26032)) {
                            \u26033.add(\u26036);
                            continue;
                        }
                        \u26034.add(\u26036);
                    }
                    continue;
                }
                object = CommandScoreboard.getEntityName(iCommandSender2, \u2603);
                if (scoreboard.addPlayerToTeam((String)object, \u26032)) {
                    \u26033.add(object);
                    continue;
                }
                \u26034.add(object);
            }
        }
        if (!\u26033.isEmpty()) {
            ICommandSender iCommandSender2;
            iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, \u26033.size());
            CommandScoreboard.notifyOperators(iCommandSender2, (ICommand)this, "commands.scoreboard.teams.join.success", \u26033.size(), \u26032, CommandScoreboard.joinNiceString(\u26033.toArray(new String[\u26033.size()])));
        }
        if (!\u26034.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", \u26034.size(), \u26032, CommandScoreboard.joinNiceString(\u26034.toArray(new String[\u26034.size()])));
        }
    }

    protected void leaveTeam(ICommandSender iCommandSender2, String[] stringArray, int n2) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        HashSet \u26032 = Sets.newHashSet();
        HashSet \u26033 = Sets.newHashSet();
        if (iCommandSender2 instanceof EntityPlayer && n2 == stringArray.length) {
            String string = CommandScoreboard.getCommandSenderAsPlayer(iCommandSender2).getName();
            if (scoreboard.removePlayerFromTeams(string)) {
                \u26032.add(string);
            } else {
                \u26033.add(string);
            }
        } else {
            int n2;
            while (n2 < stringArray.length) {
                Object object;
                if ((\u2603 = stringArray[n2++]).startsWith("@")) {
                    object = CommandScoreboard.func_175763_c(iCommandSender2, \u2603);
                    Iterator \u26034 = object.iterator();
                    while (\u26034.hasNext()) {
                        Entity entity = (Entity)\u26034.next();
                        String \u26035 = CommandScoreboard.getEntityName(iCommandSender2, entity.getUniqueID().toString());
                        if (scoreboard.removePlayerFromTeams(\u26035)) {
                            \u26032.add(\u26035);
                            continue;
                        }
                        \u26033.add(\u26035);
                    }
                    continue;
                }
                object = CommandScoreboard.getEntityName(iCommandSender2, \u2603);
                if (scoreboard.removePlayerFromTeams((String)object)) {
                    \u26032.add(object);
                    continue;
                }
                \u26033.add(object);
            }
        }
        if (!\u26032.isEmpty()) {
            ICommandSender iCommandSender2;
            iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, \u26032.size());
            CommandScoreboard.notifyOperators(iCommandSender2, (ICommand)this, "commands.scoreboard.teams.leave.success", \u26032.size(), CommandScoreboard.joinNiceString(\u26032.toArray(new String[\u26032.size()])));
        }
        if (!\u26033.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", \u26033.size(), CommandScoreboard.joinNiceString(\u26033.toArray(new String[\u26033.size()])));
        }
    }

    protected void emptyTeam(ICommandSender iCommandSender2, String[] stringArray, int n) throws CommandException {
        ICommandSender iCommandSender2;
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam \u26032 = this.getTeam(stringArray[n]);
        if (\u26032 == null) {
            return;
        }
        ArrayList \u26033 = Lists.newArrayList(\u26032.getMembershipCollection());
        iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, \u26033.size());
        if (\u26033.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", \u26032.getRegisteredName());
        }
        for (String string : \u26033) {
            scoreboard.removePlayerFromTeam(string, \u26032);
        }
        CommandScoreboard.notifyOperators(iCommandSender2, (ICommand)this, "commands.scoreboard.teams.empty.success", \u26033.size(), \u26032.getRegisteredName());
    }

    protected void removeObjective(ICommandSender iCommandSender, String string) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScoreObjective \u26032 = this.getObjective(string, false);
        scoreboard.removeObjective(\u26032);
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.remove.success", string);
    }

    protected void listObjectives(ICommandSender iCommandSender) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        Collection<ScoreObjective> \u26032 = scoreboard.getScoreObjectives();
        if (\u26032.size() > 0) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.objectives.list.count", \u26032.size());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
            for (ScoreObjective scoreObjective : \u26032) {
                iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.objectives.list.entry", scoreObjective.getName(), scoreObjective.getDisplayName(), scoreObjective.getCriteria().getName()));
            }
        } else {
            throw new CommandException("commands.scoreboard.objectives.list.empty", new Object[0]);
        }
    }

    protected void setObjectiveDisplay(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String \u26032 = stringArray[n++];
        int \u26033 = Scoreboard.getObjectiveDisplaySlotNumber(\u26032);
        ScoreObjective \u26034 = null;
        if (stringArray.length == 4) {
            \u26034 = this.getObjective(stringArray[n], false);
        }
        if (\u26033 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", \u26032);
        }
        scoreboard.setObjectiveInDisplaySlot(\u26033, \u26034);
        if (\u26034 != null) {
            CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getObjectiveDisplaySlot(\u26033), \u26034.getName());
        } else {
            CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getObjectiveDisplaySlot(\u26033));
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    protected void listPlayers(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if (stringArray.length > n) {
            String string = CommandScoreboard.getEntityName(iCommandSender, stringArray[n]);
            Map<ScoreObjective, Score> \u26032 = scoreboard.getObjectivesForEntity(string);
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u26032.size());
            if (\u26032.size() <= 0) throw new CommandException("commands.scoreboard.players.list.player.empty", string);
            ChatComponentTranslation \u26033 = new ChatComponentTranslation("commands.scoreboard.players.list.player.count", \u26032.size(), string);
            \u26033.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(\u26033);
            for (Score score : \u26032.values()) {
                iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.players.list.player.entry", score.getScorePoints(), score.getObjective().getDisplayName(), score.getObjective().getName()));
            }
            return;
        } else {
            Collection<String> \u26034 = scoreboard.getObjectiveNames();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, \u26034.size());
            if (\u26034.size() <= 0) throw new CommandException("commands.scoreboard.players.list.empty", new Object[0]);
            ChatComponentTranslation \u26035 = new ChatComponentTranslation("commands.scoreboard.players.list.count", \u26034.size());
            \u26035.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(\u26035);
            iCommandSender.addChatMessage(new ChatComponentText(CommandScoreboard.joinNiceString(\u26034.toArray())));
        }
    }

    protected void setPlayer(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Object object;
        String string = stringArray[n - 1];
        int \u26032 = n;
        if ((\u2603 = CommandScoreboard.getEntityName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", \u2603, 40);
        }
        ScoreObjective \u26033 = this.getObjective(stringArray[n++], true);
        int n2 = \u2603 = string.equalsIgnoreCase("set") ? CommandScoreboard.parseInt(stringArray[n++]) : CommandScoreboard.parseInt(stringArray[n++], 0);
        if (stringArray.length > n) {
            object = CommandScoreboard.getEntity(iCommandSender, stringArray[\u26032]);
            try {
                \u2603 = JsonToNBT.getTagFromJson(CommandScoreboard.buildString(stringArray, n));
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                ((Entity)object).writeToNBT(nBTTagCompound);
                if (!NBTUtil.func_181123_a((NBTBase)\u2603, nBTTagCompound, true)) {
                    throw new CommandException("commands.scoreboard.players.set.tagMismatch", \u2603);
                }
            }
            catch (NBTException nBTException) {
                throw new CommandException("commands.scoreboard.players.set.tagError", nBTException.getMessage());
            }
        }
        object = this.getScoreboard();
        \u2603 = ((Scoreboard)object).getValueFromObjective(\u2603, \u26033);
        if (string.equalsIgnoreCase("set")) {
            ((Score)\u2603).setScorePoints(\u2603);
        } else if (string.equalsIgnoreCase("add")) {
            ((Score)\u2603).increseScore(\u2603);
        } else {
            ((Score)\u2603).decreaseScore(\u2603);
        }
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.set.success", \u26033.getName(), \u2603, ((Score)\u2603).getScorePoints());
    }

    protected void resetPlayers(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String \u26032 = CommandScoreboard.getEntityName(iCommandSender, stringArray[n++]);
        if (stringArray.length > n) {
            ScoreObjective scoreObjective = this.getObjective(stringArray[n++], false);
            scoreboard.removeObjectiveFromEntity(\u26032, scoreObjective);
            CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.resetscore.success", scoreObjective.getName(), \u26032);
        } else {
            scoreboard.removeObjectiveFromEntity(\u26032, null);
            CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.reset.success", \u26032);
        }
    }

    protected void func_175779_n(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if ((\u2603 = CommandScoreboard.getPlayerName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", \u2603, 40);
        }
        ScoreObjective \u26032 = this.getObjective(stringArray[n], false);
        if (\u26032.getCriteria() != IScoreObjectiveCriteria.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", \u26032.getName());
        }
        Score \u26033 = scoreboard.getValueFromObjective(\u2603, \u26032);
        \u26033.setLocked(false);
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.enable.success", \u26032.getName(), \u2603);
    }

    protected void func_175781_o(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if ((\u2603 = CommandScoreboard.getEntityName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", \u2603, 40);
        }
        if (!scoreboard.entityHasObjective(\u2603, \u2603 = this.getObjective(stringArray[n++], false))) {
            throw new CommandException("commands.scoreboard.players.test.notFound", \u2603.getName(), \u2603);
        }
        int \u26032 = stringArray[n].equals("*") ? Integer.MIN_VALUE : CommandScoreboard.parseInt(stringArray[n]);
        int \u26033 = ++n >= stringArray.length || stringArray[n].equals("*") ? Integer.MAX_VALUE : CommandScoreboard.parseInt(stringArray[n], \u26032);
        Score \u26034 = scoreboard.getValueFromObjective(\u2603, \u2603);
        if (\u26034.getScorePoints() < \u26032 || \u26034.getScorePoints() > \u26033) {
            throw new CommandException("commands.scoreboard.players.test.failed", \u26034.getScorePoints(), \u26032, \u26033);
        }
        CommandScoreboard.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.test.success", \u26034.getScorePoints(), \u26032, \u26033);
    }

    protected void func_175778_p(ICommandSender iCommandSender2, String[] stringArray, int n) throws CommandException {
        ICommandSender iCommandSender2;
        Scoreboard scoreboard = this.getScoreboard();
        String \u26032 = CommandScoreboard.getEntityName(iCommandSender2, stringArray[n++]);
        ScoreObjective \u26033 = this.getObjective(stringArray[n++], true);
        String \u26034 = stringArray[n++];
        String \u26035 = CommandScoreboard.getEntityName(iCommandSender2, stringArray[n++]);
        ScoreObjective \u26036 = this.getObjective(stringArray[n], false);
        if (\u26032.length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", \u26032, 40);
        }
        if (\u26035.length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", \u26035, 40);
        }
        Score \u26037 = scoreboard.getValueFromObjective(\u26032, \u26033);
        if (!scoreboard.entityHasObjective(\u26035, \u26036)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", \u26036.getName(), \u26035);
        }
        Score \u26038 = scoreboard.getValueFromObjective(\u26035, \u26036);
        if (\u26034.equals("+=")) {
            \u26037.setScorePoints(\u26037.getScorePoints() + \u26038.getScorePoints());
        } else if (\u26034.equals("-=")) {
            \u26037.setScorePoints(\u26037.getScorePoints() - \u26038.getScorePoints());
        } else if (\u26034.equals("*=")) {
            \u26037.setScorePoints(\u26037.getScorePoints() * \u26038.getScorePoints());
        } else if (\u26034.equals("/=")) {
            if (\u26038.getScorePoints() != 0) {
                \u26037.setScorePoints(\u26037.getScorePoints() / \u26038.getScorePoints());
            }
        } else if (\u26034.equals("%=")) {
            if (\u26038.getScorePoints() != 0) {
                \u26037.setScorePoints(\u26037.getScorePoints() % \u26038.getScorePoints());
            }
        } else if (\u26034.equals("=")) {
            \u26037.setScorePoints(\u26038.getScorePoints());
        } else if (\u26034.equals("<")) {
            \u26037.setScorePoints(Math.min(\u26037.getScorePoints(), \u26038.getScorePoints()));
        } else if (\u26034.equals(">")) {
            \u26037.setScorePoints(Math.max(\u26037.getScorePoints(), \u26038.getScorePoints()));
        } else if (\u26034.equals("><")) {
            int n2 = \u26037.getScorePoints();
            \u26037.setScorePoints(\u26038.getScorePoints());
            \u26038.setScorePoints(n2);
        } else {
            throw new CommandException("commands.scoreboard.players.operation.invalidOperation", \u26034);
        }
        CommandScoreboard.notifyOperators(iCommandSender2, (ICommand)this, "commands.scoreboard.players.operation.success", new Object[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray2, BlockPos blockPos) {
        String[] stringArray2;
        if (stringArray2.length == 1) {
            return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "objectives", "players", "teams");
        }
        if (stringArray2[0].equalsIgnoreCase("objectives")) {
            if (stringArray2.length == 2) {
                return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "list", "add", "remove", "setdisplay");
            }
            if (stringArray2[1].equalsIgnoreCase("add")) {
                if (stringArray2.length == 4) {
                    Set<String> set = IScoreObjectiveCriteria.INSTANCES.keySet();
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, set);
                }
            } else if (stringArray2[1].equalsIgnoreCase("remove")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(false));
                }
            } else if (stringArray2[1].equalsIgnoreCase("setdisplay")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, Scoreboard.getDisplaySlotStrings());
                }
                if (stringArray2.length == 4) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(false));
                }
            }
        } else if (stringArray2[0].equalsIgnoreCase("players")) {
            if (stringArray2.length == 2) {
                return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "set", "add", "remove", "reset", "list", "enable", "test", "operation");
            }
            if (stringArray2[1].equalsIgnoreCase("set") || stringArray2[1].equalsIgnoreCase("add") || stringArray2[1].equalsIgnoreCase("remove") || stringArray2[1].equalsIgnoreCase("reset")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
                }
                if (stringArray2.length == 4) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(true));
                }
            } else if (stringArray2[1].equalsIgnoreCase("enable")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
                }
                if (stringArray2.length == 4) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_175782_e());
                }
            } else if (stringArray2[1].equalsIgnoreCase("list") || stringArray2[1].equalsIgnoreCase("test")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.getScoreboard().getObjectiveNames());
                }
                if (stringArray2.length == 4 && stringArray2[1].equalsIgnoreCase("test")) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(false));
                }
            } else if (stringArray2[1].equalsIgnoreCase("operation")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.getScoreboard().getObjectiveNames());
                }
                if (stringArray2.length == 4) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(true));
                }
                if (stringArray2.length == 5) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><");
                }
                if (stringArray2.length == 6) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
                }
                if (stringArray2.length == 7) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.func_147184_a(false));
                }
            }
        } else if (stringArray2[0].equalsIgnoreCase("teams")) {
            if (stringArray2.length == 2) {
                return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "add", "remove", "join", "leave", "empty", "list", "option");
            }
            if (stringArray2[1].equalsIgnoreCase("join")) {
                if (stringArray2.length == 3) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.getScoreboard().getTeamNames());
                }
                if (stringArray2.length >= 4) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
                }
            } else {
                if (stringArray2[1].equalsIgnoreCase("leave")) {
                    return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, MinecraftServer.getServer().getAllUsernames());
                }
                if (stringArray2[1].equalsIgnoreCase("empty") || stringArray2[1].equalsIgnoreCase("list") || stringArray2[1].equalsIgnoreCase("remove")) {
                    if (stringArray2.length == 3) {
                        return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.getScoreboard().getTeamNames());
                    }
                } else if (stringArray2[1].equalsIgnoreCase("option")) {
                    if (stringArray2.length == 3) {
                        return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, this.getScoreboard().getTeamNames());
                    }
                    if (stringArray2.length == 4) {
                        return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility");
                    }
                    if (stringArray2.length == 5) {
                        if (stringArray2[3].equalsIgnoreCase("color")) {
                            return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, EnumChatFormatting.getValidValues(true, false));
                        }
                        if (stringArray2[3].equalsIgnoreCase("nametagVisibility") || stringArray2[3].equalsIgnoreCase("deathMessageVisibility")) {
                            return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, Team.EnumVisible.func_178825_a());
                        }
                        if (stringArray2[3].equalsIgnoreCase("friendlyfire") || stringArray2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                            return CommandScoreboard.getListOfStringsMatchingLastWord(stringArray2, "true", "false");
                        }
                    }
                }
            }
        }
        return null;
    }

    protected List<String> func_147184_a(boolean bl) {
        Collection<ScoreObjective> collection = this.getScoreboard().getScoreObjectives();
        ArrayList \u26032 = Lists.newArrayList();
        for (ScoreObjective scoreObjective : collection) {
            if (bl && scoreObjective.getCriteria().isReadOnly()) continue;
            \u26032.add(scoreObjective.getName());
        }
        return \u26032;
    }

    protected List<String> func_175782_e() {
        Collection<ScoreObjective> collection = this.getScoreboard().getScoreObjectives();
        ArrayList \u26032 = Lists.newArrayList();
        for (ScoreObjective scoreObjective : collection) {
            if (scoreObjective.getCriteria() != IScoreObjectiveCriteria.TRIGGER) continue;
            \u26032.add(scoreObjective.getName());
        }
        return \u26032;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        if (stringArray[0].equalsIgnoreCase("players")) {
            if (stringArray.length > 1 && stringArray[1].equalsIgnoreCase("operation")) {
                return n == 2 || n == 5;
            }
            return n == 2;
        }
        if (stringArray[0].equalsIgnoreCase("teams")) {
            return n == 2;
        }
        return false;
    }
}

