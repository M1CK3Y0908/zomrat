"""Print a start-up diagnostics block so the in-game checklist needs one glance, not log archaeology."""
import sys

PATH = r"F:\Projects\zomrat\src\main\java\dev\m1ckey\zombies\core\Bootstrap.java"

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

if "printDiagnostics" in text:
    print("SKIP: already wired")
    sys.exit(0)

ANCHOR = "            dev.m1ckey.zombies.core.bridge.LegacyEventPublisher.install(context);"
if ANCHOR not in text:
    print("FAIL: publisher anchor missing")
    sys.exit(1)
text = text.replace(ANCHOR, ANCHOR + "\n            printDiagnostics(context);", 1)

METHOD_ANCHOR = "    /**\n     * Writes the profiler CSV at shutdown when profiling is enabled."
METHOD = '''    /**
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

'''

if METHOD_ANCHOR not in text:
    print("FAIL: method anchor missing")
    sys.exit(1)
text = text.replace(METHOD_ANCHOR, METHOD + METHOD_ANCHOR, 1)

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("ok: Bootstrap prints the diagnostics block")
