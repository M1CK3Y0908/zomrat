package dev.m1ckey.zombies.module;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Provisional category map for legacy modules.
 *
 * <p>The legacy client has no category concept at all (audit finding M-7): its GUI pages are hardcoded
 * lists, and three modules appear in none of them. Until each module is migrated and declares its own
 * category (Phase 5), the adapter needs a mapping; this one is derived from the pages the existing UI
 * uses, keyed by <b>display name</b> because that is the catalog's identity.</p>
 *
 * <p>Unknown names fall back to {@link Category#MISC} rather than being hidden, so a module can never be
 * unreachable again just because nobody added it to a list.</p>
 */
public final class LegacyCategories {

    private static final Map<String, Category> BY_NAME = new HashMap<String, Category>();

    static {
        combat("Rage");

        render("ESP", "Chams", "NameTags", "Fullbright", "HUD", "Radar", "BabyZombieWarning", "NoHurtCam",
                "ViewClip", "BulletTrails", "GhostTeammates", "NameHider", "ItemPhysics", "SkinLayers3D",
                "JumpCircles", "KillEffect", "TargetMarker", "BreadCrumbs", "HurtColor", "Ambience",
                "HighLight", "Crosshair", "ViewModel", "MotionCamera", "DownedESP", "DroppedPowerUpESP",
                "LastMobWarning");

        player("AutoRevive", "FlameTrail", "PerspectiveFollowing", "FreeLook", "FreeCam", "HologramFixer",
                "AiAssistant", "ChatBypass", "VisualAntiAim");

        misc("ClickGUI", "ClientTheme");
    }

    private LegacyCategories() {
    }

    private static void combat(String... names) {
        put(Category.COMBAT, names);
    }

    private static void render(String... names) {
        put(Category.RENDER, names);
    }

    private static void player(String... names) {
        put(Category.PLAYER, names);
    }

    private static void misc(String... names) {
        put(Category.MISC, names);
    }

    private static void put(Category category, String... names) {
        for (String name : names) {
            BY_NAME.put(name.toLowerCase(Locale.ROOT), category);
        }
    }

    /** Category for a display name; {@link Category#MISC} when unknown. */
    public static Category categoryOf(String displayName) {
        if (displayName == null) {
            return Category.MISC;
        }
        Category category = BY_NAME.get(displayName.toLowerCase(Locale.ROOT));
        return category == null ? Category.MISC : category;
    }

    /** Number of explicitly mapped names (diagnostics/tests). */
    public static int mappedNames() {
        return BY_NAME.size();
    }
}
