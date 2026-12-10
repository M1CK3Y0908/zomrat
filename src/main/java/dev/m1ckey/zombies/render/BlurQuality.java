package dev.m1ckey.zombies.render;

/**
 * Quality of the menu glass blur.
 *
 * <p>The menu's blur runs a full-scene copy plus a downsample/upsample pyramid every menu frame (audit
 * F-13). The pyramid depth is the cheapest knob: it changes the number of full-screen passes without
 * touching the shaders.</p>
 *
 * <p>{@link #HIGH} is three levels, which is exactly what the pre-existing code did - so the default keeps
 * today's rendering unchanged and lower settings are opt-in.</p>
 */
public enum BlurQuality {

    /** One downsample level: the cheapest, visibly softer. */
    LOW(1),
    /** Two levels: roughly half the pyramid cost. */
    MEDIUM(2),
    /** Three levels: the original behaviour and the default. */
    HIGH(3);

    private final int pyramidLevels;

    BlurQuality(int pyramidLevels) {
        this.pyramidLevels = pyramidLevels;
    }

    public int pyramidLevels() {
        return this.pyramidLevels;
    }

    /** Values stored on disk are ordinals; anything unknown maps to {@link #HIGH} (today's behaviour). */
    public static BlurQuality fromStored(int stored) {
        BlurQuality[] values = values();
        if (stored < 0 || stored >= values.length) {
            return HIGH;
        }
        return values[stored];
    }

    public static int toStored(BlurQuality quality) {
        return quality == null ? HIGH.ordinal() : quality.ordinal();
    }

    public static String displayName(BlurQuality quality) {
        if (quality == null) {
            return "High";
        }
        switch (quality) {
            case LOW:
                return "Low";
            case MEDIUM:
                return "Medium";
            default:
                return "High";
        }
    }
}
