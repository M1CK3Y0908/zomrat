/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.channel.ChannelHandlerContext
 */
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import javax.crypto.Cipher;
import javax.crypto.ShortBufferException;

public class NettyEncryptionTranslator {
    private final Cipher cipher;
    private byte[] field_150505_b = new byte[0];
    private byte[] field_150506_c = new byte[0];

    protected NettyEncryptionTranslator(Cipher cipher) {
        this.cipher = cipher;
    }

    private byte[] func_150502_a(ByteBuf byteBuf) {
        int n = byteBuf.readableBytes();
        if (this.field_150505_b.length < n) {
            this.field_150505_b = new byte[n];
        }
        byteBuf.readBytes(this.field_150505_b, 0, n);
        return this.field_150505_b;
    }

    protected ByteBuf decipher(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws ShortBufferException {
        int n = byteBuf.readableBytes();
        byte[] \u26032 = this.func_150502_a(byteBuf);
        ByteBuf \u26033 = channelHandlerContext.alloc().heapBuffer(this.cipher.getOutputSize(n));
        \u26033.writerIndex(this.cipher.update(\u26032, 0, n, \u26033.array(), \u26033.arrayOffset()));
        return \u26033;
    }

    protected void cipher(ByteBuf byteBuf, ByteBuf byteBuf2) throws ShortBufferException {
        int n = byteBuf.readableBytes();
        byte[] \u26032 = this.func_150502_a(byteBuf);
        \u2603 = this.cipher.getOutputSize(n);
        if (this.field_150506_c.length < \u2603) {
            this.field_150506_c = new byte[\u2603];
        }
        byteBuf2.writeBytes(this.field_150506_c, 0, this.cipher.update(\u26032, 0, n, this.field_150506_c));
    }
}

