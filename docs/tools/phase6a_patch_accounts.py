"""Phase 6a: remove the per-frame account disk I/O (audit F-14).

AccountManager.load() was called from MixinGuiMainMenu.drawScreen every frame: it stat'ed the
directory, listed it and parsed every .arc file. The manager now loads lazily once and exposes
ensureLoaded() (cheap, no I/O after the first call), while load() stays the explicit refresh used by
the account GUI and the auth event handlers. save() ensures a load first so an unread list can never
wipe accounts that are on disk.
"""
import re
import sys

ACCOUNT = r"F:\Projects\zomrat\src\main\java\zomrat\clientvisual\ui\accountmanager\AccountManager.java"
MIXIN = r"F:\Projects\zomrat\src\main\java\zomrat\clientmain\mixin\MixinGuiMainMenu.java"


def patch(path, pattern, replacement, label, flags=re.S):
    with open(path, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, flags))
    if len(matches) != 1:
        print(f"FAIL {label}: {len(matches)} matches")
        sys.exit(1)
    text = text[:matches[0].start()] + replacement + text[matches[0].end():]
    with open(path, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    print(f"ok   {label}")


# 1. cached flag next to the account list
patch(
    ACCOUNT,
    r"public static final ArrayList<Account> accounts = new ArrayList<>\(\);",
    """public static final ArrayList<Account> accounts = new ArrayList<>();

    /** Phase 6a (F-14): true once the account files have been read at least once. */
    private static boolean loaded;""",
    "loaded flag",
)

# 2. load() marks the cache primed (all early returns included)
patch(
    ACCOUNT,
    r"public static void load\(\) \{\s*accounts\.clear\(\);",
    """public static void load() {

        // Phase 6a (F-14): explicit refresh; the flag makes ensureLoaded() I/O free afterwards.
        loaded = true;

        accounts.clear();""",
    "load() marks the cache primed",
)

# 3. ensureLoaded() + invalidate(), inserted before save()
patch(
    ACCOUNT,
    r"public static void save\(\) \{",
    """/**
     * Phase 6a (F-14): loads the accounts only if they were never read.
     *
     * <p>The main menu used to call {@link #load()} from its draw loop, which listed and parsed every
     * account file on every frame. Callers that render may use this instead; callers that mutate or
     * refresh (the account GUI, auth events) keep calling {@link #load()}.</p>
     */
    public static void ensureLoaded() {

        if (!loaded) {

            load();

        }

    }

    /** Forces the next {@link #ensureLoaded()} to re-read the files (e.g. after an external edit). */
    public static void invalidate() {

        loaded = false;

    }

    public static void save() {

        // Never write (and therefore never delete) from a list that was not read yet.
        ensureLoaded();
""",
    "ensureLoaded/invalidate + save() guard",
)

# 4. the main menu no longer reads the disk per frame
patch(
    MIXIN,
    r"zomrat\.clientvisual\.ui\.accountmanager\.AccountManager\.load\(\);",
    """// Phase 6a (F-14): was AccountManager.load() - per-frame directory listing and JSON parsing.
        zomrat.clientvisual.ui.accountmanager.AccountManager.ensureLoaded();""",
    "main menu uses ensureLoaded()",
)
print("done")
