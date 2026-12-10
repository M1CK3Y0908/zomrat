package zomrat.clientvisual.ui.nlmenu;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

final class FontAtlas {
    private static final int EM = 48;
    private static final int CELL = 96;
    private static final int PADDING = 8;
    private static final int QUAD_PADDING = 4;
    private static final int MAX_MIP_LEVEL = 3;
    private final String resourcePath;
    private final float baseline;
    private final float tracking;
    private final int textureSize;
    private final int columns;
    private final Map<Integer, Glyph> glyphs = new HashMap<>();
    private Font font;
    private Font fallback;
    private BufferedImage stamp;
    private FontRenderContext context;
    private ByteBuffer pixels;
    private int[] mipPixels;
    private float capCenter;
    private int texture;

    FontAtlas(String resourcePath, float baseline, float tracking) {
        this(resourcePath, baseline, tracking, 2048);
    }

    FontAtlas(String resourcePath) {
        this(resourcePath, 0, 0, 1024);
    }

    FontAtlas(String resourcePath, float baseline, float tracking, int textureSize) {
        this.resourcePath = resourcePath;
        this.baseline = baseline;
        this.tracking = tracking * EM / 32f;
        this.textureSize = textureSize;
        columns = textureSize / CELL;
    }

    float width(String text, float size) {
        if (text == null || text.isEmpty()) return 0;
        initialize();
        float width = 0;
        for (int offset = 0; offset < text.length();) {
            int code = text.codePointAt(offset);
            width += glyph(code).advance + tracking;
            offset += Character.charCount(code);
        }
        return width * size / EM;
    }

    void draw(String text, float x, float y, float size, int color) {
        drawAtBaseline(text, x, y + baseline * size, size, color);
    }

    void drawCenteredY(String text, float x, float y, float height, float size, int color) {
        if (text == null || text.isEmpty() || size <= 0 || color >>> 24 == 0) return;
        initialize();
        drawAtBaseline(text, x, y + height * .5f - capCenter * size / EM, size, color);
    }

    private void drawAtBaseline(String text, float x, float textBaseline, float size, int color) {
        if (text == null || text.isEmpty() || size <= 0 || color >>> 24 == 0) return;
        initialize();
        Draw.begin(true);
        try {
            bind();
            for (int offset = 0; offset < text.length();) {
                int code = text.codePointAt(offset);
                Glyph glyph = glyph(code);
                if (!glyph.uploaded && !glyph.bounds.isEmpty()) upload(glyph);
                offset += Character.charCount(code);
            }
            float scale = size / EM;
            Draw.tint(color);
            GL11.glBegin(GL11.GL_QUADS);
            for (int offset = 0; offset < text.length();) {
                int code = text.codePointAt(offset);
                Glyph glyph = glyph(code);
                if (!glyph.bounds.isEmpty()) {
                    float left = x + (glyph.bounds.x - QUAD_PADDING) * scale;
                    float top = textBaseline + (glyph.bounds.y - QUAD_PADDING) * scale;
                    quad(glyph, left, top, scale);
                }
                x += (glyph.advance + tracking) * scale;
                offset += Character.charCount(code);
            }
            GL11.glEnd();
        } finally {
            Draw.end();
        }
    }

    void drawIcon(int codePoint, float x, float y, float size, int color) {
        if (size <= 0 || color >>> 24 == 0) return;
        initialize();
        if (!font.canDisplay(codePoint)) return;
        Glyph glyph = glyph(codePoint);
        if (glyph.bounds.isEmpty()) return;
        float scale = size / Math.max(glyph.bounds.width, glyph.bounds.height);
        float left = x + (size - (glyph.bounds.width + 2 * QUAD_PADDING) * scale) / 2;
        float top = y + (size - (glyph.bounds.height + 2 * QUAD_PADDING) * scale) / 2;
        Draw.begin(true);
        try {
            bind();
            if (!glyph.uploaded) upload(glyph);
            Draw.tint(color);
            GL11.glBegin(GL11.GL_QUADS);
            quad(glyph, left, top, scale);
            GL11.glEnd();
        } finally {
            Draw.end();
        }
    }

    private void quad(Glyph glyph, float left, float top, float scale) {
        int width = glyph.bounds.width + 2 * QUAD_PADDING;
        int height = glyph.bounds.height + 2 * QUAD_PADDING;
        float right = left + width * scale;
        float bottom = top + height * scale;
        int cellX = glyph.x + PADDING - QUAD_PADDING;
        int cellY = glyph.y + PADDING - QUAD_PADDING;
        float u = cellX / (float) textureSize;
        float v = cellY / (float) textureSize;
        float rightUv = (cellX + width) / (float) textureSize;
        float bottomUv = (cellY + height) / (float) textureSize;
        vertex(u, v, left, top);
        vertex(rightUv, v, right, top);
        vertex(rightUv, bottomUv, right, bottom);
        vertex(u, bottomUv, left, bottom);
    }

    private void initialize() {
        if (font != null) return;
        fallback = new Font("Dialog", Font.PLAIN, EM);
        font = loadFont(resourcePath);
        if (font == null) font = fallback;
        stamp = new BufferedImage(CELL, CELL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = stamp.createGraphics();
        hints(graphics);
        context = graphics.getFontRenderContext();
        graphics.dispose();
        Font metricsFace = font.canDisplay('H') ? font : fallback;
        Rectangle2D capital = metricsFace.createGlyphVector(context, "H").getVisualBounds();
        capCenter = (float) capital.getCenterY();
        pixels = BufferUtils.createByteBuffer(CELL * CELL);
        mipPixels = new int[CELL * CELL];
        glyph('?');
    }

    /** Loads an atlas face from the classpath, or from an absolute path (supports .ttc collections). */
    private static Font loadFont(String path) {
        try (InputStream stream = FontAtlas.class.getResourceAsStream(path)) {
            if (stream != null) return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont((float) EM);
        } catch (Exception ignored) {
            // fall through to the filesystem
        }
        try {
            java.io.File file = new java.io.File(path);
            if (!file.isFile()) return null;
            // Java 8's createFont accepts the first face of a .ttc collection.
            return Font.createFont(Font.TRUETYPE_FONT, file).deriveFont((float) EM);
        } catch (Exception ignored) {
            return null;
        }
    }
    private Glyph glyph(int code) {
        Glyph cached = glyphs.get(code);
        if (cached != null) return cached;
        if (glyphs.size() >= columns * columns) return glyphs.get((int) '?');
        Font face = font.canDisplay(code) ? font : fallback;
        if (!face.canDisplay(code)) return glyphs.get((int) '?');
        GlyphVector vector = face.layoutGlyphVector(context, Character.toChars(code), 0,
                Character.charCount(code), Font.LAYOUT_LEFT_TO_RIGHT);
        Rectangle bounds = vector.getPixelBounds(context, 0, 0);
        if (bounds.width + 2 * PADDING > CELL || bounds.height + 2 * PADDING > CELL) return glyphs.get((int) '?');
        int index = glyphs.size();
        float advance = (float) vector.getGlyphPosition(vector.getNumGlyphs()).getX();
        Glyph glyph = new Glyph(vector, bounds, advance, index % columns * CELL, index / columns * CELL);
        glyphs.put(code, glyph);
        return glyph;
    }

    private static int boundTexture;

    /** Called once per menu frame: MC may have bound another texture since the last frame. */
    static void invalidateBinding() {
        boundTexture = 0;
    }

    private void bind() {
        if (texture != 0) {
            if (boundTexture == texture) return;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
            boundTexture = texture;
            return;
        }
        texture = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        boundTexture = texture;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, MAX_MIP_LEVEL);
        for (int level = 0; level <= MAX_MIP_LEVEL; level++) {
            int side = textureSize >> level;
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_ALPHA8, side, side, 0,
                    GL11.GL_ALPHA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        }
    }

    private void upload(Glyph glyph) {
        Graphics2D graphics = stamp.createGraphics();
        hints(graphics);
        graphics.setComposite(AlphaComposite.Clear);
        graphics.fillRect(0, 0, CELL, CELL);
        graphics.setComposite(AlphaComposite.SrcOver);
        graphics.setColor(Color.WHITE);
        graphics.drawGlyphVector(glyph.vector, PADDING - glyph.bounds.x, PADDING - glyph.bounds.y);
        graphics.dispose();
        int[] source = ((DataBufferInt) stamp.getRaster().getDataBuffer()).getData();
        for (int index = 0; index < mipPixels.length; index++) mipPixels[index] = source[index] >>> 24;
        for (int level = 0; level <= MAX_MIP_LEVEL; level++) {
            int side = CELL >> level;
            pixels.clear();
            for (int index = 0; index < side * side; index++) pixels.put((byte) mipPixels[index]);
            pixels.flip();
            GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, level, glyph.x >> level, glyph.y >> level,
                    side, side, GL11.GL_ALPHA, GL11.GL_UNSIGNED_BYTE, pixels);
            if (level < MAX_MIP_LEVEL) downsample(side);
        }
        glyph.uploaded = true;
    }

    private void downsample(int side) {
        int half = side / 2;
        for (int y = 0; y < half; y++) {
            for (int x = 0; x < half; x++) {
                int top = 2 * (y * side + x);
                int sum = mipPixels[top] + mipPixels[top + 1] + mipPixels[top + side] + mipPixels[top + side + 1];
                mipPixels[y * half + x] = (sum + 2) / 4;
            }
        }
    }

    private static void hints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private static void vertex(float u, float v, float x, float y) {
        GL11.glTexCoord2f(u, v);
        GL11.glVertex2f(x, y);
    }

    private static final class Glyph {
        final GlyphVector vector;
        final Rectangle bounds;
        final float advance;
        final int x;
        final int y;
        boolean uploaded;

        Glyph(GlyphVector vector, Rectangle bounds, float advance, int x, int y) {
            this.vector = vector;
            this.bounds = bounds;
            this.advance = advance;
            this.x = x;
            this.y = y;
        }
    }
}
