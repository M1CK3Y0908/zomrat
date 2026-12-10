package dev.m1ckey.zombies.module;

/**
 * Module grouping for the GUI and for configuration listings.
 *
 * <p>This is <b>new</b>: the audited source had no category type at all - its ClickGUI kept
 * hardcoded module lists, and three shipped modules appeared in no page (Phase 0, finding M-7). The
 * enum mirrors the pages the existing UI already exposes, so the visual layout can be preserved
 * while the membership becomes queryable.</p>
 */
public enum Category {

    COMBAT("Combat"),
    RENDER("Render"),
    PLAYER("Player"),
    WORLD("World"),
    MISC("Misc");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return this.displayName;
    }
}
