# Development workflow

Standing rule for this repository (requested by the owner on 2026-12-11):

> **Every session builds and pushes.** At the end of each session: verify the build, commit the work, push
> to `origin master`.

## What "build and push" means here

1. **Build** — from `F:\Projects\zomrat`:

   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'   # Gradle daemon only; bytecode targets Java 8
   .\gradlew.bat build --offline --console=plain
   ```

   Expected: `BUILD SUCCESSFUL` and `build/libs/Zomrat-<version>.jar` containing
   `mixins.zomrat.refmap.json`. Offline works because the Gradle cache is populated.

2. **Verify the headless suites** (18 suites, 612 assertions) — the command is in
   [`README.md`](README.md#verification). Do this before pushing anything that touches `src/`.

3. **Commit** — one commit per phase part, message in the repository's existing style
   (`feat(phaseNb): …`, `fix(phaseNb): …`, `docs: …`, `refactor(phaseNb): …`).

4. **Push** — `git push origin master:main`.

5. **Copy the artifact** — overwrite the instance's mod jar:

   ```powershell
   Copy-Item F:\Projects\zomrat\build\libs\Zomrat-073026.jar `
             'D:\Minecraft\PrismLauncher\instances\ZomRat\minecraft\mods\Zomrat-073026.jar' -Force
   ```

   Verify with `Get-FileHash` on both sides before reporting success.

## Artifacts policy

- `build/` and `*.jar` are **git-ignored** (see `.gitignore`). The ~56 MB mod jar is a build artifact and is
  not committed; it is reproducible from a clean checkout with the command above.
- If a jar needs to be distributed, attach it to a GitHub release (or copy it out) rather than adding it to
  the history — committing it would grow every clone by 56 MB per build.

## Repository facts

| Item | Value |
|---|---|
| Remote | `https://github.com/M1CK3Y0908/zomrat` (`origin`), default branch **`main`** |
| Local branch | `master`, tracking `origin/main`; push with `git push origin master:main` |
| History | the migration branch and the repository's original history are joined by a merge commit; **never force-push** |
| Wrapper | `gradle/wrapper/gradle-wrapper.jar` must stay tracked (a `*.jar` ignore rule once excluded it and made fresh clones unbuildable) |
| Artifact target | `D:\Minecraft\PrismLauncher\instances\ZomRat\minecraft\mods\Zomrat-073026.jar` |
| Build tool | Gradle wrapper 7.6.4, gg.essential.loom 0.10.0.5 (not ForgeGradle) |
| JDK | Gradle on JDK 17; compile target Java 8 |
| MC / Forge | 1.8.9 |
| Entry point | `zomrat.Zomrat` (legacy) + `dev.m1ckey.zombies.core.Bootstrap` (new framework) |
