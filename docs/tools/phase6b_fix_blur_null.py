"""Make BlurQuality.displayName null-safe (the fixtures call it with null)."""
import sys

PATH = r"F:\Projects\zomrat\src\main\java\dev\m1ckey\zombies\render\BlurQuality.java"

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

OLD = """    public static String displayName(BlurQuality quality) {
        switch (quality) {"""

NEW = """    public static String displayName(BlurQuality quality) {
        if (quality == null) {
            return "High";
        }
        switch (quality) {"""

if OLD not in text:
    print("FAIL: displayName body not found")
    sys.exit(1)
text = text.replace(OLD, NEW, 1)

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("ok: displayName is null-safe")
