package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.game.EntityKind;
import dev.m1ckey.zombies.game.EntitySignature;
import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.GameInfo;
import dev.m1ckey.zombies.game.zombies.ThreatInstance;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;
import dev.m1ckey.zombies.game.zombies.ZombiesSnapshot;
import dev.m1ckey.zombies.game.zombies.ZombiesStateTracker;
import dev.m1ckey.zombies.game.zombies.ZombieTracker;
import dev.m1ckey.zombies.game.zombies.rule.MapRules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * End-to-end fixture for the new game-data pipeline over a scripted timeline.
 *
 * <p>The unit suites check the pieces; this one checks that they compose: state tracker (scoreboard +
 * map + last mob) driving the persistent zombie tracker across ticks, including a boss lifetime, a
 * mid-session room change, and a world reset. It runs headless because every stage is Minecraft-free.</p>
 */
public final class ZombiesPipelineTest {

    private static int passed;
    private static int failed;

    private ZombiesPipelineTest() {
    }

    public static void main(String[] args) {
        MapRules.RoomMatcher rooms = roomMatcher();
        ZombiesStateTracker state = new ZombiesStateTracker(rooms);
        ZombieTracker threats = new ZombieTracker();

        // ---- ticks 1-19: Dead End round 1, a single zombie, no boss ----
        List<EntitySnapshot> oneZombie = Collections.singletonList(zombie(100));
        ZombiesSnapshot first = state.update(1L, ZombiesMap.DEAD_END, info("Round 1", "10"), oneZombie);
        check("pipeline: in game", first.inGame());
        eq("pipeline: map", ZombiesMap.DEAD_END, first.map());
        eq("pipeline: round", 1, first.round());
        eq("pipeline: zombies left", 10, first.zombiesLeft());
        eq("pipeline: last mob with a single hostile", 100, first.lastMobEntityId());
        eq("pipeline: no threats yet", 0,
                threats.update(1L, first.map(), first.round(), oneZombie, 0, 64, 0).size());

        // ---- tick 20: a World Ender plus two zombies ----
        List<EntitySnapshot> wave = Arrays.asList(
                boss(200, "World Ender", 1000.0F, 1000.0F),
                zombie(101),
                zombie(102));
        ZombiesSnapshot atSpawn = state.update(20L, ZombiesMap.DEAD_END, info("Round 1", "3"), wave);
        check("pipeline: last mob cleared with three hostiles", !atSpawn.hasLastMob());
        List<ThreatInstance> tracked = threats.update(20L, atSpawn.map(), atSpawn.round(), wave, 0, 64, 0);
        eq("pipeline: boss tracked", 1, tracked.size());
        eq("pipeline: boss id", "WORLD_ENDER", tracked.get(0).ruleId());
        eq("pipeline: boss threat", ThreatLevel.INSTANT_FAIL, tracked.get(0).threat());
        eq("pipeline: boss first seen", 20L, tracked.get(0).firstSeenTick());

        // ---- tick 25: the boss is still alive; the kill window narrowed ----
        List<EntitySnapshot> wave5 = Arrays.asList(
                boss(200, "World Ender", 500.0F, 1000.0F),
                zombie(101),
                zombie(102));
        ZombiesSnapshot at25 = state.update(25L, ZombiesMap.DEAD_END, info("Round 1", "3"), wave5);
        ThreatInstance aged = threats.update(25L, at25.map(), at25.round(), wave5, 0, 64, 0).get(0);
        eq("pipeline: boss lifetime grows", 5L, aged.activeTicks());
        eq("pipeline: kill window shrinks", 95L, aged.remainingKillWindowTicks());
        eq("pipeline: health percent", 50.0F, aged.healthPercent());

        // ---- tick 30: boss gone, one zombie left on the scoreboard ----
        List<EntitySnapshot> last = Collections.singletonList(zombie(102));
        ZombiesSnapshot at30 = state.update(30L, ZombiesMap.DEAD_END, info("Round 1", "1"), last);
        eq("pipeline: last mob returns", 102, at30.lastMobEntityId());
        eq("pipeline: boss removed when it disappears", 0,
                threats.update(30L, at30.map(), at30.round(), last, 0, 64, 0).size());

        // ---- tick 40: the room changes to Bad Blood; the room match overrides the block signature ----
        ZombiesSnapshot at40 = state.update(40L, ZombiesMap.DEAD_END, info("Round 12", "8", "Mansion"), last);
        eq("pipeline: room overrides the block signature", ZombiesMap.BAD_BLOOD, at40.map());
        eq("pipeline: round follows the scoreboard", 12, at40.round());

        // ---- round text disappears: the value is latched ----
        ZombiesSnapshot at41 = state.update(41L, ZombiesMap.BAD_BLOOD, new GameInfo("", "", "", "", "Mansion"), last);
        eq("pipeline: round latched", 12, at41.round());

        // ---- a nurse appears; it is a critical special enemy, not a boss ----
        List<EntitySnapshot> withNurse = Arrays.asList(zombie(102), named(300, "Nurse Zombie",
                EntitySignature.ZOMBIE, 40.0F, 40.0F));
        List<ThreatInstance> mixed = threats.update(42L, at41.map(), at41.round(), withNurse, 0, 64, 0);
        eq("pipeline: nurse tracked", 1, mixed.size());
        eq("pipeline: nurse classification", ThreatLevel.CRITICAL, mixed.get(0).threat());
        check("pipeline: nurse is not a boss", !mixed.get(0).isBoss());

        // ---- world reset clears both stages ----
        state.reset();
        threats.reset();
        ZombiesSnapshot afterReset = state.update(50L, ZombiesMap.UNKNOWN, GameInfo.EMPTY,
                new ArrayList<EntitySnapshot>());
        check("pipeline: reset leaves the game", !afterReset.inGame());
        eq("pipeline: reset clears the round", 0, afterReset.round());
        eq("pipeline: reset clears the tracker", 0, threats.trackedCount());

        System.out.println();
        System.out.println("zombies pipeline: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ helpers

    private static MapRules.RoomMatcher roomMatcher() {
        Map<ZombiesMap, List<String>> aliases = new HashMap<ZombiesMap, List<String>>();
        aliases.put(ZombiesMap.DEAD_END, Arrays.asList("Gallery", "画廊"));
        aliases.put(ZombiesMap.BAD_BLOOD, Arrays.asList("Mansion", "豪宅"));
        return MapRules.RoomMatcher.of(aliases, ZombiesMap.DEAD_END, ZombiesMap.BAD_BLOOD);
    }

    private static GameInfo info(String round, String left) {
        return info(round, left, "");
    }

    private static GameInfo info(String round, String left, String area) {
        return new GameInfo(round, left, "Normal", "1:00", area);
    }

    private static EntitySnapshot zombie(int id) {
        return new EntitySnapshot(id, new UUID(0L, id), EntityKind.HOSTILE, EntitySignature.ZOMBIE, "",
                0, 64, 0, 0, 64, 0, 0.6F, 1.8F, 20.0F, 20.0F, false, false,
                false, false, false, false, false);
    }

    private static EntitySnapshot boss(int id, String name, float health, float maxHealth) {
        return named(id, name, EntitySignature.OTHER, health, maxHealth);
    }

    private static EntitySnapshot named(int id, String name, EntitySignature signature,
                                        float health, float maxHealth) {
        return new EntitySnapshot(id, new UUID(0L, id), EntityKind.HOSTILE, signature, name,
                0, 64, 0, 0, 64, 0, 0.6F, 1.8F, health, maxHealth, false, false,
                false, false, false, false, false);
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
            System.out.println("  ok   " + name + " = " + actual);
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
