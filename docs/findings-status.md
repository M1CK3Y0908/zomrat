# Findings status

Date: 2026-12-11 · Source register: [`audit/13-findings.csv`](audit/13-findings.csv) (56 findings)

Every finding in the audit register appears exactly once. **`fixed` rows carry a machine-checked
marker** - a file that must contain (or must not contain) a string - so this table cannot claim a fix
that is not in the tree; regenerate it with `docs/tools/findings_matrix.py`.

| Status | Count |
|---|---|
| fixed | 12 |
| partial | 14 |
| preserved (by decision) | 5 |
| not started (deferred) | 19 |
| informational | 6 |
| **total** | **56** |

## What the numbers mean

- **fixed** - the problem is gone from the code that runs, and the marker proves it.
- **partial** - the replacement is done where the new pipeline runs, but the legacy path is still live
  (the migration is incremental by design: both paths exist until the switchover gate passes).
- **preserved** - deliberately unchanged, because the audit contract freezes that behaviour or because
  it is an owner decision (auth, rule tables, legacy quirks).
- **not started (deferred)** - untouched, with the phase that owns it named in the note.
- **informational** - a correction to the brief, not a defect.

## Every finding

| id | sev | status | note | subsystem |
|---|---|---|---|---|
| F-01 | S2 | partial | the duplicate frustum test is gone (4d); merging the 2D/3D scan needs the EntityTracker switchover | zombies/render |
| F-02 | S2 | fixed | capture hoisted to one entry point per pass (4b/4d) | render |
| F-03 | S2 | fixed | ProjectionManager replaced the 24-glGet path (4b) and the dead method was deleted (8a) | render |
| F-04 | S2 | fixed | one primitive-bounds visibility test from the captured frustum (4d) | render |
| F-05 | S2 | not started (deferred) | the analysis still runs in Render3D; the new pipeline is observation-only until the P3 switchover gate passes | zombies |
| F-06 | S2 | partial | the new ScoreboardCache deduplicates polls/parses; the HUD still calls parse 3x until switchover | zombies/HUD |
| F-07 | S2 | not started (deferred) | per-frame rebuild still in the legacy engine; owned by the P3 switchover | zombies |
| F-08 | S2 | not started (deferred) | room matching exists in MapRules for the new pipeline; the legacy path is unchanged | zombies |
| F-09 | S2 | not started (deferred) | ArmorStand scan unchanged; owned by the P3 switchover | zombies |
| F-10 | S1 | not started (deferred) | LastMobCache is correct in the new pipeline; the legacy rescan remains until switchover | zombies |
| F-11 | S2 | not started (deferred) | sort/UUID work untouched; owned by Phase 5/8 | util |
| F-12 | S2 | not started (deferred) | stripName regex compilation untouched; owned by Phase 8 | util |
| F-13 | S2 | partial | blur quality knob shipped (6b); the scissored MASK clear and per-surface attrib push remain | ui |
| F-14 | S2 | fixed | lazy account load; the main menu no longer touches the disk per frame (6a) | ui/accounts |
| F-15 | S3 | partial | the new EventBus replaces reflective dispatch; the legacy bus still dispatches until Phase 7 | event |
| F-16 | S3 | fixed | setEnabled now manages subscriptions in both frameworks | modules |
| F-17 | S2 | not started (deferred) | empty-handler local capture is a mixin-repair item (Phase 6) | mixin |
| F-18 | S1 | fixed | client-thread hand-off: queue + deferred flush | network |
| F-19 | S2 | not started (deferred) | getFont allocation untouched; Phase 6 UI work | font |
| B-01 | S1 | partial | the new tracker handles an empty hostile list (fixtures); the legacy engine can still throw until switchover | zombies |
| B-02 | S1 | partial | activeTicks/kill window are correct in the new tracker (fixtures); the legacy display is unchanged until switchover | zombies |
| B-03 | S1 | not started (deferred) | injector parameter repair is a mixin task (Phase 6) | mixin |
| B-04 | S1 | not started (deferred) | setReturnValue/cancel repair is a mixin task (Phase 6) | mixin |
| B-05 | S2 | not started (deferred) | SEND-event coverage belongs with the Phase 7 event unification | network |
| B-06 | S2 | partial | the new TickEvent carries PRE/POST so subscribers can filter; the legacy engine still runs twice | zombies |
| B-07 | S3 | partial | the new ThreatInstance fills health/kill-window fields (fixtures); legacy fields untouched | zombies |
| B-08 | S3 | preserved (by decision) | unreachable weights kept: the rule table is frozen by the migration contract | zombies |
| B-09 | S3 | preserved (by decision) | legacy findNearestRoom behaviour kept; MapRules is a separate implementation | zombies |
| B-10 | S3 | preserved (by decision) | the dead 25-language list is data; deleting it is a product decision | zombies |
| B-11 | undetermined | not started (deferred) | mixin inheritance dispatch needs runtime evidence; not judged safe to change blindly | mixin |
| B-12 | S3 | not started (deferred) | pass-through redirects are a mixin-repair item (Phase 6) | mixin |
| B-13 | S3 | fixed | the foreign NativeGuard binary was not copied; the Java facade and the auth flow are unchanged | backend |
| B-14 | S1 | preserved (by decision) | the validation gate stays exactly as it was: auth is an owner decision | module |
| B-15 | S1 | fixed | FlagGuard + finally restore outline/glow/shadows/visibility (4c) | render |
| B-16 | S2 | not started (deferred) | @Overwrite review belongs with the mixin repair pass (Phase 6) | mixin |
| B-17 | S3 | not started (deferred) | duplicate of F-17; same mixin-repair item | mixin |
| B-18 | S1 | not started (deferred) | null-guard repair is a mixin task (Phase 6) | mixin |
| B-19 | S3 | fixed | line endings normalised to LF with a .gitattributes rule | source tree |
| T-01 | S1 | partial | the new pipeline receives signals on the client thread (fixtures); legacy handlers are unchanged | zombies/network |
| T-02 | S1 | partial | new snapshot/cache types are immutable; legacy shared lists remain until Phase 7 | zombies |
| T-03 | S1 | fixed | packets for join/respawn are queued and flushed on the client thread | network |
| T-04 | S3 | not started (deferred) | chunk-worker flag reads are legacy code; Phase 7 | mixin |
| T-05 | S3 | partial | the new bus publishes immutable snapshots; the legacy HashMap remains | event |
| E-1 | S3 | fixed | subscription lifecycle exists and is used by setEnabled | event |
| E-2 | S1 | preserved (by decision) | the auth gate stays in the toggle path; no bypass was added | event |
| E-4 | S3 | partial | the new bus detects duplicates; the legacy map still has none | event |
| E-6 | S3 | partial | the new bus logs, counts and continues; the legacy bus still prints per failure | event |
| M-1 | S1 | fixed | setEnabled manages subscriptions (M-1 = F-16) | module |
| M-3 | S3 | not started (deferred) | the legacy Config still reaches into HUD; owned by the config-source migration | config |
| M-7 | S2 | partial | Category exists and all 39 modules are mapped; the UI still uses hardcoded lists | ui |
| C-01 | info | informational | build-tool correction recorded in the audit | build |
| C-02 | info | informational | mixin discovery correction recorded in the audit | mixin |
| C-03 | info | informational | no Category in the original source; the new framework adds one | ui |
| C-04 | info | informational | auth is already an offline facade; unchanged | auth |
| C-05 | info | informational | frustum API correction recorded in the audit | render |
| C-06 | info | informational | config identity contract recorded and pinned by ConfigStoreTest | module |

## Files this matrix touches

| Phase | Reports |
|---|---|
| 1-2 | `phase-1-report.md`, `phase-2-report.md` |
| 3 | `phase-3a/b/c-report.md` |
| 4 | `phase-4a` ... `phase-4d-report.md` |
| 5 | `phase-5a-report.md`, `phase-5b-report.md` |
| 6 | `phase-6a-report.md`, `phase-6b-report.md` |
| 7-8 | `phase-7a-report.md`, `phase-8a-report.md`, `phase-8b-report.md`, `HANDOVER.md` |
