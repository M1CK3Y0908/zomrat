/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

public class Score {
    public static final Comparator<Score> scoreComparator = new Comparator<Score>(){

        @Override
        public int compare(Score score, Score score2) {
            if (score.getScorePoints() > score2.getScorePoints()) {
                return 1;
            }
            if (score.getScorePoints() < score2.getScorePoints()) {
                return -1;
            }
            return score2.getPlayerName().compareToIgnoreCase(score.getPlayerName());
        }

        @Override
        public /* synthetic */ int compare(Object object, Object object2) {
            return this.compare((Score)object, (Score)object2);
        }
    };
    private final Scoreboard theScoreboard;
    private final ScoreObjective theScoreObjective;
    private final String scorePlayerName;
    private int scorePoints;
    private boolean locked;
    private boolean forceUpdate;

    public Score(Scoreboard scoreboard, ScoreObjective scoreObjective, String string) {
        this.theScoreboard = scoreboard;
        this.theScoreObjective = scoreObjective;
        this.scorePlayerName = string;
        this.forceUpdate = true;
    }

    public void increseScore(int n) {
        if (this.theScoreObjective.getCriteria().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }
        this.setScorePoints(this.getScorePoints() + n);
    }

    public void decreaseScore(int n) {
        if (this.theScoreObjective.getCriteria().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }
        this.setScorePoints(this.getScorePoints() - n);
    }

    public void func_96648_a() {
        if (this.theScoreObjective.getCriteria().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }
        this.increseScore(1);
    }

    public int getScorePoints() {
        return this.scorePoints;
    }

    public void setScorePoints(int n) {
        \u2603 = this.scorePoints;
        this.scorePoints = n;
        if (\u2603 != n || this.forceUpdate) {
            this.forceUpdate = false;
            this.getScoreScoreboard().func_96536_a(this);
        }
    }

    public ScoreObjective getObjective() {
        return this.theScoreObjective;
    }

    public String getPlayerName() {
        return this.scorePlayerName;
    }

    public Scoreboard getScoreScoreboard() {
        return this.theScoreboard;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean bl) {
        this.locked = bl;
    }

    public void func_96651_a(List<EntityPlayer> list) {
        this.setScorePoints(this.theScoreObjective.getCriteria().setScore(list));
    }
}

