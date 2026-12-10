package dev.m1ckey.zombies.test;

import com.google.gson.JsonObject;
import dev.m1ckey.zombies.config.ConfigDocument;
import dev.m1ckey.zombies.config.ConfigStore;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.module.Category;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.setting.Setting;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Fixtures for the new configuration layer.
 *
 * <p>These pin the compatibility contract the audit established (finding C-06): module <b>display
 * names</b> and setting <b>names</b> are the on-disk keys, and a partial file must never reset values it
 * does not mention. They also pin the improvement over the legacy writer: unknown blocks survive.</p>
 */
public final class ConfigStoreTest {

    private static int passed;
    private static int failed;

    private ConfigStoreTest() {
    }

    /** Legacy-shaped module: display name "HUD" with legacy setting names. */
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

    /** Legacy-shaped module: display name "ESP" with a mode setting that round-trips as a string. */
    static final class EspLike extends Module {
        final Setting.Mode mode = new Setting.Mode("mode", 3, "NONE", "2D", "3D", "OUTLINE");

        EspLike() {
            super("ESP", "fixture", Category.RENDER);
            this.setting(this.mode);
        }
    }

    public static void main(String[] args) throws Exception {
        // Each case gets a fresh registry: earlier cases intentionally change module state (the legacy
        // file disables HUD and sets Rage X to 77), and sharing it made assertions depend on order.
        writesLegacyLayout(registry());
        readsLegacyFile(registry());
        partialFileKeepsDefaults();
        unknownBlocksSurvive(registry());
        corruptFileIsSafe();
        fileRoundTrip(registry());

        System.out.println();
        System.out.println("config store: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static ModuleManager registry() {
        ModuleManager modules = new ModuleManager(new EventBus());
        modules.register(new HudLike(), true);
        modules.register(new EspLike(), false);
        return modules;
    }

    private static void writesLegacyLayout(ModuleManager modules) {
        ConfigStore store = ConfigStore.empty();
        eq("config: modules written", 2, store.writeFrom(modules));

        JsonObject hud = store.document().moduleBlock("HUD");
        check("config: module block keyed by display name", hud != null);
        check("config: toggled present", hud.has("toggled"));
        check("config: key present", hud.has("key"));
        check("config: hidden present", hud.has("hidden"));
        check("config: hold present", hud.has("hold"));
        check("config: setting keyed by setting name", hud.has("Rage Indicator"));
        eq("config: setting value", true, hud.get("Animations").getAsBoolean());
        eq("config: int setting value", 5, hud.get("Rage X").getAsInt());

        JsonObject esp = store.document().moduleBlock("ESP");
        check("config: mode serialised as its name", esp.get("mode").isJsonPrimitive()
                && esp.get("mode").getAsString().equals("OUTLINE"));
    }

    private static void readsLegacyFile(ModuleManager modules) {
        String legacy = "{\n"
                + "  \"HUD\": { \"toggled\": false, \"key\": 42, \"hidden\": true, \"hold\": false,\n"
                + "           \"Animations\": false, \"Rage Indicator\": false, \"Rage X\": 77 },\n"
                + "  \"ESP\": { \"toggled\": true, \"key\": 0, \"hidden\": false, \"hold\": false,\n"
                + "           \"mode\": \"2D\" }\n"
                + "}";
        ConfigStore store = ConfigStore.of(ConfigDocument.parse(legacy));
        eq("config: modules applied", 2, store.readInto(modules));

        HudLike hud = modules.getAs(HudLike.class);
        eq("config: toggled applied (and subscription lifecycle follows)", false, hud.isEnabled());
        eq("config: key applied", 42, hud.key());
        eq("config: hidden applied", true, hud.isHidden());
        eq("config: bool setting applied", false, hud.animations.get());
        eq("config: int setting applied", 77, hud.rageX.get());

        EspLike esp = modules.getAs(EspLike.class);
        eq("config: enabled from file", true, esp.isEnabled());
        eq("config: mode read by name", 1, esp.mode.get());
    }

    private static void partialFileKeepsDefaults() {
        String partial = "{ \"HUD\": { \"toggled\": true, \"Animations\": true } }";
        ConfigStore store = ConfigStore.of(ConfigDocument.parse(partial));
        HudLike hud = new HudLike();
        ModuleManager fresh = new ModuleManager(new EventBus());
        fresh.register(hud, false);
        store.readInto(fresh);
        eq("config: missing setting keeps the default", 5, hud.rageX.get());
        eq("config: present setting applied", true, hud.animations.get());
        eq("config: module enabled by the file", true, hud.isEnabled());
    }

    private static void unknownBlocksSurvive(ModuleManager modules) {
        String withExtra = "{ \"OldModule\": { \"toggled\": true, \"Some Setting\": 3 },"
                + " \"HUD\": { \"toggled\": true, \"Unrelated Key\": \"keep me\" } }";
        ConfigStore store = ConfigStore.of(ConfigDocument.parse(withExtra));
        store.writeFrom(modules);

        check("config: unknown module preserved", store.document().hasModule("OldModule"));
        eq("config: unknown module value intact", 3,
                store.document().moduleBlock("OldModule").get("Some Setting").getAsInt());
        eq("config: unknown key inside a known block preserved", "keep me",
                store.document().moduleBlock("HUD").get("Unrelated Key").getAsString());
        eq("config: known module block still updated", true,
                store.document().moduleBlock("HUD").get("toggled").getAsBoolean());
    }

    private static void corruptFileIsSafe() {
        ConfigStore broken = ConfigStore.load(new File("does/not/exist.json"));
        eq("config: missing file yields empty document", 0, broken.document().size());
        check("config: missing file is not reported as an error", broken.lastError().isEmpty());

        File temp = null;
        try {
            temp = File.createTempFile("m1ckey-config-test", ".json");
            Files.write(temp.toPath(), "{ this is not json".getBytes(StandardCharsets.UTF_8));
            ConfigStore parsed = ConfigStore.load(temp);
            eq("config: corrupt file yields empty document", 0, parsed.document().size());
            check("config: corrupt file reports an error", !parsed.lastError().isEmpty());
        } catch (Exception problem) {
            check("config: corrupt file test could not run: " + problem, false);
        } finally {
            if (temp != null) {
                temp.delete();
            }
        }
    }

    private static void fileRoundTrip(ModuleManager modules) throws Exception {
        File dir = Files.createTempDirectory("m1ckey-config").toFile();
        File file = new File(dir, "default.json");
        try {
            ConfigStore store = ConfigStore.empty();
            store.writeFrom(modules);
            check("config: save succeeds", store.save(file));
            check("config: file exists", file.isFile());

            ConfigStore reloaded = ConfigStore.load(file);
            eq("config: reload sees both modules", 2, reloaded.document().size());
            eq("config: reloaded value", 5,
                    reloaded.document().moduleBlock("HUD").get("Rage X").getAsInt());
        } finally {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File child : files) {
                    child.delete();
                }
            }
            dir.delete();
        }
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
