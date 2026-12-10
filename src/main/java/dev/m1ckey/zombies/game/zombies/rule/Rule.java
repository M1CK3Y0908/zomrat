package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.EntitySignature;

import dev.m1ckey.zombies.game.zombies.EnemyClassification;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;

import java.util.Locale;

/**
 * One row of the special-enemy corpus.
 *
 * <p>Every condition is optional; a rule matches when all configured conditions hold. The corpus is
 * an ordered list and the first match wins, exactly like the legacy {@code if} chain. Conditions are
 * data (keywords, signature, map, round, flags) rather than code, so the corpus is reviewable as a
 * table and testable without Minecraft.</p>
 */
final class Rule {

    private final String id;
    private final ThreatLevel level;
    private final EnemyClassification classification;
    private final String note;

    private String displayName;

    private String[] any = new String[0];
    private String[] none = new String[0];
    private ZombiesMap map;
    private int minRound;
    private EntitySignature signature;
    private Boolean invisible;
    private boolean invisibleOrName;
    private boolean baby;
    private boolean charged;
    private boolean requiresDiamondSword;
    private boolean requiresArmor;
    private float minMaxHealth;
    private boolean pigmanVariant;
    private boolean visible = true;

    private Rule(String id, ThreatLevel level, EnemyClassification classification, String note) {
        this.id = id;
        this.level = level;
        this.classification = classification;
        this.note = note;
    }

    static Rule of(String id, ThreatLevel level, EnemyClassification classification, String note) {
        return new Rule(id, level, classification, note);
    }

    Rule any(String... keywords) {
        this.any = keywords;
        return this;
    }

    /** Overrides the display name where the legacy string differs from the id's title case. */
    Rule display(String displayName) {
        this.displayName = displayName;
        return this;
    }

    Rule none(String... keywords) {
        this.none = keywords;
        return this;
    }

    Rule map(ZombiesMap map) {
        this.map = map;
        return this;
    }

    Rule minRound(int round) {
        this.minRound = round;
        return this;
    }

    Rule signature(EntitySignature signature) {
        this.signature = signature;
        return this;
    }

    /** Requires the entity to be invisible (or, with {@link #invisibleOrName()}, to match by name). */
    Rule invisible() {
        this.invisible = Boolean.TRUE;
        return this;
    }

    /** Matches when the entity is invisible OR its name contains one of {@code any}. */
    Rule invisibleOrName() {
        this.invisibleOrName = true;
        return this;
    }

    Rule baby() {
        this.baby = true;
        return this;
    }

    Rule charged() {
        this.charged = true;
        return this;
    }

    Rule diamondSword() {
        this.requiresDiamondSword = true;
        return this;
    }

    Rule armor() {
        this.requiresArmor = true;
        return this;
    }

    Rule minMaxHealth(float health) {
        this.minMaxHealth = health;
        return this;
    }

    Rule hidden() {
        this.visible = false;
        return this;
    }

    /**
     * Resolves the id with a {@code _PIGMAN} / {@code _ZOMBIE} suffix from the name.
     * Legacy: {@code "murder" -> MURDER_PIGMAN if the name also contains "pigman", else MURDER_ZOMBIE}.
     */
    Rule pigmanVariant() {
        this.pigmanVariant = true;
        return this;
    }

    boolean matches(String nameLower, RuleContext context) {
        if (this.map != null && context.map != this.map) {
            return false;
        }
        if (this.minRound > 0 && context.round < this.minRound) {
            return false;
        }
        if (this.signature != null && context.signature != this.signature) {
            return false;
        }
        if (this.invisible != null && context.invisible != this.invisible) {
            return false;
        }
        if (this.baby && !context.baby) {
            return false;
        }
        if (this.charged && !context.chargedCreeper) {
            return false;
        }
        if (this.requiresDiamondSword && !context.diamondSword) {
            return false;
        }
        if (this.requiresArmor && !context.ironOrChainArmor) {
            return false;
        }
        if (this.minMaxHealth > 0.0F && context.maxHealth < this.minMaxHealth) {
            return false;
        }
        if (this.invisibleOrName) {
            if (!context.invisible && !containsAny(nameLower, this.any)) {
                return false;
            }
        } else if (this.any.length > 0 && !containsAny(nameLower, this.any)) {
            return false;
        }
        if (this.none.length > 0 && containsAny(nameLower, this.none)) {
            return false;
        }
        return true;
    }

    ThreatRule build(String nameLower) {
        String resolvedId = this.id;
        if (this.pigmanVariant) {
            resolvedId = nameLower.contains("pigman") ? this.id + "_PIGMAN" : this.id + "_ZOMBIE";
        }
        return new ThreatRule(resolvedId, this.displayName, this.level, this.classification,
                this.note, this.visible);
    }

    private static boolean containsAny(String haystack, String[] needles) {
        for (int i = 0; i < needles.length; i++) {
            if (haystack.contains(needles[i])) {
                return true;
            }
        }
        return false;
    }

    static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
