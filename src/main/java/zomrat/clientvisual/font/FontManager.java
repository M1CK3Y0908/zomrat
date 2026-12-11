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



    private static final String FALLBACK_WEIGHT = "Semibold";

    /**
     * Resolves the font files for the selected mode.
     *
     * <p>Resolved <b>by name</b>, not by option index: the option list is a persisted mode property, so an
     * index-based switch silently breaks whenever entries are added or removed (a saved profile keeps the
     * old value and would render the wrong weight, or none).</p>
     *
     * <p>The distribution only ships the four most-used CJK weights to keep the jar small; anything else
     * falls back to {@link #FALLBACK_WEIGHT} instead of loading a missing resource (which would silently
     * degrade to Arial inside {@link UFontRenderer}).</p>
     */
    private String[] getPathsForCurrentMode() {

        ClientTheme theme = ClientTheme.getInstance();

        if (theme == null) return weightPaths(FALLBACK_WEIGHT);

        String mode = theme.fontMode.getModeString();

        if ("Minecraft".equals(mode)) return new String[]{null, null};

        if ("PrismDeck Text".equals(mode)) {
            return new String[]{"/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Text.ttf",
                    cnPath("Regular")};
        }

        if ("PrismDeck Strong".equals(mode)) {
            return new String[]{"/assets/zomrat/fonts/prismdeck/PrismDeckRounded-Strong.ttf",
                    cnPath(FALLBACK_WEIGHT)};
        }

        String weight = mode.startsWith("MiSans-") ? mode.substring("MiSans-".length()) : FALLBACK_WEIGHT;

        return weightPaths(weight);

    }

    /** Weight pair with a per-file fallback so a trimmed font pack can never render the wrong glyph set. */
    private String[] weightPaths(String weight) {

        String latin = "/assets/zomrat/fonts/misans/MiSansLatin-" + weight + ".ttf";

        String cjk = cnPath(weight);

        if (!resourceExists(latin)) latin = "/assets/zomrat/fonts/misans/MiSansLatin-" + FALLBACK_WEIGHT + ".ttf";

        return new String[]{latin, cjk};

    }

    private String cnPath(String weight) {

        String path = "/assets/zomrat/fonts/misans_cn/MiSans-" + weight + ".ttf";

        return resourceExists(path) ? path : "/assets/zomrat/fonts/misans_cn/MiSans-" + FALLBACK_WEIGHT + ".ttf";

    }

    private boolean resourceExists(String path) {

        java.io.InputStream stream = FontManager.class.getResourceAsStream(path);

        if (stream == null) return false;

        try {
            stream.close();
        } catch (java.io.IOException ignored) {
            // Closing a classpath stream cannot fail in a way that matters here.
        }

        return true;

    }

}

