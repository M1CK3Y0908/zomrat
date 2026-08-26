package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.ColorProperty;
import arcadium.clientother.property.properties.PercentProperty;

public class HurtColor extends Module {
    public final BooleanProperty useTheme = new BooleanProperty("UseThemeColor", true);
    public final ColorProperty customColor = new ColorProperty("CustomColor", 0xFF3C3C);
    public final PercentProperty alpha = new PercentProperty("Alpha", 50);

    public HurtColor() {
        super("HurtColor", false);
    }

    public int getColor() {
        int a = (int) (alpha.getValue() * 2.55F);
        if (useTheme.getValue()) {
            int themeCol = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
            int r = (themeCol >> 16) & 255;
            int g = (themeCol >> 8) & 255;
            int b = themeCol & 255;
            return (a << 24) | (r << 16) | (g << 8) | b;
        } else {
            int hex = customColor.getValue();
            int r = (hex >> 16) & 255;
            int g = (hex >> 8) & 255;
            int b = hex & 255;
            return (a << 24) | (r << 16) | (g << 8) | b;
        }
    }
}
