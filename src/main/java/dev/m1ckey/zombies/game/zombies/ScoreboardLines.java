package dev.m1ckey.zombies.game.zombies;

import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Reads the sidebar into colour-stripped lines.
 *
 * <p>Mirrors the legacy collection logic exactly (team colour display slot first, then slot 1; at
 * most the last 15 non-{@code #} entries), but the buffer is reused and the caller decides how often
 * to poll. Parsing is not done here; {@link ScoreboardCache} owns that.</p>
 *
 * <p>Client thread only.</p>
 */
public final class ScoreboardLines {

    private static final int MAX_LINES = 15;

    private final List<Score> scoreBuffer = new ArrayList<Score>(MAX_LINES);
    private final List<String> lineBuffer = new ArrayList<String>(MAX_LINES);

    /**
     * @return the current sidebar lines; the returned list is reused, so callers must not retain it
     */
    public List<String> collect(Minecraft mc) {
        this.lineBuffer.clear();
        if (mc == null || mc.theWorld == null || mc.thePlayer == null) {
            return this.lineBuffer;
        }
        Scoreboard scoreboard = mc.theWorld.getScoreboard();
        if (scoreboard == null) {
            return this.lineBuffer;
        }
        ScoreObjective objective = null;
        ScorePlayerTeam team = scoreboard.getPlayersTeam(mc.thePlayer.getName());
        if (team != null) {
            int colourIndex = team.getChatFormat().getColorIndex();
            if (colourIndex >= 0) {
                objective = scoreboard.getObjectiveInDisplaySlot(3 + colourIndex);
            }
        }
        if (objective == null) {
            objective = scoreboard.getObjectiveInDisplaySlot(1);
        }
        if (objective == null) {
            return this.lineBuffer;
        }

        Collection<Score> scores = scoreboard.getSortedScores(objective);
        this.scoreBuffer.clear();
        for (Score score : scores) {
            String name = score.getPlayerName();
            if (name != null && !name.startsWith("#")) {
                this.scoreBuffer.add(score);
            }
        }
        int start = Math.max(0, this.scoreBuffer.size() - MAX_LINES);
        for (int i = start; i < this.scoreBuffer.size(); i++) {
            Score score = this.scoreBuffer.get(i);
            String name = score.getPlayerName();
            ScorePlayerTeam lineTeam = scoreboard.getPlayersTeam(name);
            String formatted = ScorePlayerTeam.formatPlayerName(lineTeam, name);
            String clean = StringUtils.stripControlCodes(formatted).trim();
            if (!clean.isEmpty()) {
                this.lineBuffer.add(clean);
            }
        }
        return this.lineBuffer;
    }

    public void clear() {
        this.scoreBuffer.clear();
        this.lineBuffer.clear();
    }
}
