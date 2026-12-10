# Phase 6b (part 1) — ModuleCatalog and the legacy adapter (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Why this is the unblocker

The Phase 5b attempt established that the UI owns the module registry directly
(`NeverloseMenu` keeps `List<Module>` of the legacy type plus 34 hardcoded entries) and that the legacy
`Config` keys off the same map. Module replacement therefore cannot start until the UI talks to an
abstraction instead of a registry.

This round adds that abstraction **and** an adapter that presents the existing legacy modules through it,
so the UI can be migrated first, page by page, with zero behaviour change.

## 2. Delivered

| File | Purpose |
|---|---|
| `module/ModuleCatalog` | the UI's only view: `modules()`, `byCategory`, `byName`, `setEnabled(name, …)` |
| `module/CatalogModule` | live module view: name/label/description/category/enabled/key/hidden/hold/settings/toggle |
| `module/CatalogSetting` | live setting view: name/label/kind/value text/prompt/modes/bounds/visible/`setText` |
| `module/SettingKind` | the eight kinds, mirroring the legacy property types 1:1 |
| `module/LegacyModuleCatalog` | adapter over legacy modules + `PropertyManager` |
| `module/LegacyCategories` | provisional display-name → category map (38 names) |
| `test/ModuleCatalogTest` | 39 fixtures |

Legacy classes stay untouched: nothing in `zomrat.*` was modified this round.

## 3. Design decisions

1. **Live views, not snapshots.** The UI polls entries every frame while a page is open; creating
   snapshots would allocate per frame. Instead each entry wraps the live legacy module, and the
   module/setting lists are materialised **once** in the constructor.
2. **`toggle()` delegates to the legacy toggle** rather than calling `setEnabled(!enabled)`, so the click
   sound and the validation gate keep their exact behaviour. `setEnabled(name, boolean)` is the explicit
   API for the rest.
3. **The category map is provisional and documented.** The legacy client has no categories (audit M-7);
   this map is derived from its GUI pages and is keyed by display name. Unknown names fall back to
   `MISC` instead of being dropped, so no module can be unreachable again. It becomes redundant when each
   module declares its own category in Phase 5.
4. **Every legacy format/description/prompt call is guarded.** `getDescription()`, `formatValue()` and
   `getValuePrompt()` go through client layers that do not exist headlessly (or before start-up); all
   three degrade to empty text instead of throwing into the UI loop. The adapter must never be able to
   break rendering.
5. **Invalid input never throws.** `setText` swallows `NumberFormatException`-class failures and returns
   false, which is what the text editor needs.

## 4. Two bugs the fixtures caught

1. **Legacy values use `&`-codes, not `§`.** `formatValue()` returns `"&atrue"`, so the first version's
   `Text.stripFormatting` (§ only) left `&atrue` visible. Fix: added `Text.stripDisplay` which strips
   both, and deliberately kept `stripFormatting` (§ only) for entity names so a mob named with a literal
   `&` is untouched.
2. **`settings()` allocated an unmodifiable wrapper on every call** — a per-frame allocation once the UI
   is on this path. The fixtures' identity check (`entry.settings() == entry.settings()`) caught it; the
   wrapper is now cached, and the module list view too.

## 5. Evidence

```
module catalog: passed 39, failed 0
fourteen suites: 498 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
```

Fixture coverage: listing order, category mapping (combat/render/unknown→misc), case-insensitive lookup,
enable/disable through the catalog reflecting into the legacy module, all three setting kinds exposed with
values/prompts/bounds, visibility suppliers, mode set-by-name with rejection of unknown modes, garbage and
out-of-range numeric input rejected without throwing, and cached list identity.

## 7. Part 2 — Configurable blur quality (added in the same phase)

The menu glass runs a full-scene copy plus a downsample/upsample pyramid every menu frame. The pyramid
**depth** is the cheapest knob: it changes the number of full-screen passes without touching shaders or
looks-per-pass.

| Piece | Detail |
|---|---|
| `render/BlurQuality` | `LOW` 1 level, `MEDIUM` 2, `HIGH` 3 (the original behaviour) |
| `MenuSettings.blurQuality` | persisted as `blurQuality` in `config/Zomrat/nl_hud.txt`, default `2` = HIGH |
| `BackdropBlur.prepare(..., int levels)` | level-aware loops, clamped to the allocated targets; the 4-arg entry point still exists and means "3 levels" |
| `NeverloseMenu` | passes the configured quality |

**Default is a no-op by construction.** With 3 levels the generated sequence is exactly the old one:
copy → downsample 0,1,2 → upsample 1,0 → final upsample into `SCENE` (7 passes). `LOW` produces
copy → downsample 0 → final upsample (3 passes), `MEDIUM` 5. Unknown or out-of-range stored values fall
back to `HIGH`.

**Known limitation (stated):** the knob is read from the settings file only — there is no menu row for it
yet. The row is a visual change and belongs with the UI switch-over; until then the value can be set by
editing `nl_hud.txt`.

### Bug caught by the new fixtures

`BlurQuality.displayName(null)` threw `NullPointerException` (a `switch` on a null enum). The fixture
called it with `null` and the suite failed; the method now returns `"High"`. Small, but it is exactly the
kind of call a UI does when a config value is missing.

### Evidence

```
blur quality: passed 14, failed 0
fifteen suites: 512 assertions, exit 0
```

## 9. Part 3 — Second implementation, and the substitutability claim tested

The Phase 6b design rests on one claim: **the UI behaves identically whether it reads a legacy module or a
new-style module.** Part 1 only shipped the legacy implementation, so that claim was untested.

Added `module/ModuleManagerCatalog` — the same interface over the new `ModuleManager`/`Module`/`Setting`
types, with the kind mapping, value text, prompts, mode lists, bounds, visibility and input parsing the UI
needs.

Then `test/ModuleCatalogContractTest` runs **one contract against both implementations** (39 assertions
each, 78 total):

| Contract surface | Asserted identically for both |
|---|---|
| registry | one module, case-insensitive lookup, unknown → null, category filter |
| enable state | starts disabled, `setEnabled` by name, unknown name rejected, key/hidden/hold defaults |
| settings | four settings, cached list identity, one entry per name |
| boolean | kind, `"true"`, prompt `true/false`, set to `"false"` |
| mode | kind, `"OFF"`, three modes, prompt `OFF, ON, FANCY`, set by name, unknown mode rejected |
| int | kind, prompt `0-10`, bounds 0/10, set `7`, garbage rejected, out-of-range rejected |
| visibility | supplier honoured for a hidden setting |
| neutrality | non-mode settings expose no modes; non-numeric expose no bounds |

All 78 passed on the first run, which is meaningful: the two adapters were written independently against
the same interface.

**Stated gap:** the contract covers the kinds the UI currently renders (boolean, int, mode) plus the shared
surface. `COLOR`, `PERCENT`, `FLOAT` and `TEXT` are implemented in both adapters but are **not** covered by
the contract yet; they join it when a page actually renders them.

### Consequence for the next steps

Phase 5 can now replace a module without touching the UI: the new class appears through
`ModuleManagerCatalog` with the same observable behaviour the UI already renders. The remaining UI work is
purely visual (switch the source + add the blur row).



## 10. Still open in 6b

- **Switch the UI onto `ModuleCatalog`**: `NeverloseMenu` still reads `Zomrat.moduleManager` directly
  with 34 hardcoded entries.
- Scissored MASK clear for the glass surfaces (F-13 remainder), and a menu row for the blur quality.
