package dev.m1ckey.zombies.module;

/**
 * Kind of a setting, for UI widgets that must pick a controller.
 *
 * <p>Mirrors the legacy property types 1:1 so the adapter can present existing modules without the UI
 * having to know either type system.</p>
 */
public enum SettingKind {

    BOOLEAN,
    INT,
    FLOAT,
    PERCENT,
    MODE,
    COLOR,
    TEXT,
    BOUNDS
}
