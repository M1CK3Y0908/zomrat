package dev.m1ckey.zombies.test;

import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.events.Event;
import zomrat.clientother.module.Module;

/**
 * Verifies the Phase 2 subscription lifecycle against the <em>legacy</em> module base class and bus.
 *
 * <p>This is the checkpoint that the 39 existing modules migrate onto immediately: a disabled module
 * must receive no callbacks, and enabling it must install the handlers again. It runs outside
 * Minecraft because only reflection, the bus and the module state machine are exercised - no
 * renderer, world or packet type is touched.</p>
 */
public final class LegacyLifecycleTest {

    private static int passed;
    private static int failed;

    private LegacyLifecycleTest() {
    }

    /** Event type used only by this test. */
    static final class ProbeEvent implements Event {
    }

    /** Minimal legacy module; its handler counts deliveries. */
    static final class ProbeModule extends Module {
        int hits;

        ProbeModule() {
            super("ProbeModule", false);
        }

        @EventTarget
        public void onProbe(ProbeEvent event) {
            this.hits++;
        }
    }

    public static void main(String[] args) {
        ProbeModule module = new ProbeModule();

        // Mirrors Zomrat.init(): only enabled modules subscribe.
        if (module.isEnabled()) {
            EventManager.register(module);
        }
        EventManager.call(new ProbeEvent());
        check("disabled module receives nothing", module.hits == 0);

        module.setEnabled(true);
        EventManager.call(new ProbeEvent());
        check("enabling subscribes the handler", module.hits == 1);

        EventManager.call(new ProbeEvent());
        check("handler keeps receiving while enabled", module.hits == 2);

        module.setEnabled(false);
        EventManager.call(new ProbeEvent());
        check("disabling unsubscribes the handler", module.hits == 2);

        module.setEnabled(true);
        EventManager.call(new ProbeEvent());
        check("re-enabling subscribes again", module.hits == 3);
        module.setEnabled(false);

        // No duplicate registration: enable/disable/enable must leave exactly one subscription.
        module.setEnabled(true);
        module.setEnabled(false);
        module.setEnabled(true);
        int before = module.hits;
        EventManager.call(new ProbeEvent());
        check("no duplicate subscription after toggling", module.hits - before == 1);
        module.setEnabled(false);

        System.out.println();
        System.out.println("legacy lifecycle: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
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
