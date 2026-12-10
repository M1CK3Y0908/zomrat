# Phase 6a — Main-menu disk I/O removed (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

Scope note: this is the first Phase 6 item, taken early because it is fully verifiable without a
Minecraft client. Phase 4d (frustum-based ESP filtering) is deferred — it needs a filter/capture
restructure whose correctness can only be confirmed on screen.

## 1. The finding (audit F-14)

`MixinGuiMainMenu.drawScreen` injected at `RETURN` and called `AccountManager.load()` **every frame**.
That method:

1. stat'ed the account directory,
2. listed every `*.arc` file,
3. parsed each one as JSON (`new JsonParser().parse(new BufferedReader(new FileReader(f)))`),
4. rebuilt the whole `accounts` list.

On the main menu this ran continuously, which is exactly the kind of disk I/O that shows up as
stutter — and no amount of in-game optimisation touches it.

## 2. The fix

| Change | Detail |
|---|---|
| `AccountManager.loaded` flag | set when the files have been read at least once |
| `AccountManager.ensureLoaded()` | reads once, then **zero I/O** |
| `AccountManager.invalidate()` | forces the next `ensureLoaded()` to re-read (external edits, explicit refresh) |
| `MixinGuiMainMenu` | calls `ensureLoaded()` instead of `load()` |
| `AccountManager.save()` | calls `ensureLoaded()` first |

`load()` keeps its exact semantics and is still used where it belongs: the account GUI on open
(`GuiAccountManager:139`) and the three auth event handlers in `Events.java`.

### A latent data-loss hazard also closed

`save()` deletes every file in the directory and rewrites the in-memory list. If it were ever called
before a `load()`, the in-memory list would be empty and **all account files would be deleted**. The
old code happened to be safe only because the main menu reloaded every frame. With the per-frame load
gone, `save()` now calls `ensureLoaded()` first, so the hazard is closed rather than merely avoided.

## 3. Behaviour trade-off (stated explicitly)

External edits to `.arc` files no longer appear while the player idles on the main menu; they appear
when the account GUI is opened (which calls `load()`). That is the standard refresh-on-open pattern and
is the intended trade for removing per-frame I/O.

## 4. Verification

```
AccountManager.load( call sites after the change:
  Events.java:95, :175, :225        (auth events — not per frame)
  GuiAccountManager.java:139        (screen open — not per frame)
  MixinGuiMainMenu.java             (none)
```

Plus a new headless suite, `SourceHygieneTest` (9 fixtures), which reads the sources and pins the
invariants so a future edit cannot silently undo them:

| Guard | Prevents |
|---|---|
| main menu: no `AccountManager.load(`, uses `ensureLoaded()` | reintroducing F-14 |
| ESP: exactly 2 `callSetupCameraTransform(`, 0 `projectToScreen(`, 1 `projection.beginPass(` | undoing F-02/F-03 |
| ESP: exactly 1 `isInViewFrustum(` | reintroducing the duplicate test (F-04) |
| ESP: `FlagGuard` present | undoing B-15 |
| DelayManager: `flushRequested` present, single enqueue point | undoing F-18 |

All ten suites: **381 assertions, exit 0**. `compileJava --offline`: BUILD SUCCESSFUL.

No frame-time claim is made: the stutter source is removed by construction (no per-frame file system
calls remain), and the actual main-menu smoothness must be observed in-game (scenario 1/9 of the
benchmark plan).

## 5. Checkpoint status

| Checkpoint | Status |
|---|---|
| P6-A per-frame I/O removed | **pass** (call-site audit + hygiene test) |
| P6-B in-game main-menu smoothness | **pending owner run** |
| P6 blur quality / scissored mask clear | not started |
| Config/GuiConfig duplication | not started (Phase 6 proper) |

## 6. Next

1. **Phase 4d**: capture the pass before filtering, switch ESP visibility to `FrustumPlanes` (removes the
   last per-test AABB allocation), keeping a screenshot gate for the owner.
2. **Phase 6b**: blur quality setting + scissored MASK clear + the `GuiConfig`/`Config` duplication.
