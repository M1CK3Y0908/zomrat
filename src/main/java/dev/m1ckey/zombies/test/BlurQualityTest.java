package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.render.BlurQuality;

/**
 * Fixtures for the blur quality knob.
 *
 * <p>The important property is that the default reproduces the pre-existing pass count exactly: a quality
 * setting must never change rendering unless the user opts in.</p>
 */
public final class BlurQualityTest {

    private static int passed;
    private static int failed;

    private BlurQualityTest() {
    }

    public static void main(String[] args) {
        defaultsAreUnchanged();
        levelsOrdered();
        storedValuesAreSafe();
        displayNames();

        System.out.println();
        System.out.println("blur quality: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void defaultsAreUnchanged() {
        eq("blur: HIGH is the default", BlurQuality.HIGH, BlurQuality.fromStored(BlurQuality.HIGH.ordinal()));
        eq("blur: HIGH keeps three pyramid levels (the old behaviour)", 3, BlurQuality.HIGH.pyramidLevels());
        eq("blur: default stored value is HIGH", BlurQuality.HIGH.ordinal(), BlurQuality.toStored(null));
    }

    private static void levelsOrdered() {
        check("blur: LOW < MEDIUM", BlurQuality.LOW.pyramidLevels() < BlurQuality.MEDIUM.pyramidLevels());
        check("blur: MEDIUM < HIGH", BlurQuality.MEDIUM.pyramidLevels() < BlurQuality.HIGH.pyramidLevels());
        eq("blur: LOW is one level", 1, BlurQuality.LOW.pyramidLevels());
    }

    private static void storedValuesAreSafe() {
        eq("blur: negative stored value falls back to HIGH", BlurQuality.HIGH, BlurQuality.fromStored(-3));
        eq("blur: oversized stored value falls back to HIGH", BlurQuality.HIGH, BlurQuality.fromStored(99));
        eq("blur: LOW round-trips", BlurQuality.LOW,
                BlurQuality.fromStored(BlurQuality.toStored(BlurQuality.LOW)));
        eq("blur: MEDIUM round-trips", BlurQuality.MEDIUM,
                BlurQuality.fromStored(BlurQuality.toStored(BlurQuality.MEDIUM)));
    }

    private static void displayNames() {
        eq("blur: LOW display", "Low", BlurQuality.displayName(BlurQuality.LOW));
        eq("blur: MEDIUM display", "Medium", BlurQuality.displayName(BlurQuality.MEDIUM));
        eq("blur: HIGH display", "High", BlurQuality.displayName(BlurQuality.HIGH));
        eq("blur: null display is High", "High", BlurQuality.displayName(null));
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
