# Phase 7a (early) — Dead shader stack removed (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What was removed

| File | Why it was dead |
|---|---|
| `RQShader.java` | zero call sites (audit §7.8) |
| `ROQShader.java` | zero call sites; also had a latent "recompile every draw" loop when linking failed |
| `GaussianBlurShader.java` | zero call sites; allocated two display-sized FBOs that were never freed |
| `BloomShader.java` | zero call sites; same FBO pattern |
| `GaussianKernel.java` | only used by the two blur shaders above |
| `ShaderUtil.java` | only used by the four shaders above; it also re-resolved uniform locations on every set |

Three files lost now-unused imports: `GuiEditHUD`, `FlatButton`, `GuiAccountManager`.

**Kept:** `Shader` (base class), `GlowShader` and `OutlineShader` — these are live in the ESP outline path.

## 2. Evidence gathered before deleting

Per the "never delete before tracing usages" rule, every candidate was counted first:

```
RQShader             real usages: 0
ROQShader            real usages: 0
GaussianBlurShader   real usages: 0
BloomShader          real usages: 0
GaussianKernel       4 (all inside the two blur shaders)
ShaderUtil          32 (all inside the four shaders; only 4 files reference it)
```

After deletion:

```
remaining shader classes: GlowShader, OutlineShader, Shader
dangling references to the deleted names: none
compileJava --offline: BUILD SUCCESSFUL
eleven suites: 408 assertions, exit 0
```

## 3. Why this cannot change behaviour

Nothing referenced the deleted types after import cleanup: they were never instantiated, so no shader
program, framebuffer or texture they owned could ever have been created. Their removal also eliminates
two latent hazards the audit flagged (per-draw recompilation attempts on link failure, and unfreed
display-sized framebuffers they would have allocated had anything ever used them).

## 4. Deliberately left behind

- `assets/zomrat/shaders/blur.frag`, `roq.frag`, `rq.frag` are now unused resources. They cost jar
  bytes only and are left for the full Phase 7 cleanup so this commit stays purely about code.
- `GuiAccountManager` still imports other UI helpers; only the shader imports were touched.

## 5. Checkpoint note

This is Phase 7 work executed early because it is **fully verifiable headlessly** and has no behavioural
surface. Phase 7 itself (removing the legacy event bus, `Property`, the old `Module`, the `Zomrat`
statics) still waits until the module/UI migration is complete.
