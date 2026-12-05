package zomrat.clientvisual.font;

import zomrat.clientother.module.modules.ClientTheme;
import java.util.HashMap;
import java.util.Map;

public class FontManager {
    // Lazy load cache: Map<FontPath, Map<Size, UFontRenderer>>
    private final Map<String, Map<Integer, UFontRenderer>> fontCache = new HashMap<>();

    public void init() {
        // Removed aggressive pre-loading to save memory and startup time
    }

    public UFontRenderer getFont(int size) {
        String[] paths = getPathsForCurrentMode();
        if (paths[0] == null) {
            Map<Integer, UFontRenderer> sizeMap = fontCache.computeIfAbsent("Minecraft", k -> new HashMap<>());
            return sizeMap.computeIfAbsent(size, s -> new UFontRenderer("Minecraft", s) {
                private float getScale() { return s / 18.0f; }

                @Override
                public int drawString(String text, float x, float y, int color) {
                    return drawString(text, x, y, color, false);
                }

                @Override
                public int drawString(String text, float x, float y, int color, boolean dropShadow) {
                    float scale = getScale();
                    if (scale == 1.0f) {
                        return net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.drawString(text, x, y, color, dropShadow);
                    }
                    org.lwjgl.opengl.GL11.glPushMatrix();
                    org.lwjgl.opengl.GL11.glScalef(scale, scale, scale);
                    int res = net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.drawString(text, x / scale, y / scale, color, dropShadow);
                    org.lwjgl.opengl.GL11.glPopMatrix();
                    return (int)(res * scale);
                }

                @Override
                public int drawStringWithShadow(String text, float x, float y, int color) {
                    return drawString(text, x, y, color, true);
                }

                @Override
                public int getStringWidth(String text) {
                    return (int)(net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) * getScale());
                }

                @Override
                public void drawCenteredString(String text, float x, float y, int color) {
                    drawString(text, x - getStringWidth(text) / 2f, y, color, false);
                }

                @Override
                public int getHeight() {
                    return (int)(net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT * getScale());
                }
            });
        }
        

        String cacheKey = paths[0] != null ? paths[0] : "Minecraft";
        
        Map<Integer, UFontRenderer> sizeMap = fontCache.computeIfAbsent(cacheKey, k -> new HashMap<>());
        return sizeMap.computeIfAbsent(size, s -> new UFontRenderer(paths[0], paths[1], s));
    }
    
    public UFontRenderer getIconFont(int size) {
        String cacheKey = "/assets/zomrat/fonts/fontawesome.ttf";
        Map<Integer, UFontRenderer> sizeMap = fontCache.computeIfAbsent(cacheKey, k -> new HashMap<>());
        return sizeMap.computeIfAbsent(size, s -> new UFontRenderer(cacheKey, cacheKey, s));
    }

    private String[] getPathsForCurrentMode() {
        ClientTheme theme = ClientTheme.getInstance();
        if (theme == null) return new String[]{"/assets/zomrat/fonts/misans/MiSansLatin-Semibold.ttf", "/assets/zomrat/fonts/misans_cn/MiSans-Semibold.ttf"};
        
        int mode = theme.fontMode.getValue();
        String weight = "Semibold";
        switch (mode) {
            case 0: return new String[]{null, null}; // Minecraft
            case 1: weight = "Regular"; break;
            case 2: weight = "Normal"; break;
            case 3: weight = "Medium"; break;
            case 4: weight = "Semibold"; break;
            case 5: weight = "Demibold"; break;
            case 6: weight = "Bold"; break;
            case 7: weight = "Heavy"; break;
            case 8: weight = "Light"; break;
            case 9: weight = "ExtraLight"; break;
            case 10: weight = "Thin"; break;            case 11: return new String[]{"/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Text.ttf", "/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Text.ttf"};            case 12: return new String[]{"/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Strong.ttf", "/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Strong.ttf"};
        }
        
        return new String[]{
            "/assets/zomrat/fonts/misans/MiSansLatin-" + weight + ".ttf",
            "/assets/zomrat/fonts/misans_cn/MiSans-" + weight + ".ttf"
        };
    }
}
