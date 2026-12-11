/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;

public class DifficultyInstance {
    private final EnumDifficulty worldDifficulty;
    private final float additionalDifficulty;

    public DifficultyInstance(EnumDifficulty enumDifficulty, long l, long l2, float f) {
        this.worldDifficulty = enumDifficulty;
        this.additionalDifficulty = this.calculateAdditionalDifficulty(enumDifficulty, l, l2, f);
    }

    public float getAdditionalDifficulty() {
        return this.additionalDifficulty;
    }

    public float getClampedAdditionalDifficulty() {
        if (this.additionalDifficulty < 2.0f) {
            return 0.0f;
        }
        if (this.additionalDifficulty > 4.0f) {
            return 1.0f;
        }
        return (this.additionalDifficulty - 2.0f) / 2.0f;
    }

    private float calculateAdditionalDifficulty(EnumDifficulty enumDifficulty, long l, long l2, float f) {
        if (enumDifficulty == EnumDifficulty.PEACEFUL) {
            return 0.0f;
        }
        boolean bl = enumDifficulty == EnumDifficulty.HARD;
        float \u26032 = 0.75f;
        float \u26033 = MathHelper.clamp_float(((float)l + -72000.0f) / 1440000.0f, 0.0f, 1.0f) * 0.25f;
        \u26032 += \u26033;
        float \u26034 = 0.0f;
        \u26034 += MathHelper.clamp_float((float)l2 / 3600000.0f, 0.0f, 1.0f) * (bl ? 1.0f : 0.75f);
        \u26034 += MathHelper.clamp_float(f * 0.25f, 0.0f, \u26033);
        if (enumDifficulty == EnumDifficulty.EASY) {
            \u26034 *= 0.5f;
        }
        return (float)enumDifficulty.getDifficultyId() * (\u26032 += \u26034);
    }
}

