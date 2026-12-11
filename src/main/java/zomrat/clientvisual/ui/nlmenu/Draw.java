package zomrat.clientvisual.ui.nlmenu;

import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;

final class Draw {
    private static final float CORNER_SMOOTHING = .35f;
    static final float CORNER_EXPONENT = 2 + 3.6f * CORNER_SMOOTHING;
    private static final float EDGE_FEATHER = 1.0f;
    private static final int POINTS_PER_CORNER = 13;
    private static final int POINTS = 4 * POINTS_PER_CORNER;
    private static final float[] UNIT_X = new float[POINTS];
    private static final float[] UNIT_Y = new float[POINTS];
    private static final float[] SQUIRCLE_X = new float[POINTS];
    private static final float[] SQUIRCLE_Y = new float[POINTS];
    /** Microsoft YaHei when available, otherwise the bundled PrismDeck Rounded faces. */
    private static final String FACE_REGULAR = fontPath("C:/Windows/Fonts/msyh.ttc",
            "/assets/zomrat/fonts/nl/PrismDeckRounded-Text.ttf");
    private static final String FACE_SEMIBOLD = fontPath("C:/Windows/Fonts/msyhbd.ttc",
            "/assets/zomrat/fonts/nl/PrismDeckRounded-Strong.ttf");
    private static final boolean YAHEI = FACE_REGULAR.startsWith("C:");
    private static final int ATLAS = YAHEI ? 3072 : 2048;
    private static final FontAtlas REGULAR = new FontAtlas(FACE_REGULAR, YAHEI ? .84f : .88f, YAHEI ? .04f : .16f, ATLAS);
    private static final FontAtlas SEMIBOLD = new FontAtlas(FACE_SEMIBOLD, YAHEI ? .84f : .88f, YAHEI ? .02f : .08f, ATLAS);

    static {
        for (int i = 0; i < POINTS; i++) {
            double cornerStep = (i % POINTS_PER_CORNER) / (double) (POINTS_PER_CORNER - 1);
            double angle = Math.PI / 2 * (i / POINTS_PER_CORNER - 1 + cornerStep);
            UNIT_X[i] = (float) Math.cos(angle);
            UNIT_Y[i] = (float) Math.sin(angle);
            SQUIRCLE_X[i] = superellipse(UNIT_X[i]);
            SQUIRCLE_Y[i] = superellipse(UNIT_Y[i]);
        }
    }

    private Draw() {}

    private static String fontPath(String systemFace, String bundledFace) {
        try {
            if (new java.io.File(systemFace).isFile()) return systemFace;
        } catch (RuntimeException ignored) {
            // restricted environments keep the bundled face
        }
        return bundledFace;
    }
    static void rect(float x, float y, float w, float h, int color) {
        gradient(x, y, w, h, 0, color, color, false);
    }

    static void round(float x, float y, float w, float h, float r, int color) {
        gradient(x, y, w, h, r, color, color, false);
    }

    static void gradient(float x, float y, float w, float h, float r, int start, int end, boolean vertical) {
        if (w <= 0 || h <= 0 || ((start | end) >>> 24) == 0) return;
        begin(false);
        if (r <= 0) {
            vertex(x, y, start);
            vertex(x + w, y, vertical ? start : end);
            vertex(x + w, y + h, end);
            vertex(x, y + h, vertical ? end : start);
            flush(GL11.GL_QUADS);
        } else {
            boolean smooth = isSquircle(w, h, r);
            r = cornerRadius(w, h, r);
            fillRounded(x, y, w, h, r, smooth, start, end, vertical);
            ring(x, y, w, h, r, smooth, 0, -EDGE_FEATHER, start, end, vertical, 1, 0);
        }
        end();
    }

    static void outline(float x, float y, float w, float h, float r, float lineWidth, int color) {
        if (lineWidth <= 0 || w <= 0 || h <= 0 || (color >>> 24) == 0) return;
        float inset = Math.min(lineWidth, Math.min(w, h) / 2);
        boolean smooth = isSquircle(w, h, r);
        r = cornerRadius(w, h, r);
        begin(false);
        ring(x, y, w, h, r, smooth, 0, inset, color, color, false, 1, 1);
        ring(x, y, w, h, r, smooth, 0, -EDGE_FEATHER, color, color, false, 1, 0);
        if (w > inset * 2 + 1 && h > inset * 2 + 1) {
            ring(x, y, w, h, r, smooth, inset, inset + EDGE_FEATHER, color, color, false, 1, 0);
        }
        end();
    }

    static void shadow(float x, float y, float w, float h, float r, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) return;
        float top = y + 1.5f;
        boolean smooth = isSquircle(w, h, r);
        r = cornerRadius(w, h, r);
        begin(false);
        int center = alpha(color, .68f);
        fillRounded(x, top, w, h, r, smooth, center, center, false);
        shadowRim(x, top, w, h, r, smooth, 12, color);
        end();
    }

    static void shadowOutside(float x, float y, float w, float h, float r, int color) {
        shadowOutside(x, y, w, h, r, 16, color);
    }

    static void shadowOutside(float x, float y, float w, float h, float r, float spread, int color) {
        if (w <= 0 || h <= 0 || spread <= 0 || (color >>> 24) == 0) return;
        begin(false);
        shadowRim(x, y, w, h, cornerRadius(w, h, r), isSquircle(w, h, r), spread, color);
        end();
    }

    static void glowOutside(float x, float y, float w, float h, float r, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) return;
        begin(false);
        ring(x, y, w, h, cornerRadius(w, h, r), isSquircle(w, h, r), 0, -1.5f,
                color, color, false, 1, 0);
        end();
    }

    static void dimOutside(float x, float y, float w, float h, float r, float extent, int color) {
        if (w <= 0 || h <= 0 || extent <= 0 || (color >>> 24) == 0) return;
        begin(false);
        ring(x, y, w, h, cornerRadius(w, h, r), isSquircle(w, h, r), 0, -extent,
                color, color, false, 1, 1);
        end();
    }

    private static void shadowRim(float x, float y, float w, float h, float r,
                                  boolean smooth, float spread, int color) {
        float near = -.21f * spread, middle = -.42f * spread, far = -.67f * spread;
        ring(x, y, w, h, r, smooth, 0, near, color, color, false, .68f, .48f);
        ring(x, y, w, h, r, smooth, near, middle, color, color, false, .48f, .23f);
        ring(x, y, w, h, r, smooth, middle, far, color, color, false, .23f, .07f);
        ring(x, y, w, h, r, smooth, far, -spread, color, color, false, .07f, 0);
    }

    private static void fillRounded(float x, float y, float w, float h, float r, boolean smooth,
                                    int start, int end, boolean vertical) {
        vertex(x + w / 2, y + h / 2, mix(start, end, .5f));
        for (int i = 0; i <= POINTS; i++) {
            point(i % POINTS, x, y, w, h, r, smooth, 0, start, end, vertical, 1);
        }
        flush(GL11.GL_TRIANGLE_FAN);
    }

    private static void ring(float x, float y, float w, float h, float r, boolean smooth, float insetA, float insetB,
                             int start, int end, boolean vertical, float opacityA, float opacityB) {
        for (int i = 0; i <= POINTS; i++) {
            point(i % POINTS, x, y, w, h, r, smooth, insetA, start, end, vertical, opacityA);
            point(i % POINTS, x, y, w, h, r, smooth, insetB, start, end, vertical, opacityB);
        }
        flush(GL11.GL_TRIANGLE_STRIP);
    }

    private static void point(int i, float x, float y, float w, float h, float r, boolean smooth, float inset,
                              int start, int end, boolean vertical, float opacity) {
        int corner = i / POINTS_PER_CORNER;
        float radius = Math.max(0, r - inset);
        float centerDistance = inset + radius;
        float px = (corner < 2 ? w - centerDistance : centerDistance) + (smooth ? SQUIRCLE_X[i] : UNIT_X[i]) * radius;
        float py = (corner == 1 || corner == 2 ? h - centerDistance : centerDistance) + (smooth ? SQUIRCLE_Y[i] : UNIT_Y[i]) * radius;
        int color = start == end ? start : mix(start, end, vertical ? py / h : px / w);
        vertex(x + px, y + py, opacity == 1 ? color : alpha(color, opacity));
    }

    private static float superellipse(float unit) {
        return (float) Math.copySign(Math.pow(Math.abs(unit), 2 / CORNER_EXPONENT), unit);
    }

    // Use the rounded-rectangle formula for corners while keeping circles and capsules round.
    private static boolean isSquircle(float w, float h, float radius) {
        float halfSide = Math.min(w, h) / 2;
        return radius > 0 && radius < halfSide && halfSide > 1;
    }

    static float cornerRadius(float w, float h, float radius) {
        float halfSide = Math.min(w, h) / 2;
        if (!isSquircle(w, h, radius)) return Math.min(Math.max(0, radius), halfSide);
        return Math.min(radius / (1 - .6f * CORNER_SMOOTHING), halfSide - 1);
    }

    private static final int BATCH_CAPACITY = 256;
    private static final java.nio.FloatBuffer BATCH_VERTICES = BufferUtils.createFloatBuffer(BATCH_CAPACITY * 2);
    private static final java.nio.FloatBuffer BATCH_COLORS = BufferUtils.createFloatBuffer(BATCH_CAPACITY * 4);
    private static int batchVertices;

    /** One glDrawArrays per rounded shape instead of one JNI call per vertex. */
    private static void vertex(float x, float y, int color) {
        BATCH_VERTICES.put(x).put(y);
        BATCH_COLORS.put((color >> 16 & 255) / 255f).put((color >> 8 & 255) / 255f)
                .put((color & 255) / 255f).put((color >>> 24) / 255f);
        batchVertices++;
    }

    private static void flush(int mode) {
        if (batchVertices == 0) return;
        BATCH_VERTICES.flip();
        BATCH_COLORS.flip();
        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
        GL11.glVertexPointer(2, 0, BATCH_VERTICES);
        GL11.glColorPointer(4, 0, BATCH_COLORS);
        GL11.glDrawArrays(mode, 0, batchVertices);
        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
        BATCH_VERTICES.clear();
        BATCH_COLORS.clear();
        batchVertices = 0;
    }
    static void text(String s, float x, float y, float size, int color) { REGULAR.draw(s, x, y, size, color); }
    static void bold(String s, float x, float y, float size, int color) { SEMIBOLD.draw(s, x, y, size, color); }
    static void textCenteredY(String s, float x, float y, float height, float size, int color) {
        REGULAR.drawCenteredY(s, x, y, height, size, color);
    }
    static void boldCenteredY(String s, float x, float y, float height, float size, int color) {
        SEMIBOLD.drawCenteredY(s, x, y, height, size, color);
    }
    static float width(String s, float size) { return REGULAR.width(s, size); }
    static float boldWidth(String s, float size) { return SEMIBOLD.width(s, size); }

    static int alpha(int color, float factor) {
        return (color & 0x00ffffff) | (Math.round((color >>> 24) * unit(factor)) << 24);
    }

    static int mix(int a, int b, float t) {
        float amount = unit(t);
        int aa = blendChannel(a >>> 24, b >>> 24, amount);
        int rr = blendChannel(a >> 16 & 255, b >> 16 & 255, amount);
        int gg = blendChannel(a >> 8 & 255, b >> 8 & 255, amount);
        int bb = blendChannel(a & 255, b & 255, amount);
        return aa << 24 | rr << 16 | gg << 8 | bb;
    }

    static void clip(float x, float y, float w, float h, int screenW, int screenH) {
        Minecraft mc = Minecraft.getMinecraft();
        float sx = mc.displayWidth / (float) screenW;
        float sy = mc.displayHeight / (float) screenH;
        int left = (int) Math.floor(x * sx);
        int right = (int) Math.ceil((x + w) * sx);
        int bottom = (int) Math.floor(mc.displayHeight - (y + h) * sy);
        int top = (int) Math.ceil(mc.displayHeight - y * sy);
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        if (GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) {
            java.nio.IntBuffer box = org.lwjgl.BufferUtils.createIntBuffer(16);
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, box);
            left = Math.max(left, box.get(0));
            bottom = Math.max(bottom, box.get(1));
            right = Math.min(right, box.get(0) + box.get(2));
            top = Math.min(top, box.get(1) + box.get(3));
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, bottom, Math.max(0, right - left), Math.max(0, top - bottom));
    }

    static void unclip() { GL11.glPopAttrib(); }

    private static int frameDepth;
    private static int textureMode = -1;

    /**
     * Frames the menu/watermark with one state save: every sprite used to push and pop
     * GL_ALL-ish attribute bits, which dominates the frame time on this GPU path.
     */
    static void beginFrame() {
        if (frameDepth++ > 0) return;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_LIGHTING_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_LINE_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL13.glActiveTexture(GL13.GL_TEXTURE1);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        textureMode = 1;
        FontAtlas.invalidateBinding();
    }

    /** Drops the cached texture mode after external raw-GL passes (menu glass shaders). */
    static void invalidateState() {
        textureMode = -1;
    }

    static void endFrame() {
        if (frameDepth == 0) return;
        if (--frameDepth == 0) {
            GL11.glPopAttrib();
            textureMode = -1;
        }
    }

    static void begin(boolean textured) {
        int mode = textured ? 1 : 0;
        if (mode == textureMode) return;
        if (textured) {
            // The glyph atlas contains only coverage. Vanilla hurt flashes leave unit 0 in
            // COMBINE mode, which also samples the atlas's zero RGB and turns glyphs black.
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
        }
        textureMode = mode;
    }

    static void end() { }

    static void tint(int c) {
        GL11.glColor4ub((byte) (c >> 16), (byte) (c >> 8), (byte) c, (byte) (c >>> 24));
    }

    static float unit(float amount) { return Math.max(0, Math.min(1, amount)); }

    private static int blendChannel(int a, int b, float t) { return Math.round(a + (b - a) * t); }
}
