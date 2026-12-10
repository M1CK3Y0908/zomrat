package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.EntitySignature;

import dev.m1ckey.zombies.game.zombies.ZombiesMap;

/**
 * Reusable per-entity scratch state for the rule engine.
 *
 * <p>Owned by the tracker and refilled before each classification, so classifying N entities per
 * tick allocates nothing. Public fields are intentional: this is a hot-path struct, not API.</p>
 */
public final class RuleContext {

    public ZombiesMap map = ZombiesMap.UNKNOWN;
    public int round;
    public EntitySignature signature = EntitySignature.OTHER;
    public float maxHealth;
    public boolean invisible;
    public boolean baby;
    public boolean chargedCreeper;
    public boolean diamondSword;
    public boolean ironOrChainArmor;
    /** Legacy boss rule: {@code EntitySlime.getSlimeSize() >= 8}. */
    public boolean bigSlime;

    /** Resets the per-entity fields; map and round are set by the caller once per tick. */
    public void resetEntity(EntitySignature signature, float maxHealth, boolean invisible, boolean baby,
                            boolean chargedCreeper, boolean diamondSword, boolean ironOrChainArmor) {
        this.signature = signature;
        this.maxHealth = maxHealth;
        this.invisible = invisible;
        this.baby = baby;
        this.chargedCreeper = chargedCreeper;
        this.diamondSword = diamondSword;
        this.ironOrChainArmor = ironOrChainArmor;
    }

    public void resetRound(ZombiesMap map, int round) {
        this.map = map;
        this.round = round;
    }
}
