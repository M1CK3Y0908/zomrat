"""Add Profiler.writeCsv(File) so a profiling session produces an artifact at shutdown."""
import sys

PATH = r"F:\Projects\zomrat\src\main\java\dev\m1ckey\zombies\core\profile\Profiler.java"

ANCHOR = "    /** One named measurement ring buffer. */"

BLOCK = '''    /**
     * Writes the CSV report to {@code file}, creating parent directories.
     *
     * <p>Used by the shutdown hook so a profiling session produces an artifact without any in-game
     * command. Never throws: a failure to write must not affect shutdown.</p>
     */
    public static boolean writeCsv(java.io.File file) {
        if (file == null) {
            return false;
        }
        try {
            java.io.File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                System.err.println("[profiler] could not create " + parent);
                return false;
            }
            java.nio.file.Files.write(file.toPath(),
                    csv().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (java.io.IOException | RuntimeException problem) {
            System.err.println("[profiler] could not write " + file + ": " + problem);
            return false;
        }
    }

'''

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

if ANCHOR not in text:
    print("FAIL: anchor not found")
    sys.exit(1)
if "writeCsv" in text:
    print("SKIP: writeCsv already present")
    sys.exit(0)

text = text.replace(ANCHOR, BLOCK + ANCHOR, 1)
with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("ok: Profiler.writeCsv added")
