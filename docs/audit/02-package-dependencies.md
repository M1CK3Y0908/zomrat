# 02 — Package dependency graph

Derived from 1,000+ `import` statements across 314 files.
Raw edges: [`data/boundary-edges.tsv`](data/boundary-edges.tsv) ·
Mermaid: [`data/dependency-graph.mmd`](data/dependency-graph.mmd)

## 2.1 Heaviest edges (boundary → boundary, import count)

| From | To | Imports |
|---|---|---|
| `clientother.module` | `clientmisc.event` | 95 |
| `clientother.module` | `clientother.property` | 54 |
| `clientmain.mixin` | `clientmisc.event` | 32 |
| `clientmain.mixin` | `clientother.module` | 20 |
| `clientother.management` | `clientmisc.event` | 19 |
| `clientother.module` | `clientother.util` | 18 |
| `clientmain.mixin` | `zomrat` (root) | 17 |
| `clientvisual.ui` | `clientother.module` | 16 |
| `clientother.module` | `zomrat` (root) | 15 |
| `clientvisual.ui` | `clientother.property` | 13 |
| `clientother.module` | `clientvisual.render` | 12 |
| `clientvisual.ui` | `dev.vonrommel.org` | 11 |
| `clientother.module` | `clientother.zombies` | 10 |

## 2.2 Cycles — five real ones

The current graph is not a DAG. Cycles are listed because they are the actual migration
constraint: a cycle must be cut in one step, not migrated gradually.

| Cycle | Direction A→B | Direction B→A | Cut strategy |
|---|---|---|---|
| **C1** `module` ↔ `property` | 54 | 2 | Move `Property.owner` coupling to an interface (`SettingOwner`) in `setting/`; `property` must not import `module`. |
| **C2** `module` ↔ `clientmain.mixin` | 6 | 20 | Modules import accessors (e.g. `IAccessorRenderManager`) directly. Introduce `game/access/` facade; modules stop importing mixin types. |
| **C3** `module` ↔ `clientvisual.ui` | 1 | 16 | One module imports UI; UI imports many modules. Move the UI's module lookup behind `ModuleManager` query API; the single reverse edge goes through `GuiModule`. |
| **C4** `clientvisual.font` ↔ `module` | 4 | 1 | Font code imports a module for a toggle; replace with a `FontSettings` context value. |
| **C5** root `zomrat` ↔ `clientmisc.config` | 3 | 2 | `Zomrat` holds the managers; `Config` reaches back through `Zomrat`. Introduce `ClientContext` as the single mutable registry; both sides depend on it. |

Secondary cycle: `clientvisual.skins` ↔ `clientother.module` (2/1) — same cut as C2.
`clientother.util` also imports upward into `module` (1) and `mixin` (1) — must be inverted into
callbacks or moved into `game/`.

## 2.3 Layering violations (relative to the target architecture)

| Violation | Evidence | Why it hurts |
|---|---|---|
| Render layer depends on mixin accessors | `clientvisual.render` → `clientmain.mixin` (3) | Any mixin refactor breaks rendering; blocks testing render math without Minecraft. |
| Utility layer depends on modules and mixins | `clientother.util` → `module` (1), `mixin` (1) | `TeamUtil`/`ZombiesInfoHelper` become untestable and un-reusable. |
| UI reaches into `dev.vonrommel` | `clientvisual.ui` → `dev.vonrommel.org` (11) | External integration is welded into the client UI; cannot be disabled independently. |
| Domain detectors import `net.minecraft` entity types directly | `zombies.detector` | Blocks the regression tests the spec requires (§07). Fixed by a thin entity-view interface. |
| Bootstrap is a god object | `Zomrat.java` (341 lines) wires 12 managers + 39 modules + config + auth + icons | Single point of failure; enforces the `config`↔`Zomrat` cycle. |

## 2.4 Target layering (dependency rule for the migration)

```
util/  ──────────────►  (nothing except JDK)
setting/  ────────────►  util
event/  ──────────────►  util
core/  ───────────────►  util, event, setting
game/  ───────────────►  core, util, event            (entity views, not MC types, in public API)
render/  ─────────────►  core, util, game
module/  ─────────────►  core, event, setting, game, render
ui/  ─────────────────►  core, module, render, setting
integration/fisproxy/ ►  core
```

Rules to enforce mechanically (Phase 7 / final decoupling):

1. `module/` **must not** import `clientmain.mixin`; access goes through `game/access/`.
2. `render/` and `ui/` **must not** import `net.minecraft.client.renderer.*` outside their own
   adapter package.
3. `game/` public API exposes entity **snapshots** (`EntitySnapshot`), not `Entity`.
4. No cycle may be introduced; the build gets an architecture test (§12, checkpoint P7-2).

## 2.5 Migration order implied by the graph

The graph dictates a specific order, because some boundaries cannot be touched until their
consumers are moved:

1. **`event` first** (95 + 32 + 19 inbound edges; no cycle of its own once the bus is standalone).
   It is the highest-fan-in node and has the fewest dependencies.
2. **`property` + `module` together** (C1 must be cut in one commit).
3. **`game/EntityTracker`** can be built in parallel with (1)–(2) because it only needs `util`.
4. **`render`** only after `game` exists (it consumes snapshots) and after C2 is cut.
5. **`ui` last**, because it depends on `module` for both state and layout (§09 preservation).

This is the basis of the phase order in [`12-migration-roadmap.md`](12-migration-roadmap.md).
