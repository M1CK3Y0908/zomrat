/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardSaveData;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard
extends Scoreboard {
    private final MinecraftServer scoreboardMCServer;
    private final Set<ScoreObjective> field_96553_b = Sets.newHashSet();
    private ScoreboardSaveData scoreboardSaveData;

    public ServerScoreboard(MinecraftServer minecraftServer) {
        this.scoreboardMCServer = minecraftServer;
    }

    @Override
    public void func_96536_a(Score score) {
        super.func_96536_a(score);
        if (this.field_96553_b.contains(score.getObjective())) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(score));
        }
        this.markSaveDataDirty();
    }

    @Override
    public void func_96516_a(String string) {
        super.func_96516_a(string);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(string));
        this.markSaveDataDirty();
    }

    @Override
    public void func_178820_a(String string, ScoreObjective scoreObjective) {
        super.func_178820_a(string, scoreObjective);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(string, scoreObjective));
        this.markSaveDataDirty();
    }

    @Override
    public void setObjectiveInDisplaySlot(int n, ScoreObjective scoreObjective) {
        \u2603 = this.getObjectiveInDisplaySlot(n);
        super.setObjectiveInDisplaySlot(n, scoreObjective);
        if (\u2603 != scoreObjective && \u2603 != null) {
            if (this.func_96552_h(\u2603) > 0) {
                this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(n, scoreObjective));
            } else {
                this.sendDisplaySlotRemovalPackets(\u2603);
            }
        }
        if (scoreObjective != null) {
            if (this.field_96553_b.contains(scoreObjective)) {
                this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(n, scoreObjective));
            } else {
                this.func_96549_e(scoreObjective);
            }
        }
        this.markSaveDataDirty();
    }

    @Override
    public boolean addPlayerToTeam(String string, String string2) {
        if (super.addPlayerToTeam(string, string2)) {
            ScorePlayerTeam scorePlayerTeam = this.getTeam(string2);
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, Arrays.asList(string), 3));
            this.markSaveDataDirty();
            return true;
        }
        return false;
    }

    @Override
    public void removePlayerFromTeam(String string, ScorePlayerTeam scorePlayerTeam) {
        super.removePlayerFromTeam(string, scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, Arrays.asList(string), 4));
        this.markSaveDataDirty();
    }

    @Override
    public void onScoreObjectiveAdded(ScoreObjective scoreObjective) {
        super.onScoreObjectiveAdded(scoreObjective);
        this.markSaveDataDirty();
    }

    @Override
    public void onObjectiveDisplayNameChanged(ScoreObjective scoreObjective) {
        super.onObjectiveDisplayNameChanged(scoreObjective);
        if (this.field_96553_b.contains(scoreObjective)) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3BPacketScoreboardObjective(scoreObjective, 2));
        }
        this.markSaveDataDirty();
    }

    @Override
    public void onScoreObjectiveRemoved(ScoreObjective scoreObjective) {
        super.onScoreObjectiveRemoved(scoreObjective);
        if (this.field_96553_b.contains(scoreObjective)) {
            this.sendDisplaySlotRemovalPackets(scoreObjective);
        }
        this.markSaveDataDirty();
    }

    @Override
    public void broadcastTeamCreated(ScorePlayerTeam scorePlayerTeam) {
        super.broadcastTeamCreated(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 0));
        this.markSaveDataDirty();
    }

    @Override
    public void sendTeamUpdate(ScorePlayerTeam scorePlayerTeam) {
        super.sendTeamUpdate(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 2));
        this.markSaveDataDirty();
    }

    @Override
    public void func_96513_c(ScorePlayerTeam scorePlayerTeam) {
        super.func_96513_c(scorePlayerTeam);
        this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(scorePlayerTeam, 1));
        this.markSaveDataDirty();
    }

    public void func_96547_a(ScoreboardSaveData scoreboardSaveData) {
        this.scoreboardSaveData = scoreboardSaveData;
    }

    protected void markSaveDataDirty() {
        if (this.scoreboardSaveData != null) {
            this.scoreboardSaveData.markDirty();
        }
    }

    public List<Packet> func_96550_d(ScoreObjective scoreObjective2) {
        ScoreObjective scoreObjective2;
        ArrayList arrayList = Lists.newArrayList();
        arrayList.add(new S3BPacketScoreboardObjective(scoreObjective2, 0));
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective2) continue;
            arrayList.add(new S3DPacketDisplayScoreboard(i, scoreObjective2));
        }
        for (Score \u26032 : this.getSortedScores(scoreObjective2)) {
            arrayList.add(new S3CPacketUpdateScore(\u26032));
        }
        return arrayList;
    }

    public void func_96549_e(ScoreObjective scoreObjective2) {
        ScoreObjective scoreObjective2;
        List<Packet> list = this.func_96550_d(scoreObjective2);
        for (EntityPlayerMP entityPlayerMP : this.scoreboardMCServer.getConfigurationManager().getPlayerList()) {
            for (Packet packet : list) {
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
        }
        this.field_96553_b.add(scoreObjective2);
    }

    public List<Packet> func_96548_f(ScoreObjective scoreObjective) {
        ArrayList arrayList = Lists.newArrayList();
        arrayList.add(new S3BPacketScoreboardObjective(scoreObjective, 1));
        for (int i = 0; i < 19; ++i) {
            if (this.getObjectiveInDisplaySlot(i) != scoreObjective) continue;
            arrayList.add(new S3DPacketDisplayScoreboard(i, scoreObjective));
        }
        return arrayList;
    }

    public void sendDisplaySlotRemovalPackets(ScoreObjective scoreObjective2) {
        ScoreObjective scoreObjective2;
        List<Packet> list = this.func_96548_f(scoreObjective2);
        for (EntityPlayerMP entityPlayerMP : this.scoreboardMCServer.getConfigurationManager().getPlayerList()) {
            for (Packet packet : list) {
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
        }
        this.field_96553_b.remove(scoreObjective2);
    }

    public int func_96552_h(ScoreObjective scoreObjective) {
        int n = 0;
        for (\u2603 = 0; \u2603 < 19; ++\u2603) {
            if (this.getObjectiveInDisplaySlot(\u2603) != scoreObjective) continue;
            ++n;
        }
        return n;
    }
}

