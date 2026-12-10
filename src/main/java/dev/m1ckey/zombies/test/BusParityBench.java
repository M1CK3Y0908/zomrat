package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.event.Subscribe;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.EventTarget;

/**
 * Checkpoint P2-1: one measurement per JVM so cases cannot pollute each other's JIT profile.
 *
 * <p>Usage: {@code BusParityBench <legacy|new> <listeners> <iterations>}. Run each case in a fresh
 * process; a wrapper script compares the rows. Warm-up is 2,000,000 dispatches, then 5,000,000 are
 * measured; the harness prints ns/dispatch on stdout.</p>
 */
public final class BusParityBench {

    static long sink;

    static final class LegacyEvent implements zomrat.clientmisc.event.events.Event {
    }

    static final class LegacyListener {
        final int id;

        LegacyListener(int id) {
            this.id = id;
        }

        @EventTarget
        public void onEvent(LegacyEvent event) {
            sink += this.id;
        }
    }

    static final class NewEvent implements dev.m1ckey.zombies.event.Event {
    }

    static final class NewListener {
        final int id;

        NewListener(int id) {
            this.id = id;
        }

        @Subscribe
        public void onEvent(NewEvent event) {
            sink += this.id;
        }
    }

    public static void main(String[] args) {
        String impl = args.length > 0 ? args[0] : "new";
        int listeners = args.length > 1 ? Integer.parseInt(args[1]) : 8;
        int iterations = args.length > 2 ? Integer.parseInt(args[2]) : 5_000_000;

        if ("legacy".equals(impl)) {
            runLegacy(listeners, iterations);
        } else {
            runNew(listeners, iterations);
        }
        System.out.println("sink=" + sink);
    }

    private static void runLegacy(int listeners, int iterations) {
        for (int i = 0; i < listeners; i++) {
            EventManager.register(new LegacyListener(i));
        }
        final LegacyEvent event = new LegacyEvent();
        for (int i = 0; i < 2_000_000; i++) {
            EventManager.call(event);
        }
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            EventManager.call(event);
        }
        long elapsed = System.nanoTime() - start;
        System.out.printf("legacy,%d,%.1f%n", listeners, elapsed / (double) iterations);
    }

    private static void runNew(int listeners, int iterations) {
        final EventBus bus = new EventBus();
        for (int i = 0; i < listeners; i++) {
            bus.subscribe(new NewListener(i));
        }
        final NewEvent event = new NewEvent();
        for (int i = 0; i < 2_000_000; i++) {
            bus.post(event);
        }
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            bus.post(event);
        }
        long elapsed = System.nanoTime() - start;
        System.out.printf("new,%d,%.1f%n", listeners, elapsed / (double) iterations);
    }
}
