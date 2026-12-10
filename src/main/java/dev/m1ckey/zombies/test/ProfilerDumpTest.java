package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.core.profile.Profiler;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Fixtures for the profiler CSV dump used by the Phase 8 benchmarking protocol.
 *
 * <p>The profiler is disabled by default ({@code -Dm1ckey.profile=true} enables it), so these fixtures
 * check the artifact path: the file is created, the header is stable, parent directories are created, and
 * a failure never throws.</p>
 */
public final class ProfilerDumpTest {

    private static int passed;
    private static int failed;

    private ProfilerDumpTest() {
    }

    public static void main(String[] args) throws Exception {
        writesHeader();
        createsParentDirectories();
        nullIsSafe();

        System.out.println();
        System.out.println("profiler dump: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void writesHeader() throws Exception {
        File file = File.createTempFile("m1ckey-profile", ".csv");
        try {
            check("profiler: write succeeds", Profiler.writeCsv(file));
            String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            check("profiler: header written", content.startsWith("section,count,avg_ns,p50_ns,p95_ns,p99_ns,max_ns"));
            String[] lines = content.split("\n");
            check("profiler: header is a single line while disabled",
                    Profiler.ENABLED || lines.length == 1);
        } finally {
            file.delete();
        }
    }

    private static void createsParentDirectories() throws Exception {
        File base = Files.createTempDirectory("m1ckey-profile-dir").toFile();
        File nested = new File(new File(base, "logs"), "run-01.csv");
        try {
            check("profiler: nested path is created", Profiler.writeCsv(nested));
            check("profiler: file exists after write", nested.isFile());
        } finally {
            File logs = new File(base, "logs");
            if (nested.exists()) {
                nested.delete();
            }
            if (logs.exists()) {
                logs.delete();
            }
            base.delete();
        }
    }

    private static void nullIsSafe() {
        check("profiler: null file returns false", !Profiler.writeCsv(null));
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
}
