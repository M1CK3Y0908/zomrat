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

## 6. What remains for 6b

- **Switch the UI onto the catalog.** `NeverloseMenu` still reads `Zomrat.moduleManager` directly and
  hardcodes its 34 entries; that is the next change, and it is visual — it needs the owner's screenshot
  pass, but the catalog side is now ready and unit-tested.
- Blur quality setting and the scissored MASK clear (F-13) are independent and still open.
- Then Phase 5 can start replacing modules group by group; the catalog is the seam that makes it possible
  without touching the UI again.
