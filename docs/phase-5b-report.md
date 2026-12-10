# Phase 5b — Module migration attempted; dependency found and order amended (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What was attempted

Port the first `KEEP` module group onto `dev.m1ckey.zombies.module.Module` with identical display and
setting names, replacing the legacy classes.

I started by tracing what each candidate class is wired into, and the answer changed the plan: **module
replacement is blocked on the UI and config layers**, not on the module framework.

## 2. Evidence gathered before writing any code

| Dependency | Measurement |
|---|---|
| Mixins referencing concrete module classes | **19 distinct classes** (`FreeLook` 2, `ESP` 2, `HUD` 2, `FreeCam` 2, `ViewModel` 2, `ViewClip` 2, `ItemPhysics`, `HurtColor`, `NameTags`, `HighLight`, `SkinLayers3D`, `Chams`, `NoHurtCam`, `ChatBypass`, `AiAssistant`, `PerspectiveFollowing`, `Crosshair`, `NameHider`, `MotionCamera`) |
| UI references to the legacy type | `NeverloseMenu` holds `List<Module>` of the **legacy** type and calls `Zomrat.moduleManager.getModule(Rage.class)` etc. |
| UI hardcoded module entries | **34** `renderModules.add(...)` / `playerModules.add(...)` lines |
| Config coupling | legacy `Config` iterates `Zomrat.moduleManager.modules.values()`, keys by `module.getName()`, and reads `propertyManager.properties.get(module.getClass())` |

### Why that blocks a one-module replacement

Replacing `ESP` (say) with a new-style module requires **all three** of these in the same commit:

1. every mixin that reaches `Zomrat.moduleManager...get(ESP.class)` must be repointed;
2. the UI lists must be repointed (they are typed to the legacy `Module`);
3. the config source must change, because the legacy `Config` would serialise the new module with only
   `toggled/key/hidden/hold` and **drop all of its settings** on the next save.

Items 1 and 2 are visual/behavioural surfaces that cannot be verified in this environment (no client),
and item 3 is a data-loss path. Doing them blind would violate the discipline this migration has kept
so far.

## 3. Decision: the phase order is amended

The roadmap (§12) ordered Phase 5 (modules) before Phase 6 (UI). The dependency above shows the real
order must be:

```
6a (done: per-frame I/O)  ->  6b UI/config source migration  ->  5 module replacement
```

This is recorded as an amendment, not a deviation: the roadmap explicitly says phases proceed "only
after each phase's checkpoints pass", and Phase 5's own checkpoint (config parity against a real file)
cannot pass while two module registries disagree about who owns the settings.

## 4. What was delivered instead

`config/ConfigMigration` + `config/MigrationReport` (18 fixtures): a **read-only analyzer** that compares
a real configuration file with the registry and reports

| Report field | Meaning |
|---|---|
| matched modules | blocks that will be applied |
| unmatched blocks | file blocks with no registered module (preserved, unused) |
| unknown settings | keys the module does not declare (kept in the file, ignored at load) |
| missing settings | settings that will keep their defaults because the file has none |

This is what makes "your settings survived" checkable instead of hoped for, and it is exactly the tool
needed on the first run of a build with new-style modules.

Fixtures cover: a partially-migrated file (matched/unmatched/unknown/missing all non-empty), a clean
file, reserved keys (`toggled/key/hidden/hold`) not being reported as unknown settings, and null /
unparsable inputs.

## 5. Evidence

```
config migration: passed 18, failed 0
thirteen suites: 459 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
```

A Gson detail caught again during implementation: `JsonObject.keySet()` does not exist in Gson 2.2.4
(1.8.9's shipped version), so the analyzer iterates `entrySet()`; the class documents why.

## 6. Checklist for the real Phase 5 (when 6b is done)

1. `ModuleCatalog` in the new framework; UI reads it instead of the legacy `LinkedHashMap`.
2. Legacy `Config` replaced by `ConfigStore`; the analyzer runs on the first launch and logs its report.
3. For each module group: create the new class, repoint mixins + UI, delete the legacy class, and run the
   golden-config test comparing the legacy file against a re-saved file.
4. Only then delete the legacy `Module`/`Property`/`EventManager` (Phase 7).

## 7. Next (Phase 6b)

1. `ModuleCatalog` interface + `LegacyModuleAdapter` so the UI can be switched page by page while modules
   are still legacy — the missing piece that unblocks Phase 5.
2. Then blur quality settings and the scissored MASK clear (F-13).
