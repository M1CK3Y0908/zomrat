/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.ByteBufAllocator
 *  io.netty.buffer.ByteBufInputStream
 *  io.netty.buffer.ByteBufOutputStream
 *  io.netty.buffer.ByteBufProcessor
 *  io.netty.handler.codec.DecoderException
 *  io.netty.handler.codec.EncoderException
 */
package net.minecraft.network;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.ByteBufProcessor;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.util.UUID;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;

public class PacketBuffer
extends ByteBuf {
    private final ByteBuf buf;

    public PacketBuffer(ByteBuf byteBuf) {
        this.buf = byteBuf;
    }

    public static int getVarIntSize(int n) {
        for (\u2603 = 1; \u2603 < 5; ++\u2603) {
            if ((n & -1 << \u2603 * 7) != 0) continue;
            return \u2603;
        }
        return 5;
    }

    public void writeByteArray(byte[] byArray) {
        this.writeVarIntToBuffer(byArray.length);
        this.writeBytes(byArray);
    }

    public byte[] readByteArray() {
        byte[] byArray = new byte[this.readVarIntFromBuffer()];
        this.readBytes(byArray);
        return byArray;
    }

    public BlockPos readBlockPos() {
        return BlockPos.fromLong(this.readLong());
    }

    public void writeBlockPos(BlockPos blockPos) {
        this.writeLong(blockPos.toLong());
    }

    public IChatComponent readChatComponent() throws IOException {
        return IChatComponent.Serializer.jsonToComponent(this.readStringFromBuffer(Short.MAX_VALUE));
    }

    public void writeChatComponent(IChatComponent iChatComponent) throws IOException {
        this.writeString(IChatComponent.Serializer.componentToJson(iChatComponent));
    }

    public <T extends Enum<T>> T readEnumValue(Class<T> clazz) {
        return (T)((Enum[])clazz.getEnumConstants())[this.readVarIntFromBuffer()];
    }

    public void writeEnumValue(Enum<?> enum_) {
        this.writeVarIntToBuffer(enum_.ordinal());
    }

    public int readVarIntFromBuffer() {
        int n = 0;
        \u2603 = 0;
        do {
            byte by = this.readByte();
            n |= (by & 0x7F) << \u2603++ * 7;
            if (\u2603 <= 5) continue;
            throw new RuntimeException("VarInt too big");
        } while ((by & 0x80) == 128);
        return n;
    }

    public long readVarLong() {
        long l = 0L;
        int \u26032 = 0;
        do {
            byte by = this.readByte();
            l |= (long)(by & 0x7F) << \u26032++ * 7;
            if (\u26032 <= 10) continue;
            throw new RuntimeException("VarLong too big");
        } while ((by & 0x80) == 128);
        return l;
    }

    public void writeUuid(UUID uUID) {
        this.writeLong(uUID.getMostSignificantBits());
        this.writeLong(uUID.getLeastSignificantBits());
    }

    public UUID readUuid() {
        return new UUID(this.readLong(), this.readLong());
    }

    public void writeVarIntToBuffer(int n) {
        while (true) {
            if ((n & 0xFFFFFF80) == 0) {
                this.writeByte(n);
                return;
            }
            this.writeByte(n & 0x7F | 0x80);
            n >>>= 7;
        }
    }

    public void writeVarLong(long l) {
        while (true) {
            if ((l & 0xFFFFFFFFFFFFFF80L) == 0L) {
                this.writeByte((int)l);
                return;
            }
            this.writeByte((int)(l & 0x7FL) | 0x80);
            l >>>= 7;
        }
    }

    public void writeNBTTagCompoundToBuffer(NBTTagCompound nBTTagCompound) {
        if (nBTTagCompound == null) {
            this.writeByte(0);
        } else {
            try {
                CompressedStreamTools.write(nBTTagCompound, (DataOutput)new ByteBufOutputStream((ByteBuf)this));
            }
            catch (IOException iOException) {
                throw new EncoderException((Throwable)iOException);
            }
        }
    }

    public NBTTagCompound readNBTTagCompoundFromBuffer() throws IOException {
        int n = this.readerIndex();
        byte \u26032 = this.readByte();
        if (\u26032 == 0) {
            return null;
        }
        this.readerIndex(n);
        return CompressedStreamTools.read((DataInput)new ByteBufInputStream((ByteBuf)this), new NBTSizeTracker(0x200000L));
    }

    public void writeItemStackToBuffer(ItemStack itemStack) {
        if (itemStack == null) {
            this.writeShort(-1);
        } else {
            this.writeShort(Item.getIdFromItem(itemStack.getItem()));
            this.writeByte(itemStack.stackSize);
            this.writeShort(itemStack.getMetadata());
            NBTTagCompound nBTTagCompound = null;
            if (itemStack.getItem().isDamageable() || itemStack.getItem().getShareTag()) {
                nBTTagCompound = itemStack.getTagCompound();
            }
            this.writeNBTTagCompoundToBuffer(nBTTagCompound);
        }
    }

    public ItemStack readItemStackFromBuffer() throws IOException {
        ItemStack \u26034 = null;
        short \u26032 = this.readShort();
        if (\u26032 >= 0) {
            byte by = this.readByte();
            short \u26033 = this.readShort();
            \u26034 = new ItemStack(Item.getItemById(\u26032), (int)by, (int)\u26033);
            \u26034.setTagCompound(this.readNBTTagCompoundFromBuffer());
        }
        return \u26034;
    }

    public String readStringFromBuffer(int n) {
        \u2603 = this.readVarIntFromBuffer();
        if (\u2603 > n * 4) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + \u2603 + " > " + n * 4 + ")");
        }
        if (\u2603 < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        }
        String string = new String(this.readBytes(\u2603).array(), Charsets.UTF_8);
        if (string.length() > n) {
            throw new DecoderException("The received string length is longer than maximum allowed (" + \u2603 + " > " + n + ")");
        }
        return string;
    }

    public PacketBuffer writeString(String string) {
        byte[] byArray = string.getBytes(Charsets.UTF_8);
        if (byArray.length > Short.MAX_VALUE) {
            throw new EncoderException("String too big (was " + string.length() + " bytes encoded, max " + Short.MAX_VALUE + ")");
        }
        this.writeVarIntToBuffer(byArray.length);
        this.writeBytes(byArray);
        return this;
    }

    public int capacity() {
        return this.buf.capacity();
    }

    public ByteBuf capacity(int n) {
        return this.buf.capacity(n);
    }

    public int maxCapacity() {
        return this.buf.maxCapacity();
    }

    public ByteBufAllocator alloc() {
        return this.buf.alloc();
    }

    public ByteOrder order() {
        return this.buf.order();
    }

    public ByteBuf order(ByteOrder byteOrder) {
        return this.buf.order(byteOrder);
    }

    public ByteBuf unwrap() {
        return this.buf.unwrap();
    }

    public boolean isDirect() {
        return this.buf.isDirect();
    }

    public int readerIndex() {
        return this.buf.readerIndex();
    }

    public ByteBuf readerIndex(int n) {
        return this.buf.readerIndex(n);
    }

    public int writerIndex() {
        return this.buf.writerIndex();
    }

    public ByteBuf writerIndex(int n) {
        return this.buf.writerIndex(n);
    }

    public ByteBuf setIndex(int n, int n2) {
        return this.buf.setIndex(n, n2);
    }

    public int readableBytes() {
        return this.buf.readableBytes();
    }

    public int writableBytes() {
        return this.buf.writableBytes();
    }

    public int maxWritableBytes() {
        return this.buf.maxWritableBytes();
    }

    public boolean isReadable() {
        return this.buf.isReadable();
    }

    public boolean isReadable(int n) {
        return this.buf.isReadable(n);
    }

    public boolean isWritable() {
        return this.buf.isWritable();
    }

    public boolean isWritable(int n) {
        return this.buf.isWritable(n);
    }

    public ByteBuf clear() {
        return this.buf.clear();
    }

    public ByteBuf markReaderIndex() {
        return this.buf.markReaderIndex();
    }

    public ByteBuf resetReaderIndex() {
        return this.buf.resetReaderIndex();
    }

    public ByteBuf markWriterIndex() {
        return this.buf.markWriterIndex();
    }

    public ByteBuf resetWriterIndex() {
        return this.buf.resetWriterIndex();
    }

    public ByteBuf discardReadBytes() {
        return this.buf.discardReadBytes();
    }

    public ByteBuf discardSomeReadBytes() {
        return this.buf.discardSomeReadBytes();
    }

    public ByteBuf ensureWritable(int n) {
        return this.buf.ensureWritable(n);
    }

    public int ensureWritable(int n, boolean bl) {
        return this.buf.ensureWritable(n, bl);
    }

    public boolean getBoolean(int n) {
        return this.buf.getBoolean(n);
    }

    public byte getByte(int n) {
        return this.buf.getByte(n);
    }

    public short getUnsignedByte(int n) {
        return this.buf.getUnsignedByte(n);
    }

    public short getShort(int n) {
        return this.buf.getShort(n);
    }

    public int getUnsignedShort(int n) {
        return this.buf.getUnsignedShort(n);
    }

    public int getMedium(int n) {
        return this.buf.getMedium(n);
    }

    public int getUnsignedMedium(int n) {
        return this.buf.getUnsignedMedium(n);
    }

    public int getInt(int n) {
        return this.buf.getInt(n);
    }

    public long getUnsignedInt(int n) {
        return this.buf.getUnsignedInt(n);
    }

    public long getLong(int n) {
        return this.buf.getLong(n);
    }

    public char getChar(int n) {
        return this.buf.getChar(n);
    }

    public float getFloat(int n) {
        return this.buf.getFloat(n);
    }

    public double getDouble(int n) {
        return this.buf.getDouble(n);
    }

    public ByteBuf getBytes(int n, ByteBuf byteBuf) {
        return this.buf.getBytes(n, byteBuf);
    }

    public ByteBuf getBytes(int n, ByteBuf byteBuf, int n2) {
        return this.buf.getBytes(n, byteBuf, n2);
    }

    public ByteBuf getBytes(int n, ByteBuf byteBuf, int n2, int n3) {
        return this.buf.getBytes(n, byteBuf, n2, n3);
    }

    public ByteBuf getBytes(int n, byte[] byArray) {
        return this.buf.getBytes(n, byArray);
    }

    public ByteBuf getBytes(int n, byte[] byArray, int n2, int n3) {
        return this.buf.getBytes(n, byArray, n2, n3);
    }

    public ByteBuf getBytes(int n, ByteBuffer byteBuffer) {
        return this.buf.getBytes(n, byteBuffer);
    }

    public ByteBuf getBytes(int n, OutputStream outputStream, int n2) throws IOException {
        return this.buf.getBytes(n, outputStream, n2);
    }

    public int getBytes(int n, GatheringByteChannel gatheringByteChannel, int n2) throws IOException {
        return this.buf.getBytes(n, gatheringByteChannel, n2);
    }

    public ByteBuf setBoolean(int n, boolean bl) {
        return this.buf.setBoolean(n, bl);
    }

    public ByteBuf setByte(int n, int n2) {
        return this.buf.setByte(n, n2);
    }

    public ByteBuf setShort(int n, int n2) {
        return this.buf.setShort(n, n2);
    }

    public ByteBuf setMedium(int n, int n2) {
        return this.buf.setMedium(n, n2);
    }

    public ByteBuf setInt(int n, int n2) {
        return this.buf.setInt(n, n2);
    }

    public ByteBuf setLong(int n, long l) {
        return this.buf.setLong(n, l);
    }

    public ByteBuf setChar(int n, int n2) {
        return this.buf.setChar(n, n2);
    }

    public ByteBuf setFloat(int n, float f) {
        return this.buf.setFloat(n, f);
    }

    public ByteBuf setDouble(int n, double d) {
        return this.buf.setDouble(n, d);
    }

    public ByteBuf setBytes(int n, ByteBuf byteBuf) {
        return this.buf.setBytes(n, byteBuf);
    }

    public ByteBuf setBytes(int n, ByteBuf byteBuf, int n2) {
        return this.buf.setBytes(n, byteBuf, n2);
    }

    public ByteBuf setBytes(int n, ByteBuf byteBuf, int n2, int n3) {
        return this.buf.setBytes(n, byteBuf, n2, n3);
    }

    public ByteBuf setBytes(int n, byte[] byArray) {
        return this.buf.setBytes(n, byArray);
    }

    public ByteBuf setBytes(int n, byte[] byArray, int n2, int n3) {
        return this.buf.setBytes(n, byArray, n2, n3);
    }

    public ByteBuf setBytes(int n, ByteBuffer byteBuffer) {
        return this.buf.setBytes(n, byteBuffer);
    }

    public int setBytes(int n, InputStream inputStream, int n2) throws IOException {
        return this.buf.setBytes(n, inputStream, n2);
    }

    public int setBytes(int n, ScatteringByteChannel scatteringByteChannel, int n2) throws IOException {
        return this.buf.setBytes(n, scatteringByteChannel, n2);
    }

    public ByteBuf setZero(int n, int n2) {
        return this.buf.setZero(n, n2);
    }

    public boolean readBoolean() {
        return this.buf.readBoolean();
    }

    public byte readByte() {
        return this.buf.readByte();
    }

    public short readUnsignedByte() {
        return this.buf.readUnsignedByte();
    }

    public short readShort() {
        return this.buf.readShort();
    }

    public int readUnsignedShort() {
        return this.buf.readUnsignedShort();
    }

    public int readMedium() {
        return this.buf.readMedium();
    }

    public int readUnsignedMedium() {
        return this.buf.readUnsignedMedium();
    }

    public int readInt() {
        return this.buf.readInt();
    }

    public long readUnsignedInt() {
        return this.buf.readUnsignedInt();
    }

    public long readLong() {
        return this.buf.readLong();
    }

    public char readChar() {
        return this.buf.readChar();
    }

    public float readFloat() {
        return this.buf.readFloat();
    }

    public double readDouble() {
        return this.buf.readDouble();
    }

    public ByteBuf readBytes(int n) {
        return this.buf.readBytes(n);
    }

    public ByteBuf readSlice(int n) {
        return this.buf.readSlice(n);
    }

    public ByteBuf readBytes(ByteBuf byteBuf) {
        return this.buf.readBytes(byteBuf);
    }

    public ByteBuf readBytes(ByteBuf byteBuf, int n) {
        return this.buf.readBytes(byteBuf, n);
    }

    public ByteBuf readBytes(ByteBuf byteBuf, int n, int n2) {
        return this.buf.readBytes(byteBuf, n, n2);
    }

    public ByteBuf readBytes(byte[] byArray) {
        return this.buf.readBytes(byArray);
    }

    public ByteBuf readBytes(byte[] byArray, int n, int n2) {
        return this.buf.readBytes(byArray, n, n2);
    }

    public ByteBuf readBytes(ByteBuffer byteBuffer) {
        return this.buf.readBytes(byteBuffer);
    }

    public ByteBuf readBytes(OutputStream outputStream, int n) throws IOException {
        return this.buf.readBytes(outputStream, n);
    }

    public int readBytes(GatheringByteChannel gatheringByteChannel, int n) throws IOException {
        return this.buf.readBytes(gatheringByteChannel, n);
    }

    public ByteBuf skipBytes(int n) {
        return this.buf.skipBytes(n);
    }

    public ByteBuf writeBoolean(boolean bl) {
        return this.buf.writeBoolean(bl);
    }

    public ByteBuf writeByte(int n) {
        return this.buf.writeByte(n);
    }

    public ByteBuf writeShort(int n) {
        return this.buf.writeShort(n);
    }

    public ByteBuf writeMedium(int n) {
        return this.buf.writeMedium(n);
    }

    public ByteBuf writeInt(int n) {
        return this.buf.writeInt(n);
    }

    public ByteBuf writeLong(long l) {
        return this.buf.writeLong(l);
    }

    public ByteBuf writeChar(int n) {
        return this.buf.writeChar(n);
    }

    public ByteBuf writeFloat(float f) {
        return this.buf.writeFloat(f);
    }

    public ByteBuf writeDouble(double d) {
        return this.buf.writeDouble(d);
    }

    public ByteBuf writeBytes(ByteBuf byteBuf) {
        return this.buf.writeBytes(byteBuf);
    }

    public ByteBuf writeBytes(ByteBuf byteBuf, int n) {
        return this.buf.writeBytes(byteBuf, n);
    }

    public ByteBuf writeBytes(ByteBuf byteBuf, int n, int n2) {
        return this.buf.writeBytes(byteBuf, n, n2);
    }

    public ByteBuf writeBytes(byte[] byArray) {
        return this.buf.writeBytes(byArray);
    }

    public ByteBuf writeBytes(byte[] byArray, int n, int n2) {
        return this.buf.writeBytes(byArray, n, n2);
    }

    public ByteBuf writeBytes(ByteBuffer byteBuffer) {
        return this.buf.writeBytes(byteBuffer);
    }

    public int writeBytes(InputStream inputStream, int n) throws IOException {
        return this.buf.writeBytes(inputStream, n);
    }

    public int writeBytes(ScatteringByteChannel scatteringByteChannel, int n) throws IOException {
        return this.buf.writeBytes(scatteringByteChannel, n);
    }

    public ByteBuf writeZero(int n) {
        return this.buf.writeZero(n);
    }

    public int indexOf(int n, int n2, byte by) {
        return this.buf.indexOf(n, n2, by);
    }

    public int bytesBefore(byte by) {
        return this.buf.bytesBefore(by);
    }

    public int bytesBefore(int n, byte by) {
        return this.buf.bytesBefore(n, by);
    }

    public int bytesBefore(int n, int n2, byte by) {
        return this.buf.bytesBefore(n, n2, by);
    }

    public int forEachByte(ByteBufProcessor byteBufProcessor) {
        return this.buf.forEachByte(byteBufProcessor);
    }

    public int forEachByte(int n, int n2, ByteBufProcessor byteBufProcessor) {
        return this.buf.forEachByte(n, n2, byteBufProcessor);
    }

    public int forEachByteDesc(ByteBufProcessor byteBufProcessor) {
        return this.buf.forEachByteDesc(byteBufProcessor);
    }

    public int forEachByteDesc(int n, int n2, ByteBufProcessor byteBufProcessor) {
        return this.buf.forEachByteDesc(n, n2, byteBufProcessor);
    }

    public ByteBuf copy() {
        return this.buf.copy();
    }

    public ByteBuf copy(int n, int n2) {
        return this.buf.copy(n, n2);
    }

    public ByteBuf slice() {
        return this.buf.slice();
    }

    public ByteBuf slice(int n, int n2) {
        return this.buf.slice(n, n2);
    }

    public ByteBuf duplicate() {
        return this.buf.duplicate();
    }

    public int nioBufferCount() {
        return this.buf.nioBufferCount();
    }

    public ByteBuffer nioBuffer() {
        return this.buf.nioBuffer();
    }

    public ByteBuffer nioBuffer(int n, int n2) {
        return this.buf.nioBuffer(n, n2);
    }

    public ByteBuffer internalNioBuffer(int n, int n2) {
        return this.buf.internalNioBuffer(n, n2);
    }

    public ByteBuffer[] nioBuffers() {
        return this.buf.nioBuffers();
    }

    public ByteBuffer[] nioBuffers(int n, int n2) {
        return this.buf.nioBuffers(n, n2);
    }

    public boolean hasArray() {
        return this.buf.hasArray();
    }

    public byte[] array() {
        return this.buf.array();
    }

    public int arrayOffset() {
        return this.buf.arrayOffset();
    }

    public boolean hasMemoryAddress() {
        return this.buf.hasMemoryAddress();
    }

    public long memoryAddress() {
        return this.buf.memoryAddress();
    }

    public String toString(Charset charset) {
        return this.buf.toString(charset);
    }

    public String toString(int n, int n2, Charset charset) {
        return this.buf.toString(n, n2, charset);
    }

    public int hashCode() {
        return this.buf.hashCode();
    }

    public boolean equals(Object object) {
        return this.buf.equals(object);
    }

    public int compareTo(ByteBuf byteBuf) {
        return this.buf.compareTo(byteBuf);
    }

    public String toString() {
        return this.buf.toString();
    }

    public ByteBuf retain(int n) {
        return this.buf.retain(n);
    }

    public ByteBuf retain() {
        return this.buf.retain();
    }

    public int refCnt() {
        return this.buf.refCnt();
    }

    public boolean release() {
        return this.buf.release();
    }

    public boolean release(int n) {
        return this.buf.release(n);
    }
}

