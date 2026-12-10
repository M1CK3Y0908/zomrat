package dev.m1ckey.zombies.core.diagnostics;

import dev.m1ckey.zombies.config.ConfigDocument;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Builds the start-up diagnostics by taking every fact as a parameter.
 *
 * <p>Deliberately free of client lookups: the call site (the composition root) reads the live registries and
 * passes the numbers, so this class stays testable headlessly.</p>
 */
public final class Diagnostics {

    private Diagnostics() {
    }

    /**
     * @param servicesStarted services started by the framework
     * @param newModules      modules known to the new registry
     * @param legacyModules   modules known to the legacy registry, or a negative value when unavailable
     * @param configFile      the legacy config file the client would load, may be null
     */
    public static DiagnosticsReport collect(String clientName, String version, int servicesStarted,
                                            int newModules, int legacyModules, File configFile) {
        DiagnosticsReport report = new DiagnosticsReport()
                .header(clientName, version)
                .key("services", servicesStarted + " started")
                .key("modules", "new=" + newModules + " legacy="
                        + (legacyModules < 0 ? "unknown" : Integer.toString(legacyModules)))
                .key("config", describe(configFile));
        if (newModules == 0) {
            report.note("new registry is empty: the legacy modules still drive the UI and rendering");
        }
        if (configFile != null && !configFile.isFile()) {
            report.note("config file not found: a first launch is expected, a later one is not");
        }
        return report;
    }

    /** {@code missing}, {@code unreadable}, or {@code <path>: N blocks}. */
    static String describe(File configFile) {
        if (configFile == null) {
            return "not configured";
        }
        if (!configFile.isFile()) {
            return "missing (" + configFile.getPath() + ")";
        }
        try {
            String json = new String(Files.readAllBytes(configFile.toPath()), StandardCharsets.UTF_8);
            ConfigDocument document = ConfigDocument.parse(json);
            if (document == null) {
                return "unreadable (" + configFile.getPath() + ")";
            }
            return configFile.getPath() + ": " + document.size() + " blocks";
        } catch (Exception problem) {
            return "unreadable (" + configFile.getPath() + ": " + problem.getClass().getSimpleName() + ")";
        }
    }
}
