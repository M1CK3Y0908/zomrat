package zomrat.clientvisual.ui.clickgui.style;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;
import zomrat.clientvisual.font.UFontRenderer;

/**
 * Drawing primitives that mirror neverlose's UI renderer.
 *
 * <p>neverlose does not draw plain ImGui rectangles: every surface goes through one SDF pass
 * ({@code neverwin_sdf_shadow}) that evaluates a superellipse distance function, so a "rounded
 * rectangle" there is really {@code n = 2 + 3.6 * smoothing} with the radius scaled by
 * {@code 1 / max(1 - 0.6 * smoothing, 0.01)}. {@link #smoothRect(float, float, float, float, float, int)}
 * reproduces that silhouette with a triangle fan; the {@code smoothing} parameter is exposed so
 * cards, sheets and the window can use the same 0.35 the reference uses for its menu chrome.</p>
 *
 * <p>All colours go through {@link #mul(int)} which applies the global fade used by the open /
 * tab-switch animations, so a whole menu can fade by touching {@link #setAlpha(float)}.</p>
 */
public final class NeverloseRender {

    private static final int CORNER_SEGMENTS = 7;

    /** Global alpha multiplier used by the menu open / content transitions. */
    private static float globalAlpha = 1.0F;

    /** GL state captured by {@link #setup()} and put back by {@link #restore()}. */
    private static boolean cullWasEnabled;
    private static boolean alphaTestWasEnabled;

    private NeverloseRender() {
    }

    // ------------------------------------------------------------------
    // Global state
    // ------------------------------------------------------------------

    public static void setAlpha(float alpha) {
        globalAlpha = Math.max(0.0F, Math.min(1.0F, alpha));
    }

    public static float alpha() {
        return globalAlpha;
    }

    /** Applies the global fade to an ARGB colour. */
    public static int mul(int argb) {
        if (globalAlpha >= 1.0F) return argb;
        return NeverloseTheme.alpha(argb, globalAlpha);
    }

    // ------------------------------------------------------------------
    // Rectangles
    // ------------------------------------------------------------------

    /** Plain filled rectangle (no rounding), still honouring the global fade. */
    public static void rect(float x1, float y1, float x2, float y2, int color) {
        color = mul(color);
        if ((color >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;
        setup();
        applyColor(color);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x1, y2);
        GL11.glVertex2f(x2, y2);
        GL11.glVertex2f(x2, y1);
        GL11.glEnd();
        restore();
    }

    /** Rectangle fill for colours that already went through {@link #mul(int)}. */
    private static void quadRaw(float x1, float y1, float x2, float y2, int color) {
        if ((color >>> 24) == 0) return;
        setup();
        applyColor(color);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x1, y2);
        GL11.glVertex2f(x2, y2);
        GL11.glVertex2f(x2, y1);
        GL11.glEnd();
        restore();
    }

    /** Rounded rectangle with neverlose's default smoothing. */
    public static void smoothRect(float x1, float y1, float x2, float y2, float radius, int color) {
        smoothRect(x1, y1, x2, y2, radius, color, NeverloseTheme.SMOOTHING);
    }

    /**
     * Superellipse rounded rectangle — the shape neverlose's {@code rect_distance} describes.
     *
     * @param smoothing 0 keeps an ordinary rounded rect, 1 is a very soft squircle
     */
    public static void smoothRect(float x1, float y1, float x2, float y2, float radius, int color, float smoothing) {
        color = mul(color);
        if ((color >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;

        float halfW = (x2 - x1) * 0.5F;
        float halfH = (y2 - y1) * 0.5F;
        float maxRadius = Math.min(halfW, halfH);
        float r = Math.max(0.0F, Math.min(radius, maxRadius));
        if (r <= 0.5F) {
            quadRaw(x1, y1, x2, y2, color);
            return;
        }

        float n = 2.0F + 3.6F * smoothing;
        float shapedRadius = Math.min(maxRadius, r / Math.max(1.0F - 0.6F * smoothing, 0.01F));
        float exponent = 2.0F / n;

        setup();
        applyColor(color);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        float cx = (x1 + x2) * 0.5F;
        float cy = (y1 + y2) * 0.5F;
        GL11.glVertex2f(cx, cy);

        // corners: 0 = top-left, 1 = top-right, 2 = bottom-right, 3 = bottom-left
        for (int corner = 0; corner < 4; corner++) {
            float ccx = (corner == 0 || corner == 3) ? x1 + shapedRadius : x2 - shapedRadius;
            float ccy = (corner < 2) ? y1 + shapedRadius : y2 - shapedRadius;
            for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                float t = (float) i / CORNER_SEGMENTS;
                // sweep each corner quarter: TL 180..270, TR 270..360, BR 0..90, BL 90..180
                double angle = Math.toRadians(180.0 + corner * 90.0 + t * 90.0);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                float px = ccx + signPow(cos, exponent) * shapedRadius;
                float py = ccy + signPow(sin, exponent) * shapedRadius;
                GL11.glVertex2f(px, py);
            }
        }
        // GL_TRIANGLE_FAN does not close the perimeter automatically. Repeat
        // the first perimeter vertex so the final left edge is filled too.
        GL11.glVertex2f(x1, y1 + shapedRadius);
        GL11.glEnd();
        restore();
    }

    private static float signPow(float value, float exponent) {
        float magnitude = (float) Math.pow(Math.abs(value), exponent);
        return value < 0.0F ? -magnitude : magnitude;
    }

    /** 1px (or width) hairline outline of a smoothed rectangle. */
    public static void outline(float x1, float y1, float x2, float y2, float radius, int color) {
        outline(x1, y1, x2, y2, radius, color, 1.0F);
    }

    public static void outline(float x1, float y1, float x2, float y2, float radius, int color, float width) {
        color = mul(color);
        if ((color >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;

        float inset = width * 0.5F;
        float ox1 = x1 + inset;
        float oy1 = y1 + inset;
        float ox2 = x2 - inset;
        float oy2 = y2 - inset;
        if (ox2 <= ox1 || oy2 <= oy1) return;

        float halfW = (ox2 - ox1) * 0.5F;
        float halfH = (oy2 - oy1) * 0.5F;
        float maxRadius = Math.min(halfW, halfH);
        float r = Math.max(0.0F, Math.min(radius, maxRadius));
        float n = 2.0F + 3.6F * NeverloseTheme.SMOOTHING;
        float shapedRadius = r <= 0.5F ? 0.0F : Math.min(maxRadius, r / Math.max(1.0F - 0.6F * NeverloseTheme.SMOOTHING, 0.01F));
        float exponent = 2.0F / n;

        setup();
        applyColor(color);
        GL11.glLineWidth(width);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        if (shapedRadius <= 0.5F) {
            GL11.glVertex2f(ox1, oy1);
            GL11.glVertex2f(ox2, oy1);
            GL11.glVertex2f(ox2, oy2);
            GL11.glVertex2f(ox1, oy2);
        } else {
            for (int corner = 0; corner < 4; corner++) {
                float ccx = (corner == 0 || corner == 3) ? ox1 + shapedRadius : ox2 - shapedRadius;
                float ccy = (corner < 2) ? oy1 + shapedRadius : oy2 - shapedRadius;
                for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                    float t = (float) i / CORNER_SEGMENTS;
                    double angle = Math.toRadians(180.0 + corner * 90.0 + t * 90.0);
                    float cos = (float) Math.cos(angle);
                    float sin = (float) Math.sin(angle);
                    GL11.glVertex2f(ccx + signPow(cos, exponent) * shapedRadius,
                            ccy + signPow(sin, exponent) * shapedRadius);
                }
            }
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(1.0F);
        restore();
    }

    /**
     * Soft drop shadow. neverlose renders one through its SDF shadow pass
     * ({@code 1 - smoothstep(saturate((d + size/2) / size))}); stacked translucent layers give
     * the same falloff with fixed-function GL.
     *
     * @param spread how far the shadow reaches past the rectangle
     */
    public static void shadow(float x1, float y1, float x2, float y2, float radius, float spread, int color) {
        int layers = 6;
        for (int i = layers - 1; i >= 0; i--) {
            float t = (float) i / (layers - 1);
            float grow = spread * (0.35F + 0.65F * t);
            float layerAlpha = (1.0F - t) * (1.0F - t);
            int c = NeverloseTheme.alpha(color, layerAlpha);
            if ((c >>> 24) == 0) continue;
            smoothRect(x1 - grow, y1 - grow, x2 + grow, y2 + grow, radius + grow, c);
        }
    }

    /** Vertical two-stop gradient inside a rectangle. */
    public static void gradientV(float x1, float y1, float x2, float y2, int top, int bottom) {
        top = mul(top);
        bottom = mul(bottom);
        if (x2 <= x1 || y2 <= y1) return;
        setup();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer world = tessellator.getWorldRenderer();
        world.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        world.pos(x1, y2, 0).color(bottom >> 16 & 0xFF, bottom >> 8 & 0xFF, bottom & 0xFF, bottom >>> 24 & 0xFF).endVertex();
        world.pos(x2, y2, 0).color(bottom >> 16 & 0xFF, bottom >> 8 & 0xFF, bottom & 0xFF, bottom >>> 24 & 0xFF).endVertex();
        world.pos(x2, y1, 0).color(top >> 16 & 0xFF, top >> 8 & 0xFF, top & 0xFF, top >>> 24 & 0xFF).endVertex();
        world.pos(x1, y1, 0).color(top >> 16 & 0xFF, top >> 8 & 0xFF, top & 0xFF, top >>> 24 & 0xFF).endVertex();
        tessellator.draw();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        restore();
    }

    /**
     * neverlose's "accent bar" primitive: a vertical multi-stop gradient (clear -&gt; full -&gt;
     * clear, stops 0 / 0.1 / 0.5 / 0.9 / 1) with a soft glow of the same colour. The shader
     * computes it as {@code lerp(fill, glow, outside)}; here the glow is a cheat of two wider,
     * dimmer copies.
     */
    public static void accentBar(float x1, float y1, float x2, float y2, float radius, int accent) {
        int clear = NeverloseTheme.withAlpha(accent, 0);
        int half = NeverloseTheme.withAlpha(accent, 150);
        shadow(x1 - 1.0F, y1, x2 + 1.0F, y2, radius, 2.0F, NeverloseTheme.withAlpha(accent, 60));
        gradientV(x1, y1 + (y2 - y1) * 0.1F, x2, y1 + (y2 - y1) * 0.9F, clear, clear);
        // three stacked stops reproduce the 0.1 / 0.5 / 0.9 falloff of the reference gradient
        gradientV(x1, y1 + (y2 - y1) * 0.1F, x2, y1 + (y2 - y1) * 0.5F, clear, half);
        gradientV(x1, y1 + (y2 - y1) * 0.5F, x2, y1 + (y2 - y1) * 0.9F, half, clear);
    }

    public static void circle(float cx, float cy, float radius, int color) {
        circle(cx, cy, radius, color, 28);
    }

    public static void circle(float cx, float cy, float radius, int color, int segments) {
        color = mul(color);
        if ((color >>> 24) == 0 || radius <= 0.0F) return;
        setup();
        applyColor(color);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(cx, cy);
        for (int i = 0; i <= segments; i++) {
            double angle = i * (Math.PI * 2.0 / segments);
            GL11.glVertex2f(cx + (float) Math.cos(angle) * radius, cy + (float) Math.sin(angle) * radius);
        }
        GL11.glEnd();
        restore();
    }

    /** Filled triangle, used by the chevron glyphs. */
    public static void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        color = mul(color);
        if ((color >>> 24) == 0) return;
        setup();
        applyColor(color);
        GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x2, y2);
        GL11.glVertex2f(x3, y3);
        GL11.glEnd();
        restore();
    }

    // ------------------------------------------------------------------
    // Text
    // ------------------------------------------------------------------

    public static void text(UFontRenderer font, String text, float x, float y, int color) {
        drawText(font, text, x, y, color);
    }

    /** Draws text vertically centred inside the {@code [top, bottom]} band. */
    public static void textCenteredY(UFontRenderer font, String text, float x, float top, float bottom, int color) {
        if (font == null || text == null || text.isEmpty()) return;
        float y = top + (bottom - top - font.getHeight()) * 0.5F;
        drawText(font, text, x, y, color);
    }

    public static void textCenteredX(UFontRenderer font, String text, float left, float right, float y, int color) {
        if (font == null || text == null || text.isEmpty()) return;
        float x = left + (right - left - font.getStringWidth(text)) * 0.5F;
        drawText(font, text, x, y, color);
    }

    /** Right-aligned text ending at {@code right}. */
    public static void textRight(UFontRenderer font, String text, float right, float y, int color) {
        if (font == null || text == null || text.isEmpty()) return;
        drawText(font, text, right - font.getStringWidth(text), y, color);
    }

    /**
     * UFontRenderer forces a fully opaque colour when the alpha channel is 0, which would make
     * text pop in during the menu fade. Skip transparent draws instead.
     */
    private static void drawText(UFontRenderer font, String text, float x, float y, int color) {
        if (font == null || text == null || text.isEmpty()) return;
        int c = mul(color);
        if ((c >>> 24) == 0) return;
        font.drawString(text, x, y, c, false);
    }

    /** Truncates with an ellipsis so a label never escapes its row. */
    public static String trim(UFontRenderer font, String text, float maxWidth) {
        if (font == null || text == null) return "";
        if (font.getStringWidth(text) <= maxWidth) return text;
        String ellipsis = "...";
        float limit = maxWidth - font.getStringWidth(ellipsis);
        StringBuilder builder = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (font.getStringWidth(builder.toString() + c) > limit) break;
            builder.append(c);
        }
        return builder + ellipsis;
    }

    // ------------------------------------------------------------------
    // Icons (FontAwesome — the same `fa_*` glyphs neverlose falls back to)
    // ------------------------------------------------------------------

    public static void icon(String glyph, float x, float y, int color, int pixelSize) {
        UFontRenderer font = NeverloseTheme.iconFont(pixelSize);
        if (font == null) return;
        drawText(font, glyph, x, y, color);
    }

    /** Icon centred inside a square box. */
    public static void iconCentered(String glyph, float x, float y, float size, int color, int pixelSize) {
        UFontRenderer font = NeverloseTheme.iconFont(pixelSize);
        if (font == null) return;
        float glyphWidth = font.getStringWidth(glyph);
        float glyphHeight = font.getHeight();
        drawText(font, glyph, x + (size - glyphWidth) * 0.5F, y + (size - glyphHeight) * 0.5F, color);
    }

    public static float iconWidth(String glyph, int pixelSize) {
        UFontRenderer font = NeverloseTheme.iconFont(pixelSize);
        return font == null ? 0.0F : font.getStringWidth(glyph);
    }

    public static float textWidth(UFontRenderer font, String text) {
        return font == null || text == null ? 0.0F : font.getStringWidth(text);
    }

    // ------------------------------------------------------------------
    // Widgets
    // ------------------------------------------------------------------

    /**
     * neverlose toggle switch: a pill track that fades to the accent colour plus a sliding knob.
     *
     * @param t 0 = off, 1 = on (animated by the caller)
     */
    public static void toggle(float x, float y, float t, int accent) {
        float w = NeverloseTheme.TOGGLE_W;
        float h = NeverloseTheme.TOGGLE_H;
        float radius = h / 2.0F;

        int track = NeverloseTheme.mix(NeverloseTheme.TOGGLE_OFF, accent, t);
        smoothRect(x, y, x + w, y + h, radius, track);
        outline(x, y, x + w, y + h, radius,
                NeverloseTheme.alpha(NeverloseTheme.mix(NeverloseTheme.SHEET_BORDER,
                        NeverloseTheme.withAlpha(accent, 0xAA), t), 1.0F - 0.35F * t));

        float knobRadius = radius - 2.0F;
        float knobX = x + radius + (w - h) * t;
        circle(knobX, y + radius, knobRadius, 0xFFFFFFFF);
    }

    /** Small rounded chip with centred text — used by the bind row. */
    public static void chip(float x, float y, float w, float h, String text, UFontRenderer font,
                            int background, int border, int textColor) {
        smoothRect(x, y, x + w, y + h, NeverloseTheme.RADIUS_CHIP, background);
        if ((border >>> 24) != 0) outline(x, y, x + w, y + h, NeverloseTheme.RADIUS_CHIP, border);
        textCenteredX(font, text, x, x + w, y + (h - font.getHeight()) / 2.0F, textColor);
    }

    // ------------------------------------------------------------------
    // Clipping
    // ------------------------------------------------------------------

    /** Scissor in GUI logical space; {@code scale} is the ClickGui render scale. */
    public static void scissorStart(float x, float y, float width, float height, float scale) {
        Minecraft mc = Minecraft.getMinecraft();
        // getCustomScale() contains the inverse GUI scale used by the active
        // matrix. Scissor coordinates are framebuffer pixels, so restore the
        // GUI scale factor before converting logical coordinates.
        float pixelScale = scale * new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * pixelScale),
                mc.displayHeight - (int) ((y + height) * pixelScale),
                Math.max(0, (int) (width * pixelScale)),
                Math.max(0, (int) (height * pixelScale)));
    }

    public static void scissorEnd() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    // ------------------------------------------------------------------
    // GL plumbing
    // ------------------------------------------------------------------

    private static void setup() {
        cullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        alphaTestWasEnabled = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
    }

    private static void applyColor(int color) {
        float a = (color >>> 24 & 0xFF) / 255.0F;
        float r = (color >>> 16 & 0xFF) / 255.0F;
        float g = (color >>> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        GlStateManager.color(r, g, b, a);
    }

    private static void restore() {
        GlStateManager.enableTexture2D();
        if (alphaTestWasEnabled) {
            GlStateManager.enableAlpha();
        } else {
            GlStateManager.disableAlpha();
        }
        if (cullWasEnabled) {
            GlStateManager.enableCull();
        } else {
            GlStateManager.disableCull();
        }
        GlStateManager.resetColor();
    }
}
