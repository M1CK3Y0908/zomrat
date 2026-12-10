# 03 — Build and environment

Everything below was verified by reading the files and by executing the build.

## 3.1 Facts (verified, not assumed)

| Item | Value | Source |
|---|---|---|
| Build system | **`gg.essential.loom` 0.10.0.5** (architectury-loom), **not ForgeGradle** | `build.gradle.kts:9`, `settings.gradle.kts:15` |
| Gradle DSL | Kotlin (`build.gradle.kts`, `settings.gradle.kts`) | files |
| Gradle wrapper | **7.6.4** | `gradle/wrapper/gradle-wrapper.properties:3` |
| Pack200 | `dev.architectury.architectury-pack200` 0.1.3 | `build.gradle.kts:11` |
| Shadow | `com.github.johnrengelman.shadow` 7.1.2 | `build.gradle.kts:13` |
| Minecraft | `1.8.9` | `build.gradle.kts:133` |
| Mappings | `de.oceanlabs.mcp:mcp_stable:22-1.8.9` | `build.gradle.kts:135` |
| Forge | `1.8.9-11.15.1.2318-1.8.9` | `build.gradle.kts:137` |
| Mixin (runtime, shadowed) | `org.spongepowered:mixin:0.7.11-SNAPSHOT`, `isTransitive=false` | `build.gradle.kts:141-145` |
| Mixin (annotation processor) | `0.8.5-SNAPSHOT` | `build.gradle.kts:147` |
| Dev auth | `me.djtheredstoner:DevAuth-forge-legacy:1.2.1` (runtimeOnly) | `build.gradle.kts:151` |
| Compile-only | `org.apache.bcel:bcel:6.5.0`, `org.slf4j:slf4j-api:1.7.25` | `build.gradle.kts:158-160` |
| Java toolchain | **8** (`JavaLanguageVersion.of(8)`) | `build.gradle.kts:35-39` |
| Gradle JVM args | `-Xmx2g` | `gradle.properties:2` |
| Identity | `baseGroup=zomrat`, `modid=zomrat`, `version=073026`, `jarName=Zomrat` | `gradle.properties:3-7` |
| Mixin config | `mixins.zomrat.json`, refmap `mixins.zomrat.refmap.json` | `build.gradle.kts:81,97` |
| Access transformer | **absent** — the build guards for `accesstransformer.cfg`, which does not exist | `build.gradle.kts:31,83-89`; file check |
| Manifest | `FMLCorePluginContainsFMLMod`, `ForceLoadAsMod`, `TweakClass=MixinTweaker`, `MixinConfigs`, `FMLAT` (only if AT exists) | `build.gradle.kts:186-202` |

`sourceSets.main.output.resourcesDir` is redirected to the **java classes directory**
(`build.gradle.kts:103-107`). This is why `mixins.zomrat.refmap.json` and the processed resources
land next to the `.class` files, and it means resource processing and compilation share a directory.

## 3.2 The Gradle daemon must run on JDK 17+, while bytecode targets Java 8

This is the single most important operational fact, and it is not stated anywhere in the repo.

**Verified experiment 1** — `JAVA_HOME=jdk8`, `gradlew compileJava --offline`:

```
> Could not resolve dev.architectury:architectury-pack200:0.1.3
   - Incompatible because this component declares an API of a component compatible with Java 16
     and the consumer needed a runtime of a component compatible with Java 8
BUILD FAILED in 8s
```

**Verified experiment 2** — `JAVA_HOME=jdk-17`, same command:

```
> Task :compileJava UP-TO-DATE
BUILD SUCCESSFUL in 11s
```

So: **the build JVM is JDK 17; the produced bytecode is Java 8.** The installed environments are
`C:\Program Files\Java\jdk-17` and `C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot`
(toolchain source). Reproduce with:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
cd F:\Projects\OpenArcadium
.\gradlew.bat compileJava --offline --console=plain
```

Everything needed is already in the local caches (`~/.gradle/caches/polyfrost-loom/...`,
`build/loom-cache/*.tiny`, `build/classes/java/main/`), so **the migration can be compiled and
verified offline**. That is the migration's safety net: every phase is a `compileJava` away from
being proven not broken.

Existing artifacts prove the full pipeline worked: `build/libs/Zomrat-073026.jar` (58,016,625 B,
1,125 entries), `…-without-deps.jar`, `…-non-obfuscated-with-deps.jar`.

## 3.3 Mixin registration is dynamic — the JSON declares no mixins

`src/main/resources/mixins.zomrat.json` (expanded):

```json
{
  "package": "zomrat.clientmain.mixin",
  "plugin": "zomrat.clientmain.init.FMLLoadingPlugin",
  "refmap": "mixins.zomrat.refmap.json",
  "minVersion": "0.7",
  "compatibilityLevel": "JAVA_8"
}
```

There is **no `mixins`, `client` or `server` array**. Registration happens in
`FMLLoadingPlugin.getMixins()` (`FMLLoadingPlugin.java:77-99`), which walks the code source and
registers **every class** under `zomrat.clientmain.mixin` (`tryAddMixinClass`, `:70-75`;
`walkDir` `:101-108`; `walkJar` `:110-121`).

Consequences for the migration:

1. **Renaming or moving the mixin package changes the mixin set.** `baseGroup` substitution feeds
   the `package` field (`build.gradle.kts:206-224`), so a package rename must be done in one step
   together with the class-path scan package.
2. **Failure is silent.** If the scan cannot resolve the code source, `getMixins()` returns an empty
   list and the client runs with zero mixins and no error (`:81-98`).
3. **Any non-mixin class placed in that package becomes a mixin candidate** and will be handed to
   Mixin, which is a crash waiting to happen; the package must stay reserved for mixin types.
4. `getRefMapperConfig()` returns `null` (`:129-131`) while the JSON declares a refmap. Which one
   Mixin honours is *undetermined* here; the generated refmap exists at
   `build/classes/java/main/mixins.zomrat.refmap.json` and was used as evidence in §06.

## 3.4 Target-specific build risks for the migration

| Risk | Why it matters | Mitigation |
|---|---|---|
| `shadowJar`/`remapJar` chain | Output jar is produced from shadow, not `jar` (`build.gradle.kts:226-268`) | Keep the task graph untouched; only add source sets if unavoidable. |
| Resources emitted into the classes dir | Renaming packages can leave stale resources | Clean build (`--rerun-tasks`) after any package move. |
| DevAuth `runtimeOnly` | Runtime-only; must not appear in compile-time API | Do not import DevAuth types. |
| `bcel`/`slf4j` are `compileOnly` | Not available at runtime unless MC/Forge provides them | Do not reference them from new code. |
| No access transformer | All private access goes through the 13 accessors | Keep accessor interfaces; they are load-bearing (§06). |
| Font resources ~83 MB | Jar size and startup cost | Out of scope until Phase 6; do not change loading now. |

## 3.5 Mixin resource facts for Phase 4+

- 39 mixin/accessor classes, all auto-registered (§3.3).
- 2 `@Overwrite`s (`MixinLayerCape.doRenderLayer`, `MixinRenderEntityItem.doRender`) — these fight
  other mods and both contain state-restoration errors (§06).
- `MixinEntityRenderer` contains 21 injection sites, all per frame, including one handler with
  `LocalCapture.CAPTURE_FAILSOFT` that captures 13 locals and does nothing
  (`MixinEntityRenderer.java:177-203`).
- 13 handlers call `CallbackInfoReturnable.setReturnValue(...)` without `cancel()`, so their return
  values never take effect (§06.4).

## 3.6 The `NativeGuard.class` anomaly — resolved

Spec §10 asks whether the extra `NativeGuard.class` binary is referenced, packaged, or stale.

**Findings (verified):**

| Question | Answer | Evidence |
|---|---|---|
| Is there a `.class` in the source tree? | Yes — `src/main/java/zomrat/clientmisc/backend/NativeGuard.class`, 1,936 B | file listing |
| Is there also a `.java`? | Yes — `NativeGuard.java`, 1,956 B, an **offline facade** over `WebClient` | `NativeGuard.java:3-28` |
| What is the binary's internal name? | **`arcadium/auth/NativeGuard`** (not the path it sits at) | constant pool of the `.class` |
| What does it do? | Loads a native library: `arcadium_guard.dll` from resources into a temp file and `System.load`s it; methods `initializeAndAuth`, `getMOTD`, `getUserRole`, `sendIrcMessage`, `getSyncedPlayersJson`, `getValidationToken`, `isLoaded`; prints `[Arcadium] NativeGuard loaded successfully.` | constant pool strings |
| Is it compiled into the build? | **No.** `javac` ignores `.class` files in a source dir, and the shipped jar's entry at that path is the **remapped facade** from `NativeGuard.java` (2,583 B, constant pool contains `zomrat/clientmisc/backend/NativeGuard` + `WebClient` methods) | jar entry inspection |
| Does the jar contain `arcadium_guard.dll`? | No | jar has no `.dll` |
| Is the binary referenced by code? | No. The only reference is `zomrat.clientmisc.backend.NativeGuard.getValidationToken()` in `Module.java:66` | grep |

**Interpretation:** the binary is a **stale foreign artifact** from the upstream Arcadium codebase,
left in the tree by an earlier import. It is dead weight, it is not packaged, and it cannot load
(`arcadium_guard.dll` is absent).

**Decision for the migration (no silent bypass):** the binary is **not copied** into the new tree.
The authentication/licensing surface that the client actually uses is `NativeGuard.java` +
`WebClient` (already an offline, local-file implementation: `WebClient.java:17-48`, config store at
`<mcDataDir>/config/zomrat/<name>.json`, `:101-110`). That surface is preserved behind an
`integration/auth/AuthService` interface (Phase 7) with identical semantics, including the
`validationToken` gate in `Module.toggle()` — documented in
[`10-external-integrations.md`](10-external-integrations.md) §10.3 and **not** silently disabled.
Removing the gate is a product decision for the owner, not something this migration may do.
