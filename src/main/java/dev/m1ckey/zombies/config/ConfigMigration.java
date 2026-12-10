package dev.m1ckey.zombies.config;

import com.google.gson.JsonObject;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compares a configuration file with the module registry and reports what a migration would change.
 *
 * <p>Read-only by design: the owner can inspect a report over a real config file before accepting the new
 * build, which is the difference between "your settings survived" and "your settings silently reset"
 * (audit finding C-06).</p>
 *
 * <p>Reserved keys that are not settings: {@code toggled}, {@code key}, {@code hidden}, {@code hold}.</p>
 */
public final class ConfigMigration {

    private static final Set<String> RESERVED = new LinkedHashSet<String>();

    static {
        RESERVED.add("toggled");
        RESERVED.add("key");
        RESERVED.add("hidden");
        RESERVED.add("hold");
    }

    private ConfigMigration() {
    }

    public static MigrationReport analyze(ConfigDocument document, ModuleManager modules) {
        if (document == null || modules == null) {
            return MigrationReport.empty();
        }
        List<String> matched = new ArrayList<String>();
        List<String> unmatched = new ArrayList<String>();
        Map<String, List<String>> unknownSettings = new LinkedHashMap<String, List<String>>();
        Map<String, List<String>> missingSettings = new LinkedHashMap<String, List<String>>();

        List<Module> registered = modules.modules();
        Map<String, Module> byName = new LinkedHashMap<String, Module>();
        for (int i = 0; i < registered.size(); i++) {
            Module module = registered.get(i);
            byName.put(module.name(), module);
        }

        for (String blockName : document.moduleNames()) {
            if (!byName.containsKey(blockName)) {
                unmatched.add(blockName);
            }
        }

        for (int i = 0; i < registered.size(); i++) {
            Module module = registered.get(i);
            JsonObject block = document.moduleBlock(module.name());
            if (block == null) {
                List<String> missing = new ArrayList<String>();
                for (Setting<?> setting : module.settings()) {
                    missing.add(setting.name());
                }
                if (!missing.isEmpty()) {
                    Collections.sort(missing);
                    missingSettings.put(module.name(), missing);
                }
                continue;
            }
            matched.add(module.name());

            Set<String> declared = new LinkedHashSet<String>();
            for (Setting<?> setting : module.settings()) {
                declared.add(setting.name());
            }

            List<String> unknown = new ArrayList<String>();
            // entrySet(), not keySet(): Minecraft 1.8.9 ships Gson 2.2.4 where JsonObject is not a Map.
            for (java.util.Map.Entry<String, com.google.gson.JsonElement> entry : block.entrySet()) {
                String key = entry.getKey();
                if (!RESERVED.contains(key) && !declared.contains(key)) {
                    unknown.add(key);
                }
            }
            if (!unknown.isEmpty()) {
                Collections.sort(unknown);
                unknownSettings.put(module.name(), unknown);
            }

            List<String> missing = new ArrayList<String>();
            for (String name : declared) {
                if (!block.has(name)) {
                    missing.add(name);
                }
            }
            if (!missing.isEmpty()) {
                Collections.sort(missing);
                missingSettings.put(module.name(), missing);
            }
        }

        return new MigrationReport(matched, unmatched, unknownSettings, missingSettings);
    }
}
