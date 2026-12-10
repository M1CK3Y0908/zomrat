"""Write a profiler CSV at shutdown when profiling is enabled (-Dm1ckey.profile=true)."""
import sys

PATH = r"F:\Projects\zomrat\src\main\java\dev\m1ckey\zombies\core\Bootstrap.java"

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

if "installProfilerDump" in text:
    print("SKIP: already installed")
    sys.exit(0)

ANCHOR = "            context.start();"
if ANCHOR not in text:
    print("FAIL: context.start() anchor missing")
    sys.exit(1)
text = text.replace(ANCHOR, ANCHOR + "\n            installProfilerDump();", 1)

METHOD_ANCHOR = "    public static boolean isInstalled() {"
METHOD = '''    /**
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

'''

if METHOD_ANCHOR not in text:
    print("FAIL: isInstalled anchor missing")
    sys.exit(1)
text = text.replace(METHOD_ANCHOR, METHOD + METHOD_ANCHOR, 1)

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("ok: Bootstrap installs the profiler dump hook")
