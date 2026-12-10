"""Phase 6b (part 2): configurable menu blur quality.

The default (HIGH / three pyramid levels) reproduces the pre-existing pass sequence exactly, so the change
cannot alter rendering unless the user stores a lower value in config/Zomrat/nl_hud.txt.
"""
import re
import sys

SETTINGS = r"F:\Projects\zomrat\src\main\java\zomrat\clientvisual\ui\nlmenu\MenuSettings.java"
BLUR = r"F:\Projects\zomrat\src\main\java\zomrat\clientvisual\ui\nlmenu\BackdropBlur.java"
MENU = r"F:\Projects\zomrat\src\main\java\zomrat\clientvisual\ui\nlmenu\NeverloseMenu.java"


def patch(path, pattern, build, label, expect=1):
    with open(path, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, re.S))
    if len(matches) != expect:
        print(f"FAIL {label}: {len(matches)} matches (expected {expect})")
        sys.exit(1)
    match = matches[0]
    text = text[:match.start()] + build(match) + text[match.end():]
    with open(path, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    print(f"ok   {label}")


# 1. settings: field, load, save
patch(SETTINGS, r"boolean blur = true;",
      lambda m: m.group(0) + "\n\n    /** 0 = low, 1 = medium, 2 = high (default; the original behaviour). */\n    int blurQuality = 2;",
      "MenuSettings: blurQuality field")

patch(SETTINGS, r"blur = bool\(properties, \"blur\", blur\);",
      lambda m: m.group(0) + "\n        blurQuality = integer(properties, \"blurQuality\", blurQuality);",
      "MenuSettings: load blurQuality")

patch(SETTINGS, r"properties\.setProperty\(\"blur\", Boolean\.toString\(blur\)\);",
      lambda m: m.group(0) + "\n        properties.setProperty(\"blurQuality\", Integer.toString(blurQuality));",
      "MenuSettings: save blurQuality")

# 2. blur: 5-arg prepare + level-aware loops, keeping the 4-arg entry point
patch(BLUR,
      r"static boolean prepare\(int width, int height, int guiScale, float menuScale\) \{",
      lambda m: ("static boolean prepare(int width, int height, int guiScale, float menuScale) {\n"
                 "        // Backwards-compatible entry point: three levels, exactly the old behaviour.\n"
                 "        return prepare(width, height, guiScale, menuScale, PYRAMID.length);\n"
                 "    }\n\n"
                 "    /**\n"
                 "     * @param requestedLevels pyramid depth, clamped to the number of allocated targets\n"
                 "     *                        (3 = the original pass sequence)\n"
                 "     */\n"
                 "    static boolean prepare(int width, int height, int guiScale, float menuScale,\n"
                 "                           int requestedLevels) {"),
      "BackdropBlur: prepare with levels")

patch(BLUR,
      r"Target input = SCENE;[\s\S]*?GL20\.glUseProgram\(upProgram\);[\s\S]*?\n\s*\}\n",
      lambda m: """Target input = SCENE;
            int levels = Math.max(1, Math.min(PYRAMID.length, requestedLevels));
            GL20.glUseProgram(downProgram);
            for (int level = 0; level < levels; level++) {
                filter(input, PYRAMID[level], downStep, 1.35f * menuScale, guiWidth, guiHeight);
                input = PYRAMID[level];
            }
            GL20.glUseProgram(upProgram);
            for (int level = levels - 2; level >= 0; level--) {
                filter(input, PYRAMID[level], upStep, 2.25f * menuScale, guiWidth, guiHeight);
                input = PYRAMID[level];
            }
""",
      "BackdropBlur: level-aware pyramid")

# 3. menu: pass the configured quality
patch(MENU,
      r"&& BackdropBlur\.prepare\(mc\.displayWidth, mc\.displayHeight, \(int\) guiDisplayScale\(\), pixelScale\);",
      lambda m: ("&& BackdropBlur.prepare(mc.displayWidth, mc.displayHeight, (int) guiDisplayScale(),\n"
                 "                        pixelScale,\n"
                 "                        dev.m1ckey.zombies.render.BlurQuality\n"
                 "                                .fromStored(SETTINGS.blurQuality).pyramidLevels());"),
      "NeverloseMenu: passes the blur quality")
print("done")
