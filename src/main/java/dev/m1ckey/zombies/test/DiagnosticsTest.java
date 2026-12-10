package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.core.diagnostics.Diagnostics;
import dev.m1ckey.zombies.core.diagnostics.DiagnosticsReport;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Fixtures for the start-up diagnostics block.
 *
 * <p>The report is what the owner reads first when verifying in game, so its shape is pinned: a marker line,
 * aligned {@code key: value} rows, and explicit wording for the three config states (present, missing,
 * unreadable) - the difference between "first launch" and "your config failed to parse" must not be
 * guesswork.</p>
 */
public final class DiagnosticsTest {

    private static int passed;
    private static int failed;

    private DiagnosticsTest() {
    }

    public static void main(String[] args) throws Exception {
        reportsAConfig();
        reportsAMissingConfig();
        reportsAnUnreadableConfig();
        reportsUnknownLegacyRegistry();
        reportShape();

        System.out.println();
        System.out.println("diagnostics: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void reportsAConfig() throws Exception {
        File file = File.createTempFile("m1ckey-diag", ".json");
        try {
            Files.write(file.toPath(), ("{\"HUD\":{\"toggled\":true},\"ESP\":{\"toggled\":false},"
                    + "\"Radar\":{\"toggled\":true}}").getBytes(StandardCharsets.UTF_8));
            DiagnosticsReport report = Diagnostics.collect("M1CK3Y Zombies", "test", 2, 0, 39, file);
            String text = report.render();
            check("diag: block count reported", text.contains("3 blocks"));
            check("diag: services reported", text.contains("2 started"));
            check("diag: module split reported", text.contains("new=0 legacy=39"));
            check("diag: empty new registry is called out",
                    text.contains("new registry is empty"));
        } finally {
            file.delete();
        }
    }

    private static void reportsAMissingConfig() {
        DiagnosticsReport report = Diagnostics.collect("M1CK3Y Zombies", "test", 1, 0, 12,
                new File("does/not/exist.json"));
        String text = report.render();
        check("diag: missing file named", text.contains("missing"));
        check("diag: missing file notes first launch", text.contains("first launch"));
    }

    private static void reportsAnUnreadableConfig() throws Exception {
        File file = File.createTempFile("m1ckey-diag-bad", ".json");
        try {
            Files.write(file.toPath(), "{ not json".getBytes(StandardCharsets.UTF_8));
            String text = Diagnostics.collect("M1CK3Y Zombies", "test", 1, 1, 5, file).render();
            check("diag: unreadable reported", text.contains("unreadable"));
            check("diag: no false block count", !text.contains("blocks"));
        } finally {
            file.delete();
        }
    }

    private static void reportsUnknownLegacyRegistry() {
        String text = Diagnostics.collect("M1CK3Y Zombies", "test", 0, 0, -1, null).render();
        check("diag: unavailable legacy registry reads as unknown", text.contains("legacy=unknown"));
        check("diag: absent config file path is explicit", text.contains("not configured"));
    }

    private static void reportShape() {
        DiagnosticsReport report = new DiagnosticsReport()
                .header("M1CK3Y Zombies", "0.1")
                .key("services", "3 started")
                .note("a note");
        eq("diag: three lines", 3, report.size());
        String[] lines = report.render().split("\n");
        check("diag: header carries the marker", lines[0].startsWith("[m1ckey] diagnostics - M1CK3Y"));
        check("diag: key rows are indented", lines[1].startsWith("  services"));
        check("diag: key rows are aligned", lines[1].indexOf(':') == 14);
        check("diag: notes are marked", lines[2].equals("  - a note"));
        check("diag: null value renders as a dash",
                new DiagnosticsReport().key("x", null).render().endsWith(": -"));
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
            System.out.println("  ok   " + name + " = " + actual);
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
