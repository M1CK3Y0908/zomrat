package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.game.EntityKind;
import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.EnemyClassification;
import dev.m1ckey.zombies.game.zombies.GameInfo;
import dev.m1ckey.zombies.game.zombies.LastMobCache;
import dev.m1ckey.zombies.game.zombies.ScoreboardParser;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;
import dev.m1ckey.zombies.game.zombies.rule.BossRules;
import dev.m1ckey.zombies.game.zombies.rule.EntitySignature;
import dev.m1ckey.zombies.game.zombies.rule.MapRules;
import dev.m1ckey.zombies.game.zombies.rule.RuleContext;
import dev.m1ckey.zombies.game.zombies.rule.SpecialEnemyRules;
import dev.m1ckey.zombies.game.zombies.rule.ThreatRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Regression fixtures for the preserved Zombies rule corpus (spec §07).
 *
 * <p>Runs without Minecraft: the rules, the scoreboard grammar, the map matcher and the last-mob
 * boundary are all pure. This is the suite that must stay green through Phases 3–7.</p>
 */
public final class ZombiesRulesTest {

    private static int passed;
    private static int failed;

    private ZombiesRulesTest() {
    }

    public static void main(String[] args) {
        bossCorpus();
        miniBossCorpus();
        specialEnemyCorpus();
        ruleOrderingQuirks();
        mapRules();
        roomMatcher();
        scoreboardParser();
        lastMobBoundaries();
        lastMobCaching();

        System.out.println();
        System.out.println("zombies rules: passed " + passed + ", failed " + failed);
        System.out.println("special rules in corpus: " + SpecialEnemyRules.ruleCount());
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ fixtures

    private static RuleContext ctx() {
        return new RuleContext();
    }

    private static RuleContext deadEnd() {
        RuleContext context = new RuleContext();
        context.resetRound(ZombiesMap.DEAD_END, 5);
        return context;
    }

    private static RuleContext prison(int round) {
        RuleContext context = new RuleContext();
        context.resetRound(ZombiesMap.PRISON, round);
        return context;
    }

    private static EntitySnapshot mob(int id, boolean dead) {
        return new EntitySnapshot(id, new UUID(0L, id), EntityKind.HOSTILE,
                0, 0, 0, 0, 0, 0, 0.6F, 1.8F, 20.0F, 20.0F, false, dead);
    }

    // ------------------------------------------------------------------ boss corpus

    private static void bossCorpus() {
        eq("boss: world ender EN", "WORLD_ENDER", BossRules.detect("World Ender", ctx()));
        eq("boss: world ender CN", "WORLD_ENDER", BossRules.detect("终焉灭世者", ctx()));
        eq("boss: bombie", "BOMBIE", BossRules.detect("Bombie", ctx()));
        eq("boss: li'l bombie is not a boss", null, BossRules.detect("Li'l Bombie", ctx()));
        eq("boss: inferno", "INFERNO", BossRules.detect("Inferno", ctx()));
        eq("boss: broodmother runs first in resolve order", "BROODMOTHER",
                BossRules.detect("Broodmother", ctx()));
        eq("boss: king slime", "KING_SLIME", BossRules.detect("King Slime", ctx()));
        eq("boss: wither", "WITHER", BossRules.detect("Wither", ctx()));
        eq("boss: wither skeleton is not a boss", null, BossRules.detect("Wither Skeleton", ctx()));
        eq("boss: herobrine", "HEROBRINE", BossRules.detect("Herobrine", ctx()));
        eq("boss: herobrine minion is not a boss", null, BossRules.detect("Herobrine's Minion", ctx()));
        eq("boss: warden", "THE_WARDEN", BossRules.detect("The Warden", ctx()));
        eq("boss: corrupted pigman", "CORRUPTED_PIGMAN", BossRules.detect("Corrupted Pigman", ctx()));
        // Legacy quirk preserved: the "corrupeted" typo exists only in the is-boss check, not in the
        // id resolution, so this name is recognised as a boss but resolves to UNKNOWN_BOSS.
        eq("boss: typo variant is a boss but has no id", BossRules.UNKNOWN_BOSS,
                BossRules.detect("Corrupeted Pigman", ctx()));
        eq("boss: angry prisoner", "ANGRY_PRISONER", BossRules.detect("Angry Prisoner", ctx()));
        eq("boss: angry prisoner minion is not a boss", null,
                BossRules.detect("Angry Prisoner Minion", ctx()));
        eq("boss: the old one", "THE_OLD_ONE", BossRules.detect("The Old One", ctx()));
        eq("boss: rainbow giant", "RAINBOW_GIANT", BossRules.detect("Rainbow Giant", ctx()));

        RuleContext giant = ctx();
        giant.signature = EntitySignature.GIANT_ZOMBIE;
        eq("boss: giant signature", "GIANT_BOSS", BossRules.detect("", giant));
        RuleContext wither = ctx();
        wither.signature = EntitySignature.WITHER;
        eq("boss: wither signature", "WITHER_BOSS", BossRules.detect("", wither));
        RuleContext slime = ctx();
        slime.signature = EntitySignature.SLIME;
        slime.bigSlime = true;
        eq("boss: big slime has no specific id", BossRules.UNKNOWN_BOSS, BossRules.detect("", slime));

        eq("boss: level world ender", ThreatLevel.INSTANT_FAIL, BossRules.levelOf("WORLD_ENDER"));
        eq("boss: level final boss", ThreatLevel.FINAL_BOSS, BossRules.levelOf("BROODMOTHER"));
        eq("boss: level normal boss", ThreatLevel.BOSS, BossRules.levelOf("INFERNO"));
    }

    private static void miniBossCorpus() {
        check("mini: lily", BossRules.isMiniBoss("Lily"));
        check("mini: lily CN", BossRules.isMiniBoss("莉莉"));
        check("mini: gertrude", BossRules.isMiniBoss("Gertrude"));
        check("mini: exact match only", !BossRules.isMiniBoss("Lilyx"));
        eq("mini: gertrude is critical", ThreatLevel.CRITICAL, BossRules.miniBossLevel("Gertrude"));
        eq("mini: lily is high", ThreatLevel.HIGH, BossRules.miniBossLevel("Lily"));
    }

    // ------------------------------------------------------------------ special enemies

    private static void specialEnemyCorpus() {
        RuleContext context = deadEnd();
        eq("special: ender zombie", "ENDER_ZOMBIE",
                id(SpecialEnemyRules.classify("Ender Zombie", context)));
        eq("special: ender zombie level", ThreatLevel.CRITICAL,
                SpecialEnemyRules.classify("Ender Zombie", context).level());

        RuleContext guardian = ctx();
        guardian.signature = EntitySignature.GUARDIAN;
        eq("special: guardian by signature", "GUARDIAN_ZOMBIE",
                id(SpecialEnemyRules.classify("", guardian)));

        eq("special: drowned wolf by name", "DROWNED_WOLF",
                id(SpecialEnemyRules.classify("Drowned Wolf", ctx())));
        RuleContext prisonWolf = prison(21);
        prisonWolf.signature = EntitySignature.WOLF;
        eq("special: drowned wolf by prison round gate", "DROWNED_WOLF",
                id(SpecialEnemyRules.classify("", prisonWolf)));

        RuleContext knight = prison(10);
        knight.diamondSword = true;
        eq("special: knight drowned by diamond sword", "KNIGHT_DROWNED",
                id(SpecialEnemyRules.classify("", knight)));

        RuleContext tank = prison(10);
        tank.ironOrChainArmor = true;
        tank.maxHealth = 40.0F;
        eq("special: tank zombie by armor and health", "TANK_ZOMBIE",
                id(SpecialEnemyRules.classify("", tank)));

        eq("special: nurse", "NURSE_ZOMBIE",
                id(SpecialEnemyRules.classify("Nurse Zombie", ctx())));
        RuleContext creeper = ctx();
        creeper.signature = EntitySignature.CREEPER;
        creeper.chargedCreeper = true;
        eq("special: charged creeper", "CHARGED_CREEPER",
                id(SpecialEnemyRules.classify("", creeper)));

        RuleContext shady = prison(5);
        shady.invisible = true; // legacy rule: invisible OR name keyword, gated on the map
        eq("special: shady skeleton on prison", "SHADY_SKELETON",
                id(SpecialEnemyRules.classify("", shady)));
        RuleContext alien = ctx();
        alien.resetRound(ZombiesMap.ALIEN_ZOMRAT, 5);
        alien.invisible = true;
        eq("special: sentinel on alien zomrat", "SENTINEL",
                id(SpecialEnemyRules.classify("", alien)));
        RuleContext invisible = ctx();
        invisible.invisible = true;
        ThreatRule invisibleRule = SpecialEnemyRules.classify("", invisible);
        eq("special: invisible default id", "INVISIBLE_ZOMBIE", id(invisibleRule));
        check("special: invisible rule hides the entity", !invisibleRule.isVisible());

        RuleContext baby = ctx();
        baby.baby = true;
        eq("special: baby zombie", "BABY_ZOMBIE", id(SpecialEnemyRules.classify("Baby Zombie", baby)));
        eq("special: li'l bombie", "LIL_BOMBIE", id(SpecialEnemyRules.classify("Li'l Bombie", baby)));
        eq("special: li'l bombie display name", "Li'l Bombie",
                SpecialEnemyRules.classify("Li'l Bombie", baby).displayName());
        eq("special: baby space blaster", "BABY_SPACE_BLASTER",
                id(SpecialEnemyRules.classify("Baby Space Blaster", baby)));

        RuleContext endermite = ctx();
        endermite.signature = EntitySignature.ENDERMITE;
        eq("special: endermite signature", "ENDERMITE", id(SpecialEnemyRules.classify("", endermite)));
        RuleContext silverfish = ctx();
        silverfish.signature = EntitySignature.SILVERFISH;
        eq("special: silverfish is medium", ThreatLevel.MEDIUM,
                SpecialEnemyRules.classify("", silverfish).level());

        eq("special: da bomb", "DA_BOMB", id(SpecialEnemyRules.classify("Da Bomb", ctx())));
        eq("special: bomb zombie", "BOMB_ZOMBIE", id(SpecialEnemyRules.classify("Bomb Zombie", ctx())));
        eq("special: blaze", "BLAZE", id(SpecialEnemyRules.classify("Blaze", ctx())));
        eq("special: witch", "WITCH", id(SpecialEnemyRules.classify("Witch", ctx())));

        RuleContext skelefish = deadEnd();
        skelefish.signature = EntitySignature.SKELETON;
        eq("special: skelefish on dead end", "SKELEFISH",
                id(SpecialEnemyRules.classify("", skelefish)));

        eq("special: werewolf", "WEREWOLF", id(SpecialEnemyRules.classify("Werewolf", ctx())));
        eq("special: zombie wolf", "ZOMBIE_WOLF", id(SpecialEnemyRules.classify("Zombie Wolf", ctx())));
        eq("special: ghast", "GHAST", id(SpecialEnemyRules.classify("Ghast", ctx())));
        eq("special: iron golem", "IRON_GOLEM", id(SpecialEnemyRules.classify("Iron Golem", ctx())));
        eq("special: giant", "GIANT", id(SpecialEnemyRules.classify("Giant", ctx())));

        eq("special: prison frost", "FROST_ZOMBIE", id(SpecialEnemyRules.classify("Frost", prison(5))));
        eq("special: prison king drowned", "KING_DROWNED",
                id(SpecialEnemyRules.classify("King Drowned", prison(5))));
        eq("special: prison murder pigman", "MURDER_PIGMAN",
                id(SpecialEnemyRules.classify("Murder Pigman", prison(5))));
        eq("special: prison murder zombie", "MURDER_ZOMBIE",
                id(SpecialEnemyRules.classify("Murder Zombie", prison(5))));
        eq("special: prison fly pigman", "FLY_PIGMAN",
                id(SpecialEnemyRules.classify("Fly Pigman", prison(5))));
        eq("special: prison drowned display", "Prison Drowned",
                SpecialEnemyRules.classify("Drowned", prison(5)).displayName());

        eq("special: empowered", "EMPOWERED_ZOMBIE", id(SpecialEnemyRules.classify("Empowered", ctx())));
        RuleContext slime = ctx();
        slime.signature = EntitySignature.SLIME;
        eq("special: slime", "SLIME", id(SpecialEnemyRules.classify("", slime)));
        eq("special: chagluglu", "CHAGLUGLU", id(SpecialEnemyRules.classify("Chagluglu", ctx())));
        eq("special: follower", "FOLLOWER", id(SpecialEnemyRules.classify("Follower", ctx())));
        eq("special: unknown entity does not match", null,
                id(SpecialEnemyRules.classify("Steve", ctx())));

        check("special: corpus has the full rule count (>= 55)", SpecialEnemyRules.ruleCount() >= 55);
        eq("special: classification of guardian", EnemyClassification.RANGED_ENEMY,
                SpecialEnemyRules.classify("", guardian).classification());
    }

    private static void ruleOrderingQuirks() {
        // inferno is a boss before it can ever be an INFERNO_PIGMAN; the rules keep both branches.
        check("order: inferno pigman unreachable through boss rules",
                BossRules.detect("Inferno Pigman", ctx()) != null);
        // A name containing "guard" must resolve to GUARD_ZOMBIE, not GUARDIAN (guardian comes first
        // only when the name contains "guardian").
        eq("order: guard zombie", "GUARD_ZOMBIE",
                id(SpecialEnemyRules.classify("Guard Zombie", ctx())));
        // "giant" is a HIGH special enemy, but a giant-signature boss is caught by BossRules first.
        RuleContext giant = ctx();
        giant.signature = EntitySignature.GIANT_ZOMBIE;
        eq("order: giant signature is a boss", "GIANT_BOSS", BossRules.detect("", giant));
    }

    // ------------------------------------------------------------------ maps

    private static void mapRules() {
        eq("map: wool carpet", ZombiesMap.ALIEN_ZOMRAT, MapRules.fromBlockName("tile.woolCarpet"));
        eq("map: stone bricks", ZombiesMap.BAD_BLOOD, MapRules.fromBlockName("tile.stonebricksmooth"));
        eq("map: cloth", ZombiesMap.DEAD_END, MapRules.fromBlockName("tile.cloth"));
        eq("map: stained clay", ZombiesMap.PRISON, MapRules.fromBlockName("tile.clayHardenedStained"));
        eq("map: air is the lab", ZombiesMap.THE_LAB, MapRules.fromBlockName("tile.air"));
        eq("map: unknown block", ZombiesMap.UNKNOWN, MapRules.fromBlockName("tile.dirt"));
        eq("map: unknown name", ZombiesMap.UNKNOWN, MapRules.fromBlockName(null));

        eq("map: round fallback above 30", ZombiesMap.ALIEN_ZOMRAT,
                MapRules.fromRound(31, ZombiesMap.UNKNOWN));
        eq("map: no fallback at 30", ZombiesMap.UNKNOWN, MapRules.fromRound(30, ZombiesMap.UNKNOWN));
        eq("map: known map is not overridden", ZombiesMap.PRISON,
                MapRules.fromRound(40, ZombiesMap.PRISON));
    }

    private static void roomMatcher() {
        Map<ZombiesMap, List<String>> aliases = new HashMap<ZombiesMap, List<String>>();
        aliases.put(ZombiesMap.DEAD_END, Arrays.asList("Gallery", "画廊"));
        aliases.put(ZombiesMap.BAD_BLOOD, Arrays.asList("Mansion", "豪宅"));
        MapRules.RoomMatcher matcher = MapRules.RoomMatcher.of(aliases,
                ZombiesMap.DEAD_END, ZombiesMap.BAD_BLOOD);

        eq("room: exact", ZombiesMap.DEAD_END, matcher.match("Gallery"));
        eq("room: case insensitive", ZombiesMap.DEAD_END, matcher.match("gallery"));
        eq("room: contains (legacy semantics)", ZombiesMap.DEAD_END, matcher.match("The Gallery"));
        eq("room: chinese alias", ZombiesMap.DEAD_END, matcher.match("画廊"));
        eq("room: second map", ZombiesMap.BAD_BLOOD, matcher.match("Mansion"));
        eq("room: no match", null, matcher.match("Nowhere"));
        eq("room: alias count", 4, matcher.aliasCount());
    }

    // ------------------------------------------------------------------ scoreboard

    private static void scoreboardParser() {
        GameInfo english = ScoreboardParser.parseLines(Arrays.asList(
                "Zombies Left: 12",
                "Round 7",
                "Difficulty: Normal",
                "Time: 3:46 Kills: 37",
                "Area: Gallery"));
        eq("scoreboard: round", "Round 7", english.round());
        eq("scoreboard: zombies left", "12", english.zombiesLeft());
        eq("scoreboard: difficulty", "Normal", english.difficulty());
        eq("scoreboard: time", "3:46", english.time());
        eq("scoreboard: area", "Gallery", english.area());

        GameInfo chinese = ScoreboardParser.parseLines(Arrays.asList(
                "剩余僵尸: 3",
                "回合: 12",
                "难度: 困难",
                "时间: 12:34 击杀: 5",
                "区域: 画廊"));
        eq("scoreboard: CN round", "Round 12", chinese.round());
        eq("scoreboard: CN zombies left", "3", chinese.zombiesLeft());
        eq("scoreboard: CN difficulty", "困难", chinese.difficulty());
        eq("scoreboard: CN time", "12:34", chinese.time());
        eq("scoreboard: CN area", "画廊", chinese.area());

        eq("scoreboard: first number of round text", 7, ScoreboardParser.firstNumber("Round 7"));
        eq("scoreboard: first number missing", -1, ScoreboardParser.firstNumber("Round"));
        check("scoreboard: empty lines give empty info", ScoreboardParser.parseLines(
                new ArrayList<String>()).isEmpty());
        check("scoreboard: equality is value based", english.equals(
                ScoreboardParser.parseLines(Arrays.asList(
                        "Zombies Left: 12", "Round 7", "Difficulty: Normal",
                        "Time: 3:46 Kills: 37", "Area: Gallery"))));
    }

    // ------------------------------------------------------------------ last mob (spec §03-I)

    private static void lastMobBoundaries() {
        // The audit's confirmed crash: empty list + zombiesLeft == 1 threw IndexOutOfBoundsException.
        eqCached("lastmob: zero hostiles, zombiesLeft=1", 0, null,
                Arrays.<EntitySnapshot>asList(), 1);
        eqCached("lastmob: zero hostiles, zombiesLeft=0", 1, null,
                Arrays.<EntitySnapshot>asList(), 0);
        eqCached("lastmob: zero hostiles, zombiesLeft=2", 2, null,
                Arrays.<EntitySnapshot>asList(), 2);

        eqCached("lastmob: one hostile", 3, 7, Arrays.asList(mob(7, false)), 0);
        eqCached("lastmob: one hostile, zombiesLeft=1", 4, 7, Arrays.asList(mob(7, false)), 1);

        eqCached("lastmob: two hostiles, zombiesLeft=1 -> first", 5, 7,
                Arrays.asList(mob(7, false), mob(8, false)), 1);
        eqCached("lastmob: two hostiles, zombiesLeft=2 -> none", 6, null,
                Arrays.asList(mob(7, false), mob(8, false)), 2);
        eqCached("lastmob: two hostiles, zombiesLeft=0 -> none", 7, null,
                Arrays.asList(mob(7, false), mob(8, false)), 0);

        eqCached("lastmob: three hostiles -> none", 8, null,
                Arrays.asList(mob(7, false), mob(8, false), mob(9, false)), 1);
        eqCached("lastmob: dead hostiles ignored", 9, 7,
                Arrays.asList(mob(7, false), mob(8, true)), 0);
        eqCached("lastmob: all dead -> none", 10, null,
                Arrays.asList(mob(7, true), mob(8, true)), 1);
    }

    private static void lastMobCaching() {
        LastMobCache cache = new LastMobCache();
        List<EntitySnapshot> hostiles = Arrays.asList(mob(7, false));
        cache.update(100L, hostiles, 0);
        eq("lastmob: cached id", 7, cache.lastMobEntityId());
        check("lastmob: isLastMob matches the cached entity", cache.isLastMob(7));
        check("lastmob: isLastMob rejects others", !cache.isLastMob(8));

        // Same tick: must not recompute (the list changed, the result must not change).
        cache.update(100L, Arrays.asList(mob(8, false)), 0);
        eq("lastmob: recomputes only on a new tick", 7, cache.lastMobEntityId());

        cache.update(101L, Arrays.asList(mob(8, false)), 0);
        eq("lastmob: recomputes on the next tick", 8, cache.lastMobEntityId());
        eq("lastmob: candidate count", 1, cache.candidateCount());

        LastMobCache empty = new LastMobCache();
        eq("lastmob: uninitialised id is NONE", LastMobCache.NONE, empty.lastMobEntityId());
        check("lastmob: uninitialised isLastMob is false", !empty.isLastMob(7));
    }

    // ------------------------------------------------------------------ assertions

    private static String id(ThreatRule rule) {
        return rule == null ? null : rule.id();
    }

    private static void eqCached(String name, long tick, Integer expectedId,
                                 List<EntitySnapshot> hostiles, int zombiesLeft) {
        LastMobCache cache = new LastMobCache();
        cache.update(tick, hostiles, zombiesLeft);
        int actual = cache.lastMobEntityId();
        Integer boxed = actual == LastMobCache.NONE ? null : Integer.valueOf(actual);
        eq(name, expectedId, boxed);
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
