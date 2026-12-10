package dev.m1ckey.zombies.core;

/**
 * Single entry point for the new framework.
 *
 * <p>Called once from the legacy startup mixin, immediately after the old client's constructor. It
 * is <b>additive</b>: the legacy client keeps initialising exactly as before, and this bootstrap
 * only brings up the new context. Any failure is contained - a framework problem must never prevent
 * Minecraft from starting (the audit found the legacy bootstrap could crash the game from a static
 * initialiser).</p>
 */
public final class Bootstrap {

    private static volatile boolean installed;

    private Bootstrap() {
    }

    /** Brings the framework up. Idempotent and exception-safe. */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        long start = System.nanoTime();
        try {
            ClientContext context = ClientContext.create();
            // Services must be registered before the context starts.
            context.services().register(new dev.m1ckey.zombies.game.EntityTrackerService(
                    context.eventBus(), context.entityTracker(), context.packetQueue()));
            context.services().register(new dev.m1ckey.zombies.game.zombies.ZombiesStateService(
                    context.eventBus(), context.entityTracker()));
            context.start();
            dev.m1ckey.zombies.core.bridge.LegacyEventPublisher.install(context);
        } catch (Throwable problem) {
            System.err.println("[m1ckey] framework bootstrap failed (client continues): " + problem);
            problem.printStackTrace();
        } finally {
            long elapsedMicros = (System.nanoTime() - start) / 1000L;
            System.out.println("[m1ckey] bootstrap finished in " + elapsedMicros + " us");
        }
    }

    public static boolean isInstalled() {
        return installed;
    }
}
