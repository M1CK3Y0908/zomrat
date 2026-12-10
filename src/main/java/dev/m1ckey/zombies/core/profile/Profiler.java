package dev.m1ckey.zombies.core.profile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight section profiler.
 *
 * <p>Design rules from the audit (spec §13): named sections, nanosecond timing, rolling statistics,
 * no per-frame logging, negligible cost when disabled. {@link #ENABLED} is a {@code static final}
 * constant so the JIT removes every call site when profiling is off.</p>
 *
 * <p>Enable with {@code -Dm1ckey.profile=true}; dump with {@link #csv()}.</p>
 */
public final class Profiler {

    /** Compile-time switch: false unless {@code -Dm1ckey.profile=true}. */
    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("m1ckey.profile", "false"));

    private static final int WINDOW = 256;
    private static final Map<String, Section> SECTIONS = new ConcurrentHashMap<String, Section>();
    private static volatile long frames;
    private static volatile long frameStartNanos;

    private Profiler() {
    }

    /** Starts a section measurement. Returns {@link System#nanoTime()} or 0 when disabled. */
    public static long begin() {
        return ENABLED ? System.nanoTime() : 0L;
    }

    /** Ends a section measurement. No-op when disabled or when {@code start} is 0. */
    public static void end(String section, long startNanos) {
        if (!ENABLED || startNanos == 0L) {
            return;
        }
        long elapsed = System.nanoTime() - startNanos;
        Section target = SECTION(section);
        target.record(elapsed);
    }

    private static Section SECTION(String name) {
        Section section = SECTIONS.get(name);
        if (section == null) {
            section = new Section(name);
            Section existing = SECTIONS.putIfAbsent(name, section);
            if (existing != null) {
                section = existing;
            }
        }
        return section;
    }

    /** Records a frame boundary and the time since the previous one. */
    public static void frame() {
        if (!ENABLED) {
            return;
        }
        long now = System.nanoTime();
        long previous = frameStartNanos;
        frameStartNanos = now;
        if (previous != 0L) {
            SECTION("frame").record(now - previous);
        }
        frames++;
    }

    public static long frames() {
        return frames;
    }

    public static void reset() {
        SECTIONS.clear();
        frames = 0L;
        frameStartNanos = 0L;
    }

    /** All sections sorted by name. */
    public static List<Section> sections() {
        List<Section> copy = new ArrayList<Section>(SECTIONS.values());
        Collections.sort(copy, (left, right) -> left.name.compareTo(right.name));
        return copy;
    }

    /** CSV report: one row per section. Never called from the frame loop. */
    public static String csv() {
        StringBuilder out = new StringBuilder();
        out.append("section,count,avg_ns,p50_ns,p95_ns,p99_ns,max_ns\n");
        for (Section section : sections()) {
            out.append(section.name).append(',')
                    .append(section.count()).append(',')
                    .append(section.average()).append(',')
                    .append(section.percentile(50)).append(',')
                    .append(section.percentile(95)).append(',')
                    .append(section.percentile(99)).append(',')
                    .append(section.max()).append('\n');
        }
        return out.toString();
    }

    /**
     * Writes the CSV report to {@code file}, creating parent directories.
     *
     * <p>Used by the shutdown hook so a profiling session produces an artifact without any in-game
     * command. Never throws: a failure to write must not affect shutdown.</p>
     */
    public static boolean writeCsv(java.io.File file) {
        if (file == null) {
            return false;
        }
        try {
            java.io.File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                System.err.println("[profiler] could not create " + parent);
                return false;
            }
            java.nio.file.Files.write(file.toPath(),
                    csv().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (java.io.IOException | RuntimeException problem) {
            System.err.println("[profiler] could not write " + file + ": " + problem);
            return false;
        }
    }

    /** One named measurement ring buffer. */
    public static final class Section {
        private final String name;
        private final long[] window = new long[WINDOW];
        private int index;
        private int filled;
        private long count;
        private long total;
        private long max;

        Section(String name) {
            this.name = name;
        }

        public String name() {
            return this.name;
        }

        public long count() {
            return this.count;
        }

        public long average() {
            return this.count == 0L ? 0L : this.total / this.count;
        }

        public long max() {
            return this.max;
        }

        synchronized void record(long nanos) {
            this.window[this.index] = nanos;
            this.index = (this.index + 1) % WINDOW;
            if (this.filled < WINDOW) {
                this.filled++;
            }
            this.count++;
            this.total += nanos;
            if (nanos > this.max) {
                this.max = nanos;
            }
        }

        /** Percentile of the rolling window (0-100). */
        public synchronized long percentile(int percent) {
            if (this.filled == 0) {
                return 0L;
            }
            long[] sorted = new long[this.filled];
            System.arraycopy(this.window, 0, sorted, 0, this.filled);
            java.util.Arrays.sort(sorted);
            int rank = (int) Math.ceil(percent / 100.0 * this.filled) - 1;
            if (rank < 0) {
                rank = 0;
            }
            if (rank >= this.filled) {
                rank = this.filled - 1;
            }
            return sorted[rank];
        }
    }
}
