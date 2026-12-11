/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.primitives.Floats
 *  org.apache.logging.log4j.LogManager
 */
package net.minecraft.client.renderer;

import com.google.common.primitives.Floats;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;

public class WorldRenderer {
    private ByteBuffer byteBuffer;
    private IntBuffer rawIntBuffer;
    private ShortBuffer rawShortBuffer;
    private FloatBuffer rawFloatBuffer;
    private int vertexCount;
    private VertexFormatElement vertexFormatElement;
    private int vertexFormatIndex;
    private boolean noColor;
    private int drawMode;
    private double xOffset;
    private double yOffset;
    private double zOffset;
    private VertexFormat vertexFormat;
    private boolean isDrawing;

    public WorldRenderer(int n) {
        this.byteBuffer = GLAllocation.createDirectByteBuffer(n * 4);
        this.rawIntBuffer = this.byteBuffer.asIntBuffer();
        this.rawShortBuffer = this.byteBuffer.asShortBuffer();
        this.rawFloatBuffer = this.byteBuffer.asFloatBuffer();
    }

    private void growBuffer(int n) {
        if (n <= this.rawIntBuffer.remaining()) {
            return;
        }
        \u2603 = this.byteBuffer.capacity();
        \u2603 = \u2603 % 0x200000;
        \u2603 = \u2603 + (((this.rawIntBuffer.position() + n) * 4 - \u2603) / 0x200000 + 1) * 0x200000;
        LogManager.getLogger().warn("Needed to grow BufferBuilder buffer: Old size " + \u2603 + " bytes, new size " + \u2603 + " bytes.");
        \u2603 = this.rawIntBuffer.position();
        ByteBuffer byteBuffer = GLAllocation.createDirectByteBuffer(\u2603);
        this.byteBuffer.position(0);
        byteBuffer.put(this.byteBuffer);
        byteBuffer.rewind();
        this.byteBuffer = byteBuffer;
        this.rawFloatBuffer = this.byteBuffer.asFloatBuffer().asReadOnlyBuffer();
        this.rawIntBuffer = this.byteBuffer.asIntBuffer();
        this.rawIntBuffer.position(\u2603);
        this.rawShortBuffer = this.byteBuffer.asShortBuffer();
        this.rawShortBuffer.position(\u2603 << 1);
    }

    public void sortVertexData(float f, float f2, float f3) {
        int n = this.vertexCount / 4;
        final float[] \u26032 = new float[n];
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            \u26032[\u2603] = WorldRenderer.getDistanceSq(this.rawFloatBuffer, (float)((double)f + this.xOffset), (float)((double)f2 + this.yOffset), (float)((double)f3 + this.zOffset), this.vertexFormat.getIntegerSize(), \u2603 * this.vertexFormat.getNextOffset());
        }
        Integer[] \u26033 = new Integer[n];
        for (\u2603 = 0; \u2603 < \u26033.length; ++\u2603) {
            \u26033[\u2603] = \u2603;
        }
        Arrays.sort(\u26033, new Comparator<Integer>(){

            @Override
            public int compare(Integer n, Integer n2) {
                return Floats.compare((float)\u26032[n2], (float)\u26032[n]);
            }

            @Override
            public /* synthetic */ int compare(Object object, Object object2) {
                return this.compare((Integer)object, (Integer)object2);
            }
        });
        BitSet \u26034 = new BitSet();
        \u2603 = this.vertexFormat.getNextOffset();
        int[] \u26035 = new int[\u2603];
        \u2603 = 0;
        while ((\u2603 = \u26034.nextClearBit(\u2603)) < \u26033.length) {
            \u2603 = \u26033[\u2603];
            if (\u2603 != \u2603) {
                this.rawIntBuffer.limit(\u2603 * \u2603 + \u2603);
                this.rawIntBuffer.position(\u2603 * \u2603);
                this.rawIntBuffer.get(\u26035);
                \u26036 = \u2603;
                \u26037 = \u26033[\u26036];
                while (\u26036 != \u2603) {
                    this.rawIntBuffer.limit(\u26037 * \u2603 + \u2603);
                    this.rawIntBuffer.position(\u26037 * \u2603);
                    IntBuffer intBuffer = this.rawIntBuffer.slice();
                    this.rawIntBuffer.limit(\u26036 * \u2603 + \u2603);
                    this.rawIntBuffer.position(\u26036 * \u2603);
                    this.rawIntBuffer.put(intBuffer);
                    \u26034.set(\u26036);
                    int \u26036 = \u26037;
                    int \u26037 = \u26033[\u26036];
                }
                this.rawIntBuffer.limit(\u2603 * \u2603 + \u2603);
                this.rawIntBuffer.position(\u2603 * \u2603);
                this.rawIntBuffer.put(\u26035);
            }
            \u26034.set(\u2603);
            ++\u2603;
        }
    }

    public State getVertexState() {
        this.rawIntBuffer.rewind();
        int n = this.getBufferSize();
        this.rawIntBuffer.limit(n);
        int[] \u26032 = new int[n];
        this.rawIntBuffer.get(\u26032);
        this.rawIntBuffer.limit(this.rawIntBuffer.capacity());
        this.rawIntBuffer.position(n);
        return new State(\u26032, new VertexFormat(this.vertexFormat));
    }

    private int getBufferSize() {
        return this.vertexCount * this.vertexFormat.getIntegerSize();
    }

    private static float getDistanceSq(FloatBuffer floatBuffer, float f, float f2, float f3, int n, int n2) {
        float f4 = floatBuffer.get(n2 + n * 0 + 0);
        \u2603 = floatBuffer.get(n2 + n * 0 + 1);
        \u2603 = floatBuffer.get(n2 + n * 0 + 2);
        \u2603 = floatBuffer.get(n2 + n * 1 + 0);
        \u2603 = floatBuffer.get(n2 + n * 1 + 1);
        \u2603 = floatBuffer.get(n2 + n * 1 + 2);
        \u2603 = floatBuffer.get(n2 + n * 2 + 0);
        \u2603 = floatBuffer.get(n2 + n * 2 + 1);
        \u2603 = floatBuffer.get(n2 + n * 2 + 2);
        \u2603 = floatBuffer.get(n2 + n * 3 + 0);
        \u2603 = floatBuffer.get(n2 + n * 3 + 1);
        \u2603 = floatBuffer.get(n2 + n * 3 + 2);
        \u2603 = (f4 + \u2603 + \u2603 + \u2603) * 0.25f - f;
        \u2603 = (\u2603 + \u2603 + \u2603 + \u2603) * 0.25f - f2;
        \u2603 = (\u2603 + \u2603 + \u2603 + \u2603) * 0.25f - f3;
        return \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
    }

    public void setVertexState(State state) {
        this.rawIntBuffer.clear();
        this.growBuffer(state.getRawBuffer().length);
        this.rawIntBuffer.put(state.getRawBuffer());
        this.vertexCount = state.getVertexCount();
        this.vertexFormat = new VertexFormat(state.getVertexFormat());
    }

    public void reset() {
        this.vertexCount = 0;
        this.vertexFormatElement = null;
        this.vertexFormatIndex = 0;
    }

    public void begin(int n, VertexFormat vertexFormat) {
        if (this.isDrawing) {
            throw new IllegalStateException("Already building!");
        }
        this.isDrawing = true;
        this.reset();
        this.drawMode = n;
        this.vertexFormat = vertexFormat;
        this.vertexFormatElement = vertexFormat.getElement(this.vertexFormatIndex);
        this.noColor = false;
        this.byteBuffer.limit(this.byteBuffer.capacity());
    }

    public WorldRenderer tex(double d, double d2) {
        int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
        switch (this.vertexFormatElement.getType()) {
            case FLOAT: {
                this.byteBuffer.putFloat(n, (float)d);
                this.byteBuffer.putFloat(n + 4, (float)d2);
                break;
            }
            case UINT: 
            case INT: {
                this.byteBuffer.putInt(n, (int)d);
                this.byteBuffer.putInt(n + 4, (int)d2);
                break;
            }
            case USHORT: 
            case SHORT: {
                this.byteBuffer.putShort(n, (short)d2);
                this.byteBuffer.putShort(n + 2, (short)d);
                break;
            }
            case UBYTE: 
            case BYTE: {
                this.byteBuffer.put(n, (byte)d2);
                this.byteBuffer.put(n + 1, (byte)d);
            }
        }
        this.nextVertexFormatIndex();
        return this;
    }

    public WorldRenderer lightmap(int n, int n2) {
        \u2603 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
        switch (this.vertexFormatElement.getType()) {
            case FLOAT: {
                this.byteBuffer.putFloat(\u2603, n);
                this.byteBuffer.putFloat(\u2603 + 4, n2);
                break;
            }
            case UINT: 
            case INT: {
                this.byteBuffer.putInt(\u2603, n);
                this.byteBuffer.putInt(\u2603 + 4, n2);
                break;
            }
            case USHORT: 
            case SHORT: {
                this.byteBuffer.putShort(\u2603, (short)n2);
                this.byteBuffer.putShort(\u2603 + 2, (short)n);
                break;
            }
            case UBYTE: 
            case BYTE: {
                this.byteBuffer.put(\u2603, (byte)n2);
                this.byteBuffer.put(\u2603 + 1, (byte)n);
            }
        }
        this.nextVertexFormatIndex();
        return this;
    }

    public void putBrightness4(int n, int n2, int n3, int n4) {
        \u2603 = (this.vertexCount - 4) * this.vertexFormat.getIntegerSize() + this.vertexFormat.getUvOffsetById(1) / 4;
        \u2603 = this.vertexFormat.getNextOffset() >> 2;
        this.rawIntBuffer.put(\u2603, n);
        this.rawIntBuffer.put(\u2603 + \u2603, n2);
        this.rawIntBuffer.put(\u2603 + \u2603 * 2, n3);
        this.rawIntBuffer.put(\u2603 + \u2603 * 3, n4);
    }

    public void putPosition(double d, double d2, double d3) {
        int n = this.vertexFormat.getIntegerSize();
        \u2603 = (this.vertexCount - 4) * n;
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            \u2603 = \u2603 + \u2603 * n;
            \u2603 = \u2603 + 1;
            \u2603 = \u2603 + 1;
            this.rawIntBuffer.put(\u2603, Float.floatToRawIntBits((float)(d + this.xOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(\u2603))));
            this.rawIntBuffer.put(\u2603, Float.floatToRawIntBits((float)(d2 + this.yOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(\u2603))));
            this.rawIntBuffer.put(\u2603, Float.floatToRawIntBits((float)(d3 + this.zOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(\u2603))));
        }
    }

    private int getColorIndex(int n) {
        return ((this.vertexCount - n) * this.vertexFormat.getNextOffset() + this.vertexFormat.getColorOffset()) / 4;
    }

    public void putColorMultiplier(float f, float f2, float f3, int n) {
        \u2603 = this.getColorIndex(n);
        \u2603 = -1;
        if (!this.noColor) {
            \u2603 = this.rawIntBuffer.get(\u2603);
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                \u2603 = (int)((float)(\u2603 & 0xFF) * f);
                \u2603 = (int)((float)(\u2603 >> 8 & 0xFF) * f2);
                \u2603 = (int)((float)(\u2603 >> 16 & 0xFF) * f3);
                \u2603 &= 0xFF000000;
                \u2603 |= \u2603 << 16 | \u2603 << 8 | \u2603;
            } else {
                \u2603 = (int)((float)(\u2603 >> 24 & 0xFF) * f);
                \u2603 = (int)((float)(\u2603 >> 16 & 0xFF) * f2);
                \u2603 = (int)((float)(\u2603 >> 8 & 0xFF) * f3);
                \u2603 &= 0xFF;
                \u2603 |= \u2603 << 24 | \u2603 << 16 | \u2603 << 8;
            }
        }
        this.rawIntBuffer.put(\u2603, \u2603);
    }

    private void putColor(int n, int n2) {
        \u2603 = this.getColorIndex(n2);
        \u2603 = n >> 16 & 0xFF;
        \u2603 = n >> 8 & 0xFF;
        \u2603 = n & 0xFF;
        \u2603 = n >> 24 & 0xFF;
        this.putColorRGBA(\u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public void putColorRGB_F(float f, float f2, float f3, int n) {
        \u2603 = this.getColorIndex(n);
        \u2603 = MathHelper.clamp_int((int)(f * 255.0f), 0, 255);
        \u2603 = MathHelper.clamp_int((int)(f2 * 255.0f), 0, 255);
        \u2603 = MathHelper.clamp_int((int)(f3 * 255.0f), 0, 255);
        this.putColorRGBA(\u2603, \u2603, \u2603, \u2603, 255);
    }

    private void putColorRGBA(int n, int n2, int n3, int n4, int n5) {
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.rawIntBuffer.put(n, n5 << 24 | n4 << 16 | n3 << 8 | n2);
        } else {
            this.rawIntBuffer.put(n, n2 << 24 | n3 << 16 | n4 << 8 | n5);
        }
    }

    public void noColor() {
        this.noColor = true;
    }

    public WorldRenderer color(float f, float f2, float f3, float f4) {
        return this.color((int)(f * 255.0f), (int)(f2 * 255.0f), (int)(f3 * 255.0f), (int)(f4 * 255.0f));
    }

    public WorldRenderer color(int n, int n2, int n3, int n4) {
        if (this.noColor) {
            return this;
        }
        \u2603 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
        switch (this.vertexFormatElement.getType()) {
            case FLOAT: {
                this.byteBuffer.putFloat(\u2603, (float)n / 255.0f);
                this.byteBuffer.putFloat(\u2603 + 4, (float)n2 / 255.0f);
                this.byteBuffer.putFloat(\u2603 + 8, (float)n3 / 255.0f);
                this.byteBuffer.putFloat(\u2603 + 12, (float)n4 / 255.0f);
                break;
            }
            case UINT: 
            case INT: {
                this.byteBuffer.putFloat(\u2603, n);
                this.byteBuffer.putFloat(\u2603 + 4, n2);
                this.byteBuffer.putFloat(\u2603 + 8, n3);
                this.byteBuffer.putFloat(\u2603 + 12, n4);
                break;
            }
            case USHORT: 
            case SHORT: {
                this.byteBuffer.putShort(\u2603, (short)n);
                this.byteBuffer.putShort(\u2603 + 2, (short)n2);
                this.byteBuffer.putShort(\u2603 + 4, (short)n3);
                this.byteBuffer.putShort(\u2603 + 6, (short)n4);
                break;
            }
            case UBYTE: 
            case BYTE: {
                if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                    this.byteBuffer.put(\u2603, (byte)n);
                    this.byteBuffer.put(\u2603 + 1, (byte)n2);
                    this.byteBuffer.put(\u2603 + 2, (byte)n3);
                    this.byteBuffer.put(\u2603 + 3, (byte)n4);
                    break;
                }
                this.byteBuffer.put(\u2603, (byte)n4);
                this.byteBuffer.put(\u2603 + 1, (byte)n3);
                this.byteBuffer.put(\u2603 + 2, (byte)n2);
                this.byteBuffer.put(\u2603 + 3, (byte)n);
            }
        }
        this.nextVertexFormatIndex();
        return this;
    }

    public void addVertexData(int[] nArray) {
        this.growBuffer(nArray.length);
        this.rawIntBuffer.position(this.getBufferSize());
        this.rawIntBuffer.put(nArray);
        this.vertexCount += nArray.length / this.vertexFormat.getIntegerSize();
    }

    public void endVertex() {
        ++this.vertexCount;
        this.growBuffer(this.vertexFormat.getIntegerSize());
    }

    public WorldRenderer pos(double d, double d2, double d3) {
        int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
        switch (this.vertexFormatElement.getType()) {
            case FLOAT: {
                this.byteBuffer.putFloat(n, (float)(d + this.xOffset));
                this.byteBuffer.putFloat(n + 4, (float)(d2 + this.yOffset));
                this.byteBuffer.putFloat(n + 8, (float)(d3 + this.zOffset));
                break;
            }
            case UINT: 
            case INT: {
                this.byteBuffer.putInt(n, Float.floatToRawIntBits((float)(d + this.xOffset)));
                this.byteBuffer.putInt(n + 4, Float.floatToRawIntBits((float)(d2 + this.yOffset)));
                this.byteBuffer.putInt(n + 8, Float.floatToRawIntBits((float)(d3 + this.zOffset)));
                break;
            }
            case USHORT: 
            case SHORT: {
                this.byteBuffer.putShort(n, (short)(d + this.xOffset));
                this.byteBuffer.putShort(n + 2, (short)(d2 + this.yOffset));
                this.byteBuffer.putShort(n + 4, (short)(d3 + this.zOffset));
                break;
            }
            case UBYTE: 
            case BYTE: {
                this.byteBuffer.put(n, (byte)(d + this.xOffset));
                this.byteBuffer.put(n + 1, (byte)(d2 + this.yOffset));
                this.byteBuffer.put(n + 2, (byte)(d3 + this.zOffset));
            }
        }
        this.nextVertexFormatIndex();
        return this;
    }

    public void putNormal(float f, float f2, float f3) {
        int n = (byte)(f * 127.0f) & 0xFF;
        \u2603 = (byte)(f2 * 127.0f) & 0xFF;
        \u2603 = (byte)(f3 * 127.0f) & 0xFF;
        \u2603 = n | \u2603 << 8 | \u2603 << 16;
        \u2603 = this.vertexFormat.getNextOffset() >> 2;
        \u2603 = (this.vertexCount - 4) * \u2603 + this.vertexFormat.getNormalOffset() / 4;
        this.rawIntBuffer.put(\u2603, \u2603);
        this.rawIntBuffer.put(\u2603 + \u2603, \u2603);
        this.rawIntBuffer.put(\u2603 + \u2603 * 2, \u2603);
        this.rawIntBuffer.put(\u2603 + \u2603 * 3, \u2603);
    }

    private void nextVertexFormatIndex() {
        ++this.vertexFormatIndex;
        this.vertexFormatIndex %= this.vertexFormat.getElementCount();
        this.vertexFormatElement = this.vertexFormat.getElement(this.vertexFormatIndex);
        if (this.vertexFormatElement.getUsage() == VertexFormatElement.EnumUsage.PADDING) {
            this.nextVertexFormatIndex();
        }
    }

    public WorldRenderer normal(float f, float f2, float f3) {
        int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
        switch (this.vertexFormatElement.getType()) {
            case FLOAT: {
                this.byteBuffer.putFloat(n, f);
                this.byteBuffer.putFloat(n + 4, f2);
                this.byteBuffer.putFloat(n + 8, f3);
                break;
            }
            case UINT: 
            case INT: {
                this.byteBuffer.putInt(n, (int)f);
                this.byteBuffer.putInt(n + 4, (int)f2);
                this.byteBuffer.putInt(n + 8, (int)f3);
                break;
            }
            case USHORT: 
            case SHORT: {
                this.byteBuffer.putShort(n, (short)((int)f * Short.MAX_VALUE & 0xFFFF));
                this.byteBuffer.putShort(n + 2, (short)((int)f2 * Short.MAX_VALUE & 0xFFFF));
                this.byteBuffer.putShort(n + 4, (short)((int)f3 * Short.MAX_VALUE & 0xFFFF));
                break;
            }
            case UBYTE: 
            case BYTE: {
                this.byteBuffer.put(n, (byte)((int)f * 127 & 0xFF));
                this.byteBuffer.put(n + 1, (byte)((int)f2 * 127 & 0xFF));
                this.byteBuffer.put(n + 2, (byte)((int)f3 * 127 & 0xFF));
            }
        }
        this.nextVertexFormatIndex();
        return this;
    }

    public void setTranslation(double d, double d2, double d3) {
        this.xOffset = d;
        this.yOffset = d2;
        this.zOffset = d3;
    }

    public void finishDrawing() {
        if (!this.isDrawing) {
            throw new IllegalStateException("Not building!");
        }
        this.isDrawing = false;
        this.byteBuffer.position(0);
        this.byteBuffer.limit(this.getBufferSize() * 4);
    }

    public ByteBuffer getByteBuffer() {
        return this.byteBuffer;
    }

    public VertexFormat getVertexFormat() {
        return this.vertexFormat;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public int getDrawMode() {
        return this.drawMode;
    }

    public void putColor4(int n) {
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            this.putColor(n, \u2603 + 1);
        }
    }

    public void putColorRGB_F4(float f, float f2, float f3) {
        for (int i = 0; i < 4; ++i) {
            this.putColorRGB_F(f, f2, f3, i + 1);
        }
    }

    public class State {
        private final int[] stateRawBuffer;
        private final VertexFormat stateVertexFormat;

        public State(int[] nArray, VertexFormat vertexFormat) {
            this.stateRawBuffer = nArray;
            this.stateVertexFormat = vertexFormat;
        }

        public int[] getRawBuffer() {
            return this.stateRawBuffer;
        }

        public int getVertexCount() {
            return this.stateRawBuffer.length / this.stateVertexFormat.getIntegerSize();
        }

        public VertexFormat getVertexFormat() {
            return this.stateVertexFormat;
        }
    }
}

