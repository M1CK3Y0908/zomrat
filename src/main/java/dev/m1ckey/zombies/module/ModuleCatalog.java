package dev.m1ckey.zombies.module;

import java.util.List;

/**
 * The UI's only view of the module registry.
 *
 * <p>Introducing this interface is what unblocks the module migration (roadmap amendment, Phase 5b):
 * the UI can be switched to it page by page while modules are still legacy, and later the same UI works
 * unchanged against new-style modules. Nothing in {@code ui/} should reach into a registry map.</p>
 */
public interface ModuleCatalog {

    /** Every module, in registration order. */
    List<CatalogModule> modules();

    /** Modules of one category, in registration order. */
    List<CatalogModule> byCategory(Category category);

    /** Lookup by frozen name (case-insensitive); null when absent. */
    CatalogModule byName(String name);

    /**
     * Enables or disables a module by name.
     *
     * @return true when a module with that name exists (the state may already have matched)
     */
    boolean setEnabled(String name, boolean enabled);
}
