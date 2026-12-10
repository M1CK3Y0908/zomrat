package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.module.CatalogModule;
import dev.m1ckey.zombies.module.CatalogSetting;
import dev.m1ckey.zombies.module.Category;
import dev.m1ckey.zombies.module.LegacyModuleCatalog;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleCatalog;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.module.ModuleManagerCatalog;
import dev.m1ckey.zombies.module.SettingKind;
import dev.m1ckey.zombies.setting.Setting;
import zomrat.clientother.property.PropertyManager;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.IntProperty;
import zomrat.clientother.property.properties.ModeProperty;

import java.util.ArrayList;

/**
 * One contract, two implementations.
 *
 * <p>The Phase 6b design claims the UI behaves identically against legacy modules (during the migration)
 * and new-style modules (after it). That claim is only worth something if it is tested, so this suite runs
 * the <b>same assertions</b> against {@link LegacyModuleCatalog} and {@link ModuleManagerCatalog}.</p>
 *
 * <p>Only behaviour the UI actually uses is in the contract: names, categories, enable state, setting
 * kinds, value text, prompts, mode lists, numeric bounds, visibility, and input rejection.</p>
 */
public final class ModuleCatalogContractTest {

    private static int passed;
    private static int failed;

    private ModuleCatalogContractTest() {
    }

    /** Legacy-backed fixture: "ESP" with the three setting kinds the contract covers. */
    static final class LegacyFixture extends zomrat.clientother.module.Module {
        final BooleanProperty flag = new BooleanProperty("Flag", true);
        final ModeProperty mode = new ModeProperty("Mode", 0, new String[]{"OFF", "ON", "FANCY"});
        final IntProperty count = new IntProperty("Count", 5, 0, 10);
        final BooleanProperty hiddenSetting = new BooleanProperty("Hidden", true, () -> false);

        LegacyFixture() {
            super("ESP", false);
        }
    }

    /** New-framework fixture with the same names, defaults and kinds. */
    static final class ManagedFixture extends Module {
        final Setting.Bool flag = new Setting.Bool("Flag", true);
        final Setting.Mode mode = new Setting.Mode("Mode", 0, "OFF", "ON", "FANCY");
        final Setting.Int count = new Setting.Int("Count", 5, 0, 10);
        final Setting.Bool hiddenSetting = new Setting.Bool("Hidden", true, () -> false);

        ManagedFixture() {
            super("ESP", "fixture", Category.RENDER);
            this.setting(this.flag);
            this.setting(this.mode);
            this.setting(this.count);
            this.setting(this.hiddenSetting);
            this.attach(new EventBus());
        }
    }

    public static void main(String[] args) {
        contract("legacy", legacyCatalog());
        contract("managed", managedCatalog());

        System.out.println();
        System.out.println("module catalog contract: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static ModuleCatalog legacyCatalog() {
        LegacyFixture fixture = new LegacyFixture();
        PropertyManager properties = new PropertyManager();
        ArrayList<zomrat.clientother.property.Property<?>> declared =
                new ArrayList<zomrat.clientother.property.Property<?>>();
        declared.add(fixture.flag);
        declared.add(fixture.mode);
        declared.add(fixture.count);
        declared.add(fixture.hiddenSetting);
        properties.properties.put(fixture.getClass(), declared);
        // Explicit category so the contract does not depend on the provisional name map.
        return LegacyModuleCatalog.of(java.util.Collections.singletonList(fixture), properties,
                module -> Category.RENDER);
    }

    private static ModuleCatalog managedCatalog() {
        ModuleManager manager = new ModuleManager(new EventBus());
        manager.register(new ManagedFixture(), false);
        return new ModuleManagerCatalog(manager);
    }

    private static void contract(String label, ModuleCatalog catalog) {
        String p = label + ": ";

        // registry surface
        eq(p + "one module", 1, catalog.modules().size());
        check(p + "lookup by name", catalog.byName("ESP") != null);
        check(p + "lookup is case-insensitive", catalog.byName("esp") != null);
        check(p + "unknown name is null", catalog.byName("Nope") == null);
        eq(p + "category", Category.RENDER, catalog.byName("ESP").category());
        eq(p + "category filter", 1, catalog.byCategory(Category.RENDER).size());
        eq(p + "empty category filter", 0, catalog.byCategory(Category.COMBAT).size());

        // enable state
        CatalogModule entry = catalog.byName("ESP");
        eq(p + "starts disabled", false, entry.enabled());
        check(p + "setEnabled by name", catalog.setEnabled("ESP", true));
        eq(p + "enabled after set", true, entry.enabled());
        check(p + "unknown name rejected", !catalog.setEnabled("Nope", true));
        eq(p + "key/hidden/hold defaults", true, entry.key() == 0 && !entry.hidden() && !entry.hold());

        // settings surface
        eq(p + "four settings", 4, entry.settings().size());
        check(p + "settings list cached", entry.settings() == entry.settings());

        CatalogSetting flag = find(entry, "Flag");
        eq(p + "boolean kind", SettingKind.BOOLEAN, flag.kind());
        eq(p + "boolean value", "true", flag.valueText());
        eq(p + "boolean prompt", "true/false", flag.prompt());
        check(p + "boolean set", flag.setText("false"));
        eq(p + "boolean after set", "false", flag.valueText());

        CatalogSetting mode = find(entry, "Mode");
        eq(p + "mode kind", SettingKind.MODE, mode.kind());
        eq(p + "mode value", "OFF", mode.valueText());
        eq(p + "mode count", 3, mode.modes().size());
        eq(p + "mode prompt lists modes", "OFF, ON, FANCY", mode.prompt());
        check(p + "mode set by name", mode.setText("FANCY"));
        eq(p + "mode after set", "FANCY", mode.valueText());
        check(p + "unknown mode rejected", !mode.setText("NOPE"));
        eq(p + "mode unchanged", "FANCY", mode.valueText());

        CatalogSetting count = find(entry, "Count");
        eq(p + "int kind", SettingKind.INT, count.kind());
        eq(p + "int prompt", "0-10", count.prompt());
        near(p + "int minimum", 0.0F, count.minimum());
        near(p + "int maximum", 10.0F, count.maximum());
        check(p + "int set", count.setText("7"));
        eq(p + "int after set", "7", count.valueText());
        check(p + "int garbage rejected", !count.setText("abc"));
        check(p + "int out of range rejected", !count.setText("99"));
        eq(p + "int unchanged", "7", count.valueText());

        CatalogSetting hidden = find(entry, "Hidden");
        check(p + "visibility supplier honoured", !hidden.visible());
        check(p + "non-mode settings expose no modes", flag.modes().isEmpty());
        check(p + "non-numeric settings expose no bounds", Float.isNaN(flag.minimum()));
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
