/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.scoreboard;

import java.util.Collection;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldSavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardSaveData
extends WorldSavedData {
    private static final Logger logger = LogManager.getLogger();
    private Scoreboard theScoreboard;
    private NBTTagCompound delayedInitNbt;

    public ScoreboardSaveData() {
        this("scoreboard");
    }

    public ScoreboardSaveData(String string) {
        super(string);
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.theScoreboard = scoreboard;
        if (this.delayedInitNbt != null) {
            this.readFromNBT(this.delayedInitNbt);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        if (this.theScoreboard == null) {
            this.delayedInitNbt = nBTTagCompound;
            return;
        }
        this.readObjectives(nBTTagCompound.getTagList("Objectives", 10));
        this.readScores(nBTTagCompound.getTagList("PlayerScores", 10));
        if (nBTTagCompound.hasKey("DisplaySlots", 10)) {
            this.readDisplayConfig(nBTTagCompound.getCompoundTag("DisplaySlots"));
        }
        if (nBTTagCompound.hasKey("Teams", 9)) {
            this.readTeams(nBTTagCompound.getTagList("Teams", 10));
        }
    }

    protected void readTeams(NBTTagList nBTTagList) {
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(i);
            String \u26032 = nBTTagCompound.getString("Name");
            if (\u26032.length() > 16) {
                \u26032 = \u26032.substring(0, 16);
            }
            ScorePlayerTeam \u26033 = this.theScoreboard.createTeam(\u26032);
            String \u26034 = nBTTagCompound.getString("DisplayName");
            if (\u26034.length() > 32) {
                \u26034 = \u26034.substring(0, 32);
            }
            \u26033.setTeamName(\u26034);
            if (nBTTagCompound.hasKey("TeamColor", 8)) {
                \u26033.setChatFormat(EnumChatFormatting.getValueByName(nBTTagCompound.getString("TeamColor")));
            }
            \u26033.setNamePrefix(nBTTagCompound.getString("Prefix"));
            \u26033.setNameSuffix(nBTTagCompound.getString("Suffix"));
            if (nBTTagCompound.hasKey("AllowFriendlyFire", 99)) {
                \u26033.setAllowFriendlyFire(nBTTagCompound.getBoolean("AllowFriendlyFire"));
            }
            if (nBTTagCompound.hasKey("SeeFriendlyInvisibles", 99)) {
                \u26033.setSeeFriendlyInvisiblesEnabled(nBTTagCompound.getBoolean("SeeFriendlyInvisibles"));
            }
            if (nBTTagCompound.hasKey("NameTagVisibility", 8) && (\u2603 = Team.EnumVisible.func_178824_a(nBTTagCompound.getString("NameTagVisibility"))) != null) {
                \u26033.setNameTagVisibility(\u2603);
            }
            if (nBTTagCompound.hasKey("DeathMessageVisibility", 8) && (\u2603 = Team.EnumVisible.func_178824_a(nBTTagCompound.getString("DeathMessageVisibility"))) != null) {
                \u26033.setDeathMessageVisibility(\u2603);
            }
            this.func_96502_a(\u26033, nBTTagCompound.getTagList("Players", 8));
        }
    }

    protected void func_96502_a(ScorePlayerTeam scorePlayerTeam, NBTTagList nBTTagList) {
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            this.theScoreboard.addPlayerToTeam(nBTTagList.getStringTagAt(i), scorePlayerTeam.getRegisteredName());
        }
    }

    protected void readDisplayConfig(NBTTagCompound nBTTagCompound) {
        for (int i = 0; i < 19; ++i) {
            if (!nBTTagCompound.hasKey("slot_" + i, 8)) continue;
            String string = nBTTagCompound.getString("slot_" + i);
            ScoreObjective \u26032 = this.theScoreboard.getObjective(string);
            this.theScoreboard.setObjectiveInDisplaySlot(i, \u26032);
        }
    }

    protected void readObjectives(NBTTagList nBTTagList) {
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(i);
            IScoreObjectiveCriteria \u26032 = IScoreObjectiveCriteria.INSTANCES.get(nBTTagCompound.getString("CriteriaName"));
            if (\u26032 == null) continue;
            String \u26033 = nBTTagCompound.getString("Name");
            if (\u26033.length() > 16) {
                \u26033 = \u26033.substring(0, 16);
            }
            ScoreObjective \u26034 = this.theScoreboard.addScoreObjective(\u26033, \u26032);
            \u26034.setDisplayName(nBTTagCompound.getString("DisplayName"));
            \u26034.setRenderType(IScoreObjectiveCriteria.EnumRenderType.func_178795_a(nBTTagCompound.getString("RenderType")));
        }
    }

    protected void readScores(NBTTagList nBTTagList) {
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(i);
            ScoreObjective \u26032 = this.theScoreboard.getObjective(nBTTagCompound.getString("Objective"));
            String \u26033 = nBTTagCompound.getString("Name");
            if (\u26033.length() > 40) {
                \u26033 = \u26033.substring(0, 40);
            }
            Score \u26034 = this.theScoreboard.getValueFromObjective(\u26033, \u26032);
            \u26034.setScorePoints(nBTTagCompound.getInteger("Score"));
            if (!nBTTagCompound.hasKey("Locked")) continue;
            \u26034.setLocked(nBTTagCompound.getBoolean("Locked"));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound) {
        if (this.theScoreboard == null) {
            logger.warn("Tried to save scoreboard without having a scoreboard...");
            return;
        }
        nBTTagCompound.setTag("Objectives", this.objectivesToNbt());
        nBTTagCompound.setTag("PlayerScores", this.scoresToNbt());
        nBTTagCompound.setTag("Teams", this.func_96496_a());
        this.func_96497_d(nBTTagCompound);
    }

    protected NBTTagList func_96496_a() {
        NBTTagList nBTTagList = new NBTTagList();
        Collection<ScorePlayerTeam> \u26032 = this.theScoreboard.getTeams();
        for (ScorePlayerTeam scorePlayerTeam : \u26032) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setString("Name", scorePlayerTeam.getRegisteredName());
            nBTTagCompound.setString("DisplayName", scorePlayerTeam.getTeamName());
            if (scorePlayerTeam.getChatFormat().getColorIndex() >= 0) {
                nBTTagCompound.setString("TeamColor", scorePlayerTeam.getChatFormat().getFriendlyName());
            }
            nBTTagCompound.setString("Prefix", scorePlayerTeam.getColorPrefix());
            nBTTagCompound.setString("Suffix", scorePlayerTeam.getColorSuffix());
            nBTTagCompound.setBoolean("AllowFriendlyFire", scorePlayerTeam.getAllowFriendlyFire());
            nBTTagCompound.setBoolean("SeeFriendlyInvisibles", scorePlayerTeam.getSeeFriendlyInvisiblesEnabled());
            nBTTagCompound.setString("NameTagVisibility", scorePlayerTeam.getNameTagVisibility().internalName);
            nBTTagCompound.setString("DeathMessageVisibility", scorePlayerTeam.getDeathMessageVisibility().internalName);
            NBTTagList \u26033 = new NBTTagList();
            for (String string : scorePlayerTeam.getMembershipCollection()) {
                \u26033.appendTag(new NBTTagString(string));
            }
            nBTTagCompound.setTag("Players", \u26033);
            nBTTagList.appendTag(nBTTagCompound);
        }
        return nBTTagList;
    }

    protected void func_96497_d(NBTTagCompound nBTTagCompound) {
        \u2603 = new NBTTagCompound();
        boolean \u26032 = false;
        for (int i = 0; i < 19; ++i) {
            ScoreObjective scoreObjective = this.theScoreboard.getObjectiveInDisplaySlot(i);
            if (scoreObjective == null) continue;
            \u2603.setString("slot_" + i, scoreObjective.getName());
            \u26032 = true;
        }
        if (\u26032) {
            nBTTagCompound.setTag("DisplaySlots", \u2603);
        }
    }

    protected NBTTagList objectivesToNbt() {
        NBTTagList nBTTagList = new NBTTagList();
        Collection<ScoreObjective> \u26032 = this.theScoreboard.getScoreObjectives();
        for (ScoreObjective scoreObjective : \u26032) {
            if (scoreObjective.getCriteria() == null) continue;
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setString("Name", scoreObjective.getName());
            nBTTagCompound.setString("CriteriaName", scoreObjective.getCriteria().getName());
            nBTTagCompound.setString("DisplayName", scoreObjective.getDisplayName());
            nBTTagCompound.setString("RenderType", scoreObjective.getRenderType().func_178796_a());
            nBTTagList.appendTag(nBTTagCompound);
        }
        return nBTTagList;
    }

    protected NBTTagList scoresToNbt() {
        NBTTagList nBTTagList = new NBTTagList();
        Collection<Score> \u26032 = this.theScoreboard.getScores();
        for (Score score : \u26032) {
            if (score.getObjective() == null) continue;
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setString("Name", score.getPlayerName());
            nBTTagCompound.setString("Objective", score.getObjective().getName());
            nBTTagCompound.setInteger("Score", score.getScorePoints());
            nBTTagCompound.setBoolean("Locked", score.isLocked());
            nBTTagList.appendTag(nBTTagCompound);
        }
        return nBTTagList;
    }
}

