"""Delete the now-unused RenderUtil.projectToScreen (dead after the Phase 4d ESP migration).

ESP was the only caller; the new path projects through ProjectionManager. Removing it deletes the
24-glGet-per-entity code path entirely instead of leaving it around as a trap.
"""
import re
import sys

PATH = r"F:\Projects\zomrat\src\main\java\zomrat\clientvisual\render\RenderUtil.java"

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

pattern = (r"public static Vector4d projectToScreen\(Entity entity, double screenScale\) \{"
           r"[\s\S]*?return vector4d;\s*\n\s*\}\n")
matches = list(re.finditer(pattern, text))
if len(matches) != 1:
    print(f"FAIL: {len(matches)} matches for projectToScreen")
    sys.exit(1)

before = text.count("projectToScreen")
text = text[:matches[0].start()] + text[matches[0].end():]
after = text.count("projectToScreen")
if after != before - 1:
    print("FAIL: unexpected occurrence count after removal")
    sys.exit(1)

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print(f"ok: projectToScreen removed ({before} -> {after} occurrences)")
