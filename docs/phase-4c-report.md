# Phase 4c — ESP outline state and framebuffer lifecycle (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What changed in `ESP.java` (outline / mode 3)

| Item | Before | After |
|---|---|---|
| `gameSettings.entityShadows` | saved/restored by hand on the normal path only | `FlagGuard` around the entity pass; restored even on an exception |
| `entity.setInvisible(false)` | saved/restored per entity by hand | `FlagGuard` per entity, exception-safe |
| `outline` / `glow` flags | restored after the draw pass only | restored in a `finally` block |
| `glPushAttrib` / `glPushMatrix` | popped at the end, not on exceptions | popped in the same `finally` |
| Framebuffer clear | **after** drawing (`ESP.java:290` in the old layout) | **before** drawing |
| Framebuffer lifetime | allocated on resize even while disabled, never freed | allocated on demand, **freed in `onDisabled()`** |

The `finally` restores flags and GL stacks in one place, so any exception inside the glow pass can no
longer leave entities visible, shadows globally off, or the modelview stack unbalanced.

## 2. A bug I introduced and fixed in the same round

The first version of the patch moved `framebufferClear()` **after** `bindFramebuffer(false)`. That is
wrong: `Framebuffer.framebufferClear()` binds the target, clears it and then **unbinds to the main
framebuffer** (documented in the audit §7.5), so the subsequent entity pass would have rendered into
the screen instead of the outline target. Fixed by ordering it as:

```java
this.framebuffer.framebufferClear();   // binds itself, clears, unbinds to the main framebuffer
this.framebuffer.bindFramebuffer(false);
```

Caught by re-reading the vanilla `Framebuffer` contract, not by a test — there is no headless test for
GL binding order. Recorded because it is exactly the kind of mistake that only shows up in-game.

## 3. Visual consequence

Clearing before use changes only the **first** frame after creation/resize (from undefined content to
black); from the second frame onward the legacy code had already cleared at the end of the previous
frame, so the visible result is unchanged. This is a correctness fix, not a visual change.

## 4. Evidence

```
compileJava --offline   BUILD SUCCESSFUL
nine suites             372 assertions, exit 0
brace balance           40/40 (structural check after the block rewrite)
```

No new fixture was added: the change is GL/Java-flag plumbing that cannot be exercised headlessly.
The `FlagGuard` mechanism itself already has 11 fixtures (Phase 4a), including the exception path.

## 5. Checkpoint status

| Checkpoint | Status |
|---|---|
| P4-5 state leak (mechanism) | **pass** (FlagGuard fixtures) |
| P4-5 state leak (ESP wiring) | code now uses the guard; **in-game verification pending** |
| P4-6 FBO lifecycle | allocate on demand, clear before use, free on disable — **in-game verification pending** |
| P4-4 screenshot parity | **pending owner run** |

## 6. What remains in Phase 4

- ESP visibility still uses `RenderUtil.isInViewFrustum` (one AABB per test). Switching it to
  `FrustumPlanes` touches the filter that runs before `beginPass`, so it needs a small restructure:
  capture must happen before filtering. Deferred to 4d.
- `RenderUtil.projectToScreen` is now unused; deleted in Phase 7 with the rest of the legacy render
  helpers.

## 7. Next (Phase 4d → then Phase 6 UI work)

1. Restructure the ESP 2D/3D filters so visibility uses `FrustumPlanes` from the captured context
   (capture before filtering), removing the last per-test AABB allocation.
2. Then move to Phase 6: blur quality settings, scissored mask clear, per-frame disk I/O fix (F-14),
   and the `GuiConfig`/`Config` duplication — all measurable without a client.
