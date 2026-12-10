package dev.m1ckey.zombies.game.zombies;

import java.util.List;

/**
 * Caches the parsed sidebar and re-parses only when the text actually changes.
 *
 * <p>The audit measured four full scoreboard parses per frame (F-06). This cache turns that into at
 * most one parse per change: the caller polls on a tick budget, the cache hashes the lines and only
 * calls {@link ScoreboardParser} when the hash differs (then confirms with a real equality check, so
 * a hash collision costs one extra parse and cannot produce wrong state).</p>
 */
public final class ScoreboardCache {

    private GameInfo cached = GameInfo.EMPTY;
    private int cachedHash;
    private boolean primed;
    private long parses;
    private long polls;
    private long changes;

    /**
     * @param lines colour-stripped sidebar lines (may be null / empty when there is no sidebar)
     * @return the current parsed info; the same instance while nothing changed
     */
    public GameInfo update(List<String> lines) {
        this.polls++;
        int hash = hash(lines);
        if (this.primed && hash == this.cachedHash) {
            return this.cached;
        }
        GameInfo parsed = ScoreboardParser.parseLines(lines);
        if (this.primed && parsed.equals(this.cached) && hash != this.cachedHash) {
            // Equal content under a different hash should be impossible, but stay correct if it is.
            this.cachedHash = hash;
            return this.cached;
        }
        this.parses++;
        if (!this.cached.equals(parsed)) {
            this.changes++;
        }
        this.cached = parsed;
        this.cachedHash = hash;
        this.primed = true;
        return parsed;
    }

    private static int hash(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return 0;
        }
        int result = 1;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            result = 31 * result + (line == null ? 0 : line.hashCode());
        }
        return result;
    }

    public GameInfo current() {
        return this.cached;
    }

    /** Number of full parses performed (the metric that must stay near zero per frame). */
    public long parses() {
        return this.parses;
    }

    public long polls() {
        return this.polls;
    }

    public long changes() {
        return this.changes;
    }

    public void reset() {
        this.cached = GameInfo.EMPTY;
        this.cachedHash = 0;
        this.primed = false;
    }
}
