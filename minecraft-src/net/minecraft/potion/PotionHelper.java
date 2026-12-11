/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.potion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IntegerCache;

public class PotionHelper {
    public static final String unusedString;
    public static final String sugarEffect;
    public static final String ghastTearEffect;
    public static final String spiderEyeEffect;
    public static final String fermentedSpiderEyeEffect;
    public static final String speckledMelonEffect;
    public static final String blazePowderEffect;
    public static final String magmaCreamEffect;
    public static final String redstoneEffect;
    public static final String glowstoneEffect;
    public static final String gunpowderEffect;
    public static final String goldenCarrotEffect;
    public static final String pufferfishEffect;
    public static final String rabbitFootEffect;
    private static final Map<Integer, String> potionRequirements;
    private static final Map<Integer, String> potionAmplifiers;
    private static final Map<Integer, Integer> DATAVALUE_COLORS;
    private static final String[] potionPrefixes;

    public static boolean checkFlag(int n, int n2) {
        return (n & 1 << n2) != 0;
    }

    private static int isFlagSet(int n, int n2) {
        return PotionHelper.checkFlag(n, n2) ? 1 : 0;
    }

    private static int isFlagUnset(int n, int n2) {
        return PotionHelper.checkFlag(n, n2) ? 0 : 1;
    }

    public static int getPotionPrefixIndex(int n) {
        return PotionHelper.getPotionPrefixIndexFlags(n, 5, 4, 3, 2, 1);
    }

    public static int calcPotionLiquidColor(Collection<PotionEffect> collection) {
        int n = 3694022;
        if (collection == null || collection.isEmpty()) {
            return n;
        }
        float \u26032 = 0.0f;
        float \u26033 = 0.0f;
        float \u26034 = 0.0f;
        float \u26035 = 0.0f;
        for (PotionEffect potionEffect : collection) {
            if (!potionEffect.getIsShowParticles()) continue;
            int n2 = Potion.potionTypes[potionEffect.getPotionID()].getLiquidColor();
            for (\u2603 = 0; \u2603 <= potionEffect.getAmplifier(); ++\u2603) {
                \u26032 += (float)(n2 >> 16 & 0xFF) / 255.0f;
                \u26033 += (float)(n2 >> 8 & 0xFF) / 255.0f;
                \u26034 += (float)(n2 >> 0 & 0xFF) / 255.0f;
                \u26035 += 1.0f;
            }
        }
        if (\u26035 == 0.0f) {
            return 0;
        }
        \u26032 = \u26032 / \u26035 * 255.0f;
        \u26033 = \u26033 / \u26035 * 255.0f;
        \u26034 = \u26034 / \u26035 * 255.0f;
        return (int)\u26032 << 16 | (int)\u26033 << 8 | (int)\u26034;
    }

    public static boolean getAreAmbient(Collection<PotionEffect> collection) {
        for (PotionEffect potionEffect : collection) {
            if (potionEffect.getIsAmbient()) continue;
            return false;
        }
        return true;
    }

    public static int getLiquidColor(int n, boolean bl) {
        Integer n2 = IntegerCache.getInteger(n);
        if (!bl) {
            if (DATAVALUE_COLORS.containsKey(n2)) {
                return DATAVALUE_COLORS.get(n2);
            }
            int n3 = PotionHelper.calcPotionLiquidColor(PotionHelper.getPotionEffects(n2, false));
            DATAVALUE_COLORS.put(n2, n3);
            return n3;
        }
        return PotionHelper.calcPotionLiquidColor(PotionHelper.getPotionEffects(n2, true));
    }

    public static String getPotionPrefix(int n) {
        \u2603 = PotionHelper.getPotionPrefixIndex(n);
        return potionPrefixes[\u2603];
    }

    private static int getPotionEffect(boolean bl, boolean bl2, boolean bl3, int n, int n2, int n3, int n4) {
        \u2603 = 0;
        if (bl) {
            \u2603 = PotionHelper.isFlagUnset(n4, n2);
        } else if (n != -1) {
            if (n == 0 && PotionHelper.countSetFlags(n4) == n2) {
                \u2603 = 1;
            } else if (n == 1 && PotionHelper.countSetFlags(n4) > n2) {
                \u2603 = 1;
            } else if (n == 2 && PotionHelper.countSetFlags(n4) < n2) {
                \u2603 = 1;
            }
        } else {
            \u2603 = PotionHelper.isFlagSet(n4, n2);
        }
        if (bl2) {
            \u2603 *= n3;
        }
        if (bl3) {
            \u2603 *= -1;
        }
        return \u2603;
    }

    private static int countSetFlags(int n) {
        \u2603 = 0;
        while (n > 0) {
            n &= n - 1;
            ++\u2603;
        }
        return \u2603;
    }

    private static int parsePotionEffects(String string, int n, int n2, int n3) {
        boolean \u26039;
        boolean \u26038;
        boolean \u26036;
        boolean \u260310;
        if (n >= string.length() || n2 < 0 || n >= n2) {
            return 0;
        }
        \u2603 = string.indexOf(124, n);
        if (\u2603 >= 0 && \u2603 < n2) {
            \u2603 = PotionHelper.parsePotionEffects(string, n, \u2603 - 1, n3);
            if (\u2603 > 0) {
                return \u2603;
            }
            \u2603 = PotionHelper.parsePotionEffects(string, \u2603 + 1, n2, n3);
            if (\u2603 > 0) {
                return \u2603;
            }
            return 0;
        }
        \u2603 = string.indexOf(38, n);
        if (\u2603 >= 0 && \u2603 < n2) {
            \u2603 = PotionHelper.parsePotionEffects(string, n, \u2603 - 1, n3);
            if (\u2603 <= 0) {
                return 0;
            }
            \u2603 = PotionHelper.parsePotionEffects(string, \u2603 + 1, n2, n3);
            if (\u2603 <= 0) {
                return 0;
            }
            if (\u2603 > \u2603) {
                return \u2603;
            }
            return \u2603;
        }
        boolean \u26037 = false;
        \u260310 = false;
        \u26036 = false;
        \u26038 = false;
        \u26039 = false;
        int \u26032 = -1;
        int \u26033 = 0;
        int \u26034 = 0;
        int \u26035 = 0;
        for (int i = n; i < n2; ++i) {
            char c = string.charAt(i);
            if (c >= '0' && c <= '9') {
                if (\u26037) {
                    \u26034 = c - 48;
                    \u260310 = true;
                    continue;
                }
                \u26033 *= 10;
                \u26033 += c - 48;
                \u26036 = true;
                continue;
            }
            if (c == '*') {
                \u26037 = true;
                continue;
            }
            if (c == '!') {
                if (\u26036) {
                    \u26035 += PotionHelper.getPotionEffect(\u26038, \u260310, \u26039, \u26032, \u26033, \u26034, n3);
                    \u26038 = false;
                    \u26039 = false;
                    \u26037 = false;
                    \u260310 = false;
                    \u26036 = false;
                    \u26034 = 0;
                    \u26033 = 0;
                    \u26032 = -1;
                }
                \u26038 = true;
                continue;
            }
            if (c == '-') {
                if (\u26036) {
                    \u26035 += PotionHelper.getPotionEffect(\u26038, \u260310, \u26039, \u26032, \u26033, \u26034, n3);
                    \u26038 = false;
                    \u26039 = false;
                    \u26037 = false;
                    \u260310 = false;
                    \u26036 = false;
                    \u26034 = 0;
                    \u26033 = 0;
                    \u26032 = -1;
                }
                \u26039 = true;
                continue;
            }
            if (c == '=' || c == '<' || c == '>') {
                if (\u26036) {
                    \u26035 += PotionHelper.getPotionEffect(\u26038, \u260310, \u26039, \u26032, \u26033, \u26034, n3);
                    \u26038 = false;
                    \u26039 = false;
                    \u26037 = false;
                    \u260310 = false;
                    \u26036 = false;
                    \u26034 = 0;
                    \u26033 = 0;
                    \u26032 = -1;
                }
                if (c == '=') {
                    \u26032 = 0;
                    continue;
                }
                if (c == '<') {
                    \u26032 = 2;
                    continue;
                }
                if (c != '>') continue;
                \u26032 = 1;
                continue;
            }
            if (c != '+' || !\u26036) continue;
            \u26035 += PotionHelper.getPotionEffect(\u26038, \u260310, \u26039, \u26032, \u26033, \u26034, n3);
            \u26038 = false;
            \u26039 = false;
            \u26037 = false;
            \u260310 = false;
            \u26036 = false;
            \u26034 = 0;
            \u26033 = 0;
            \u26032 = -1;
        }
        if (\u26036) {
            \u26035 += PotionHelper.getPotionEffect(\u26038, \u260310, \u26039, \u26032, \u26033, \u26034, n3);
        }
        return \u26035;
    }

    public static List<PotionEffect> getPotionEffects(int n, boolean bl) {
        ArrayList arrayList = null;
        for (Potion potion2 : Potion.potionTypes) {
            Potion potion2;
            if (potion2 == null || potion2.isUsable() && !bl || (\u2603 = potionRequirements.get(potion2.getId())) == null || (\u2603 = PotionHelper.parsePotionEffects(\u2603, 0, \u2603.length(), n)) <= 0) continue;
            int n2 = 0;
            String \u26032 = potionAmplifiers.get(potion2.getId());
            if (\u26032 != null && (n2 = PotionHelper.parsePotionEffects(\u26032, 0, \u26032.length(), n)) < 0) {
                n2 = 0;
            }
            if (potion2.isInstant()) {
                \u2603 = 1;
            } else {
                \u2603 = 1200 * (\u2603 * 3 + (\u2603 - 1) * 2);
                \u2603 >>= n2;
                \u2603 = (int)Math.round((double)\u2603 * potion2.getEffectiveness());
                if ((n & 0x4000) != 0) {
                    \u2603 = (int)Math.round((double)\u2603 * 0.75 + 0.5);
                }
            }
            if (arrayList == null) {
                arrayList = Lists.newArrayList();
            }
            PotionEffect \u26033 = new PotionEffect(potion2.getId(), \u2603, n2);
            if ((n & 0x4000) != 0) {
                \u26033.setSplashPotion(true);
            }
            arrayList.add(\u26033);
        }
        return arrayList;
    }

    private static int brewBitOperations(int n3, int n2, boolean bl, boolean bl2, boolean bl3) {
        int n3;
        if (bl3) {
            if (!PotionHelper.checkFlag(n3, n2)) {
                return 0;
            }
        } else {
            n3 = bl ? (n3 &= ~(1 << n2)) : (bl2 ? ((n3 & 1 << n2) == 0 ? (n3 |= 1 << n2) : (n3 &= ~(1 << n2))) : (n3 |= 1 << n2));
        }
        return n3;
    }

    public static int applyIngredient(int n2, String string) {
        int n2;
        int n3 = 0;
        \u2603 = string.length();
        boolean \u26032 = false;
        boolean \u26033 = false;
        boolean \u26034 = false;
        boolean \u26035 = false;
        \u2603 = 0;
        for (\u2603 = n3; \u2603 < \u2603; ++\u2603) {
            char c = string.charAt(\u2603);
            if (c >= '0' && c <= '9') {
                \u2603 *= 10;
                \u2603 += c - 48;
                \u26032 = true;
                continue;
            }
            if (c == '!') {
                if (\u26032) {
                    n2 = PotionHelper.brewBitOperations(n2, \u2603, \u26034, \u26033, \u26035);
                    \u26035 = false;
                    \u26033 = false;
                    \u26034 = false;
                    \u26032 = false;
                    \u2603 = 0;
                }
                \u26033 = true;
                continue;
            }
            if (c == '-') {
                if (\u26032) {
                    n2 = PotionHelper.brewBitOperations(n2, \u2603, \u26034, \u26033, \u26035);
                    \u26035 = false;
                    \u26033 = false;
                    \u26034 = false;
                    \u26032 = false;
                    \u2603 = 0;
                }
                \u26034 = true;
                continue;
            }
            if (c == '+') {
                if (!\u26032) continue;
                n2 = PotionHelper.brewBitOperations(n2, \u2603, \u26034, \u26033, \u26035);
                \u26035 = false;
                \u26033 = false;
                \u26034 = false;
                \u26032 = false;
                \u2603 = 0;
                continue;
            }
            if (c != '&') continue;
            if (\u26032) {
                n2 = PotionHelper.brewBitOperations(n2, \u2603, \u26034, \u26033, \u26035);
                \u26035 = false;
                \u26033 = false;
                \u26034 = false;
                \u26032 = false;
                \u2603 = 0;
            }
            \u26035 = true;
        }
        if (\u26032) {
            n2 = PotionHelper.brewBitOperations(n2, \u2603, \u26034, \u26033, \u26035);
        }
        return n2 & Short.MAX_VALUE;
    }

    public static int getPotionPrefixIndexFlags(int n, int n2, int n3, int n4, int n5, int n6) {
        return (PotionHelper.checkFlag(n, n2) ? 16 : 0) | (PotionHelper.checkFlag(n, n3) ? 8 : 0) | (PotionHelper.checkFlag(n, n4) ? 4 : 0) | (PotionHelper.checkFlag(n, n5) ? 2 : 0) | (PotionHelper.checkFlag(n, n6) ? 1 : 0);
    }

    static {
        potionRequirements = Maps.newHashMap();
        potionAmplifiers = Maps.newHashMap();
        unusedString = null;
        ghastTearEffect = "+0-1-2-3&4-4+13";
        potionRequirements.put(Potion.regeneration.getId(), "0 & !1 & !2 & !3 & 0+6");
        sugarEffect = "-0+1-2-3&4-4+13";
        potionRequirements.put(Potion.moveSpeed.getId(), "!0 & 1 & !2 & !3 & 1+6");
        magmaCreamEffect = "+0+1-2-3&4-4+13";
        potionRequirements.put(Potion.fireResistance.getId(), "0 & 1 & !2 & !3 & 0+6");
        speckledMelonEffect = "+0-1+2-3&4-4+13";
        potionRequirements.put(Potion.heal.getId(), "0 & !1 & 2 & !3");
        spiderEyeEffect = "-0-1+2-3&4-4+13";
        potionRequirements.put(Potion.poison.getId(), "!0 & !1 & 2 & !3 & 2+6");
        fermentedSpiderEyeEffect = "-0+3-4+13";
        potionRequirements.put(Potion.weakness.getId(), "!0 & !1 & !2 & 3 & 3+6");
        potionRequirements.put(Potion.harm.getId(), "!0 & !1 & 2 & 3");
        potionRequirements.put(Potion.moveSlowdown.getId(), "!0 & 1 & !2 & 3 & 3+6");
        blazePowderEffect = "+0-1-2+3&4-4+13";
        potionRequirements.put(Potion.damageBoost.getId(), "0 & !1 & !2 & 3 & 3+6");
        goldenCarrotEffect = "-0+1+2-3+13&4-4";
        potionRequirements.put(Potion.nightVision.getId(), "!0 & 1 & 2 & !3 & 2+6");
        potionRequirements.put(Potion.invisibility.getId(), "!0 & 1 & 2 & 3 & 2+6");
        pufferfishEffect = "+0-1+2+3+13&4-4";
        potionRequirements.put(Potion.waterBreathing.getId(), "0 & !1 & 2 & 3 & 2+6");
        rabbitFootEffect = "+0+1-2+3&4-4+13";
        potionRequirements.put(Potion.jump.getId(), "0 & 1 & !2 & 3 & 3+6");
        glowstoneEffect = "+5-6-7";
        potionAmplifiers.put(Potion.moveSpeed.getId(), "5");
        potionAmplifiers.put(Potion.digSpeed.getId(), "5");
        potionAmplifiers.put(Potion.damageBoost.getId(), "5");
        potionAmplifiers.put(Potion.regeneration.getId(), "5");
        potionAmplifiers.put(Potion.harm.getId(), "5");
        potionAmplifiers.put(Potion.heal.getId(), "5");
        potionAmplifiers.put(Potion.resistance.getId(), "5");
        potionAmplifiers.put(Potion.poison.getId(), "5");
        potionAmplifiers.put(Potion.jump.getId(), "5");
        redstoneEffect = "-5+6-7";
        gunpowderEffect = "+14&13-13";
        DATAVALUE_COLORS = Maps.newHashMap();
        potionPrefixes = new String[]{"potion.prefix.mundane", "potion.prefix.uninteresting", "potion.prefix.bland", "potion.prefix.clear", "potion.prefix.milky", "potion.prefix.diffuse", "potion.prefix.artless", "potion.prefix.thin", "potion.prefix.awkward", "potion.prefix.flat", "potion.prefix.bulky", "potion.prefix.bungling", "potion.prefix.buttered", "potion.prefix.smooth", "potion.prefix.suave", "potion.prefix.debonair", "potion.prefix.thick", "potion.prefix.elegant", "potion.prefix.fancy", "potion.prefix.charming", "potion.prefix.dashing", "potion.prefix.refined", "potion.prefix.cordial", "potion.prefix.sparkling", "potion.prefix.potent", "potion.prefix.foul", "potion.prefix.odorless", "potion.prefix.rank", "potion.prefix.harsh", "potion.prefix.acrid", "potion.prefix.gross", "potion.prefix.stinky"};
    }
}

