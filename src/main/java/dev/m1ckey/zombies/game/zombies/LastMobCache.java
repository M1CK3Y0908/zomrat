package dev.m1ckey.zombies.game.zombies;

import dev.m1ckey.zombies.game.EntitySnapshot;

import java.util.List;

/**
 * "Last living mob" detection, computed once per update cycle.
 *
 * <p>Fixes two audit findings:</p>
 * <ul>
 *   <li><b>B-01</b>: the legacy rule {@code size() == 1 || (zombiesLeft == 1 && size() <= 2)} then
 *       {@code get(0)} threw {@link IndexOutOfBoundsException} on an empty list with
 *       {@code zombiesLeft == 1}. An empty list now returns null.</li>
 *   <li><b>F-10</b>: {@code isLastMob} used to re-scan the world per candidate (O(k·n) per tick).
 *       It is now a field comparison; the caller updates once per tick.</li>
 * </ul>
 */
public final class LastMobCache {

    /** Result for "no last mob" - also returned before the first update. */
    public static final int NONE = Integer.MIN_VALUE;

    private EntitySnapshot lastMob;
    private long tick = Long.MIN_VALUE;
    private int candidateCount;

    /**
     * Recomputes at most once per tick.
     *
     * @param hostiles alive hostile snapshots (already filtered by the tracker adapter)
     */
    public EntitySnapshot update(long tick, List<EntitySnapshot> hostiles, int zombiesLeft) {
        if (tick == this.tick) {
            return this.lastMob;
        }
        this.tick = tick;
        this.lastMob = compute(hostiles, zombiesLeft);
        return this.lastMob;
    }

    private EntitySnapshot compute(List<EntitySnapshot> hostiles, int zombiesLeft) {
        this.candidateCount = 0;
        EntitySnapshot first = null;
        if (hostiles != null) {
            for (int i = 0; i < hostiles.size(); i++) {
                EntitySnapshot snapshot = hostiles.get(i);
                if (snapshot == null || snapshot.isDead()) {
                    continue;
                }
                if (this.candidateCount == 0) {
                    first = snapshot;
                }
                this.candidateCount++;
                if (this.candidateCount > 2) {
                    // More than two candidates can never satisfy the legacy rule; stop early.
                    return null;
                }
            }
        }
        if (this.candidateCount == 0) {
            return null; // B-01: the legacy code called get(0) here
        }
        if (this.candidateCount == 1) {
            return first;
        }
        // Exactly two candidates: only "last mob" when the scoreboard also says one zombie is left.
        return zombiesLeft == 1 ? first : null;
    }

    public EntitySnapshot lastMob() {
        return this.lastMob;
    }

    public int lastMobEntityId() {
        return this.lastMob == null ? NONE : this.lastMob.entityId();
    }

    public boolean isLastMob(int entityId) {
        return this.lastMob != null && this.lastMob.entityId() == entityId;
    }

    public long tick() {
        return this.tick;
    }

    public int candidateCount() {
        return this.candidateCount;
    }
}
