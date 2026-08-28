package arcadium.clientother.util;

import arcadium.clientother.util.text.TextSanitizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
        public String goldText; // "1,111" or "DEAD" / "阵亡"
        public int kills; // from ping
    }

    private static final Pattern ROUND_PATTERN = Pattern.compile("(?i)(?:Round|回合|波次|第)\\s*[:：]?\\s*(\\d+)");
    private static final Pattern ZOMBIES_LEFT_PATTERN = Pattern.compile("(?:Zombies Left|剩余僵尸|剩余怪物|剩余)\\s*[:：]?\\s*(\\d+)");

    public static GameInfo parse() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return null;

        Scoreboard scoreboard = mc.theWorld.getScoreboard();
        if (scoreboard == null) return null;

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
        
        String rawTitle = objective.getDisplayName();
        String title = TextSanitizer.stripColorAndClean(rawTitle).toUpperCase();
        boolean isZombies = arcadium.clientother.zombies.util.LanguageUtils.isZombiesTitle(title)
                || title.contains("ZOMBIES") || title.contains("僵尸") || title.contains("殭屍") || title.contains("ZOMBIE")
                || arcadium.clientother.zombies.util.LanguageUtils.getMap() != arcadium.clientother.zombies.data.ZombiesMap.UNKNOWN;
        if (!isZombies) {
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
            String cleanLine = TextSanitizer.stripColorAndClean(line);
            if (!cleanLine.isEmpty()) {
                lines.add(cleanLine);
            }
        }

        for (String line : lines) {
            // 1. Round 解析 (中英文兼容: "Round 7", "回合: 7", "第 7 波", "第 7 回合")
            Matcher roundMatcher = ROUND_PATTERN.matcher(line);
            if (roundMatcher.find()) {
                info.round = "Round " + roundMatcher.group(1);
            } else if (line.toLowerCase().startsWith("round ")) {
                info.round = TextSanitizer.clean(line);
            }

            // 2. Zombies Left 解析 (中英文兼容: "Zombies Left: 2", "剩余僵尸: 2", "剩余怪物: 2")
            Matcher zlMatcher = ZOMBIES_LEFT_PATTERN.matcher(line);
            if (zlMatcher.find()) {
                info.zombiesLeft = zlMatcher.group(1);
            } else if (line.startsWith("Zombies Left:")) {
                info.zombiesLeft = TextSanitizer.clean(line.replace("Zombies Left:", ""));
            } else if (line.startsWith("剩余僵尸:") || line.startsWith("剩余僵尸：")) {
                info.zombiesLeft = TextSanitizer.clean(line.replace("剩余僵尸:", "").replace("剩余僵尸：", ""));
            }

            // 3. 难度解析
            if (line.toLowerCase().startsWith("difficulty:") || line.startsWith("难度:") || line.startsWith("难度：")) {
                info.difficulty = TextSanitizer.clean(line.replaceAll("(?i)^(?:Difficulty|难度)\\s*[:：]\\s*", ""));
            }

            // 4. 时间与击杀解析
            if (line.toLowerCase().startsWith("time:") || line.startsWith("时间:") || line.startsWith("时间：")) {
                // "Time: 3:46 Kills: 37" 或 "时间: 3:46 击杀: 37"
                String[] parts = line.split("(?i)Kills:|击杀:|击杀数:|击杀：");
                if (parts.length > 0) {
                    info.time = TextSanitizer.clean(parts[0].replaceAll("(?i)^(?:Time|时间)\\s*[:：]\\s*", ""));
                }
            }

            // 5. 区域解析
            if (line.toLowerCase().startsWith("area:") || line.startsWith("区域:") || line.startsWith("区域：") || line.startsWith("地点:") || line.startsWith("地点：")) {
                info.area = TextSanitizer.clean(line.replaceAll("(?i)^(?:Area|区域|地点|位置)\\s*[:：]\\s*", ""));
            }

            // 6. 玩家金币/状态解析 (如 "Lyn_210714: 1,111" 或 "PlayerName: DEAD" / "阵亡")
            if (line.contains(":") || line.contains("：")) {
                String[] parts = line.split("[:：]", 2);
                if (parts.length == 2) {
                    String pName = TextSanitizer.clean(parts[0]);
                    String pGold = TextSanitizer.clean(parts[1]);
                    // 排除非玩家行的键名
                    if (!pName.isEmpty() && !pName.contains(" ") && !isNonPlayerKeyword(pName)) {
                        PlayerInfo p = new PlayerInfo();
                        p.name = pName;
                        p.goldText = pGold;
                        info.players.add(p);
                    }
                }
            }
        }

        // 7. 从 TAB 列表中获取精确击杀数
        NetHandlerPlayClient netHandler = mc.getNetHandler();
        if (netHandler != null) {
            ScoreObjective tabObjective = scoreboard.getObjectiveInDisplaySlot(0); // 0 为 TAB 列表
            for (PlayerInfo p : info.players) {
                NetworkPlayerInfo npi = netHandler.getPlayerInfo(p.name);
                if (npi != null && tabObjective != null) {
                    Score score = scoreboard.getValueFromObjective(npi.getGameProfile().getName(), tabObjective);
                    p.kills = (score != null) ? score.getScorePoints() : 0;
                } else {
                    p.kills = 0;
                }
            }
        }

        return info;
    }

    private static boolean isNonPlayerKeyword(String key) {
        String lower = key.toLowerCase();
        return lower.equals("round") || lower.equals("回合") || lower.equals("波次")
                || lower.equals("zombies left") || lower.equals("剩余僵尸") || lower.equals("剩余怪物")
                || lower.equals("difficulty") || lower.equals("难度")
                || lower.equals("time") || lower.equals("时间")
                || lower.equals("kills") || lower.equals("击杀")
                || lower.equals("area") || lower.equals("区域") || lower.equals("地点") || lower.equals("位置")
                || lower.equals("map") || lower.equals("地图")
                || lower.equals("server") || lower.equals("服务器")
                || lower.contains("hypixel");
    }
}
