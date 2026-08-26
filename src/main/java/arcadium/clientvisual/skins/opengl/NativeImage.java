package arcadium.clientvisual.skins.opengl;

import org.lwjgl.opengl.GL11;
import java.nio.ByteBuffer;

public final class NativeImage implements AutoCloseable {
    private final Format format;
    private final int width;
    private final int height;
    private final ByteBuffer buffer;
    private final int size;

    public NativeImage(int width, int height, boolean hasAlpha) {
        this(Format.RGBA, width, height, hasAlpha);
    }

    public NativeImage(Format format, int width, int height, boolean hasAlpha) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid texture size: " + width + "x" + height);
        }
        this.format = format;
        this.width = width;
        this.height = height;
        this.size = width * height * format.components();
        this.buffer = ByteBuffer.allocateDirect(this.size);
    }

    private boolean isOutsideBounds(int x, int y) {
        return (x < 0 || x >= this.width || y < 0 || y >= this.height);
    }

    @Override
    public void close() {
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public Format format() {
        return this.format;
    }

    public int getPixelRGBA(int x, int y) {
        if (this.format != Format.RGBA) {
            throw new IllegalArgumentException("getPixelRGBA only works on RGBA images; have " + this.format);
        }
        if (isOutsideBounds(x, y)) {
            throw new IllegalArgumentException("(" + x + ", " + y + ") outside of image bounds (" + this.width + ", " + this.height + ")");
        }
        int index = (x + y * this.width) * 4;
        return this.buffer.getInt(index);
    }

    public void setPixelRGBA(int x, int y, int rgba) {
        if (this.format != Format.RGBA) {
            throw new IllegalArgumentException("getPixelRGBA only works on RGBA images; have " + this.format);
        }
        if (isOutsideBounds(x, y)) {
            throw new IllegalArgumentException("(" + x + ", " + y + ") outside of image bounds (" + this.width + ", " + this.height + ")");
        }
        int index = (x + y * this.width) * 4;
        this.buffer.putInt(index, rgba);
    }

    public byte getLuminanceOrAlpha(int x, int y) {
        if (isOutsideBounds(x, y)) {
            throw new IllegalArgumentException("(" + x + ", " + y + ") outside of image bounds (" + this.width + ", " + this.height + ")");
        }
        int k = (x + y * this.width) * 4 + 3;
        return this.buffer.get(k);
    }

    public void downloadTexture(int level, boolean opaque) {
        this.format.setPackPixelStoreState();
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, level, this.format.glFormat(), GL11.GL_UNSIGNED_BYTE, this.buffer);
        if (opaque && this.format.hasAlpha()) {
            for (int y = 0; y < getHeight(); y++) {
                for (int x = 0; x < getWidth(); x++) {
                    setPixelRGBA(x, y, getPixelRGBA(x, y) | (255 << this.format.alphaOffset()));
                }
            }
        }
    }

    public static int getA(int rgba) {
        return (rgba >> 24) & 0xFF;
    }

    public static int getR(int rgba) {
        return (rgba >> 0) & 0xFF;
    }

    public static int getG(int rgba) {
        return (rgba >> 8) & 0xFF;
    }

    public static int getB(int rgba) {
        return (rgba >> 16) & 0xFF;
    }

    public static int combine(int a, int b, int g, int r) {
        return (a & 0xFF) << 24 | (b & 0xFF) << 16 | (g & 0xFF) << 8 | (r & 0xFF) << 0;
    }

    public enum Format {
        RGBA(4, GL11.GL_RGBA, true, true, true, false, true, 0, 8, 16, 255, 24),
        RGB(3, GL11.GL_RGB, true, true, true, false, false, 0, 8, 16, 255, 255);

        private final int components;
        private final int glFormat;
        private final boolean hasRed;
        private final boolean hasGreen;
        private final boolean hasBlue;
        private final boolean hasLuminance;
        private final boolean hasAlpha;
        private final int redOffset;
        private final int greenOffset;
        private final int blueOffset;
        private final int luminanceOffset;
        private final int alphaOffset;

        Format(int components, int glFormat, boolean hasRed, boolean hasGreen, boolean hasBlue, boolean hasLuminance, boolean hasAlpha, int redOffset, int greenOffset, int blueOffset, int luminanceOffset, int alphaOffset) {
            this.components = components;
            this.glFormat = glFormat;
            this.hasRed = hasRed;
            this.hasGreen = hasGreen;
            this.hasBlue = hasBlue;
            this.hasLuminance = hasLuminance;
            this.hasAlpha = hasAlpha;
            this.redOffset = redOffset;
            this.greenOffset = greenOffset;
            this.blueOffset = blueOffset;
            this.luminanceOffset = luminanceOffset;
            this.alphaOffset = alphaOffset;
        }

        public int components() {
            return this.components;
        }

        public void setPackPixelStoreState() {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, components());
        }

        public void setUnpackPixelStoreState() {
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, components());
        }

        public int glFormat() {
            return this.glFormat;
        }

        public boolean hasAlpha() {
            return this.hasAlpha;
        }

        public int alphaOffset() {
            return this.alphaOffset;
        }
    }
}
