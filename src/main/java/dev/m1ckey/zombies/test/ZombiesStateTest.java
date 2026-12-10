package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.game.EntityKind;
import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.GameInfo;
import dev.m1ckey.zombies.game.zombies.LastMobCache;
import dev.m1ckey.zombies.game.zombies.ScoreboardCache;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;
import dev.m1ckey.zombies.game.zombies.ZombiesSnapshot;
import dev.m1ckey.zombies.game.zombies.ZombiesStateTracker;
import dev.m1ckey.zombies.game.zombies.rule.MapRules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Phase 3b fixtures: the cached scoreboard and the state assembler, both Minecraft-free.
 *
 * <p>These pin the properties that make the new pipeline safe to switch over to: parsing happens on
 * change only, and the snapshot matches the legacy decision order (block signature, then room
 * override, then round fallback, with stale values latched when the text is missing).</p>
 */
public final class ZombiesStateTest {

    private static int passed;
    private static int failed;

    private ZombiesStateTest() {
    }

    public static void main(String[] args) {
        cacheReparsesOnlyOnChange();
        cacheCountsChanges();
        emptyInputs();
        simulatedFrameLoop();
        blockSignatureWins();
        infoMarksGameAndFields();
        roomOverridesBlockSignature();
        roundFallbackToAlien();
        staleValuesAreLatched();
        lastMobInsideSnapshot();
        snapshotMaxRounds();
        resetClearsLatches();

        System.out.println();
        System.out.println("zombies state: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ scoreboard cache

    private static void cacheReparsesOnlyOnChange() {
        ScoreboardCache cache = new ScoreboardCache();
        List<String> lines = Arrays.asList("Round 7", "Zombies Left: 12");
        GameInfo first = cache.update(lines);
        eq("cache: first parse", 1L, cache.parses());
        eq("cache: round", "Round 7", first.round());

        GameInfo second = cache.update(lines);
        eq("cache: same text is not reparsed", 1L, cache.parses());
        check("cache: same text returns the same instance", first == second);

        GameInfo third = cache.update(Arrays.asList("Round 8", "Zombies Left: 12"));
        eq("cache: changed text reparses", 2L, cache.parses());
        eq("cache: new round", "Round 8", third.round());
        eq("cache: poll count", 3L, cache.polls());
    }

    private static void cacheCountsChanges() {
        ScoreboardCache cache = new ScoreboardCache();
        cache.update(Collections.<String>emptyList());
        long afterEmpty = cache.changes();
        cache.update(Arrays.asList("Round 1"));
        check("cache: a real change is counted", cache.changes() > afterEmpty);
    }

    private static void emptyInputs() {
        ScoreboardCache cache = new ScoreboardCache();
        check("cache: empty list gives empty info", cache.update(new ArrayList<String>()).isEmpty());
        check("cache: null list gives empty info", cache.update(null).isEmpty());
    }

    /**
     * Simulates 3,600 frames (60 s at 60 FPS) with a sidebar that changes every 5 s.
     *
     * <p>This is the design-level comparison the audit called for (F-06): the legacy path parses four
     * times per frame, i.e. 14,400 parses for these 3,600 frames; the cache parses once per change.
     * It measures the cache, not the running client.</p>
     */
    private static void simulatedFrameLoop() {
        ScoreboardCache cache = new ScoreboardCache();
        int frames = 3600;
        int changeEvery = 300; // every 5 seconds at 60 FPS
        for (int frame = 0; frame < frames; frame++) {
            int round = 1 + frame / changeEvery;
            List<String> lines = Arrays.asList("Round " + round, "Zombies Left: " + (30 - round));
            cache.update(lines);
        }
        eq("sim: frames simulated", 3600L, cache.polls());
        eq("sim: parses equal to the number of changes", 12L, cache.parses());
        check("sim: vastly fewer parses than the legacy 4-per-frame path",
                cache.parses() * 100 < cache.polls());
    }

    // ------------------------------------------------------------------ state tracker

    private static void blockSignatureWins() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        ZombiesSnapshot snapshot = tracker.update(1L, ZombiesMap.DEAD_END, GameInfo.EMPTY,
                Collections.<EntitySnapshot>emptyList());
        check("state: block signature marks in-game", snapshot.inGame());
        eq("state: block signature map", ZombiesMap.DEAD_END, snapshot.map());
        eq("state: max rounds from map", 30, snapshot.maxRounds());
        eq("state: no info means zero round", 0, snapshot.round());
        eq("state: default difficulty", "Normal", snapshot.difficulty());
    }

    private static void infoMarksGameAndFields() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        GameInfo info = new GameInfo("Round 7", "12", "Hard", "3:46", "Gallery");
        ZombiesSnapshot snapshot = tracker.update(2L, ZombiesMap.UNKNOWN, info,
                Collections.<EntitySnapshot>emptyList());
        check("state: sidebar info marks in-game", snapshot.inGame());
        eq("state: round parsed", 7, snapshot.round());
        eq("state: zombies left parsed", 12, snapshot.zombiesLeft());
        eq("state: difficulty", "Hard", snapshot.difficulty());
        eq("state: time", "3:46", snapshot.time());
        eq("state: area", "Gallery", snapshot.area());
    }

    private static void roomOverridesBlockSignature() {
        Map<ZombiesMap, List<String>> aliases = new HashMap<ZombiesMap, List<String>>();
        aliases.put(ZombiesMap.BAD_BLOOD, Arrays.asList("Mansion", "豪宅"));
        MapRules.RoomMatcher matcher = MapRules.RoomMatcher.of(aliases, ZombiesMap.BAD_BLOOD);
        ZombiesStateTracker tracker = new ZombiesStateTracker(matcher);

        GameInfo info = new GameInfo("Round 12", "4", "Normal", "10:00", "Mansion");
        ZombiesSnapshot snapshot = tracker.update(3L, ZombiesMap.DEAD_END, info,
                Collections.<EntitySnapshot>emptyList());
        // Legacy behaviour: the room match overrides the block signature.
        eq("state: room overrides block signature", ZombiesMap.BAD_BLOOD, snapshot.map());
    }

    private static void roundFallbackToAlien() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        GameInfo info = new GameInfo("Round 40", "", "", "", "");
        ZombiesSnapshot snapshot = tracker.update(4L, ZombiesMap.UNKNOWN, info,
                Collections.<EntitySnapshot>emptyList());
        eq("state: round > 30 falls back to alien", ZombiesMap.ALIEN_ZOMRAT, snapshot.map());
        eq("state: alien max rounds", 105, snapshot.maxRounds());
    }

    private static void staleValuesAreLatched() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        tracker.update(5L, ZombiesMap.DEAD_END, new GameInfo("Round 9", "20", "", "", ""),
                Collections.<EntitySnapshot>emptyList());
        ZombiesSnapshot later = tracker.update(6L, ZombiesMap.DEAD_END, new GameInfo("", "", "", "", ""),
                Collections.<EntitySnapshot>emptyList());
        eq("state: unparsable round keeps the previous one", 9, later.round());
        eq("state: unparsable left keeps the previous one", 20, later.zombiesLeft());
    }

    private static void lastMobInsideSnapshot() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        List<EntitySnapshot> hostiles = Arrays.asList(mob(7), mob(8));
        GameInfo info = new GameInfo("Round 3", "1", "", "", "");
        ZombiesSnapshot snapshot = tracker.update(7L, ZombiesMap.DEAD_END, info, hostiles);
        check("state: last mob detected from the snapshot", snapshot.hasLastMob());
        eq("state: last mob id", 7, snapshot.lastMobEntityId());

        ZombiesStateTracker noMobs = new ZombiesStateTracker(null);
        ZombiesSnapshot empty = noMobs.update(8L, ZombiesMap.DEAD_END,
                new GameInfo("Round 3", "1", "", "", ""), Collections.<EntitySnapshot>emptyList());
        check("state: no last mob when the list is empty (B-01)", !empty.hasLastMob());
        eq("state: no last mob sentinel", LastMobCache.NONE, empty.lastMobEntityId());
    }

    private static void snapshotMaxRounds() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        eq("state: prison max rounds", 30,
                tracker.update(9L, ZombiesMap.PRISON, GameInfo.EMPTY,
                        Collections.<EntitySnapshot>emptyList()).maxRounds());
        ZombiesStateTracker lab = new ZombiesStateTracker(null);
        eq("state: lab max rounds", 40,
                lab.update(10L, ZombiesMap.THE_LAB, GameInfo.EMPTY,
                        Collections.<EntitySnapshot>emptyList()).maxRounds());
    }

    private static void resetClearsLatches() {
        ZombiesStateTracker tracker = new ZombiesStateTracker(null);
        tracker.update(11L, ZombiesMap.DEAD_END, new GameInfo("Round 9", "20", "", "", ""),
                Collections.<EntitySnapshot>emptyList());
        tracker.reset();
        ZombiesSnapshot after = tracker.update(12L, ZombiesMap.UNKNOWN, GameInfo.EMPTY,
                Collections.<EntitySnapshot>emptyList());
        check("state: reset clears in-game", !after.inGame());
        eq("state: reset clears round", 0, after.round());
    }

    // ------------------------------------------------------------------ helpers

    private static EntitySnapshot mob(int id) {
        return new EntitySnapshot(id, new UUID(0L, id), EntityKind.HOSTILE,
                0, 0, 0, 0, 0, 0, 0.6F, 1.8F, 20.0F, 20.0F, false, false);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean equal = expected == null ? actual == null : expected.equals(actual);
        if (equal) {
            passed++;
            System.out.println("  ok   " + name + (expected == null ? "" : " = " + expected));
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
