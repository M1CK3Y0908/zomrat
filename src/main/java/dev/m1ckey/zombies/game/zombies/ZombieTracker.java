package dev.m1ckey.zombies.game.zombies;

import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.rule.BossRules;
import dev.m1ckey.zombies.game.zombies.rule.RuleContext;
import dev.m1ckey.zombies.game.zombies.rule.SpecialEnemyRules;
import dev.m1ckey.zombies.game.zombies.rule.ThreatRule;
import dev.m1ckey.zombies.util.Text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent boss and threat tracking.
 *
 * <p>Rebuilds nothing per frame: entities are matched once per tick against the rule corpus and their
 * records are kept keyed by entity id, so first-seen tick, lifetime and health history survive
 * (fixes B-02 and Z-1). Records vanish when the entity disappears, dies, or stops matching.</p>
 *
 * <p>Pure: the live adapter feeds it {@link EntitySnapshot}s.</p>
 */
public final class ZombieTracker {

    private static final Comparator<ThreatInstance> ORDER = new Comparator<ThreatInstance>() {
        @Override
        public int compare(ThreatInstance left, ThreatInstance right) {
            int byThreat = Integer.compare(right.threat().priority(), left.threat().priority());
            if (byThreat != 0) {
                return byThreat;
            }
            return Double.compare(left.distanceSq(), right.distanceSq());
        }
    };

    private final Map<Integer, Record> active = new LinkedHashMap<Integer, Record>();
    private final RuleContext context = new RuleContext();

    /**
     * Recomputes the tracked set.
     *
     * @param tick     client tick
     * @param map      current map (gates rules such as the Prison threat block)
     * @param round    current round (gates rules such as Drowned Wolf)
     * @param hostiles hostile snapshots from the entity tracker
     * @param playerX  player position, for distance
     * @return immutable list, strongest threat first
     */
    public List<ThreatInstance> update(long tick, ZombiesMap map, int round,
                                       List<EntitySnapshot> hostiles,
                                       double playerX, double playerY, double playerZ) {
        this.context.resetRound(map, round);
        for (Record record : this.active.values()) {
            record.seenThisTick = false;
        }

        if (hostiles != null) {
            for (int i = 0; i < hostiles.size(); i++) {
                EntitySnapshot snapshot = hostiles.get(i);
                if (snapshot == null || snapshot.isDead()) {
                    continue;
                }
                Classified classified = classify(snapshot);
                if (classified == null) {
                    continue;
                }
                Record record = this.active.get(snapshot.entityId());
                if (record == null) {
                    record = new Record(snapshot.entityId());
                    this.active.put(snapshot.entityId(), record);
                }
                record.seenThisTick = true;
                record.apply(snapshot, classified, tick, playerX, playerY, playerZ);
            }
        }

        Iterator<Map.Entry<Integer, Record>> iterator = this.active.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().getValue().seenThisTick) {
                iterator.remove();
            }
        }

        if (this.active.isEmpty()) {
            return Collections.emptyList();
        }
        List<ThreatInstance> out = new ArrayList<ThreatInstance>(this.active.size());
        for (Record record : this.active.values()) {
            out.add(record.toInstance());
        }
        Collections.sort(out, ORDER);
        return Collections.unmodifiableList(out);
    }

    /** Runs the corpus for one snapshot; null when the entity is not a boss or threat. */
    private Classified classify(EntitySnapshot snapshot) {
        String name = Text.stripFormatting(snapshot.name());
        this.context.resetEntity(snapshot.signature(), snapshot.maxHealth(), snapshot.isInvisible(),
                snapshot.isBaby(), snapshot.isChargedCreeper(), snapshot.hasDiamondSword(),
                snapshot.hasIronOrChainArmor());
        this.context.bigSlime = snapshot.isBigSlime();

        String bossId = BossRules.detect(name, this.context);
        if (bossId != null) {
            ThreatLevel level = BossRules.levelOf(bossId);
            EnemyClassification classification = level == ThreatLevel.FINAL_BOSS
                    ? EnemyClassification.FINAL_BOSS
                    : EnemyClassification.BOSS;
            return new Classified(bossId, name.isEmpty() ? bossId : name, level, classification, true, true);
        }
        if (BossRules.isMiniBoss(name)) {
            return new Classified(name.toUpperCase(java.util.Locale.ROOT), name,
                    BossRules.miniBossLevel(name), EnemyClassification.MINI_BOSS, true, false);
        }
        ThreatRule rule = SpecialEnemyRules.classify(name, this.context);
        if (rule == null) {
            return null;
        }
        return new Classified(rule.id(), rule.displayName(), rule.level(), rule.classification(),
                rule.isVisible(), false);
    }

    public int trackedCount() {
        return this.active.size();
    }

    public void reset() {
        this.active.clear();
    }

    /** Result of one classification pass. */
    private static final class Classified {
        final String id;
        final String displayName;
        final ThreatLevel level;
        final EnemyClassification classification;
        final boolean visible;
        final boolean boss;

        Classified(String id, String displayName, ThreatLevel level,
                   EnemyClassification classification, boolean visible, boolean boss) {
            this.id = id;
            this.displayName = displayName;
            this.level = level;
            this.classification = classification;
            this.visible = visible;
            this.boss = boss;
        }
    }

    /** Mutable persistent record; only copied into a {@link ThreatInstance} on publication. */
    private static final class Record {
        final int entityId;
        boolean seenThisTick;
        String ruleId = "";
        String displayName = "";
        ThreatLevel threat = ThreatLevel.LOW;
        EnemyClassification classification = EnemyClassification.NORMAL_ENEMY;
        boolean visible = true;
        boolean boss;
        dev.m1ckey.zombies.game.EntitySignature signature = dev.m1ckey.zombies.game.EntitySignature.OTHER;
        long firstSeenTick = -1L;
        long lastSeenTick;
        float health;
        float maxHealth;
        double posX;
        double posY;
        double posZ;
        double distanceSq;

        Record(int entityId) {
            this.entityId = entityId;
        }

        void apply(EntitySnapshot snapshot, Classified classified, long tick,
                   double playerX, double playerY, double playerZ) {
            if (this.firstSeenTick < 0L) {
                this.firstSeenTick = tick;
            }
            this.lastSeenTick = tick;
            this.ruleId = classified.id;
            this.displayName = classified.displayName;
            this.threat = classified.level;
            this.classification = classified.classification;
            this.visible = classified.visible;
            this.boss = classified.boss;
            this.signature = snapshot.signature();
            this.health = snapshot.health();
            this.maxHealth = snapshot.maxHealth();
            this.posX = snapshot.posX();
            this.posY = snapshot.posY();
            this.posZ = snapshot.posZ();
            this.distanceSq = snapshot.distanceSqTo(playerX, playerY, playerZ);
        }

        ThreatInstance toInstance() {
            return new ThreatInstance(this.entityId, this.ruleId, this.displayName, this.threat,
                    this.classification, this.visible, this.boss, this.signature,
                    this.firstSeenTick, this.lastSeenTick, this.lastSeenTick - this.firstSeenTick,
                    this.health, this.maxHealth, this.posX, this.posY, this.posZ, this.distanceSq);
        }
    }
}
