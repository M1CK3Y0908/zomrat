package dev.m1ckey.zombies.game;

/**
 * Coarse entity classification cached by {@link EntityTracker}.
 *
 * <p>Deliberately broad: the ESP-style 18-way {@code instanceof} chain that the audit found running
 * twice per frame is not replaced here by another chain - the tracker classifies once per tick and
 * consumers read the result. Fine-grained Hypixel enemy typing (boss, mini-boss, special) belongs to
 * the zombies rules layer in Phase 3.</p>
 */
public enum EntityKind {

    PLAYER,
    ARMOR_STAND,
    HOSTILE,
    PASSIVE,
    ITEM,
    PROJECTILE,
    OTHER
}
