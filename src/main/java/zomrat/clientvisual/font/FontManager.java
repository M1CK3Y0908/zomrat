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

    

    private static final String NL_DIR = "/assets/zomrat/fonts/nl/";

    private static final String NL_TEXT = NL_DIR + "PrismDeckRounded-Text.ttf";

    private static final String NL_STRONG = NL_DIR + "PrismDeckRounded-Strong.ttf";

    /**
     * Resolves the font files for the selected mode.
     *
     * <p>The distribution ships exactly the three typefaces the Neverlose ClickGUI renders with (regular,
     * strong and the icon face), so every mode resolves inside {@code fonts/nl/}. Resolution is <b>by
     * name</b>, not by option index: this is a persisted mode property, so an index-based switch silently
     * breaks whenever the list changes.</p>
     *
     * <p>Unknown names - which is what an old profile naming a removed typeface becomes - fall back to the
     * regular face instead of loading a missing resource (that would silently degrade to Arial inside
     * {@link UFontRenderer}).</p>
     */
    private String[] getPathsForCurrentMode() {

        ClientTheme theme = ClientTheme.getInstance();

        if (theme == null) return new String[]{NL_TEXT, NL_TEXT};

        String mode = theme.fontMode.getModeString();

        if ("Minecraft".equals(mode)) return new String[]{null, null};

        if ("PrismDeck Strong".equals(mode)) return new String[]{NL_STRONG, NL_STRONG};

        // "PrismDeck Text" and every legacy/unknown value.
        return new String[]{NL_TEXT, NL_TEXT};

    }

}

