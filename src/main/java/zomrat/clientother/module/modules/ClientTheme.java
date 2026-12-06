package zomrat.clientother.module.modules;

import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.render.ColorUtil;

import java.awt.Color;

public class ClientTheme extends Module {
    public final ModeProperty colorMode = new ModeProperty(
            "Color Mode", 0, new String[]{"SINGLE", "RAINBOW", "CHROMA", "ASTOLFO", "CUSTOM1", "CUSTOM12", "CUSTOM123"}
    );

    public final ModeProperty fontMode = new ModeProperty(
            "Font", 11, new String[]{"Minecraft", "MiSans-Regular", "MiSans-Normal", "MiSans-Medium", "MiSans-Semibold", "MiSans-Demibold", "MiSans-Bold", "MiSans-Heavy", "MiSans-Light", "MiSans-ExtraLight", "MiSans-Thin", "PrismDeck Text", "PrismDeck Strong"}
    );
    public final ModeProperty languageMode = new ModeProperty(
            "Language", 1, new String[]{"English", "Chinese"}
    );
    public final FloatProperty colorSpeed = new FloatProperty("Color Speed", 1.0F, 0.5F, 1.5F);
    public final PercentProperty colorSaturation = new PercentProperty("Color Saturation", 50);
    public final PercentProperty colorBrightness = new PercentProperty("Color Brightness", 100);

    public final ColorProperty color = new ColorProperty("Single Color", new Color(79, 125, 255).getRGB(), () -> this.colorMode.getValue() == 0);
    public final ColorProperty custom1 = new ColorProperty("Custom Color 1", Color.WHITE.getRGB(), () -> this.colorMode.getValue() == 4 || this.colorMode.getValue() == 5 || this.colorMode.getValue() == 6);
    public final ColorProperty custom2 = new ColorProperty("Custom Color 2", Color.WHITE.getRGB(), () -> this.colorMode.getValue() == 5 || this.colorMode.getValue() == 6);
    public final ColorProperty custom3 = new ColorProperty("Custom Color 3", Color.WHITE.getRGB(), () -> this.colorMode.getValue() == 6);
    
    public final BooleanProperty showAnnouncement = new BooleanProperty("Show Announcement", true);
    public final BooleanProperty showTooltips = new BooleanProperty("Show Tooltips", true);
    public final ModeProperty clickGuiScale = new ModeProperty("ClickGui Scale", 1, new String[]{"50%", "100%", "150%", "200%"});

    /** ClickGui renderer: the original square menu, or the Neverlose menu (ported from PrismDeck). */
    public final ModeProperty clickGuiStyle = new ModeProperty("ClickGui Style", 1,
            new String[]{"Classic", "Neverlose"}, null, new String[]{null, "Neverlose V4|Midnight Compact"});

    private static ClientTheme instance;

    public ClientTheme() {
        super("ClientTheme", true, true);
        instance = this;
    }

    public static ClientTheme getInstance() {
        return instance;
    }

    /**
     * @deprecated kept for source compatibility; the compact style is now the Zomrat compact menu.
     */
    @Deprecated
    public boolean isCompactClickGui() {
        return isNeverloseClickGui();
    }

    /** True when the ClickGui renders with the Zomrat compact style. */
    public boolean isNeverloseClickGui() {
        return this.clickGuiStyle.getValue() == 1;
    }

    private float getColorCycle(long time, long offset) {
        long speed = (long) (3000.0 / Math.pow(Math.min(Math.max(0.5F, this.colorSpeed.getValue()), 1.5F), 3.0));
        return 1.0F - (float) (Math.abs(time - offset * 300L) % speed) / (float) speed;
    }

    public int getColor() {
        return getColor(System.currentTimeMillis(), 0L);
    }

    public int getColor(long time, long offset) {
        Color finalColor = Color.white;
        switch (this.colorMode.getValue()) {
            case 0:
                finalColor = new Color(this.color.getValue());
                break;
            case 1:
                finalColor = ColorUtil.fromHSB(this.getColorCycle(time, offset), 1.0F, 1.0F);
                break;
            case 2:
                finalColor = ColorUtil.fromHSB(this.getColorCycle(time / 3L, 0L), 1.0F, 1.0F);
                break;
            case 3:
                float cycle = this.getColorCycle(time, offset);
                if (cycle % 1.0F < 0.5F) {
                    cycle = 1.0F - cycle % 1.0F;
                }
                finalColor = ColorUtil.fromHSB(cycle, 1.0F, 1.0F);
                break;
            case 4:
                finalColor = new Color(this.custom1.getValue());
                break;
            case 5:
                double cycle1 = this.getColorCycle(time, offset);
                finalColor = ColorUtil.interpolate(
                        (float) (2.0 * Math.abs(cycle1 - Math.floor(cycle1 + 0.5))),
                        new Color(this.custom1.getValue()),
                        new Color(this.custom2.getValue())
                );
                break;
            case 6:
                double cycle2 = this.getColorCycle(time, offset);
                float floor = (float) (2.0 * Math.abs(cycle2 - Math.floor(cycle2 + 0.5)));
                if (floor <= 0.5F) {
                    finalColor = ColorUtil.interpolate(floor * 2.0F, new Color(this.custom1.getValue()), new Color(this.custom2.getValue()));
                } else {
                    finalColor = ColorUtil.interpolate((floor - 0.5F) * 2.0F, new Color(this.custom2.getValue()), new Color(this.custom3.getValue()));
                }
        }

        float[] hsb = Color.RGBtoHSB(finalColor.getRed(), finalColor.getGreen(), finalColor.getBlue(), null);
        return Color.getHSBColor(
                hsb[0],
                hsb[1] * (this.colorSaturation.getValue().floatValue() / 100.0F),
                hsb[2] * (this.colorBrightness.getValue().floatValue() / 100.0F)
        ).getRGB();
    }
}
