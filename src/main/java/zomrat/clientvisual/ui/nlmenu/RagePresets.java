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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
 * Named Rage weapon presets, mirroring Neverlose's "weapon presets" concept: one
 * active preset per weapon group, each holding a full snapshot of the Rage settings.
 */
final class RagePresets {
    static final class Preset {
        String name;
        String weapon;
        JsonObject values = new JsonObject();
    }

    private static final File FILE = new File("config/Zomrat/rage_presets.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final RagePresets INSTANCE = new RagePresets();
    private static boolean appliedOnce;

    final List<Preset> presets = new ArrayList<>();
    final Map<String, String> active = new LinkedHashMap<>();
    private long lastSave;

    static RagePresets get() {
        return INSTANCE;
    }

    private RagePresets() {
        load();
    }

    List<Preset> forWeapon(String weapon) {
        List<Preset> result = new ArrayList<>();
        for (Preset preset : presets) {
            if (weapon.equals(preset.weapon)) result.add(preset);
        }
        return result;
    }

    Preset activePreset(String weapon) {
        String name = active.get(weapon);
        if (name == null) return null;
        for (Preset preset : presets) {
            if (weapon.equals(preset.weapon) && name.equals(preset.name)) return preset;
        }
        return null;
    }

    Preset create(String weapon, String name) {
        Preset preset = new Preset();
        preset.weapon = weapon;
        preset.name = unique(weapon, name, null);
        preset.values = snapshotValues();
        presets.add(preset);
        active.put(weapon, preset.name);
        saveNow();
        return preset;
    }

    void rename(Preset preset, String name) {
        if (preset == null || name == null) return;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return;
        String old = preset.name;
        preset.name = unique(preset.weapon, trimmed, preset);
        if (Objects.equals(active.get(preset.weapon), old)) {
            active.put(preset.weapon, preset.name);
        }
        saveNow();
    }

    void delete(Preset preset) {
        if (preset == null) return;
        presets.remove(preset);
        if (Objects.equals(active.get(preset.weapon), preset.name)) {
            active.remove(preset.weapon);
        }
        saveNow();
    }

    void select(String weapon, String name) {
        Preset preset = null;
        for (Preset candidate : presets) {
            if (weapon.equals(candidate.weapon) && candidate.name.equals(name)) {
                preset = candidate;
                break;
            }
        }
        if (preset == null) return;
        active.put(weapon, preset.name);
        apply(preset);
        saveNow();
    }

    void clearActive(String weapon) {
        active.remove(weapon);
        saveNow();
    }

    void applyActive(String weapon) {
        Preset preset = activePreset(weapon);
        if (preset != null) apply(preset);
    }

    /** Applies once when the menu is first opened so a saved preset survives a restart. */
    void applyOnFirstOpen(String weapon) {
        if (appliedOnce) return;
        appliedOnce = true;
        applyActive(weapon);
    }

    /** Stores the live Rage values back into the active preset after an edit. */
    void capture(String weapon) {
        Preset preset = activePreset(weapon);
        if (preset == null) return;
        preset.values = snapshotValues();
        save();
    }

    private void apply(Preset preset) {
        List<Property<?>> properties = rageProperties();
        if (properties == null) return;
        Map<String, Property<?>> byName = new LinkedHashMap<>();
        for (Property<?> property : properties) {
            byName.put(property.getName(), property);
        }
        for (Map.Entry<String, JsonElement> entry : preset.values.entrySet()) {
            Property<?> property = byName.get(entry.getKey());
            if (property != null) write(property, entry.getValue());
        }
    }

    private JsonObject snapshotValues() {
        JsonObject values = new JsonObject();
        List<Property<?>> properties = rageProperties();
        if (properties == null) return values;
        for (Property<?> property : properties) {
            JsonElement encoded = encode(property);
            if (encoded != null) values.add(property.getName(), encoded);
        }
        return values;
    }

    private static List<Property<?>> rageProperties() {
        return Zomrat.propertyManager.properties.get(Rage.class);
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

    private String unique(String weapon, String name, Preset ignoring) {
        String base = name == null || name.trim().isEmpty() ? "Preset" : name.trim();
        String candidate = base;
        int suffix = 2;
        while (taken(weapon, candidate, ignoring)) {
            candidate = base + " " + suffix++;
        }
        return candidate;
    }

    private boolean taken(String weapon, String name, Preset ignoring) {
        for (Preset preset : presets) {
            if (preset == ignoring) continue;
            if (weapon.equals(preset.weapon) && preset.name.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private void save() {
        long now = System.currentTimeMillis();
        if (now - lastSave < 300L) return;
        saveNow();
    }

    void saveNow() {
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
        JsonObject activeObject = new JsonObject();
        for (Map.Entry<String, String> entry : active.entrySet()) {
            activeObject.addProperty(entry.getKey(), entry.getValue());
        }
        root.add("active", activeObject);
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
            if (root.has("active") && root.get("active").isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("active").entrySet()) {
                    active.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        } catch (Exception ignored) {
            presets.clear();
            active.clear();
        }
    }
}
