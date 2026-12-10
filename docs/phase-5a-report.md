# Phase 5a — Configuration persistence layer (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Why this exists

The new framework had `setting/` (typed settings with frozen names) and `module/` (registry, lifecycle),
but **no persistence**: `Module.writeConfig`/`readConfig` operated on a `JsonObject` that nothing ever
loaded or saved. Phase 5 (porting the 39 modules) needs that layer, and the audit's compatibility
contract (C-06) lives exactly there.

## 2. Delivered

| File | Responsibility |
|---|---|
| `config/ConfigDocument` | in-memory document keyed by module display name; parse/serialise; block lookup/creation |
| `config/ConfigStore` | bridges the document to `ModuleManager` and to a file; safe load (never throws), save with parent creation, `lastError()` |
| `test/ConfigStoreTest` | 33 fixtures |

## 3. Contract pinned by the tests

| Property | Fixture |
|---|---|
| Outer key is the **module display name** (not the class) | `config: module block keyed by display name` |
| Inner keys are the **setting names** | `config: setting keyed by setting name` |
| Legacy keys `toggled/key/hidden/hold` are read and written | `config: toggled applied`, `config: key applied`, `config: hidden applied` |
| A partial file **never resets** values it omits | `config: missing setting keeps the default` |
| Enabling from a file goes through the lifecycle (so subscriptions follow) | `config: enabled from file` → `isEnabled()` true |
| Mode settings round-trip as their **string** | `config: mode read by name` |
| Corrupt or missing files never throw | `config: corrupt file reports an error`, `config: missing file …` |

### One deliberate improvement over the legacy writer

The legacy `Config.save()` rebuilt the file from scratch, so any key it did not know about was silently
deleted. `ConfigStore.writeFrom` updates only the blocks of registered modules and leaves everything else
alone:

```
config: unknown module preserved
config: unknown value intact
config: unknown key inside a known block preserved
```

This matters for users who hand-edit configs, and for rolling back to a build with extra modules.

## 4. A real portability constraint found by the compiler

Minecraft 1.8.9 ships **Gson 2.2.4**, whose `JsonObject` does not extend `Map`: `keySet()` and `size()`
do not exist. The first version of `ConfigDocument` used them and failed to compile against the actual
game classpath (it would have compiled against a modern Gson on a test classpath — a classic trap). Fixed
by using `entrySet()`, which exists in both, and documented in the class.

## 5. Second issue: my tests shared a registry

Two fixtures failed on the first run because every case shared one `ModuleManager`, and an earlier case
(the legacy-file test) had already disabled `HUD` and set `Rage X` to 77. The assertions were order
dependent. Fixed by giving each case a fresh registry — the product code was correct; the fixture was not.

```
config store: passed 33, failed 0
all twelve suites: 441 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
```

## 6. What this does *not* do yet

- It is **not wired** to the running client: the legacy `Config`/`WebClient` path still loads and saves
  `<mcDataDir>/config/zomrat/<name>.json`, and the 39 modules are still legacy modules.
- No config migration from the legacy file is performed; Phase 5 registers new modules and the store
  reads the existing file by display name, which is exactly the compatibility story the audit described.
- Selection of *which* config file (default vs named), autosave timing and the shutdown hook remain the
  legacy code's job until Phase 5 wires the new manager in.

## 7. Next (Phase 5b)

Port the first module group (the 19 `KEEP` modules) onto `module.Module`, registering display names and
setting names unchanged, then verify with a **golden config**: a legacy-shaped JSON must load into the
new registry and re-save identically (except ordering).
