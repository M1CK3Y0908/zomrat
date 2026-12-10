package dev.m1ckey.zombies.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of comparing a legacy configuration file with the current module registry.
 *
 * <p>Used when a build first runs with new-style modules: it tells us exactly what happened to the user's
 * settings instead of leaving them to guess. Nothing is mutated by producing this report.</p>
 */
public final class MigrationReport {

    private final List<String> matchedModules;
    private final List<String> unmatchedBlocks;
    private final Map<String, List<String>> unknownSettings;
    private final Map<String, List<String>> missingSettings;

    MigrationReport(List<String> matchedModules, List<String> unmatchedBlocks,
                    Map<String, List<String>> unknownSettings,
                    Map<String, List<String>> missingSettings) {
        this.matchedModules = Collections.unmodifiableList(matchedModules);
        this.unmatchedBlocks = Collections.unmodifiableList(unmatchedBlocks);
        this.unknownSettings = Collections.unmodifiableMap(unknownSettings);
        this.missingSettings = Collections.unmodifiableMap(missingSettings);
    }

    /** Modules that exist in the registry and have a block in the file. */
    public List<String> matchedModules() {
        return this.matchedModules;
    }

    /** Blocks in the file with no matching registered module (preserved, but unused). */
    public List<String> unmatchedBlocks() {
        return this.unmatchedBlocks;
    }

    /** Per module: keys present in the file that the module does not declare. */
    public Map<String, List<String>> unknownSettings() {
        return this.unknownSettings;
    }

    /** Per module: settings that will keep their defaults because the file has no value. */
    public Map<String, List<String>> missingSettings() {
        return this.missingSettings;
    }

    public int matchedCount() {
        return this.matchedModules.size();
    }

    public int unmatchedCount() {
        return this.unmatchedBlocks.size();
    }

    public int unknownSettingCount() {
        int total = 0;
        for (List<String> keys : this.unknownSettings.values()) {
            total += keys.size();
        }
        return total;
    }

    public int missingSettingCount() {
        int total = 0;
        for (List<String> keys : this.missingSettings.values()) {
            total += keys.size();
        }
        return total;
    }

    public boolean isClean() {
        return this.unmatchedBlocks.isEmpty() && this.unknownSettings.isEmpty() && this.missingSettings.isEmpty();
    }

    @Override
    public String toString() {
        return "MigrationReport{matched=" + this.matchedModules.size()
                + ", unmatchedBlocks=" + this.unmatchedBlocks.size()
                + ", unknownSettings=" + unknownSettingCount()
                + ", missingSettings=" + missingSettingCount() + '}';
    }

    static MigrationReport empty() {
        return new MigrationReport(new ArrayList<String>(), new ArrayList<String>(),
                new LinkedHashMap<String, List<String>>(), new LinkedHashMap<String, List<String>>());
    }
}
