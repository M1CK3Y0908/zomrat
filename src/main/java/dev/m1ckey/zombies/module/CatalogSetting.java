package dev.m1ckey.zombies.module;

import java.util.List;

/**
 * Read-mostly view of one setting, as the UI needs it.
 *
 * <p>Deliberately narrow: name (the frozen config key), a display label, the kind, the formatted value,
 * the prompt (range or mode list), visibility and a setter. The UI never sees a property object, so
 * either type system can sit behind it.</p>
 */
public interface CatalogSetting {

    /** Frozen persistence key. */
    String name();

    /** Text shown next to the control (same as {@link #name()} for legacy settings). */
    String label();

    SettingKind kind();

    /** Current value rendered without formatting codes. */
    String valueText();

    /** Range or mode list hint; empty when not applicable. */
    String prompt();

    /** For {@link SettingKind#MODE}: the selectable modes, otherwise empty. */
    List<String> modes();

    /** Numeric lower bound, or {@code Float.NaN} when not applicable. */
    float minimum();

    /** Numeric upper bound, or {@code Float.NaN} when not applicable. */
    float maximum();

    /** Whether the UI should show this setting right now. */
    boolean visible();

    /**
     * Applies text input.
     *
     * @return true when the value changed; false for invalid input (never throws)
     */
    boolean setText(String text);
}
