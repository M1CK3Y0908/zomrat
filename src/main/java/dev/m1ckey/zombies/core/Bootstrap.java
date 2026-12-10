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
            installProfilerDump();
            dev.m1ckey.zombies.core.bridge.LegacyEventPublisher.install(context);
            printDiagnostics(context);
        } catch (Throwable problem) {
            System.err.println("[m1ckey] framework bootstrap failed (client continues): " + problem);
            problem.printStackTrace();
        } finally {
            long elapsedMicros = (System.nanoTime() - start) / 1000L;
            System.out.println("[m1ckey] bootstrap finished in " + elapsedMicros + " us");
        }
    }

    /**
     * Prints the one-block start-up report described in {@code docs/HANDOVER.md}.
     *
     * <p>Every fact is read here, at the composition root, and handed to the pure formatter. The legacy
     * registry may not exist yet depending on start-up order, in which case its count is reported as
     * "unknown" rather than guessed. The report must never be able to break start-up.</p>
     */
    private static void printDiagnostics(ClientContext context) {
        try {
            int legacyModules = -1;
            try {
                legacyModules = zomrat.Zomrat.moduleManager.modules.size();
            } catch (Throwable notReady) {
                // Documented as "unknown" below.
            }
            String report = dev.m1ckey.zombies.core.diagnostics.Diagnostics
                    .collect(ClientInfo.NAME, ClientInfo.VERSION,
                            context.services().services().size(), 0, legacyModules,
                            new java.io.File("config/zomrat/default.json"))
                    .render();
            System.out.println(report);
        } catch (Throwable problem) {
            System.err.println("[m1ckey] diagnostics unavailable: " + problem);
        }
    }

    /**
     * Writes the profiler CSV at shutdown when profiling is enabled.
     *
     * <p>Phase 8 needs artifacts, not console noise: a session started with
     * {@code -Dm1ckey.profile=true} leaves {@code logs/m1ckey-profile-<timestamp>.csv}. When profiling is
     * off this method does nothing at all.</p>
     */
    private static void installProfilerDump() {
        if (!dev.m1ckey.zombies.core.profile.Profiler.ENABLED) {
            return;
        }
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        java.io.File file = new java.io.File("logs",
                                "m1ckey-profile-" + System.currentTimeMillis() + ".csv");
                        if (dev.m1ckey.zombies.core.profile.Profiler.writeCsv(file)) {
                            System.out.println("[m1ckey] profile written to " + file.getPath());
                        }
                    } catch (Throwable ignored) {
                        // A diagnostics hook must never affect shutdown.
                    }
                }
            }, "m1ckey-profile-dump"));
        } catch (Throwable ignored) {
            // Security manager or a late shutdown: profiling output is optional.
        }
    }

    public static boolean isInstalled() {
        return installed;
    }
}
