package dev.m1ckey.zombies.module;

import java.util.List;

/**
 * Read-mostly view of one module for the UI.
 *
 * <p>Instances are long lived views over a live module (they are not per-frame snapshots), because the UI
 * polls them every frame while a page is open. The settings list is built once.</p>
 */
public interface CatalogModule {

    /** Frozen config key (the module's display name). */
    String name();

    String label();

    String description();

    Category category();

    boolean enabled();

    int key();

    boolean hidden();

    boolean hold();

    /** Settings, in a stable order. */
    List<CatalogSetting> settings();

    /**
     * Flips the module.
     *
     * @return the new enabled state
     */
    boolean toggle();

    boolean setEnabled(boolean enabled);
}
