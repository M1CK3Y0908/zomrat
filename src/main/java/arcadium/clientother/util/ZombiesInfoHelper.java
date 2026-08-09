package arcadium.clientother.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ZombiesInfoHelper {
    public static class GameInfo {
        public String round = "";
        public String zombiesLeft = "";
        public String difficulty = "";
        public String time = "";
        public String area = "";
        public List<PlayerInfo> players = new ArrayList<>();
    }

    public static class PlayerInfo {
        public String name;
        public String goldText; // "1,111" or "DEAD"
        public int kills; // from ping
    }

    public static GameInfo parse() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return null;

        Scoreboard scoreboard = mc.theWorld.getScoreboard();
        ScoreObjective objective = null;
        ScorePlayerTeam team = scoreboard.getPlayersTeam(mc.thePlayer.getName());
        
        if (team != null) {
            int i = team.getChatFormat().getColorIndex();
            if (i >= 0) {
                objective = scoreboard.getObjectiveInDisplaySlot(3 + i);
            }
        }
        if (objective == null) {
            objective = scoreboard.getObjectiveInDisplaySlot(1);
        }
        
        if (objective == null) return null;
        
        String title = objective.getDisplayName();
        if (!net.minecraft.util.StringUtils.stripControlCodes(title).contains("ZOMBIES")) {
            return null; // Not playing zombies
        }

        GameInfo info = new GameInfo();
        Collection<Score> scores = scoreboard.getSortedScores(objective);
        List<Score> list = new ArrayList<>();
        for (Score score : scores) {
            if (score.getPlayerName() != null && !score.getPlayerName().startsWith("#")) {
                list.add(score);
            }
        }
        
        if (list.size() > 15) {
            scores = new ArrayList<>(list.subList(list.size() - 15, list.size()));
        } else {
            scores = list;
        }

        List<String> lines = new ArrayList<>();
        for (Score score : scores) {
            ScorePlayerTeam scoreTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            String line = ScorePlayerTeam.formatPlayerName(scoreTeam, score.getPlayerName());
            String cleanLine = net.minecraft.util.StringUtils.stripControlCodes(line);
            cleanLine = cleanLine.replaceAll("[^\\x20-\\x7E]", "").trim();
            lines.add(cleanLine);
        }

        // Parse from bottom to top or top to bottom
        // Looking at the image:
        // Round 7
        // Zombies Left: 2
        //
        // Tzi_YLXCI_07_25: DEAD
        // Lyn_210714: 1,111
        // scuba8775: 1,132
        // DLG1235Uxuyi: 1,351
        // 
        // Difficulty: Normal
        // Time: 3:46 Kills: 37
        // Area: Park Entrance
        
        for (String line : lines) {
            if (line.startsWith("Round ")) info.round = line;
            else if (line.startsWith("Zombies Left:")) info.zombiesLeft = line.replace("Zombies Left:", "").trim();
            else if (line.startsWith("Difficulty:")) info.difficulty = line.replace("Difficulty:", "").trim();
            else if (line.startsWith("Time:")) {
                // Time: 3:46 Kills: 37
                String[] parts = line.split("Kills:");
                if (parts.length > 1) {
                    info.time = parts[0].replace("Time:", "").trim();
                }
            }
            else if (line.startsWith("Area:")) info.area = line.replace("Area:", "").trim();
            else if (line.contains(":")) {
                // Might be a player line like "Lyn_210714: 1,111"
                String[] parts = line.split(":");
                if (parts.length == 2 && !parts[0].contains(" ")) {
                    PlayerInfo p = new PlayerInfo();
                    p.name = parts[0].trim();
                    p.goldText = parts[1].trim();
                    info.players.add(p);
                }
            }
        }

        // Get kills from TAB list objective score
        NetHandlerPlayClient netHandler = mc.getNetHandler();
        if (netHandler != null) {
            ScoreObjective tabObjective = scoreboard.getObjectiveInDisplaySlot(0); // 0 is list
            for (PlayerInfo p : info.players) {
                NetworkPlayerInfo npi = netHandler.getPlayerInfo(p.name);
                if (npi != null) {
                    if (tabObjective != null) {
                        Score score = scoreboard.getValueFromObjective(npi.getGameProfile().getName(), tabObjective);
                        if (score != null) {
                            p.kills = score.getScorePoints();
                        } else {
                            p.kills = 0;
                        }
                    } else {
                        p.kills = 0;
                    }
                } else {
                    p.kills = 0;
                }
            }
        }

        return info;
    }
}
