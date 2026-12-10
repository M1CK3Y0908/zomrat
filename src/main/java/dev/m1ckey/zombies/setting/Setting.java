package dev.m1ckey.zombies.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * A typed, named, serialisable setting.
 *
 * <p><b>The name is the persistence key and is frozen.</b> The audit established that the client
 * stores module state as {@code { "<module display name>": { "<setting name>": value } }}, so
 * renaming a setting silently resets every user's value for it (Phase 0, finding C-06). Migration
 * therefore keeps every legacy name exactly.</p>
 *
 * <p>The nested implementations are the seven setting types the legacy client used, with identical
 * value types and identical JSON encodings (mode settings round-trip as their mode <em>string</em>,
 * colours as {@code %06X}, exactly as before).</p>
 *
 * @param <T> value type
 */
public abstract class Setting<T> {

    private final String name;
    private final T defaultValue;
    private final Predicate<T> validator;
    private final BooleanSupplier visibleChecker;
    private T value;
    private SettingOwner owner;

    protected Setting(String name, T defaultValue) {
        this(name, defaultValue, null, null);
    }

    protected Setting(String name, T defaultValue, Predicate<T> validator, BooleanSupplier visibleChecker) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("setting name must not be blank");
        }
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
        this.validator = validator;
        this.visibleChecker = visibleChecker;
    }

    public final String name() {
        return this.name;
    }

    public final T defaultValue() {
        return this.defaultValue;
    }

    public final T get() {
        return this.value;
    }

    /** True when the GUI should show this setting. */
    public final boolean isVisible() {
        return this.visibleChecker == null || this.visibleChecker.getAsBoolean();
    }

    /** Applies the value if the validator accepts it, then notifies the owner. */
    public boolean set(T next) {
        if (this.validator != null && !this.validator.test(next)) {
            return false;
        }
        this.value = next;
        if (this.owner != null) {
            this.owner.onSettingChanged(this.name);
        }
        return true;
    }

    /** Restores the value this setting was constructed with. */
    public void reset() {
        this.set(this.defaultValue);
    }

    public final SettingOwner owner() {
        return this.owner;
    }

    public final void bindOwner(SettingOwner owner) {
        this.owner = owner;
    }

    /** Writes this setting into {@code target} under {@link #name()}. */
    public abstract void write(JsonObject target);

    /** Reads this setting from {@code source}; false when absent or of the wrong type. */
    public abstract boolean read(JsonObject source);

    // ------------------------------------------------------------------ bulk helpers

    public static void writeAll(List<Setting<?>> settings, JsonObject target) {
        for (int i = 0; i < settings.size(); i++) {
            settings.get(i).write(target);
        }
    }

    /** Reads every setting whose key is present; returns the number of settings applied. */
    public static int readAll(List<Setting<?>> settings, JsonObject source) {
        int applied = 0;
        for (int i = 0; i < settings.size(); i++) {
            Setting<?> setting = settings.get(i);
            if (source.has(setting.name())) {
                try {
                    if (setting.read(source)) {
                        applied++;
                    }
                } catch (RuntimeException malformed) {
                    System.err.println("[settings] failed to read '" + setting.name() + "': " + malformed);
                }
            }
        }
        return applied;
    }

    static boolean hasPrimitive(JsonObject source, String name) {
        JsonElement element = source.get(name);
        return element != null && element.isJsonPrimitive();
    }

    static JsonPrimitive primitive(JsonObject source, String name) {
        return source.get(name).getAsJsonPrimitive();
    }

    // ================================================================== implementations

    /** Boolean toggle. */
    public static final class Bool extends Setting<Boolean> {
        public Bool(String name, boolean defaultValue) {
            super(name, defaultValue);
        }

        public Bool(String name, boolean defaultValue, BooleanSupplier visibleChecker) {
            super(name, defaultValue, null, visibleChecker);
        }

        public void toggle() {
            this.set(!this.get());
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.get());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            return this.set(primitive(source, this.name()).getAsBoolean());
        }
    }

    /** Integer with an inclusive range. */
    public static final class Int extends Setting<Integer> {
        private final int min;
        private final int max;

        public Int(String name, int defaultValue, int min, int max) {
            super(name, defaultValue, value -> value != null && value >= min && value <= max, null);
            this.min = min;
            this.max = max;
        }

        public int min() {
            return this.min;
        }

        public int max() {
            return this.max;
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.get());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            return this.set(primitive(source, this.name()).getAsInt());
        }
    }

    /** Floating point value with an inclusive range. */
    public static final class Float extends Setting<java.lang.Float> {
        private final float min;
        private final float max;

        public Float(String name, float defaultValue, float min, float max) {
            super(name, defaultValue, value -> value != null && value >= min && value <= max, null);
            this.min = min;
            this.max = max;
        }

        public float min() {
            return this.min;
        }

        public float max() {
            return this.max;
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.get());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            return this.set(primitive(source, this.name()).getAsFloat());
        }
    }

    /** Percentage 0-100, stored as the integer the legacy client used. */
    public static final class Percent extends Setting<Integer> {
        public Percent(String name, int defaultValue) {
            super(name, defaultValue, value -> value != null && value >= 0 && value <= 100, null);
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.get());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            return this.set(primitive(source, this.name()).getAsInt());
        }
    }

    /**
     * Index into a fixed list of mode names.
     *
     * <p>Serialised as the mode <em>string</em>, matching the legacy encoding, so existing configs
     * keep working and reordering the array does not corrupt values.</p>
     */
    public static final class Mode extends Setting<Integer> {
        private final String[] modes;

        public Mode(String name, int defaultIndex, String... modes) {
            super(name, defaultIndex, value -> value != null && value >= 0 && value < modes.length, null);
            this.modes = modes.clone();
        }

        public String[] modes() {
            return this.modes.clone();
        }

        public String currentName() {
            return this.modes[this.get()];
        }

        public boolean setByName(String modeName) {
            if (modeName == null) {
                return false;
            }
            for (int i = 0; i < this.modes.length; i++) {
                if (this.modes[i].equalsIgnoreCase(modeName.trim())) {
                    return this.set(i);
                }
            }
            return false;
        }

        public void cycle(int step) {
            int next = (this.get() + step) % this.modes.length;
            if (next < 0) {
                next += this.modes.length;
            }
            this.set(next);
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.currentName());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            JsonPrimitive value = primitive(source, this.name());
            if (value.isString()) {
                return this.setByName(value.getAsString());
            }
            return this.set(value.getAsInt());
        }
    }

    /** 24-bit RGB colour, serialised as six hex digits like the legacy client. */
    public static final class Color extends Setting<Integer> {
        public Color(String name, int defaultRgb) {
            super(name, defaultRgb & 0xFFFFFF,
                    value -> value != null && (value & ~0xFFFFFF) == 0, null);
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), String.format("%06X", this.get()));
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            JsonPrimitive value = primitive(source, this.name());
            try {
                if (value.isString()) {
                    return this.set(Integer.parseInt(value.getAsString().replace("#", ""), 16));
                }
                return this.set(value.getAsInt() & 0xFFFFFF);
            } catch (NumberFormatException malformed) {
                return false;
            }
        }
    }

    /** Free text. */
    public static final class Text extends Setting<String> {
        public Text(String name, String defaultValue) {
            super(name, defaultValue == null ? "" : defaultValue, value -> value != null, null);
        }

        @Override
        public void write(JsonObject target) {
            target.addProperty(this.name(), this.get());
        }

        @Override
        public boolean read(JsonObject source) {
            if (!hasPrimitive(source, this.name())) {
                return false;
            }
            return this.set(primitive(source, this.name()).getAsString());
        }
    }
}
