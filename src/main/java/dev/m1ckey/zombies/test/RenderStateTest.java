package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.render.BooleanFlag;
import dev.m1ckey.zombies.render.FlagGuard;

/**
 * Fixtures for exception-safe flag restoration (audit B-15 / spec §17.14).
 *
 * <p>The legacy ESP outline path changed entity visibility and the shadows setting and restored them
 * only on the normal path. These tests pin the replacement: restoration happens on close, including
 * when the body throws, and nested guards unwind correctly.</p>
 */
public final class RenderStateTest {

    private static int passed;
    private static int failed;

    private RenderStateTest() {
    }

    public static void main(String[] args) {
        simpleRestore();
        idempotentClose();
        nestedGuards();
        exceptionSafe();
        externalMutationStillRestores();

        System.out.println();
        System.out.println("render state: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void simpleRestore() {
        MutableFlag flag = new MutableFlag(true);
        try (FlagGuard ignored = FlagGuard.open(flag, false)) {
            eq("guard: temporary value applied", false, flag.get());
            eq("guard: original captured", true, ignored.original());
        }
        eq("guard: original restored on close", true, flag.get());
    }

    private static void idempotentClose() {
        MutableFlag flag = new MutableFlag(true);
        FlagGuard guard = FlagGuard.open(flag, false);
        guard.close();
        flag.set(false);
        guard.close();
        eq("guard: second close is a no-op", false, flag.get());
        check("guard: reports closed", guard.isClosed());
    }

    private static void nestedGuards() {
        MutableFlag flag = new MutableFlag(true);
        FlagGuard outer = FlagGuard.open(flag, false);
        FlagGuard inner = FlagGuard.open(flag, true);
        eq("guard: inner applies true", true, flag.get());
        inner.close();
        eq("guard: inner restores the outer value", false, flag.get());
        outer.close();
        eq("guard: outer restores the original", true, flag.get());
    }

    private static void exceptionSafe() {
        MutableFlag flag = new MutableFlag(true);
        try {
            try (FlagGuard ignored = FlagGuard.open(flag, false)) {
                eq("guard: value changed before the throw", false, flag.get());
                throw new IllegalStateException("intentional");
            }
        } catch (IllegalStateException expected) {
            // expected
        }
        eq("guard: restored even when the body throws", true, flag.get());
    }

    private static void externalMutationStillRestores() {
        MutableFlag flag = new MutableFlag(true);
        FlagGuard guard = FlagGuard.open(flag, false);
        flag.set(true); // someone else changes it while the guard is open
        guard.close();
        eq("guard: close restores the captured value, not the current one", true, flag.get());
    }

    // ------------------------------------------------------------------ helpers

    private static final class MutableFlag implements BooleanFlag {
        private boolean value;

        MutableFlag(boolean value) {
            this.value = value;
        }

        @Override
        public boolean get() {
            return this.value;
        }

        @Override
        public void set(boolean next) {
            this.value = next;
        }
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
