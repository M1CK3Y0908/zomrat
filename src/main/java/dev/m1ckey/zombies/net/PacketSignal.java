package dev.m1ckey.zombies.net;

/**
 * Immutable, packet-derived signal handed from the network thread to the client thread.
 *
 * <p>The network thread may only extract cheap facts (direction, packet reference, sequence). It
 * must not read the world or mutate game state - the audit found vanilla world initialisation
 * running on the Netty thread (finding F-18/T-03). The drain on the client thread is where packet
 * interpretation belongs.</p>
 *
 * <p>The packet is kept as {@code Object} so this class carries no Minecraft dependency and can be
 * unit-tested; the consumer casts it once it is on the client thread.</p>
 */
public final class PacketSignal {

    private final PacketDirection direction;
    private final Object packet;
    private final long sequence;
    private final Thread producer;

    public PacketSignal(PacketDirection direction, Object packet, long sequence, Thread producer) {
        if (direction == null || packet == null) {
            throw new IllegalArgumentException("direction and packet are required");
        }
        this.direction = direction;
        this.packet = packet;
        this.sequence = sequence;
        this.producer = producer;
    }

    public PacketDirection direction() {
        return this.direction;
    }

    public Object packet() {
        return this.packet;
    }

    public long sequence() {
        return this.sequence;
    }

    public Thread producer() {
        return this.producer;
    }

    /** Packet class name; computed on demand so the hot path allocates nothing. */
    public String packetType() {
        return this.packet.getClass().getName();
    }

    @Override
    public String toString() {
        return this.direction + "#" + this.sequence + " " + this.packetType();
    }
}
