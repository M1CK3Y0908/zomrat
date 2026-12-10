package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.zombies.EnemyClassification;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;

/**
 * Result of matching an entity against the rule corpus. Immutable value object.
 */
public final class ThreatRule {

    private final String id;
    private final String displayName;
    private final ThreatLevel level;
    private final EnemyClassification classification;
    private final String note;
    private final boolean visible;

    ThreatRule(String id, ThreatLevel level, EnemyClassification classification, String note, boolean visible) {
        this(id, null, level, classification, note, visible);
    }

    ThreatRule(String id, String displayName, ThreatLevel level, EnemyClassification classification,
               String note, boolean visible) {
        this.id = id;
        this.displayName = displayName != null ? displayName : display(id);
        this.level = level;
        this.classification = classification;
        this.note = note == null ? "" : note;
        this.visible = visible;
    }

    private static String display(String id) {
        // Legacy used fixed English display names, e.g. ENDER_ZOMBIE -> "Ender Zombie".
        String lower = id.toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
        StringBuilder out = new StringBuilder(lower.length());
        boolean upper = true;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            out.append(upper ? Character.toUpperCase(c) : c);
            upper = c == ' ';
        }
        return out.toString();
    }

    public String id() {
        return this.id;
    }

    public String displayName() {
        return this.displayName;
    }

    public ThreatLevel level() {
        return this.level;
    }

    public EnemyClassification classification() {
        return this.classification;
    }

    public String note() {
        return this.note;
    }

    /** False for enemies tracked while invisible (shady skeleton, sentinel, invisible zombie). */
    public boolean isVisible() {
        return this.visible;
    }

    @Override
    public String toString() {
        return this.id + "(" + this.level + ")";
    }
}
