package dev.m1ckey.zombies.game.zombies;

import dev.m1ckey.zombies.core.Service;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.event.EventPriority;
import dev.m1ckey.zombies.event.Subscription;
import dev.m1ckey.zombies.event.events.TickEvent;
import dev.m1ckey.zombies.game.EntityTracker;
import dev.m1ckey.zombies.game.zombies.rule.MapRules;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the Zombies state once per client tick and publishes it as an immutable
 * {@link ZombiesSnapshot}.
 *
 * <p><b>Phase 3b is observation-only:</b> the legacy engine still drives the HUD, and this service
 * runs beside it, reading the same inputs and logging a parity line every 600 ticks. Only after that
 * parity is green does the render side switch to the snapshot (Phase 3c/4).</p>
 *
 * <p>Cost profile per tick: one block-state read, one sidebar poll (parse only on change), one
 * hostile-list pass for the last-mob cache. Compare with the legacy path, which parses the sidebar
 * four times per frame and scans entities several times per frame.</p>
 */
public final class ZombiesStateService implements Service {

    private static final int REPORT_INTERVAL_TICKS = 600;
    private static final BlockPos SIGNATURE_BLOCK = new BlockPos(0, 72, 12);

    private final EventBus bus;
    private final EntityTracker entityTracker;
    private final ScoreboardLines collector = new ScoreboardLines();
    private final ScoreboardCache cache = new ScoreboardCache();
    private final ZombiesStateTracker state;
    private final ZombieTracker zombieTracker = new ZombieTracker();

    private Subscription tickSubscription;
    private volatile ZombiesSnapshot snapshot = ZombiesSnapshot.NOT_IN_GAME;
    private volatile List<ThreatInstance> threats = java.util.Collections.emptyList();
    private long tick;
    private World lastWorld;
    private long parityChecks;
    private long parityMismatches;
    private String lastMismatch = "";

    public ZombiesStateService(EventBus bus, EntityTracker entityTracker) {
        this.bus = bus;
        this.entityTracker = entityTracker;
        this.state = new ZombiesStateTracker(buildRoomMatcher());
    }

    @Override
    public String name() {
        return "zombies-state";
    }

    @Override
    public byte order() {
        return 60;
    }

    @Override
    public void start() {
        this.tickSubscription = this.bus.subscribe(TickEvent.class, EventPriority.HIGH,
                event -> {
                    if (((TickEvent) event).isPre()) {
                        this.onTick();
                    }
                });
        System.out.println("[zombies] state service started (observation mode)");
    }

    @Override
    public void stop() {
        if (this.tickSubscription != null) {
            this.tickSubscription.close();
            this.tickSubscription = null;
        }
    }

    public ZombiesSnapshot snapshot() {
        return this.snapshot;
    }

    /** Bosses and threats tracked by the new pipeline, strongest first. Immutable. */
    public List<ThreatInstance> threats() {
        return this.threats;
    }

    public long parses() {
        return this.cache.parses();
    }

    public long polls() {
        return this.cache.polls();
    }

    public long parityChecks() {
        return this.parityChecks;
    }

    public long parityMismatches() {
        return this.parityMismatches;
    }

    private void onTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        this.tick++;
        if (mc.theWorld != this.lastWorld) {
            this.lastWorld = mc.theWorld;
            this.cache.reset();
            this.state.reset();
            this.zombieTracker.reset();
            this.threats = java.util.Collections.emptyList();
        }

        ZombiesMap blockMap = readBlockMap(mc);
        List<String> lines = this.collector.collect(mc);
        GameInfo info = this.cache.update(lines);
        List<dev.m1ckey.zombies.game.EntitySnapshot> hostiles = this.entityTracker.snapshot().hostiles();
        ZombiesSnapshot next = this.state.update(this.tick, blockMap, info, hostiles);
        this.snapshot = next;

        double playerX = mc.thePlayer == null ? 0.0 : mc.thePlayer.posX;
        double playerY = mc.thePlayer == null ? 0.0 : mc.thePlayer.posY;
        double playerZ = mc.thePlayer == null ? 0.0 : mc.thePlayer.posZ;
        this.threats = this.zombieTracker.update(this.tick, next.map(), next.round(), hostiles,
                playerX, playerY, playerZ);

        if (this.tick % REPORT_INTERVAL_TICKS == 0) {
            this.report(next);
            this.checkParity(next);
        }
    }

    private static ZombiesMap readBlockMap(Minecraft mc) {
        try {
            World world = mc.theWorld;
            if (world == null) {
                return ZombiesMap.UNKNOWN;
            }
            String name = world.getBlockState(SIGNATURE_BLOCK).getBlock().getUnlocalizedName();
            return MapRules.fromBlockName(name);
        } catch (Throwable problem) {
            return ZombiesMap.UNKNOWN;
        }
    }

    private void report(ZombiesSnapshot current) {
        String top = this.threats.isEmpty() ? "none" : this.threats.get(0).toString();
        System.out.println("[zombies] state: " + current
                + " polls=" + this.cache.polls() + " parses=" + this.cache.parses()
                + " changes=" + this.cache.changes()
                + " threats=" + this.threats.size() + " top=" + top
                + " lastMob=" + (current.hasLastMob() ? current.lastMobEntityId() : "none")
                + " parity=" + this.parityChecks + "/" + this.parityMismatches);
    }

    /**
     * Compares the snapshot with the legacy HUD data. This is the evidence that the new pipeline can
     * replace the old one; mismatches are logged with both values.
     */
    private void checkParity(ZombiesSnapshot current) {
        try {
            zomrat.clientother.zombies.data.ZombiesHudData legacy =
                    zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
            this.parityChecks++;
            boolean sameGame = current.inGame() == legacy.inZombiesGame;
            boolean sameMap = current.map().name().equals(legacy.map.name());
            boolean sameRound = current.round() == legacy.currentRound;
            boolean sameLeft = current.zombiesLeft() == legacy.zombiesLeft;
            if (!sameGame || !sameMap || !sameRound || !sameLeft) {
                this.parityMismatches++;
                this.lastMismatch = "new{game=" + current.inGame() + ",map=" + current.map()
                        + ",round=" + current.round() + ",left=" + current.zombiesLeft() + "}"
                        + " legacy{game=" + legacy.inZombiesGame + ",map=" + legacy.map
                        + ",round=" + legacy.currentRound + ",left=" + legacy.zombiesLeft + "}";
                System.out.println("[zombies] PARITY MISMATCH " + this.lastMismatch);
            }
        } catch (Throwable problem) {
            // Legacy classes may be absent during early migration; parity is best-effort only.
        }
    }

    private static MapRules.RoomMatcher buildRoomMatcher() {
        try {
            Map<ZombiesMap, List<String>> aliases = new HashMap<ZombiesMap, List<String>>();
            aliases.put(ZombiesMap.DEAD_END, zomrat.clientother.zombies.database.DeadEndDatabase.ROOMS);
            aliases.put(ZombiesMap.BAD_BLOOD, zomrat.clientother.zombies.database.BadBloodDatabase.ROOMS);
            aliases.put(ZombiesMap.ALIEN_ZOMRAT, zomrat.clientother.zombies.database.AlienZomratDatabase.ROOMS);
            aliases.put(ZombiesMap.PRISON, zomrat.clientother.zombies.database.PrisonDatabase.ROOMS);
            return MapRules.RoomMatcher.of(aliases,
                    ZombiesMap.DEAD_END, ZombiesMap.BAD_BLOOD, ZombiesMap.ALIEN_ZOMRAT, ZombiesMap.PRISON);
        } catch (Throwable problem) {
            // Temporary Phase 3 dependency on the legacy databases; Phase 5 ports the tables.
            System.err.println("[zombies] room matcher unavailable: " + problem);
            return null;
        }
    }
}
