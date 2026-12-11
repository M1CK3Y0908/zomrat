/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.Random;

public class EnchantmentNameParts {
    private static final EnchantmentNameParts instance = new EnchantmentNameParts();
    private Random rand = new Random();
    private String[] namePartsArray = "the elder scrolls klaatu berata niktu xyzzy bless curse light darkness fire air earth water hot dry cold wet ignite snuff embiggen twist shorten stretch fiddle destroy imbue galvanize enchant free limited range of towards inside sphere cube self other ball mental physical grow shrink demon elemental spirit animal creature beast humanoid undead fresh stale ".split(" ");

    private EnchantmentNameParts() {
    }

    public static EnchantmentNameParts getInstance() {
        return instance;
    }

    public String generateNewRandomName() {
        int n = this.rand.nextInt(2) + 3;
        String \u26032 = "";
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            if (\u2603 > 0) {
                \u26032 = \u26032 + " ";
            }
            \u26032 = \u26032 + this.namePartsArray[this.rand.nextInt(this.namePartsArray.length)];
        }
        return \u26032;
    }

    public void reseedRandomGenerator(long l) {
        this.rand.setSeed(l);
    }
}

