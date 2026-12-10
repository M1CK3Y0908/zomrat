package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.module.CatalogModule;
import dev.m1ckey.zombies.module.CatalogSetting;
import dev.m1ckey.zombies.module.Category;
import dev.m1ckey.zombies.module.LegacyCategories;
import dev.m1ckey.zombies.module.LegacyModuleCatalog;
import dev.m1ckey.zombies.module.ModuleCatalog;
import dev.m1ckey.zombies.module.SettingKind;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.PropertyManager;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.IntProperty;
import zomrat.clientother.property.properties.ModeProperty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fixtures for the UI-facing module catalog and its legacy adapter.
 *
 * <p>This is the piece that lets the UI migrate before the modules do (roadmap amendment, Phase 5b). The
 * properties and the module base class are Minecraft-free, so the adapter is exercised headlessly.</p>
 */
public final class ModuleCatalogTest {

    private static int passed;
    private static int failed;

    private ModuleCatalogTest() {
    }

    /** Legacy-style module with the three setting kinds the UI cares about most. */
    static final class FakeModule extends Module {
        public final BooleanProperty flag = new BooleanProperty("Test Flag", true);
        public final ModeProperty mode = new ModeProperty("Test Mode", 0, new String[]{"OFF", "ON", "FANCY"});
        public final IntProperty amount = new IntProperty("Test Amount", 5, 0, 10);
        public final BooleanProperty hiddenSetting =
                new BooleanProperty("Hidden Setting", true, () -> false);

        FakeModule(String name) {
            super(name, false);
        }
    }

    public static void main(String[] args) {
        listsModules();
        categoryMapping();
        lookupAndToggle();
        settingsAreExposed();
        modeSettingWorks();
        invalidInputIsSafe();
        settingsListIsStable();

        System.out.println();
        System.out.println("module catalog: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static ModuleCatalog catalog(FakeModule... modules) {
        PropertyManager properties = new PropertyManager();
        for (FakeModule module : modules) {
            ArrayList<zomrat.clientother.property.Property<?>> declared =
                    new ArrayList<zomrat.clientother.property.Property<?>>();
            declared.add(module.flag);
            declared.add(module.mode);
            declared.add(module.amount);
            declared.add(module.hiddenSetting);
            properties.properties.put(module.getClass(), declared);
        }
        return LegacyModuleCatalog.of(Arrays.asList(modules), properties);
    }

    private static void listsModules() {
        ModuleCatalog catalog = catalog(new FakeModule("Alpha"), new FakeModule("Beta"));
        eq("catalog: module count", 2, catalog.modules().size());
        eq("catalog: first module name", "Alpha", catalog.modules().get(0).name());
        eq("catalog: registration order preserved", "Beta", catalog.modules().get(1).name());
    }

    private static void categoryMapping() {
        ModuleCatalog catalog = catalog(new FakeModule("Rage"), new FakeModule("ESP"),
                new FakeModule("UnlistedModule"));
        eq("catalog: combat mapping", Category.COMBAT, catalog.byName("Rage").category());
        eq("catalog: render mapping", Category.RENDER, catalog.byName("ESP").category());
        eq("catalog: unknown falls back to misc (never hidden)", Category.MISC,
                catalog.byName("UnlistedModule").category());
        eq("catalog: category filter", 1, catalog.byCategory(Category.COMBAT).size());
        check("catalog: explicit map covers the registry names", LegacyCategories.mappedNames() >= 38);
    }

    private static void lookupAndToggle() {
        FakeModule esp = new FakeModule("ESP");
        ModuleCatalog catalog = catalog(esp);
        check("catalog: lookup is case-insensitive", catalog.byName("esp") != null);
        check("catalog: missing module returns null", catalog.byName("Nope") == null);

        CatalogModule entry = catalog.byName("ESP");
        eq("catalog: starts disabled", false, entry.enabled());
        check("catalog: setEnabled by name succeeds", catalog.setEnabled("ESP", true));
        eq("catalog: enabled through the adapter", true, entry.enabled());
        eq("catalog: legacy module follows", true, esp.isEnabled());
        check("catalog: unknown name reports failure", !catalog.setEnabled("Nope", true));

        entry.setEnabled(false);
        eq("catalog: disabling through the entry", false, esp.isEnabled());
        check("catalog: keybind/hidden/hold exposed",
                entry.key() == 0 && !entry.hidden() && !entry.hold());
    }

    private static void settingsAreExposed() {
        ModuleCatalog catalog = catalog(new FakeModule("ESP"));
        CatalogModule entry = catalog.byName("ESP");
        eq("catalog: four settings", 4, entry.settings().size());

        CatalogSetting flag = find(entry, "Test Flag");
        eq("catalog: boolean kind", SettingKind.BOOLEAN, flag.kind());
        eq("catalog: boolean value text", "true", flag.valueText());
        check("catalog: boolean visible", flag.visible());

        CatalogSetting amount = find(entry, "Test Amount");
        eq("catalog: int kind", SettingKind.INT, amount.kind());
        near("catalog: int minimum", 0.0F, amount.minimum());
        near("catalog: int maximum", 10.0F, amount.maximum());
        eq("catalog: int prompt", "0-10", amount.prompt());

        CatalogSetting hidden = find(entry, "Hidden Setting");
        check("catalog: visibility supplier honoured", !hidden.visible());
    }

    private static void modeSettingWorks() {
        ModuleCatalog catalog = catalog(new FakeModule("ESP"));
        CatalogSetting mode = find(catalog.byName("ESP"), "Test Mode");
        eq("catalog: mode kind", SettingKind.MODE, mode.kind());
        eq("catalog: modes exposed", 3, mode.modes().size());
        eq("catalog: current mode text", "OFF", mode.valueText());
        check("catalog: mode set by name", mode.setText("FANCY"));
        eq("catalog: mode value after set", "FANCY", mode.valueText());
        check("catalog: unknown mode rejected", !mode.setText("NOT_A_MODE"));
        eq("catalog: value unchanged after rejection", "FANCY", mode.valueText());
    }

    private static void invalidInputIsSafe() {
        ModuleCatalog catalog = catalog(new FakeModule("ESP"));
        CatalogSetting amount = find(catalog.byName("ESP"), "Test Amount");
        check("catalog: numeric set works", amount.setText("7"));
        eq("catalog: numeric value", "7", amount.valueText());
        check("catalog: garbage numeric input rejected (no throw)", !amount.setText("abc"));
        check("catalog: out-of-range rejected", !amount.setText("99"));
        eq("catalog: value kept after rejection", "7", amount.valueText());
    }

    private static void settingsListIsStable() {
        CatalogModule entry = catalog(new FakeModule("ESP")).byName("ESP");
        check("catalog: settings list is cached, not rebuilt per call",
                entry.settings() == entry.settings());
    }

    // ------------------------------------------------------------------ helpers

    private static CatalogSetting find(CatalogModule module, String name) {
        for (CatalogSetting setting : module.settings()) {
            if (setting.name().equals(name)) {
                return setting;
            }
        }
        throw new IllegalStateException("missing setting " + name);
    }

    private static void near(String name, float expected, float actual) {
        check(name + " (~" + expected + ", got " + actual + ")", Math.abs(expected - actual) <= 0.001F);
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
