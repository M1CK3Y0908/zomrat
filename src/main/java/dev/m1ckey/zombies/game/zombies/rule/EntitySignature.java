package dev.m1ckey.zombies.game.zombies.rule;

/**
 * Coarse entity-type hints for rules that cannot be decided from the display name alone.
 *
 * <p>Deliberately a small enum instead of {@code instanceof} chains: the rules package must stay
 * testable without Minecraft, and the live adapter maps an entity to a signature once per tick.</p>
 */
public enum EntitySignature {

    OTHER,
    ZOMBIE,
    PIG_ZOMBIE,
    SKELETON,
    WITHER_SKELETON,
    GUARDIAN,
    WOLF,
    SLIME,
    MAGMA_CUBE,
    CAVE_SPIDER,
    SPIDER,
    CREEPER,
    WITCH,
    BLAZE,
    GHAST,
    IRON_GOLEM,
    ENDERMITE,
    SILVERFISH,
    GIANT_ZOMBIE,
    WITHER;

    public boolean isSlimeFamily() {
        return this == SLIME || this == MAGMA_CUBE;
    }
}
