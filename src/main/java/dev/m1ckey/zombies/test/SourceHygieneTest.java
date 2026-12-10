package dev.m1ckey.zombies.test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Architectural regression guards that are cheaper and more reliable than in-game testing.
 *
 * <p>Each assertion pins a migration invariant that a future edit could silently undo — the kind of
 * change that compiles, looks harmless, and reintroduces exactly the cost the audit removed. They read
 * the sources, so they run without Minecraft; the suite must be started from the project root.</p>
 */
public final class SourceHygieneTest {

    private static int passed;
    private static int failed;

    private SourceHygieneTest() {
    }

    public static void main(String[] args) throws IOException {
        String mainMenu = read("src/main/java/zomrat/clientmain/mixin/MixinGuiMainMenu.java");
        String esp = read("src/main/java/zomrat/clientother/module/modules/ESP.java");
        String delay = read("src/main/java/zomrat/clientother/management/DelayManager.java");

        // F-14: the main menu must never read the account directory per frame.
        eq("hygiene: main menu no longer calls AccountManager.load()", 0, count(mainMenu, "AccountManager.load("));
        check("hygiene: main menu uses the cached accessor", count(mainMenu, "ensureLoaded()") >= 1);

        // F-02/F-03: one camera transform and one matrix capture per pass, plus the outline pass.
        eq("hygiene: ESP has exactly two camera transforms (outline + projection helper)", 2,
                count(esp, "callSetupCameraTransform("));
        eq("hygiene: ESP no longer uses the legacy per-entity projection", 0, count(esp, "projectToScreen("));
        eq("hygiene: ESP captures matrices once per pass", 1, count(esp, "projection.beginPass("));
        // F-04: visibility comes from the captured frustum, and only once per entity.
        eq("hygiene: ESP no longer calls the legacy frustum helper", 0, count(esp, "isInViewFrustum("));
        check("hygiene: ESP uses primitive-bounds visibility", count(esp, "isVisibleInProjection") >= 2);
        check("hygiene: ESP has a single capture entry point", count(esp, "beginProjectionPass") >= 2);
        // B-15: the outline path must keep using the guards.
        check("hygiene: ESP uses FlagGuard for temporary state", count(esp, "FlagGuard") >= 2);

        // F-18: the delayed-packet flush must stay on the client thread.
        check("hygiene: DelayManager keeps the deferred flush flag", count(delay, "flushRequested") >= 3);
        eq("hygiene: DelayManager has a single enqueue point", 1, count(delay, "delayedPacket.offer("));

        System.out.println();
        System.out.println("source hygiene: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static String read(String path) throws IOException {
        File file = new File(path);
        if (!file.isFile()) {
            throw new IOException("run this suite from the project root; missing: " + file.getAbsolutePath());
        }
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    private static int count(String text, String needle) {
        int count = 0;
        int index = text.indexOf(needle);
        while (index >= 0) {
            count++;
            index = text.indexOf(needle, index + needle.length());
        }
        return count;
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
