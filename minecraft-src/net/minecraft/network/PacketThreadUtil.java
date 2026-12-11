/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;
import net.minecraft.util.IThreadListener;

public class PacketThreadUtil {
    public static <T extends INetHandler> void checkThreadAndEnqueue(final Packet<T> packet, final T t, IThreadListener iThreadListener) throws ThreadQuickExitException {
        if (!iThreadListener.isCallingFromMinecraftThread()) {
            iThreadListener.addScheduledTask(new Runnable(){

                @Override
                public void run() {
                    packet.processPacket(t);
                }
            });
            throw ThreadQuickExitException.INSTANCE;
        }
    }
}

