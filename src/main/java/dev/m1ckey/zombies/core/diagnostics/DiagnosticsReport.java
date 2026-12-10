package dev.m1ckey.zombies.core.diagnostics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Small, deterministic text report printed once at start-up.
 *
 * <p>Purpose: the in-game verification checklist otherwise means reading several log lines and knowing what
 * "normal" looks like. One block that states the framework version, how many services started, how many
 * modules each registry holds and what the config file contains makes that a glance.</p>
 *
 * <p>Pure: no I/O and no client state, so its format is unit-tested and cannot drift.</p>
 */
public final class DiagnosticsReport {

    private final List<String> lines = new ArrayList<String>();

    /** Title line; also the marker the checklist greps for. */
    public DiagnosticsReport header(String clientName, String version) {
        this.lines.add("[" + "m1ckey" + "] diagnostics - " + clientName + " " + version);
        return this;
    }

    /** {@code key: value} line, aligned for readability. */
    public DiagnosticsReport key(String key, Object value) {
        String text = key == null ? "" : key;
        StringBuilder padded = new StringBuilder(text);
        while (padded.length() < 12) {
            padded.append(' ');
        }
        this.lines.add("  " + padded + ": " + (value == null ? "-" : value));
        return this;
    }

    /** Free-form note under the current section. */
    public DiagnosticsReport note(String text) {
        this.lines.add("  - " + text);
        return this;
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < this.lines.size(); i++) {
            if (i > 0) {
                out.append('\n');
            }
            out.append(this.lines.get(i));
        }
        return out.toString();
    }

    public List<String> lines() {
        return Collections.unmodifiableList(this.lines);
    }

    public int size() {
        return this.lines.size();
    }
}
