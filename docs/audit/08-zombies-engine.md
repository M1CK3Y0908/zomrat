# 08 — Hypixel Zombies engine audit

Scope: `clientother/zombies/**` (37 files, 3,468 lines) + `clientother/util/ZombiesInfoHelper.java`
and `zombies/util/LanguageUtils.java`. This subsystem is the product's core value and is treated as
a preservation target, not as legacy to discard.

## 8.1 Current scheduling — everything happens on the render callback

`ZombiesDetectionEngine.java:37-46`:

```java
@EventTarget
public void onRender3D(Render3DEvent event) {
    MapAndRoundDetector.detect(hudData);          // every frame, every server
    if (!hudData.inZombiesGame) return;
    BossAndThreatTracker.track(hudData);          // every frame
    LuckyChestDetector.update(hudData);           // every frame
    MechanicAndHazardTracker.update(hudData);     // every frame
}
```

| Entry point | Trigger | Frequency | Work |
|---|---|---|---|
| `MapAndRoundDetector.detect` | `Render3D` | **every frame, all servers** | block lookup at `(0,72,12)` + full scoreboard parse |
| `BossAndThreatTracker.track` | `Render3D` | every frame in-game | full entity scan, per-entity name/regex/angle work |
| `LuckyChestDetector.update` | `Render3D` | every frame in-game | full entity scan for armor stands |
| `MechanicAndHazardTracker.update` | `Render3D` | every frame in-game | weather/state |
| `PowerUpAndPerkTracker.updateTick` | `TickEvent` | **twice per second** (see B-06) | power-up timers |
| chat handlers | `PacketEvent(RECEIVE)` | per chat packet, **Netty thread** | lucky chest / power-up / hazard state |
| `SpeedrunTimerTracker.onSoundEffect` | `PacketEvent(RECEIVE)` | per sound packet | timer |

Additionally the HUD re-parses the scoreboard **3 times per frame** to measure one panel
(`HUD.java:1605`, `:1755`, `:1779`), so a Zombies frame performs **4 `ZombiesInfoHelper.parse()`
calls** (F-06).

## 8.2 Per-frame static cost (before any profiling)

With `N` = `loadedEntityList.size()`, `K` = living non-player/non-armor-stand entities within 120
blocks:

| Work | Count per frame | Source |
|---|---|---|
| Full entity-list iterations by the engine | 2 (+1 default-on `BabyZombieWarning`, +1 `LastMobWarning`, +1 `DroppedPowerUpESP` on tick) | `BossAndThreatTracker:39`, `LuckyChestDetector:112` |
| Scoreboard parses | **4** | engine + 3 HUD |
| Block-state lookups at (0,72,12) | 1–2 | `MapAndRoundDetector:28`, `ZombiesInfoHelper:63` |
| `String.toLowerCase()` | 2–3 × K | `isBossEntity`, `classifySpecialEnemy`, `isMiniBossEntity`, `resolveBossId` |
| `StringUtils.stripControlCodes` + `trim()` | 1 × K | `BossAndThreatTracker:62` |
| Regex `Matcher` | 1–2 × K (`parseHealth`) + ~4 per scoreboard line (≤15) × 4 parses | `:174-194`, `ZombiesInfoHelper` |
| `Pattern` compiles via `String.replaceAll` | 0–3 per scoreboard line per parse | `ZombiesInfoHelper:114,122,128` |
| `float[2]` | 1 × K | `parseHealth` |
| `BossState` / `TrackedThreat` / `IndicatorTarget` | 1 per boss / mini / special; **rebuilt every frame** | `:71`, `:79-80`, `:129` |
| Sort comparisons | O(I log I) for indicators + threats; **2 `toUpperCase()` per comparison** | `ZombiesHudData:38,45`, `IndicatorTarget:134` |
| Room-name matching allocations | ≈105 `toLowerCase()` (24+28+11+42 aliases) | `MapAndRoundDetector:78-90` |

None of these are measurements; they are counts derived from the code.

## 8.3 Confirmed defects

| ID | Defect | Evidence |
|---|---|---|
| B-02 | **World Ender kill window is broken**: `activeBosses.clear()` runs every frame and `BossState` is recreated, so `activeTicks` never exceeds ~1 and `getRemainingKillWindowTicks()` always reports ≈100 ticks (5.0 s) | `BossAndThreatTracker:29`; `BossState:41-48` |
| B-06 | `onTick` has **no `EventType` filter** while `TickEvent` fires twice per tick → power-up timers advance 2×/s and `activeTicks` increments twice per tick | `ZombiesDetectionEngine:74-86`; `MixinMinecraft:80,90` |
| Z-1 | `BossState.healthPercent`, `spawnRound`, `spawnTick`, `specialAbilities`, `detectionEvidence` are **never written**; the AI summary always prints `0%` | grep |
| Z-2 | `data.unrecordedEntities` is never populated — the "unknown entity log" is always empty | grep |
| Z-3 | `INFERNO_PIGMAN` classification is **unreachable** (any name containing "inferno" is caught by `isBossEntity` first) | `:202` vs `:399` |
| Z-4 | Two `IndicatorTarget` weights are unreachable (`INFERNO_PIGMAN` 4500 after `INFERNO` 6500; `WEREWOLF` 4000 after `WOLF` 4100) | `IndicatorTarget:65-127` |
| Z-5 | `indicatorTargets` / `primaryTarget` are **produced every frame but nothing renders them** — the only consumer is `AiGameTracker`, whose caller `AiContextHelper` is itself unreferenced | grep |
| B-01 | `LastMobTracker` **empty-list crash**: `size()==1 \|\| (zombiesLeft==1 && size()<=2)` → `get(0)` on an empty list throws `IndexOutOfBoundsException` | `LastMobTracker:40` |
| Z-6 | `findNearestRoom(x, z, map)` **ignores `map`** → a chest can be assigned a room from another map if coordinates are close | `LuckyChestDetector:167` |
| Z-7 | `LanguageUtils.ZOMBIES_LEFT_KEYWORDS` (25 languages) is **never used** — `ZombiesInfoHelper` has its own regex | grep |
| Z-8 | `THE_LAB` is only detectable through the `tile.air` block signature; there is no lab database or room list, and the scoreboard path can never produce it | `LanguageUtils:60` |
| Z-9 | Round state is not reset when a new game starts; a parse failure leaves `currentRound` stale | `MapAndRoundDetector:49-61` |

## 8.4 Rules that must be preserved verbatim

Spec §07 requires preserving all map recognition, boss names, multilingual compatibility, threat
classifications and spawn information. The complete corpus, for use as the Phase 3 regression
fixture:

### Maps (`ZombiesMap`)

| Enum | Display | Max rounds | Block at (0,72,12) |
|---|---|---|---|
| `UNKNOWN` | 未知地图 | 0 | — |
| `DEAD_END` | Dead End | 30 | `tile.cloth` |
| `BAD_BLOOD` | Bad Blood | 30 | `tile.stonebricksmooth` |
| `ALIEN_ZOMRAT` | Alien Zomrat | **105** | `tile.woolCarpet` |
| `PRISON` | Prison | 30 | `tile.clayHardenedStained` |
| `THE_LAB` | The Lab | 40 | `tile.air` |

Room aliases: Dead End 24, Bad Blood 28, Alien Zomrat 11, Prison 42 (105 total).
Wave tables: 30 / 30 / 105 / 30 / 40 rows (`SpawnTimesTracker`).

### Bosses — `isBossEntity` (all `contains`, lower-cased) → `resolveBossId`

| ID | English | Chinese |
|---|---|---|
| `WORLD_ENDER` | `world ender` | `终焉灭世者` |
| `BOMBIE` | `bombie` (excluding `li'l`/`lil`) | `自爆僵尸王` (excluding `迷你`) |
| `INFERNO` | `inferno` | `炼狱` |
| `BROODMOTHER` | `broodmother` | `母巢守护者` |
| `KING_SLIME` | `king slime` | `史莱姆王` |
| `WITHER` | `wither` (excluding skeleton/zombie) | `凋灵` |
| `HEROBRINE` | `herobrine` (excluding minion) | `恶灵领主` |
| `THE_WARDEN` | `warden` | `典狱长` |
| `CORRUPTED_PIGMAN` | `corrupted pigman`, `corrupeted pigman` (typo preserved) | `堕落腐化猪人`, `堕落猪人` |
| `ANGRY_PRISONER` | `angry prisoner` (excluding minion/follower) | `暴怒囚犯` |
| `THE_OLD_ONE` | `the old one` | `古老者` |
| `RAINBOW_GIANT` | `rainbow giant` | `彩虹巨人` |
| `GIANT_BOSS` | `instanceof EntityGiantZombie` | — |
| `WITHER_BOSS` | `instanceof EntityWither` | — |
| `UNKNOWN_BOSS` | fallback | — |

Plus `EntitySlime` with `getSlimeSize() >= 8`.
Threat assignment: `WORLD_ENDER` → `INSTANT_FAIL`; `BROODMOTHER`/`HEROBRINE`/`THE_WARDEN` →
`FINAL_BOSS`; everything else → `BOSS`.

### Mini-bosses (exact, trimmed, case-insensitive equals)

`lily`/`莉莉`, `ellie`/`艾莉`, `clarence`/`克莱伦斯`, `adam`/`亚当`, `steve`/`史蒂夫`,
`gertrude`/`格特鲁德`. Gertrude → `CRITICAL`, others → `HIGH`.

### Special enemies — 51 rules in evaluation order

Tier 3 (`CRITICAL`): ender zombie; guardian; drowned wolf; knight drowned; tank zombie;
herobrine's minion; wither skeleton; nurse; charged creeper; shady/invisible/sentinel; fire lord;
molten; inferno pigman (unreachable); headless; tank drowned.
Tier 2 (`HIGH`): baby variants (bomb / blaster / pigman / generic); endermite; silverfish (`MEDIUM`);
da bomb / bomb; creeper; blaze; witch; skelefish (Dead End); werewolf / zombie wolf; fire zombie;
wither zombie; ghast; iron golem; clown; giant; space blaster; Prison-only block (frost, king
drowned, human, murder, fly, drowned).
Tier 1 (`MEDIUM`): empowered; slime; magma cube; cave spider; space grunt; worm; chagluglu;
eye hunter; guard; scuba; basketball; prisoner skeleton (Prison); follower.

The full literal table (with IDs, threat level and classification per rule, plus the two unreachable
branches) is preserved in the Phase 0 evidence JSON and must be copied into the new
`game/zombies/rules/` as **data**, not code (see §8.8).

### Threat levels

`INSTANT_FAIL` 100 · `FINAL_BOSS` 90 · `BOSS` 85 · `CRITICAL` 70 · `HIGH` 50 · `MEDIUM` 30 ·
`LOW` 10. `isTopIndicatorEligible()` = priority ≥ 50.

### Scoreboard grammar (`ZombiesInfoHelper`)

- Round: `(?i)(?:Round|回合|波次|第)\s*[:：]?\s*(\d+)`, fallback prefix `round `.
- Zombies left: `(?:Zombies Left|剩余僵尸|剩余怪物|剩余)\s*[:：]?\s*(\d+)` + explicit prefixes.
- Difficulty prefix `Difficulty:` / `难度:`/`难度：`.
- Time line: `Time: 3:46 Kills: 37` / `时间: 3:46 击杀: 37` (split on `Kills:|击杀:|击杀数:|击杀：`).
- Area prefix `Area:` / `区域:` / `地点:` / `位置:`.
- Player lines `Name: 1,111` / `Name: DEAD` / `阵亡`, excluding keyword lines and lines with spaces.
- Kill counts from the TAB-list objective (display slot 0).
- Title must satisfy `isZombiesTitle` (EN `ZOMBIES`/`ZOMBIE`; zh-CN `僵尸`/`末日`; zh-TW `殭屍`).

### Lucky chest

26 `ROOM_COORDS` entries (Dead End 5 rooms + 2 extra aliases, Bad Blood 6, Alien Zomrat 1) with the
exact `Vec3` coordinates; per-map defaults (`Gallery`, `Mansion`, `Roller Coaster`), candidate room
lists, and the chat phrases `lucky chest has moved to` / `幸运箱已移动` / `幸运箱移动到` /
`幸运宝箱已移动` / `神秘箱已移动` with the four prefix-extraction branches.

## 8.5 `LastMobTracker` — the nested-scan hotspot

```java
public EntityLivingBase getLastLivingMob() {          // LastMobTracker.java:24-45
    List<EntityLivingBase> hostileMobs = new ArrayList<>();   // alloc per call
    for (Entity ent : mc.theWorld.loadedEntityList) { ... }   // full scan
    if (hostileMobs.size() == 1 || data.zombiesLeft == 1 && hostileMobs.size() <= 2)
        return hostileMobs.get(0);                            // ← throws when empty
    return null;
}
public boolean isLastMob(Entity entity) {             // :47-51
    EntityLivingBase last = getLastLivingMob();               // ← rescans the world
    return last != null && last.getEntityId() == entity.getEntityId();
}
```

Callers: `LastMobWarning.onRender3D` (default-on → **1 scan per frame**) and `Rage.getBestTarget`
(`Rage.java:467-468`):

```java
if (LastMobTracker.getInstance().getLastLivingMob() != null) {         // scan #1
    validEntities.removeIf(e -> LastMobTracker.getInstance().isLastMob(e));  // scan #2..k+1
}
```

With `k` candidates this is **O(k·n) per tick**. Full scan count per tick = `1 + k`.

Required replacement (Phase 3): compute `lastMob` **once per update cycle** inside
`EntityTracker`/`LastMobCache`, expose `isLastMob(entityId)` as an O(1) comparison, invalidate on
world change and entity removal, and fix the empty-list branch (`size() == 0 → null`).

Required tests (spec §03-I): zero, one, and multiple hostile entities, plus the `zombiesLeft == 1`
combinations for each.

## 8.6 Every entity scan in the tree (17 sites)

| # | Site | Callback | Frequency | Default-on |
|---|---|---|---|---|
| 1 | `BossAndThreatTracker:39` | Render3D | frame | yes (engine) |
| 2 | `LuckyChestDetector:112` | Render3D | frame | yes (engine) |
| 3 | `LastMobTracker:31` | Render3D + tick | frame + (1+k)/tick | yes (`LastMobWarning`) |
| 4 | `BabyZombieWarning:48` | Render3D | frame | **yes** |
| 5 | `ESP:101` | Render2D | frame | no |
| 6 | `ESP:184` | Render3D | frame | no |
| 7 | `DownedESP:25` | Render3D (`playerEntities`) | frame | no |
| 8 | `TeamUtil:27` via `NameTags` | Render3D | frame | no |
| 9 | `TeamUtil:27` via `Radar` | Render2D | frame | no |
| 10 | `TeamUtil:23` via HUD | Render2D | frame | **yes** |
| 11 | `KillEffect:44` (`contains`) | Update | tick | no |
| 12 | `Rage:457` | Update | tick | no |
| 13 | `AutoRevive:31` (`playerEntities`) | Update | tick | no |
| 14 | `SkinLayers3D:44` (`playerEntities`) | enable/disable only | toggle | **yes** |
| 15 | `AiGameTracker:91` | no live caller | dead | — |
| 16 | `AiGameTracker:146` | no live caller | dead | — |
| 17 | `DroppedPowerUpESP:110` | **Tick (no enabled guard)** | **2×/tick always** | **yes** |

Default-on alone: **4 full scans per frame** + 1 full scan twice per tick (item 17 runs even when the
module is disabled — finding M-1/T-2).

## 8.7 Data model and shared mutable state

`ZombiesHudData` is a **plain mutable singleton** with:
`inZombiesGame, map, currentRoom, currentRound, maxRounds, zombiesLeft, difficulty, gameTime`
(plain fields, written from `Render3D`), plus **unsynchronized `ArrayList`s** `activeBosses`,
`activeThreats`, `indicatorTargets`, `activePowerUps`, `unrecordedEntities`, and mutable
`luckyChest` / `mapSpecial` objects whose fields are written from the **packet thread**
(`LuckyChestDetector.onChatMessage`, `PowerUpAndPerkTracker.onChatMessage`,
`MechanicAndHazardTracker.onChatMessage`).

Only `activePowerUps` receives any synchronization, and only in a few places
(`synchronized (hudData.activePowerUps)` in `PowerUpAndPerkTracker` and the AI summary).
`sortAndSelectPrimaryTarget()` is `synchronized` on the data object, which does not protect the
lists from external mutation. See [`09-thread-safety.md`](09-thread-safety.md).

## 8.8 Target design (Phase 3)

```
dev.m1ckey.zombies.game.zombies
├── ZombiesDetectionEngine.java   scheduling only: tick + packet + snapshot publication
├── BossTracker.java              cached per-entity classification, persistent state
├── ThreatTracker.java            classification + priority
├── MapDetector.java              block signature + scoreboard fallback (tick cadence)
├── RoundTracker.java             round/time transitions, latched state
├── rules/                        name→ID rule tables as immutable data
└── snapshot/                     immutable ZombiesSnapshot published per tick
```

Scheduling contract (spec §03-D):

| Cadence | Work |
|---|---|
| **Client tick** | entity data refresh (via `EntityTracker`), boss/threat classification, round/map/time update (**every 5–10 ticks, not every frame**), power-up timers |
| **Packet** | chat classification → enqueue an immutable `ChatSignal` → drained on the client thread in the next tick; sound events likewise |
| **Render3D** | consume the snapshot, interpolate positions, draw indicators |
| **Render2D** | draw cached HUD data; **no parsing** |

Concrete rules:

1. Scoreboard parsing moves to a **tick-throttled `ScoreboardCache`** with change detection; the HUD
   reads the cache (removes 3 of 4 parses per frame; the 4th becomes 1 per N ticks).
2. `BossTracker` keeps **persistent state keyed by `entityId`/UUID** (spawn tick, first round, health
   history) so `activeTicks` and `healthPercent` become meaningful — this is also the fix for B-02/Z-1.
3. Name classification splits into a **pure function** `classify(name, map, round, hints) → id` so the
   whole 51-rule corpus is unit-testable without Minecraft.
4. Room/coord tables and keyword lists become immutable data loaded once.
5. `LastMobCache` (see §8.5) updated once per tick.
6. Rendering never triggers analysis; analysis never runs on the render thread.

## 8.9 Test plan (regression fixtures required by spec §07)

Pure logic that can be tested today with no Minecraft runtime (extract first):

| Candidate | Test cases |
|---|---|
| `parseHealth` | `1000/1000`, `1000 ❤`, full-width `／`, `Boss 250/500`, non-numeric |
| boss name rules | every EN/CN literal above + negatives (`Li'l Bombie`, `Wither Skeleton`, `Herobrine's Minion`, `Angry Prisoner Minion`, `corrupeted pigman`) |
| mini-boss list | exact-match and non-exact (`Lilyx`) |
| special-enemy rules | each of the 51, with map/round gates; assert the two unreachable branches stay unreachable |
| `extractRoomFromMessage` | 4 prefixes, `!`/`！`, `Unknown` |
| `findPresetCoord` / `findNearestRoom` | 26 coords, 30-block cutoff, map-scoping regression |
| scoreboard line parser | every grammar row in §8.4 |
| room→map resolution | exact alias, substring alias, THE_LAB via block only, round>30 fallback |
| `LastMobTracker` | 0/1/2 hostiles × `zombiesLeft` ∈ {0,1,2} (must not throw) |
| `IndicatorTarget.compareTo` | weight order incl. the two unreachable weights |
| `SpawnTimesTracker` | wave index boundaries, table lengths per map |
| `SpeedrunTimerTracker.getFormattedTime` | 0, 59_999, 60_000, 3_599_999 |
| `TextSanitizer.clean` | NBSP, full-width space, emoji, dangling `§` |

MC-coupled and therefore verified in-game/with a stubbed SDK: `detect()`, `parse()`, `getMap()`,
`hasDiamondSword`, `hasIronOrChainArmor`, weather/mechanic tracking.

Validation checkpoints for Phase 3: P3-1 classification fixture parity (all 51 rules + 15 boss IDs,
byte-identical JSON output), P3-2 zero scoreboard parses in `Render2D`/`Render3D` (instrumented
counter), P3-3 `LastMobTracker` unit tests green, P3-4 `activeTicks` advances monotonically across
frames, P3-5 full-scan count per frame ≤ 1 (measured by the tracker's own counter).
