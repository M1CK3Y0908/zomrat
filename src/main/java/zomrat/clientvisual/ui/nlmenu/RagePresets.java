package zomrat.clientvisual.ui.nlmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import zomrat.Zomrat;
import zomrat.clientother.module.modules.Rage;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.BoundsProperty;
import zomrat.clientother.property.properties.ColorProperty;
import zomrat.clientother.property.properties.FloatProperty;
import zomrat.clientother.property.properties.IntProperty;
import zomrat.clientother.property.properties.ModeProperty;
import zomrat.clientother.property.properties.PercentProperty;
import zomrat.clientother.property.properties.TextProperty;

/**
 * Neverlose-style weapon presets. The MAIN settings stay on the module and are shared by
 * every preset; everything else is snapshotted per preset and applied to the module for the
 * weapon that is currently held (falling back to the Global preset).
 */
public final class RagePresets {
    public static final class Preset {
        public String name;
        public String weapon;
        public JsonObject values = new JsonObject();
    }

    private static final File FILE = new File("config/Zomrat/rage_presets.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final RagePresets INSTANCE = new RagePresets();
    private static final Set<String> MAIN = new HashSet<>(Arrays.asList(
            "SilentAim", "FOV", "Swap", "SaveOne", "AutoFire", "FireDelay(ms)",
            "MovementFix", "SwapDelay(ms)"));

    public static final String[] WEAPON_KEYS = {"global", "pistol", "rifle", "shotgun", "flame", "soaker",
            "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel"};

    final List<Preset> presets = new ArrayList<>();
    private String selectedName;
    private String appliedWeapon;
    private boolean suspended;
    private long lastSave;

    public static RagePresets get() {
        return INSTANCE;
    }

    private RagePresets() {
        load();
    }

    public List<Preset> all() {
        ensureGlobal();
        return presets;
    }

    public Preset selected() {
        ensureGlobal();
        if (selectedName != null) {
            for (Preset preset : presets) {
                if (preset.name.equals(selectedName)) return preset;
            }
        }
        Preset global = globalPreset();
        selectedName = global == null ? null : global.name;
        return global;
    }

    public String selectedName() {
        Preset preset = selected();
        return preset == null ? "Global" : preset.name;
    }

    public boolean hasPresetFor(String weapon) {
        if (weapon == null || "global".equals(weapon)) return false;
        for (Preset preset : presets) {
            if (weapon.equals(preset.weapon)) return true;
        }
        return false;
    }

    public Preset presetFor(String weapon) {
        for (Preset preset : presets) {
            if (Objects.equals(weapon, preset.weapon)) return preset;
        }
        return globalPreset();
    }

    public Preset create(String weapon) {
        ensureGlobal();
        if (hasPresetFor(weapon)) return presetFor(weapon);
        Preset preset = new Preset();
        preset.weapon = weapon;
        preset.name = unique(weapon, weaponLabel(weapon));
        preset.values = snapshot();
        presets.add(preset);
        selectPreset(preset);
        return preset;
    }

    public void delete(Preset preset) {
        if (preset == null || "global".equals(preset.weapon)) return;
        boolean wasSelected = Objects.equals(selectedName, preset.name);
        presets.remove(preset);
        if (wasSelected) {
            Preset global = globalPreset();
            selectedName = global == null ? null : global.name;
            if (global != null) apply(global);
        }
        if (Objects.equals(appliedWeapon, preset.weapon)) appliedWeapon = null;
        saveNow();
    }

    public void selectPreset(Preset preset) {
        Preset current = selected();
        if (current != null && current != preset) capture(current);
        selectedName = preset.name;
        apply(preset);
        appliedWeapon = null;
        saveNow();
    }

    /** Forces the next tick to re-apply the preset of the held weapon. */
    public void invalidate() {
        appliedWeapon = null;
    }

    public void suspend(boolean value) {
        suspended = value;
        if (value) appliedWeapon = null;
    }

    public void applySelected() {
        Preset preset = selected();
        if (preset != null) apply(preset);
    }

    public void captureSelected() {
        Preset preset = selected();
        if (preset != null) capture(preset);
    }

    /** Called from the Rage tick: keeps the module on the preset of the weapon currently held. */
    public void applyForHeldWeapon(String weapon) {
        if (suspended) return;
        ensureGlobal();
        String key = weapon == null ? "global" : weapon;
        if (Objects.equals(key, appliedWeapon)) return;
        appliedWeapon = key;
        Preset preset = presetFor(key);
        if (preset != null) apply(preset);
    }

    private void ensureGlobal() {
        if (globalPreset() != null) return;
        Rage rage = rage();
        if (rage == null) return;
        Preset preset = new Preset();
        preset.weapon = "global";
        preset.name = "Global";
        preset.values = snapshot();
        presets.add(preset);
        if (selectedName == null) selectedName = preset.name;
        saveNow();
    }

    private Preset globalPreset() {
        for (Preset preset : presets) {
            if ("global".equals(preset.weapon)) return preset;
        }
        return null;
    }

    private void capture(Preset preset) {
        preset.values = snapshot();
        save();
    }

    private void apply(Preset preset) {
        List<Property<?>> properties = rageProperties();
        if (properties == null) return;
        for (Property<?> property : properties) {
            if (MAIN.contains(property.getName())) continue;
            JsonElement value = preset.values.get(property.getName());
            if (value != null) write(property, value);
        }
    }

    private JsonObject snapshot() {
        JsonObject values = new JsonObject();
        List<Property<?>> properties = rageProperties();
        if (properties == null) return values;
        for (Property<?> property : properties) {
            if (MAIN.contains(property.getName())) continue;
            JsonElement encoded = encode(property);
            if (encoded != null) values.add(property.getName(), encoded);
        }
        return values;
    }

    private static Rage rage() {
        Object module = Zomrat.moduleManager == null ? null : Zomrat.moduleManager.getModule(Rage.class);
        return module instanceof Rage ? (Rage) module : null;
    }

    private static List<Property<?>> rageProperties() {
        return Zomrat.propertyManager == null ? null : Zomrat.propertyManager.properties.get(Rage.class);
    }

    private static JsonElement encode(Property<?> property) {
        Object value = property.getValue();
        if (value instanceof Boolean) return new com.google.gson.JsonPrimitive((Boolean) value);
        if (value instanceof Float) return new com.google.gson.JsonPrimitive((Float) value);
        if (value instanceof Integer) return new com.google.gson.JsonPrimitive((Integer) value);
        if (value instanceof String) return new com.google.gson.JsonPrimitive((String) value);
        if (value instanceof float[]) {
            JsonArray array = new JsonArray();
            for (float part : (float[]) value) array.add(new com.google.gson.JsonPrimitive(part));
            return array;
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void write(Property<?> property, JsonElement element) {
        try {
            if (property instanceof BooleanProperty) {
                ((Property) property).setValue(element.getAsBoolean());
            } else if (property instanceof FloatProperty) {
                ((Property) property).setValue(element.getAsFloat());
            } else if (property instanceof IntProperty || property instanceof PercentProperty
                    || property instanceof ModeProperty || property instanceof ColorProperty) {
                ((Property) property).setValue(element.getAsInt());
            } else if (property instanceof TextProperty) {
                ((Property) property).setValue(element.getAsString());
            } else if (property instanceof BoundsProperty) {
                JsonArray array = element.getAsJsonArray();
                ((Property) property).setValue(new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat()});
            }
        } catch (RuntimeException ignored) {
            // keep the live value when a stored one cannot be parsed
        }
    }

    private String unique(String weapon, String name) {
        String candidate = name;
        int suffix = 2;
        while (taken(weapon, candidate)) candidate = name + " " + suffix++;
        return candidate;
    }

    private boolean taken(String weapon, String name) {
        for (Preset preset : presets) {
            if (weapon.equals(preset.weapon) && preset.name.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static String weaponKeyFor(Item item) {
        if (item == Items.wooden_hoe) return "pistol";
        if (item == Items.stone_hoe) return "rifle";
        if (item == Items.iron_hoe) return "shotgun";
        if (item == Items.golden_hoe) return "flame";
        if (item == Items.diamond_hoe) return "soaker";
        if (item == Items.wooden_shovel) return "sniper";
        if (item == Items.stone_shovel) return "rocket";
        if (item == Items.iron_shovel) return "dart";
        if (item == Items.golden_shovel) return "rainbow";
        if (item == Items.golden_pickaxe) return "goldDigger";
        if (item == Items.diamond_pickaxe) return "zapper";
        if (item == Items.shears) return "elder";
        if (item == Items.flint_and_steel) return "dbarrel";
        return "global";
    }

    public static String weaponLabel(String weapon) {
        switch (weapon) {
            case "pistol": return "Pistols";
            case "rifle": return "Rifles";
            case "shotgun": return "Shotguns";
            case "flame": return "Flamethrowers";
            case "soaker": return "Soakers";
            case "sniper": return "Snipers";
            case "rocket": return "Rocket Launchers";
            case "dart": return "Darts";
            case "rainbow": return "Rainbow";
            case "goldDigger": return "Gold Diggers";
            case "zapper": return "Zappers";
            case "elder": return "Elder";
            case "dbarrel": return "Double Barrels";
            default: return "Global";
        }
    }

    private void save() {
        long now = System.currentTimeMillis();
        if (now - lastSave < 300L) return;
        saveNow();
    }

    public void saveNow() {
        lastSave = System.currentTimeMillis();
        JsonObject root = new JsonObject();
        JsonArray array = new JsonArray();
        for (Preset preset : presets) {
            JsonObject object = new JsonObject();
            object.addProperty("name", preset.name);
            object.addProperty("weapon", preset.weapon);
            object.add("values", preset.values);
            array.add(object);
        }
        root.add("presets", array);
        if (selectedName != null) root.addProperty("selected", selectedName);
        File parent = FILE.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return;
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (IOException ignored) {
            // a read-only config folder must never break the menu
        }
    }

    private void load() {
        if (!FILE.isFile()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8)) {
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            JsonArray array = root.has("presets") ? root.getAsJsonArray("presets") : new JsonArray();
            for (JsonElement element : array) {
                if (!element.isJsonObject()) continue;
                JsonObject object = element.getAsJsonObject();
                Preset preset = new Preset();
                preset.name = object.has("name") ? object.get("name").getAsString() : "Preset";
                preset.weapon = object.has("weapon") ? object.get("weapon").getAsString() : "global";
                preset.values = object.has("values") && object.get("values").isJsonObject()
                        ? object.getAsJsonObject("values") : new JsonObject();
                presets.add(preset);
            }
            selectedName = root.has("selected") ? root.get("selected").getAsString() : null;
        } catch (Exception ignored) {
            presets.clear();
            selectedName = null;
        }
    }
}
