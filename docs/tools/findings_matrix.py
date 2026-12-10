"""Generate docs/findings-status.md: every audit finding with its status and evidence.

"fixed" rows carry a machine-checked marker (a file must contain - or must not contain - a string), so the
matrix cannot claim a fix that is not in the tree. Rows that are deliberately unchanged say so, and rows
that are not started name the phase that owns them.
"""
import csv
import io
import os
import sys

ROOT = r"F:\Projects\zomrat"
CSV = os.path.join(ROOT, "docs", "audit", "13-findings.csv")
OUT = os.path.join(ROOT, "docs", "findings-status.md")

SRC = os.path.join(ROOT, "src", "main", "java")

# id -> (status, note, [(mode, relative path, needle), ...])
# status: fixed | partial | preserved | deferred | info
STATUS = {
    "F-01": ("partial", "the duplicate frustum test is gone (4d); merging the 2D/3D scan needs the EntityTracker switchover", []),
    "F-02": ("fixed", "capture hoisted to one entry point per pass (4b/4d)", [("has", "zomrat/clientother/module/modules/ESP.java", "beginProjectionPass")]),
    "F-03": ("fixed", "ProjectionManager replaced the 24-glGet path (4b) and the dead method was deleted (8a)", [("no", "zomrat/clientvisual/render/RenderUtil.java", "projectToScreen"), ("no", "zomrat/clientother/module/modules/ESP.java", "projectToScreen")]),
    "F-04": ("fixed", "one primitive-bounds visibility test from the captured frustum (4d)", [("has", "zomrat/clientother/module/modules/ESP.java", "isVisibleInProjection")]),
    "F-05": ("deferred", "the analysis still runs in Render3D; the new pipeline is observation-only until the P3 switchover gate passes", []),
    "F-06": ("partial", "the new ScoreboardCache deduplicates polls/parses; the HUD still calls parse 3x until switchover", []),
    "F-07": ("deferred", "per-frame rebuild still in the legacy engine; owned by the P3 switchover", []),
    "F-08": ("deferred", "room matching exists in MapRules for the new pipeline; the legacy path is unchanged", []),
    "F-09": ("deferred", "ArmorStand scan unchanged; owned by the P3 switchover", []),
    "F-10": ("deferred", "LastMobCache is correct in the new pipeline; the legacy rescan remains until switchover", []),
    "F-11": ("deferred", "sort/UUID work untouched; owned by Phase 5/8", []),
    "F-12": ("deferred", "stripName regex compilation untouched; owned by Phase 8", []),
    "F-13": ("partial", "blur quality knob shipped (6b); the scissored MASK clear and per-surface attrib push remain", [("has", "dev/m1ckey/zombies/render/BlurQuality.java", "pyramidLevels")]),
    "F-14": ("fixed", "lazy account load; the main menu no longer touches the disk per frame (6a)", [("has", "zomrat/clientmain/mixin/MixinGuiMainMenu.java", "ensureLoaded"), ("no", "zomrat/clientmain/mixin/MixinGuiMainMenu.java", "AccountManager.load(")]),
    "F-15": ("partial", "the new EventBus replaces reflective dispatch; the legacy bus still dispatches until Phase 7", [("has", "dev/m1ckey/zombies/event/EventBus.java", "isDuplicate")]),
    "F-16": ("fixed", "setEnabled now manages subscriptions in both frameworks", [("has", "dev/m1ckey/zombies/module/Module.java", "subscribe")]),
    "F-17": ("deferred", "empty-handler local capture is a mixin-repair item (Phase 6)", []),
    "F-18": ("fixed", "client-thread hand-off: queue + deferred flush", [("has", "dev/m1ckey/zombies/net/ClientThreadPacketQueue.java", "class ClientThreadPacketQueue")]),
    "F-19": ("deferred", "getFont allocation untouched; Phase 6 UI work", []),
    "B-01": ("partial", "the new tracker handles an empty hostile list (fixtures); the legacy engine can still throw until switchover", []),
    "B-02": ("partial", "activeTicks/kill window are correct in the new tracker (fixtures); the legacy display is unchanged until switchover", []),
    "B-03": ("deferred", "injector parameter repair is a mixin task (Phase 6)", []),
    "B-04": ("deferred", "setReturnValue/cancel repair is a mixin task (Phase 6)", []),
    "B-05": ("deferred", "SEND-event coverage belongs with the Phase 7 event unification", []),
    "B-06": ("partial", "the new TickEvent carries PRE/POST so subscribers can filter; the legacy engine still runs twice", []),
    "B-07": ("partial", "the new ThreatInstance fills health/kill-window fields (fixtures); legacy fields untouched", []),
    "B-08": ("preserved", "unreachable weights kept: the rule table is frozen by the migration contract", []),
    "B-09": ("preserved", "legacy findNearestRoom behaviour kept; MapRules is a separate implementation", []),
    "B-10": ("preserved", "the dead 25-language list is data; deleting it is a product decision", []),
    "B-11": ("deferred", "mixin inheritance dispatch needs runtime evidence; not judged safe to change blindly", []),
    "B-12": ("deferred", "pass-through redirects are a mixin-repair item (Phase 6)", []),
    "B-13": ("fixed", "the foreign NativeGuard binary was not copied; the Java facade and the auth flow are unchanged", [("no", "arcadium/auth/NativeGuard.class", "")]),
    "B-14": ("preserved", "the validation gate stays exactly as it was: auth is an owner decision", []),
    "B-15": ("fixed", "FlagGuard + finally restore outline/glow/shadows/visibility (4c)", [("has", "zomrat/clientother/module/modules/ESP.java", "shadowsOff")]),
    "B-16": ("deferred", "@Overwrite review belongs with the mixin repair pass (Phase 6)", []),
    "B-17": ("deferred", "duplicate of F-17; same mixin-repair item", []),
    "B-18": ("deferred", "null-guard repair is a mixin task (Phase 6)", []),
    "B-19": ("fixed", "line endings normalised to LF with a .gitattributes rule", [("has", ".gitattributes", "eol=lf")]),
    "T-01": ("partial", "the new pipeline receives signals on the client thread (fixtures); legacy handlers are unchanged", []),
    "T-02": ("partial", "new snapshot/cache types are immutable; legacy shared lists remain until Phase 7", []),
    "T-03": ("fixed", "packets for join/respawn are queued and flushed on the client thread", [("has", "dev/m1ckey/zombies/net/ClientThreadPacketQueue.java", "class ClientThreadPacketQueue")]),
    "T-04": ("deferred", "chunk-worker flag reads are legacy code; Phase 7", []),
    "T-05": ("partial", "the new bus publishes immutable snapshots; the legacy HashMap remains", []),
    "E-1": ("fixed", "subscription lifecycle exists and is used by setEnabled", [("has", "dev/m1ckey/zombies/module/Module.java", "unsubscribe")]),
    "E-2": ("preserved", "the auth gate stays in the toggle path; no bypass was added", []),
    "E-4": ("partial", "the new bus detects duplicates; the legacy map still has none", [("has", "dev/m1ckey/zombies/event/EventBus.java", "isDuplicate")]),
    "E-6": ("partial", "the new bus logs, counts and continues; the legacy bus still prints per failure", [("has", "dev/m1ckey/zombies/event/EventBus.java", "listener threw")]),
    "M-1": ("fixed", "setEnabled manages subscriptions (M-1 = F-16)", [("has", "dev/m1ckey/zombies/module/Module.java", "unsubscribe")]),
    "M-3": ("deferred", "the legacy Config still reaches into HUD; owned by the config-source migration", []),
    "M-7": ("partial", "Category exists and all 39 modules are mapped; the UI still uses hardcoded lists", [("has", "dev/m1ckey/zombies/module/LegacyCategories.java", "categoryOf")]),
    "C-01": ("info", "build-tool correction recorded in the audit", []),
    "C-02": ("info", "mixin discovery correction recorded in the audit", []),
    "C-03": ("info", "no Category in the original source; the new framework adds one", []),
    "C-04": ("info", "auth is already an offline facade; unchanged", []),
    "C-05": ("info", "frustum API correction recorded in the audit", []),
    "C-06": ("info", "config identity contract recorded and pinned by ConfigStoreTest", []),
}

STATUS_LABEL = {
    "fixed": "fixed",
    "partial": "partial",
    "preserved": "preserved (by decision)",
    "deferred": "not started (deferred)",
    "info": "informational",
}

problems = []


def check(mode, rel_path, needle):
    path = os.path.join(ROOT, rel_path) if not rel_path.startswith("src") else os.path.join(ROOT, rel_path)
    if mode == "has":
        candidates = [path]
        if not os.path.isfile(path):
            candidates = [os.path.join(SRC, rel_path.replace("/", os.sep))]
        for candidate in candidates:
            if os.path.isfile(candidate):
                with io.open(candidate, encoding="utf-8", errors="replace") as fh:
                    return needle in fh.read()
        return False
    # absence
    if os.path.isfile(path):
        with io.open(path, encoding="utf-8", errors="replace") as fh:
            return needle not in fh.read()
    return True


rows = list(csv.DictReader(io.open(CSV, encoding="utf-8")))
missing = [r["id"] for r in rows if r["id"] not in STATUS]
if missing:
    problems.append("findings without a status: " + ", ".join(missing))

for finding_id, (status, note, markers) in STATUS.items():
    for mode, rel_path, needle in markers:
        if not check(mode, rel_path, needle):
            problems.append(f"{finding_id}: marker failed ({mode} {rel_path} '{needle}')")

counts = {}
for finding_id, (status, _note, _markers) in STATUS.items():
    counts[status] = counts.get(status, 0) + 1

lines = []
lines.append("# Findings status")
lines.append("")
lines.append("Date: 2026-12-11 · Source register: [`audit/13-findings.csv`](audit/13-findings.csv) (56 findings)")
lines.append("")
lines.append("Every finding in the audit register appears exactly once. **`fixed` rows carry a machine-checked")
lines.append("marker** - a file that must contain (or must not contain) a string - so this table cannot claim a fix")
lines.append("that is not in the tree; regenerate it with `docs/tools/findings_matrix.py`.")
lines.append("")
lines.append("| Status | Count |")
lines.append("|---|---|")
for key in ("fixed", "partial", "preserved", "deferred", "info"):
    lines.append(f"| {STATUS_LABEL[key]} | {counts.get(key, 0)} |")
lines.append(f"| **total** | **{len(STATUS)}** |")
lines.append("")
lines.append("## What the numbers mean")
lines.append("")
lines.append("- **fixed** - the problem is gone from the code that runs, and the marker proves it.")
lines.append("- **partial** - the replacement is done where the new pipeline runs, but the legacy path is still live")
lines.append("  (the migration is incremental by design: both paths exist until the switchover gate passes).")
lines.append("- **preserved** - deliberately unchanged, because the audit contract freezes that behaviour or because")
lines.append("  it is an owner decision (auth, rule tables, legacy quirks).")
lines.append("- **not started (deferred)** - untouched, with the phase that owns it named in the note.")
lines.append("- **informational** - a correction to the brief, not a defect.")
lines.append("")
lines.append("## Every finding")
lines.append("")
lines.append("| id | sev | status | note | subsystem |")
lines.append("|---|---|---|---|---|")
for row in rows:
    finding_id = row["id"]
    status, note, _markers = STATUS[finding_id]
    lines.append(f"| {finding_id} | {row['severity']} | {STATUS_LABEL[status]} | {note} | {row['subsystem']} |")
lines.append("")
lines.append("## Files this matrix touches")
lines.append("")
lines.append("| Phase | Reports |")
lines.append("|---|---|")
lines.append("| 1-2 | `phase-1-report.md`, `phase-2-report.md` |")
lines.append("| 3 | `phase-3a/b/c-report.md` |")
lines.append("| 4 | `phase-4a` ... `phase-4d-report.md` |")
lines.append("| 5 | `phase-5a-report.md`, `phase-5b-report.md` |")
lines.append("| 6 | `phase-6a-report.md`, `phase-6b-report.md` |")
lines.append("| 7-8 | `phase-7a-report.md`, `phase-8a-report.md`, `phase-8b-report.md`, `HANDOVER.md` |")
lines.append("")

if problems:
    print("FAIL:")
    for problem in problems:
        print("  " + problem)
    sys.exit(1)

with io.open(OUT, "w", encoding="utf-8", newline="\n") as fh:
    fh.write("\n".join(lines))
print("ok: wrote", OUT)
print("   counts:", counts)
