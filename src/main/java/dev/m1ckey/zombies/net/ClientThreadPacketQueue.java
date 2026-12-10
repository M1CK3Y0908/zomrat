package dev.m1ckey.zombies.net;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * FIFO boundary between the network thread and the client thread.
 *
 * <p>Contract (spec §05):</p>
 * <ul>
 *   <li>{@link #offer(PacketSignal)} is the <b>only</b> thing the network thread may call. It is
 *       lock-free and never blocks.</li>
 *   <li>Ordering is preserved: a single FIFO queue, drained in order.</li>
 *   <li>The queue is bounded; overflow drops the newest signal and is counted rather than growing
 *       without limit under a packet flood.</li>
 *   <li>{@link #drain(Consumer)} runs on the client thread and is the only place packet-derived
 *       state may be applied.</li>
 * </ul>
 *
 * <p>Cancellation semantics stay where they belong: the mixin decides cancellation synchronously
 * before a signal is enqueued, so deferring interpretation never un-cancels a packet.</p>
 */
public final class ClientThreadPacketQueue {

    public static final int DEFAULT_CAPACITY = 4096;

    private final ConcurrentLinkedQueue<PacketSignal> queue = new ConcurrentLinkedQueue<PacketSignal>();
    private final AtomicLong produced = new AtomicLong();
    private final AtomicLong drained = new AtomicLong();
    private final AtomicLong dropped = new AtomicLong();
    private final AtomicLong offClientThreadDrains = new AtomicLong();
    private final int capacity;
    private volatile Thread clientThread;

    public ClientThreadPacketQueue() {
        this(DEFAULT_CAPACITY);
    }

    public ClientThreadPacketQueue(int capacity) {
        this.capacity = capacity;
    }

    /** Network-thread safe. Returns false when the queue is full and the signal was dropped. */
    public boolean offer(PacketSignal signal) {
        if (signal == null) {
            return false;
        }
        if (this.queue.size() >= this.capacity) {
            this.dropped.incrementAndGet();
            return false;
        }
        this.queue.offer(signal);
        this.produced.incrementAndGet();
        return true;
    }

    /** Convenience for the network thread: builds and enqueues a signal. */
    public boolean publish(PacketDirection direction, Object packet) {
        return this.offer(new PacketSignal(direction, packet, this.produced.get() + 1, Thread.currentThread()));
    }

    /**
     * Drains the queue in order on the client thread.
     *
     * @return number of signals delivered
     */
    public int drain(Consumer<PacketSignal> consumer) {
        if (consumer == null) {
            return 0;
        }
        this.markClientThreadIfNeeded();
        if (!this.isClientThread()) {
            this.offClientThreadDrains.incrementAndGet();
            return 0;
        }
        int count = 0;
        while (true) {
            PacketSignal signal = this.queue.poll();
            if (signal == null) {
                break;
            }
            try {
                consumer.accept(signal);
            } catch (Throwable problem) {
                System.err.println("[packetqueue] consumer failed for " + signal + ": " + problem);
            }
            this.drained.incrementAndGet();
            count++;
        }
        return count;
    }

    /**
     * Records the calling thread as the client thread on first use.
     *
     * <p>Called from the tick handler, which is by definition on the client thread; this avoids
     * depending on a Minecraft API that differs between versions.</p>
     */
    public void markClientThreadIfNeeded() {
        if (this.clientThread == null) {
            this.clientThread = Thread.currentThread();
        }
    }

    public boolean isClientThread() {
        Thread thread = this.clientThread;
        return thread != null && thread == Thread.currentThread();
    }

    /** True when the signal is being produced on the client thread (SEND traffic normally is). */
    public boolean isProducerClientThread(PacketSignal signal) {
        Thread thread = this.clientThread;
        return thread != null && signal.producer() == thread;
    }

    public int size() {
        return this.queue.size();
    }

    public long produced() {
        return this.produced.get();
    }

    public long drained() {
        return this.drained.get();
    }

    public long dropped() {
        return this.dropped.get();
    }

    public long offClientThreadDrains() {
        return this.offClientThreadDrains.get();
    }

    public int capacity() {
        return this.capacity;
    }

    public void clear() {
        this.queue.clear();
    }
}
