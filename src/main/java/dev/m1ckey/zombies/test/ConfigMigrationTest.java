package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.config.ConfigDocument;
import dev.m1ckey.zombies.config.ConfigMigration;
import dev.m1ckey.zombies.config.MigrationReport;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.module.Category;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.setting.Setting;

/**
 * Fixtures for the configuration migration analyzer.
 *
 * <p>The analyzer is read-only and exists so that "your settings survived the migration" can be checked
 * rather than assumed (audit finding C-06): it reports matched modules, blocks with no module, keys the
 * module does not declare, and settings that will keep their defaults.</p>
 */
public final class ConfigMigrationTest {

    private static int passed;
    private static int failed;

    private ConfigMigrationTest() {
    }

    static final class HudLike extends Module {
        final Setting.Bool animations = new Setting.Bool("Animations", true);
        final Setting.Bool rageIndicator = new Setting.Bool("Rage Indicator", true);
        final Setting.Int rageX = new Setting.Int("Rage X", 5, 0, 100);

        HudLike() {
            super("HUD", "fixture", Category.RENDER);
            this.setting(this.animations);
            this.setting(this.rageIndicator);
            this.setting(this.rageX);
        }
    }

    static final class EspLike extends Module {
        final Setting.Mode mode = new Setting.Mode("mode", 3, "NONE", "2D", "3D", "OUTLINE");

        EspLike() {
            super("ESP", "fixture", Category.RENDER);
            this.setting(this.mode);
        }
    }

    public static void main(String[] args) {
        reportsDifferences();
        cleanConfiguration();
        reservedKeysIgnored();
        nullInputs();

        System.out.println();
        System.out.println("config migration: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static ModuleManager registry() {
        ModuleManager modules = new ModuleManager(new EventBus());
        modules.register(new HudLike(), true);
        modules.register(new EspLike(), false);
        return modules;
    }

    private static void reportsDifferences() {
        String json = "{\n"
                + "  \"HUD\": { \"toggled\": true, \"key\": 0, \"hidden\": false, \"hold\": false,\n"
                + "           \"Animations\": false, \"Legacy Only Setting\": 7 },\n"
                + "  \"OldModule\": { \"toggled\": true }\n"
                + "}";
        MigrationReport report = ConfigMigration.analyze(ConfigDocument.parse(json), registry());

        eq("migration: matched module", 1, report.matchedCount());
        eq("migration: matched name", "HUD", report.matchedModules().get(0));
        eq("migration: unmatched block", 1, report.unmatchedCount());
        eq("migration: unmatched name", "OldModule", report.unmatchedBlocks().get(0));
        eq("migration: unknown setting", "Legacy Only Setting",
                report.unknownSettings().get("HUD").get(0));
        eq("migration: HUD keeps two defaults", 2, report.missingSettings().get("HUD").size());
        check("migration: missing includes Rage X",
                report.missingSettings().get("HUD").contains("Rage X"));
        eq("migration: ESP has no block, all settings missing", 1,
                report.missingSettings().get("ESP").size());
        check("migration: report is not clean", !report.isClean());
        eq("migration: unknown setting count", 1, report.unknownSettingCount());
        eq("migration: missing setting count", 3, report.missingSettingCount());
    }

    private static void cleanConfiguration() {
        String json = "{\n"
                + "  \"HUD\": { \"toggled\": true, \"key\": 0, \"hidden\": false, \"hold\": false,\n"
                + "           \"Animations\": true, \"Rage Indicator\": true, \"Rage X\": 5 },\n"
                + "  \"ESP\": { \"toggled\": false, \"key\": 0, \"hidden\": false, \"hold\": false,\n"
                + "           \"mode\": \"OUTLINE\" }\n"
                + "}";
        MigrationReport report = ConfigMigration.analyze(ConfigDocument.parse(json), registry());
        eq("migration: both modules matched", 2, report.matchedCount());
        check("migration: clean report", report.isClean());
    }

    private static void reservedKeysIgnored() {
        String json = "{ \"HUD\": { \"toggled\": false, \"key\": 42, \"hidden\": true, \"hold\": true,\n"
                + "  \"Animations\": true, \"Rage Indicator\": true, \"Rage X\": 6 } }";
        MigrationReport report = ConfigMigration.analyze(ConfigDocument.parse(json), registry());
        check("migration: module state keys are not unknown settings",
                report.unknownSettings().get("HUD") == null);
        eq("migration: only ESP is missing settings", 1, report.missingSettings().size());
    }

    private static void nullInputs() {
        check("migration: null document yields an empty report",
                ConfigMigration.analyze(null, registry()).isClean());
        check("migration: null registry yields an empty report",
                ConfigMigration.analyze(ConfigDocument.empty(), null).isClean());
        eq("migration: unparsable json reports every setting as missing", 4,
                ConfigMigration.analyze(ConfigDocument.parseOrEmpty("not json"), registry())
                        .missingSettingCount());
    }

    // ------------------------------------------------------------------ assertions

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
