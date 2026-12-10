package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.net.ClientThreadPacketQueue;
import dev.m1ckey.zombies.net.PacketDirection;
import dev.m1ckey.zombies.net.PacketSignal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Verifies the network-thread -> client-thread boundary contract (spec §05).
 *
 * <p>These are the properties the packet path must keep once Phase 3 starts applying packet-derived
 * state on the client thread: FIFO ordering, bounded growth, immutability of the signal, and a hard
 * refusal to apply state from a non-client thread.</p>
 */
public final class PacketQueueTest {

    private static int passed;
    private static int failed;

    private PacketQueueTest() {
    }

    public static void main(String[] args) throws Exception {
        fifoAndIdentity();
        bounded();
        offThreadDrainRejected();
        consumerFailureIsolation();
        producerThreadRecorded();

        System.out.println();
        System.out.println("packet queue: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void fifoAndIdentity() {
        ClientThreadPacketQueue queue = new ClientThreadPacketQueue();
        queue.markClientThreadIfNeeded();

        Object first = new Object();
        Object second = new Object();
        Object third = new Object();
        queue.publish(PacketDirection.RECEIVE, first);
        queue.publish(PacketDirection.RECEIVE, second);
        queue.publish(PacketDirection.SEND, third);

        List<PacketSignal> seen = new ArrayList<PacketSignal>();
        int delivered = queue.drain(seen::add);

        check("queue: drain delivers all", delivered == 3);
        check("queue: FIFO order preserved", seen.get(0).packet() == first
                && seen.get(1).packet() == second
                && seen.get(2).packet() == third);
        check("queue: direction preserved", seen.get(0).direction() == PacketDirection.RECEIVE
                && seen.get(2).direction() == PacketDirection.SEND);
        check("queue: empty after drain", queue.size() == 0);
        check("queue: drained counter", queue.drained() == 3L);
    }

    private static void bounded() {
        ClientThreadPacketQueue queue = new ClientThreadPacketQueue(2);
        queue.markClientThreadIfNeeded();
        check("queue: first offer accepted", queue.publish(PacketDirection.RECEIVE, new Object()));
        check("queue: second offer accepted", queue.publish(PacketDirection.RECEIVE, new Object()));
        check("queue: overflow rejected", !queue.publish(PacketDirection.RECEIVE, new Object()));
        check("queue: overflow counted", queue.dropped() == 1L);
        check("queue: capacity respected", queue.size() == 2);

        int drained = queue.drain(signal -> { });
        check("queue: drains retained signals", drained == 2);
    }

    private static void offThreadDrainRejected() throws Exception {
        ClientThreadPacketQueue queue = new ClientThreadPacketQueue();
        queue.markClientThreadIfNeeded();
        queue.publish(PacketDirection.RECEIVE, new Object());

        final int[] delivered = new int[1];
        Thread worker = new Thread(() -> delivered[0] = queue.drain(signal -> { }), "queue-test-worker");
        worker.start();
        worker.join();

        check("queue: drain from a worker thread applies nothing", delivered[0] == 0);
        check("queue: refusal counted", queue.offClientThreadDrains() == 1L);
        check("queue: signal still queued", queue.size() == 1);

        int onClient = queue.drain(signal -> { });
        check("queue: client thread can still drain", onClient == 1);
    }

    private static void consumerFailureIsolation() {
        ClientThreadPacketQueue queue = new ClientThreadPacketQueue();
        queue.markClientThreadIfNeeded();
        queue.publish(PacketDirection.RECEIVE, new Object());
        queue.publish(PacketDirection.RECEIVE, new Object());

        final int[] calls = new int[1];
        int delivered = queue.drain(signal -> {
            calls[0]++;
            throw new IllegalStateException("intentional consumer failure");
        });

        check("queue: failing consumer does not abort the drain", delivered == 2 && calls[0] == 2);
        check("queue: queue emptied despite failures", queue.size() == 0);
    }

    private static void producerThreadRecorded() throws Exception {
        final ClientThreadPacketQueue queue = new ClientThreadPacketQueue();
        queue.markClientThreadIfNeeded();
        final PacketSignal[] captured = new PacketSignal[1];
        Thread netty = new Thread(() -> {
            queue.publish(PacketDirection.RECEIVE, new Object());
            queue.drain(signal -> captured[0] = signal);
        }, "netty-sim");
        netty.start();
        netty.join();

        // The drain above happened off-thread, so capture the signal on the client thread instead.
        final PacketSignal[] clientObserved = new PacketSignal[1];
        queue.drain(signal -> clientObserved[0] = signal);
        PacketSignal signal = clientObserved[0];
        check("queue: signal produced off the client thread is delivered on it",
                signal != null && captured[0] == null);
        if (signal != null) {
            check("queue: producer thread recorded as the network thread",
                    "netty-sim".equals(signal.producer().getName()));
        } else {
            check("queue: producer thread recorded as the network thread", false);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }
}
