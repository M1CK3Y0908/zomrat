package myau.font;

import myau.module.modules.ClientTheme;
import java.util.HashMap;
import java.util.Map;

public class FontManager {
    // Lazy load cache: Map<FontPath, Map<Size, UFontRenderer>>
    private final Map<String, Map<Integer, UFontRenderer>> fontCache = new HashMap<>();

    public void init() {
        // Removed aggressive pre-loading to save memory and startup time
    }

    private UFontRenderer vanillaWrapper = null;

    public UFontRenderer getFont(int size) {
        String path = getPathForCurrentMode();
        if (path == null) {
            if (vanillaWrapper == null) {
                vanillaWrapper = new UFontRenderer("Minecraft", size) {
                    @Override
                    public int drawString(String text, float x, float y, int color) {
                        return net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.drawString(text, x, y, color, false);
                    }
                    @Override
                    public int drawString(String text, float x, float y, int color, boolean dropShadow) {
                        return net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.drawString(text, x, y, color, dropShadow);
                    }
                    @Override
                    public int getStringWidth(String text) {
                        return net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.getStringWidth(text);
                    }
                    @Override
                    public void drawCenteredString(String text, float x, float y, int color) {
                        net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.drawString(text, x - getStringWidth(text) / 2f, y, color, false);
                    }
                    @Override
                    public int getHeight() {
                        return net.minecraft.client.Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT;
                    }
                };
            }
            return vanillaWrapper; // Minecraft vanilla font
        }
        
        Map<Integer, UFontRenderer> sizeMap = fontCache.computeIfAbsent(path, k -> new HashMap<>());
        return sizeMap.computeIfAbsent(size, s -> new UFontRenderer(path, s));
    }

    private String getPathForCurrentMode() {
        ClientTheme theme = ClientTheme.getInstance();
        if (theme == null) return "/assets/myau/fonts/misans/MiSansLatin-Semibold.ttf";
        
        // Font modes: {"Minecraft", "MiSans", "Novo", "Tenacity", "HarmonyOS"}
        int mode = theme.fontMode.getValue();
        switch (mode) {
            case 0: return null; // Minecraft
            case 1: return "/assets/myau/fonts/misans/MiSansLatin-Semibold.ttf";
            case 2: return "/assets/myau/fonts/novo/SFREGULAR.ttf";
            case 3: return "/assets/myau/fonts/tenacity/tenacity.ttf";
            case 4: return "/assets/myau/fonts/yaoyaolingxian/HarmonyOS_Sans_Regular_Italic.ttf";
            default: return "/assets/myau/fonts/misans/MiSansLatin-Semibold.ttf";
        }
    }
}
