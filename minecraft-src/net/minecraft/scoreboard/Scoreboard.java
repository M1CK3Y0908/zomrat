/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;

public class Scoreboard {
    private final Map<String, ScoreObjective> scoreObjectives = Maps.newHashMap();
    private final Map<IScoreObjectiveCriteria, List<ScoreObjective>> scoreObjectiveCriterias = Maps.newHashMap();
    private final Map<String, Map<ScoreObjective, Score>> entitiesScoreObjectives = Maps.newHashMap();
    private final ScoreObjective[] objectiveDisplaySlots = new ScoreObjective[19];
    private final Map<String, ScorePlayerTeam> teams = Maps.newHashMap();
    private final Map<String, ScorePlayerTeam> teamMemberships = Maps.newHashMap();
    private static String[] field_178823_g = null;

    public ScoreObjective getObjective(String string) {
        return this.scoreObjectives.get(string);
    }

    public ScoreObjective addScoreObjective(String string, IScoreObjectiveCriteria iScoreObjectiveCriteria) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The objective name '" + string + "' is too long!");
        }
        ScoreObjective scoreObjective = this.getObjective(string);
        if (scoreObjective != null) {
            throw new IllegalArgumentException("An objective with the name '" + string + "' already exists!");
        }
        scoreObjective = new ScoreObjective(this, string, iScoreObjectiveCriteria);
        ArrayList \u26032 = this.scoreObjectiveCriterias.get(iScoreObjectiveCriteria);
        if (\u26032 == null) {
            \u26032 = Lists.newArrayList();
            this.scoreObjectiveCriterias.put(iScoreObjectiveCriteria, \u26032);
        }
        \u26032.add(scoreObjective);
        this.scoreObjectives.put(string, scoreObjective);
        this.onScoreObjectiveAdded(scoreObjective);
        return scoreObjective;
    }

    public Collection<ScoreObjective> getObjectivesFromCriteria(IScoreObjectiveCriteria iScoreObjectiveCriteria) {
        Collection collection = this.scoreObjectiveCriterias.get(iScoreObjectiveCriteria);
        return collection == null ? Lists.newArrayList() : Lists.newArrayList((Iterable)collection);
    }

    public boolean entityHasObjective(String string, ScoreObjective scoreObjective) {
        Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.get(string);
        if (map == null) {
            return false;
        }
        Score \u26032 = map.get(scoreObjective);
        return \u26032 != null;
    }

    public Score getValueFromObjective(String string, ScoreObjective scoreObjective) {
        Score score;
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }
        HashMap hashMap = this.entitiesScoreObjectives.get(string);
        if (hashMap == null) {
            hashMap = Maps.newHashMap();
            this.entitiesScoreObjectives.put(string, hashMap);
        }
        if ((score = (Score)hashMap.get(scoreObjective)) == null) {
            score = new Score(this, scoreObjective, string);
            hashMap.put(scoreObjective, score);
        }
        return score;
    }

    public Collection<Score> getSortedScores(ScoreObjective scoreObjective) {
        ArrayList arrayList = Lists.newArrayList();
        for (Map<ScoreObjective, Score> map : this.entitiesScoreObjectives.values()) {
            Score score = map.get(scoreObjective);
            if (score == null) continue;
            arrayList.add(score);
        }
        Collections.sort(arrayList, Score.scoreComparator);
        return arrayList;
    }

    public Collection<ScoreObjective> getScoreObjectives() {
        return this.scoreObjectives.values();
    }

    public Collection<String> getObjectiveNames() {
        return this.entitiesScoreObjectives.keySet();
    }

    public void removeObjectiveFromEntity(String string2, ScoreObjective scoreObjective) {
        if (scoreObjective == null) {
            Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.remove(string2);
            if (map != null) {
                this.func_96516_a(string2);
            }
        } else {
            String string2;
            Map<ScoreObjective, Score> \u26032 = this.entitiesScoreObjectives.get(string2);
            if (\u26032 != null) {
                Score score = \u26032.remove(scoreObjective);
                if (\u26032.size() < 1) {
                    Map<ScoreObjective, Score> map = this.entitiesScoreObjectives.remove(string2);
                    if (map != null) {
                        this.func_96516_a(string2);
                    }
                } else if (score != null) {
                    this.func_178820_a(string2, scoreObjective);
                }
            }
        }
    }

    public Collection<Score> getScores() {
        Collection<Map<ScoreObjective, Score>> collection = this.entitiesScoreObjectives.values();
        ArrayList \u26032 = Lists.newArrayList();
        for (Map<ScoreObjective, Score> map : collection) {
            \u26032.addAll(map.values());
        }
        return \u26032;
    }

    public Map<ScoreObjective, Score> getObjectivesForEntity(String string) {
        HashMap hashMap = this.entitiesScoreObjectives.get(string);
        if (hashMap == null) {
            hashMap = Maps.newHashMap();
        }
        return hashMap;
    }

    public void removeObjective(ScoreObjective scoreObjective2) {
        ScoreObjective scoreObjective2;
        this.scoreObjectives.remove(scoreObjective2.getName());
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective2) continue;
            this.setObjectiveInDisplaySlot(i, null);
        }
        List<ScoreObjective> \u26032 = this.scoreObjectiveCriterias.get(scoreObjective2.getCriteria());
        if (\u26032 != null) {
            \u26032.remove(scoreObjective2);
        }
        for (Map<ScoreObjective, Score> map : this.entitiesScoreObjectives.values()) {
            map.remove(scoreObjective2);
        }
        this.onScoreObjectiveRemoved(scoreObjective2);
    }

    public void setObjectiveInDisplaySlot(int n, ScoreObjective scoreObjective) {
        this.objectiveDisplaySlots[n] = scoreObjective;
    }

    public ScoreObjective getObjectiveInDisplaySlot(int n) {
        return this.objectiveDisplaySlots[n];
    }

    public ScorePlayerTeam getTeam(String string) {
        return this.teams.get(string);
    }

    public ScorePlayerTeam createTeam(String string) {
        if (string.length() > 16) {
            throw new IllegalArgumentException("The team name '" + string + "' is too long!");
        }
        ScorePlayerTeam scorePlayerTeam = this.getTeam(string);
        if (scorePlayerTeam != null) {
            throw new IllegalArgumentException("A team with the name '" + string + "' already exists!");
        }
        scorePlayerTeam = new ScorePlayerTeam(this, string);
        this.teams.put(string, scorePlayerTeam);
        this.broadcastTeamCreated(scorePlayerTeam);
        return scorePlayerTeam;
    }

    public void removeTeam(ScorePlayerTeam scorePlayerTeam2) {
        ScorePlayerTeam scorePlayerTeam2;
        this.teams.remove(scorePlayerTeam2.getRegisteredName());
        for (String string : scorePlayerTeam2.getMembershipCollection()) {
            this.teamMemberships.remove(string);
        }
        this.func_96513_c(scorePlayerTeam2);
    }

    public boolean addPlayerToTeam(String string, String string2) {
        if (string.length() > 40) {
            throw new IllegalArgumentException("The player name '" + string + "' is too long!");
        }
        if (!this.teams.containsKey(string2)) {
            return false;
        }
        ScorePlayerTeam scorePlayerTeam = this.getTeam(string2);
        if (this.getPlayersTeam(string) != null) {
            this.removePlayerFromTeams(string);
        }
        this.teamMemberships.put(string, scorePlayerTeam);
        scorePlayerTeam.getMembershipCollection().add(string);
        return true;
    }

    public boolean removePlayerFromTeams(String string) {
        ScorePlayerTeam scorePlayerTeam = this.getPlayersTeam(string);
        if (scorePlayerTeam != null) {
            this.removePlayerFromTeam(string, scorePlayerTeam);
            return true;
        }
        return false;
    }

    public void removePlayerFromTeam(String string, ScorePlayerTeam scorePlayerTeam) {
        if (this.getPlayersTeam(string) != scorePlayerTeam) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + scorePlayerTeam.getRegisteredName() + "'.");
        }
        this.teamMemberships.remove(string);
        scorePlayerTeam.getMembershipCollection().remove(string);
    }

    public Collection<String> getTeamNames() {
        return this.teams.keySet();
    }

    public Collection<ScorePlayerTeam> getTeams() {
        return this.teams.values();
    }

    public ScorePlayerTeam getPlayersTeam(String string) {
        return this.teamMemberships.get(string);
    }

    public void onScoreObjectiveAdded(ScoreObjective scoreObjective) {
    }

    public void onObjectiveDisplayNameChanged(ScoreObjective scoreObjective) {
    }

    public void onScoreObjectiveRemoved(ScoreObjective scoreObjective) {
    }

    public void func_96536_a(Score score) {
    }

    public void func_96516_a(String string) {
    }

    public void func_178820_a(String string, ScoreObjective scoreObjective) {
    }

    public void broadcastTeamCreated(ScorePlayerTeam scorePlayerTeam) {
    }

    public void sendTeamUpdate(ScorePlayerTeam scorePlayerTeam) {
    }

    public void func_96513_c(ScorePlayerTeam scorePlayerTeam) {
    }

    public static String getObjectiveDisplaySlot(int n) {
        switch (n) {
            case 0: {
                return "list";
            }
            case 1: {
                return "sidebar";
            }
            case 2: {
                return "belowName";
            }
        }
        if (n >= 3 && n <= 18 && (\u2603 = EnumChatFormatting.func_175744_a(n - 3)) != null && \u2603 != EnumChatFormatting.RESET) {
            return "sidebar.team." + \u2603.getFriendlyName();
        }
        return null;
    }

    public static int getObjectiveDisplaySlotNumber(String string) {
        if (string.equalsIgnoreCase("list")) {
            return 0;
        }
        if (string.equalsIgnoreCase("sidebar")) {
            return 1;
        }
        if (string.equalsIgnoreCase("belowName")) {
            return 2;
        }
        if (string.startsWith("sidebar.team.") && (\u2603 = EnumChatFormatting.getValueByName(\u2603 = string.substring("sidebar.team.".length()))) != null && \u2603.getColorIndex() >= 0) {
            return \u2603.getColorIndex() + 3;
        }
        return -1;
    }

    public static String[] getDisplaySlotStrings() {
        if (field_178823_g == null) {
            field_178823_g = new String[19];
            for (int i = 0; i < 19; ++i) {
                Scoreboard.field_178823_g[i] = Scoreboard.getObjectiveDisplaySlot(i);
            }
        }
        return field_178823_g;
    }

    public void func_181140_a(Entity entity) {
        if (entity == null || entity instanceof EntityPlayer || entity.isEntityAlive()) {
            return;
        }
        String string = entity.getUniqueID().toString();
        this.removeObjectiveFromEntity(string, null);
        this.removePlayerFromTeams(string);
    }
}

