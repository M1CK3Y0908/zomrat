package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.game.EntityKind;
import dev.m1ckey.zombies.game.EntitySignature;
import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.EnemyClassification;
import dev.m1ckey.zombies.game.zombies.ThreatInstance;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombieTracker;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Fixtures for persistent boss/threat tracking.
 *
 * <p>The two audit findings this closes are behavioural, so they are pinned explicitly:</p>
 * <ul>
 *   <li><b>B-02</b> - the legacy code cleared and rebuilt boss state every frame, so the World Ender
 *       kill window always read ~5 s. Here {@code activeTicks} must grow monotonically and the
 *       window must shrink.</li>
 *   <li><b>Z-1</b> - {@code healthPercent} was never assigned; here it must be computed.</li>
 * </ul>
 */
public final class ZombieTrackerTest {

    private static int passed;
    private static int failed;

    private ZombieTrackerTest() {
    }

    public static void main(String[] args) {
        worldEnderWindowGrows();
        healthPercentComputed();
        removalOnDisappearance();
        removalOnDeath();
        nameFormattingStripped();
        miniBossAndSpecialClassification();
        orderingByThreat();
        nonThreatsIgnored();
        reacquisitionResetsLifetime();

        System.out.println();
        System.out.println("zombie tracker: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ B-02

    private static void worldEnderWindowGrows() {
        ZombieTracker tracker = new ZombieTracker();
        List<EntitySnapshot> hostiles = Collections.singletonList(
                hostile(101, "World Ender", EntitySignature.OTHER, 1000.0F, 1000.0F));

        List<ThreatInstance> first = tracker.update(100L, ZombiesMap.DEAD_END, 30, hostiles, 0, 0, 0);
        eq("boss: tracked", 1, first.size());
        ThreatInstance boss = first.get(0);
        eq("boss: id resolved", "WORLD_ENDER", boss.ruleId());
        eq("boss: threat", ThreatLevel.INSTANT_FAIL, boss.threat());
        eq("boss: first seen tick", 100L, boss.firstSeenTick());
        eq("boss: active ticks at first sighting", 0L, boss.activeTicks());
        eq("boss: kill window starts at 100", 100L, boss.remainingKillWindowTicks());

        List<ThreatInstance> later = tracker.update(150L, ZombiesMap.DEAD_END, 30, hostiles, 0, 0, 0);
        ThreatInstance aged = later.get(0);
        eq("boss: active ticks grow across ticks (B-02)", 50L, aged.activeTicks());
        eq("boss: kill window shrinks (B-02)", 50L, aged.remainingKillWindowTicks());

        List<ThreatInstance> expired = tracker.update(400L, ZombiesMap.DEAD_END, 30, hostiles, 0, 0, 0);
        eq("boss: kill window never negative", 0L, expired.get(0).remainingKillWindowTicks());
        eq("boss: first seen is stable", 100L, expired.get(0).firstSeenTick());
        eq("boss: last seen advances", 400L, expired.get(0).lastSeenTick());
    }

    // ------------------------------------------------------------------ Z-1

    private static void healthPercentComputed() {
        ZombieTracker tracker = new ZombieTracker();
        tracker.update(1L, ZombiesMap.PRISON, 12, Collections.singletonList(
                hostile(7, "Tank Zombie", EntitySignature.ZOMBIE, 250.0F, 500.0F)), 0, 0, 0);
        ThreatInstance tank = tracker.update(2L, ZombiesMap.PRISON, 12, Collections.singletonList(
                hostile(7, "Tank Zombie", EntitySignature.ZOMBIE, 250.0F, 500.0F)), 0, 0, 0).get(0);
        eq("health: percent computed (Z-1)", 50.0F, tank.healthPercent());
        eq("health: current", 250.0F, tank.health());
        eq("health: max", 500.0F, tank.maxHealth());

        ZombieTracker unknownMax = new ZombieTracker();
        ThreatInstance noMax = unknownMax.update(3L, ZombiesMap.PRISON, 12,
                Collections.singletonList(
                        hostile(8, "Tank Zombie", EntitySignature.ZOMBIE, 10.0F, 0.0F)), 0, 0, 0).get(0);
        eq("health: zero max does not divide by zero", 0.0F, noMax.healthPercent());
    }

    // ------------------------------------------------------------------ lifecycle

    private static void removalOnDisappearance() {
        ZombieTracker tracker = new ZombieTracker();
        List<EntitySnapshot> hostiles = Collections.singletonList(
                hostile(9, "Nurse Zombie", EntitySignature.ZOMBIE, 20.0F, 20.0F));
        eq("lifecycle: tracked while present", 1,
                tracker.update(10L, ZombiesMap.DEAD_END, 5, hostiles, 0, 0, 0).size());
        eq("lifecycle: removed when gone", 0,
                tracker.update(11L, ZombiesMap.DEAD_END, 5,
                        Collections.<EntitySnapshot>emptyList(), 0, 0, 0).size());
        eq("lifecycle: registry cleaned", 0, tracker.trackedCount());
    }

    private static void removalOnDeath() {
        ZombieTracker tracker = new ZombieTracker();
        EntitySnapshot dead = hostile(11, "Nurse Zombie", EntitySignature.ZOMBIE, 20.0F, 20.0F, true);
        eq("lifecycle: dead entity never tracked", 0,
                tracker.update(12L, ZombiesMap.DEAD_END, 5,
                        Collections.singletonList(dead), 0, 0, 0).size());
    }

    private static void nameFormattingStripped() {
        ZombieTracker tracker = new ZombieTracker();
        List<ThreatInstance> tracked = tracker.update(13L, ZombiesMap.DEAD_END, 5,
                Collections.singletonList(hostile(12, "\u00a7cWorld Ender\u00a7r",
                        EntitySignature.OTHER, 1000.0F, 1000.0F)), 0, 0, 0);
        eq("name: formatting codes stripped before matching", "WORLD_ENDER", tracked.get(0).ruleId());
        eq("name: display name cleaned", "World Ender", tracked.get(0).displayName());
    }

    private static void miniBossAndSpecialClassification() {
        ZombieTracker tracker = new ZombieTracker();
        List<EntitySnapshot> hostiles = Arrays.asList(
                hostile(20, "Lily", EntitySignature.OTHER, 100.0F, 100.0F),
                hostile(21, "Gertrude", EntitySignature.OTHER, 100.0F, 100.0F),
                hostile(22, "Nurse Zombie", EntitySignature.ZOMBIE, 40.0F, 40.0F));
        List<ThreatInstance> tracked = tracker.update(14L, ZombiesMap.DEAD_END, 8, hostiles, 0, 0, 0);
        eq("classification: three tracked", 3, tracked.size());
        // ORDER: Gertrude (CRITICAL) > Nurse (CRITICAL, same priority, closer/first) > Lily (HIGH)
        ThreatInstance gertrude = find(tracked, 21);
        ThreatInstance lily = find(tracked, 20);
        ThreatInstance nurse = find(tracked, 22);
        eq("classification: mini-boss type", EnemyClassification.MINI_BOSS, lily.classification());
        eq("classification: lily is high", ThreatLevel.HIGH, lily.threat());
        eq("classification: gertrude is critical", ThreatLevel.CRITICAL, gertrude.threat());
        eq("classification: nurse is a special enemy", EnemyClassification.SPECIAL_ENEMY,
                nurse.classification());
        check("classification: mini-boss is not a boss", !lily.isBoss());
    }

    private static void orderingByThreat() {
        ZombieTracker tracker = new ZombieTracker();
        List<EntitySnapshot> hostiles = Arrays.asList(
                hostile(30, "Blaze", EntitySignature.BLAZE, 20.0F, 20.0F),
                hostile(31, "Broodmother", EntitySignature.OTHER, 500.0F, 500.0F),
                hostile(32, "World Ender", EntitySignature.OTHER, 1000.0F, 1000.0F));
        List<ThreatInstance> tracked = tracker.update(15L, ZombiesMap.DEAD_END, 20, hostiles, 0, 0, 0);
        eq("ordering: strongest first", "WORLD_ENDER", tracked.get(0).ruleId());
        eq("ordering: final boss before high", "BROODMOTHER", tracked.get(1).ruleId());
        eq("ordering: high last", "BLAZE", tracked.get(2).ruleId());
    }

    private static void nonThreatsIgnored() {
        ZombieTracker tracker = new ZombieTracker();
        // NB: "Steve" is deliberately NOT used here - it is a legacy Bad Blood mini-boss name.
        List<EntitySnapshot> hostiles = Arrays.asList(
                hostile(40, "Bob", EntitySignature.OTHER, 20.0F, 20.0F),
                hostile(41, "", EntitySignature.ZOMBIE, 20.0F, 20.0F));
        eq("filter: unknown names are not tracked", 0,
                tracker.update(16L, ZombiesMap.DEAD_END, 2, hostiles, 0, 0, 0).size());

        // ... and the mini-boss names the corpus does know are tracked.
        eq("filter: Steve is a known mini-boss", 1,
                tracker.update(17L, ZombiesMap.BAD_BLOOD, 3, Collections.singletonList(
                        hostile(42, "Steve", EntitySignature.OTHER, 100.0F, 100.0F)), 0, 0, 0).size());
    }

    private static void reacquisitionResetsLifetime() {
        ZombieTracker tracker = new ZombieTracker();
        List<EntitySnapshot> hostiles = Collections.singletonList(
                hostile(50, "World Ender", EntitySignature.OTHER, 1000.0F, 1000.0F));
        tracker.update(1000L, ZombiesMap.DEAD_END, 30, hostiles, 0, 0, 0);
        tracker.update(1010L, ZombiesMap.DEAD_END, 30, Collections.<EntitySnapshot>emptyList(), 0, 0, 0);
        ThreatInstance again = tracker.update(1020L, ZombiesMap.DEAD_END, 30, hostiles, 0, 0, 0).get(0);
        eq("lifecycle: re-acquisition starts a new lifetime", 1020L, again.firstSeenTick());
        eq("lifecycle: re-acquired window is full again", 100L, again.remainingKillWindowTicks());
    }

    // ------------------------------------------------------------------ helpers

    private static ThreatInstance find(List<ThreatInstance> list, int entityId) {
        for (ThreatInstance instance : list) {
            if (instance.entityId() == entityId) {
                return instance;
            }
        }
        return null;
    }

    private static EntitySnapshot hostile(int id, String name, EntitySignature signature,
                                          float health, float maxHealth) {
        return hostile(id, name, signature, health, maxHealth, false);
    }

    private static EntitySnapshot hostile(int id, String name, EntitySignature signature,
                                          float health, float maxHealth, boolean dead) {
        return new EntitySnapshot(id, new UUID(0L, id), EntityKind.HOSTILE, signature, name,
                0, 64, 0, 0, 64, 0, 0.6F, 1.8F, health, maxHealth, false, dead,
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
            System.out.println("  ok   " + name + (expected == null ? "" : " = " + expected));
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
