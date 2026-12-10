package zomrat.clientother.management;



import zomrat.clientmisc.enums.DelayModules;

import zomrat.clientmisc.event.EventTarget;

import zomrat.clientmisc.event.types.EventType;

import zomrat.clientmisc.event.impl.PacketEvent;

import zomrat.clientmisc.event.impl.TickEvent;

import net.minecraft.client.Minecraft;

import net.minecraft.entity.Entity;

import net.minecraft.network.Packet;

import net.minecraft.network.handshake.client.C00Handshake;

import net.minecraft.network.login.client.C00PacketLoginStart;

import net.minecraft.network.login.client.C01PacketEncryptionResponse;

import net.minecraft.network.play.INetHandlerPlayClient;

import net.minecraft.network.play.server.S00PacketKeepAlive;

import net.minecraft.network.play.server.S01PacketJoinGame;

import net.minecraft.network.play.server.S07PacketRespawn;

import net.minecraft.network.play.server.S19PacketEntityStatus;

import net.minecraft.network.status.client.C00PacketServerQuery;

import net.minecraft.network.status.client.C01PacketPing;



import java.util.Deque;

import java.util.concurrent.ConcurrentLinkedDeque;



public class DelayManager {

    public static Minecraft mc = Minecraft.getMinecraft();

    public DelayModules delayModule = DelayModules.NONE;

    public long delay = 0L;

    // Phase 2 (F-18): set from the network thread, consumed on the next client tick.
    private volatile boolean flushRequested;

    public Deque<Packet<INetHandlerPlayClient>> delayedPacket = new ConcurrentLinkedDeque<>();



    public boolean shouldDelay(Packet<INetHandlerPlayClient> packet) {

        if (this.delayModule == DelayModules.NONE) {

            return false;

        } else if (packet instanceof S00PacketKeepAlive) {

            return false;

        } else if (!(packet instanceof S01PacketJoinGame) && !(packet instanceof S07PacketRespawn)) {

            if (packet instanceof S19PacketEntityStatus) {

                S19PacketEntityStatus s19 = (S19PacketEntityStatus) packet;

                Entity entity = s19.getEntity(mc.theWorld);

                if (entity != null && (!entity.equals(mc.thePlayer) || s19.getOpCode() != 2)) {

                    return false;

                }

            }

            this.delayedPacket.offer(packet);

            return true;

        } else {

            // Phase 2 (F-18): never process packets on the Netty thread. Request a client-thread
            // flush instead; the join/respawn packet itself still passes through undelayed.
            this.flushRequested = true;

            return false;

        }

    }



    public boolean setDelayState(boolean state, DelayModules delayModule) {

        if (state) {

            this.delay = 0;

            this.delayModule = delayModule;

        } else {

            this.delayModule = DelayModules.NONE;

            if (Minecraft.getMinecraft().getNetHandler() != null && this.delayedPacket.isEmpty()) {

                return true;

            }

            while (true) {

                Packet<INetHandlerPlayClient> packet = this.delayedPacket.poll();

                if (packet == null) {

                    this.delayedPacket.clear();

                    break;

                }

                packet.processPacket(Minecraft.getMinecraft().getNetHandler());

            }

        }

        return this.delayModule != DelayModules.NONE;

    }



    public DelayModules getDelayModule() {

        return this.delayModule;

    }



    public void delay(DelayModules modules) {

        this.delayModule = modules;

    }



    public long getDelay() {

        return this.delay;

    }



    @EventTarget

    public void onPacket(PacketEvent event) {

        if (event.getPacket() instanceof C00Handshake

                || event.getPacket() instanceof C00PacketLoginStart

                || event.getPacket() instanceof C00PacketServerQuery

                || event.getPacket() instanceof C01PacketPing

                || event.getPacket() instanceof C01PacketEncryptionResponse) {

            this.setDelayState(false, this.delayModule);

        }

    }



    @EventTarget

    public void onTick(TickEvent event) {

        if (event.getType() == EventType.POST) {

            if (this.flushRequested) {

                this.flushRequested = false;

                this.setDelayState(false, this.delayModule);

            }

            if (mc.thePlayer.isDead) {

                this.setDelayState(false, this.delayModule);

            }

            if (this.delayModule != DelayModules.NONE) {

                this.delay++;

            }

        }

    }

}

