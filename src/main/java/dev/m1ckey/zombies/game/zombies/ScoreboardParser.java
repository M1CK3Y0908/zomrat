package dev.m1ckey.zombies.game.zombies;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The scoreboard text grammar, extracted so it can be tested without Minecraft and reused by the
 * cached live service.
 *
 * <p>All four field grammars, the Chinese/English prefixes and the round/zombie number extraction are
 * preserved exactly. Player/gold lines are not parsed here yet - the HUD card that consumes them is
 * migrated in Phase 6, and it will read them from the same cached {@link GameInfo}.</p>
 */
public final class ScoreboardParser {

    private static final Pattern ROUND_PATTERN =
            Pattern.compile("(?i)(?:Round|回合|波次|第)\\s*[:：]?\\s*(\\d+)");
    private static final Pattern ZOMBIES_LEFT_PATTERN =
            Pattern.compile("(?:Zombies Left|剩余僵尸|剩余怪物|剩余)\\s*[:：]?\\s*(\\d+)");
    private static final Pattern DIFFICULTY_PREFIX =
            Pattern.compile("(?i)^(?:Difficulty|难度)\\s*[:：]\\s*");
    private static final Pattern TIME_PREFIX =
            Pattern.compile("(?i)^(?:Time|时间)\\s*[:：]\\s*");
    private static final Pattern AREA_PREFIX =
            Pattern.compile("(?i)^(?:Area|区域|地点|位置)\\s*[:：]\\s*");
    private static final Pattern KILLS_SPLIT =
            Pattern.compile("(?i)Kills:|击杀:|击杀数:|击杀：");
    private static final Pattern DIGITS = Pattern.compile("\\d+");

    private ScoreboardParser() {
    }

    /** Parses sidebar lines (already colour-stripped) into {@link GameInfo}. */
    public static GameInfo parseLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return GameInfo.EMPTY;
        }
        String round = "";
        String left = "";
        String difficulty = "";
        String time = "";
        String area = "";

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null) {
                continue;
            }
            String lower = line.toLowerCase(Locale.ROOT);

            Matcher roundMatcher = ROUND_PATTERN.matcher(line);
            if (roundMatcher.find()) {
                round = "Round " + roundMatcher.group(1);
            } else if (lower.startsWith("round ")) {
                round = line.trim();
            }

            Matcher leftMatcher = ZOMBIES_LEFT_PATTERN.matcher(line);
            if (leftMatcher.find()) {
                left = leftMatcher.group(1);
            } else if (line.startsWith("Zombies Left:")) {
                left = line.replace("Zombies Left:", "").trim();
            } else if (line.startsWith("剩余僵尸:") || line.startsWith("剩余僵尸：")) {
                left = line.replace("剩余僵尸:", "").replace("剩余僵尸：", "").trim();
            }

            if (lower.startsWith("difficulty:") || line.startsWith("难度:")
                    || line.startsWith("难度：")) {
                difficulty = DIFFICULTY_PREFIX.matcher(line).replaceFirst("").trim();
            }

            if (lower.startsWith("time:") || line.startsWith("时间:") || line.startsWith("时间：")) {
                String[] parts = KILLS_SPLIT.split(line);
                if (parts.length > 0) {
                    time = TIME_PREFIX.matcher(parts[0]).replaceFirst("").trim();
                }
            }

            if (lower.startsWith("area:") || line.startsWith("区域:") || line.startsWith("区域：")
                    || line.startsWith("地点:") || line.startsWith("地点：")) {
                area = AREA_PREFIX.matcher(line).replaceFirst("").trim();
            }
        }
        return new GameInfo(round, left, difficulty, time, area);
    }

    /** First integer in {@code text}, or -1. Used for the round text and the zombies-left field. */
    public static int firstNumber(String text) {
        if (text == null) {
            return -1;
        }
        Matcher matcher = DIGITS.matcher(text);
        return matcher.find() ? Integer.parseInt(matcher.group()) : -1;
    }
}
