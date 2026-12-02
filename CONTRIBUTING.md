# Working on PinkLib

The primary development branch is `main`. Create focused branches from `main` and target it for pull requests. Minecraft maintenance branches, when needed, use the Minecraft version alone, such as `26.2`; target one only for a change intended for that maintained version.

## Setup

Install JDK 25, clone this repository and import its root Gradle project into IntelliJ. Use the checked-in Gradle wrapper; no neighbouring mod repositories or local artifact host are needed to build PinkLib. The first build downloads its toolchain dependencies.

```sh
./gradlew build
```

On Windows, use `.\gradlew.bat build`. Set IntelliJ's Gradle JVM to JDK 25 and let Gradle sync and indexing finish before reviewing editor errors. If Minecraft types remain unresolved, run the build and reload the Gradle project before changing source code. Loader run tasks and the source layout are documented in [README.md](README.md).

## Scope and structure

- Put reusable logic in `common/src/main`, and shared client UI in `common/src/client`.
- Keep loader APIs inside `fabric`, `neoforge` or `forge`. Extend the platform-service interface only when shared code actually needs another loader service.
- Keep client-only types out of main code. Server logic also runs in single-player's integrated server.
- Preserve public API signatures and config formats unless a breaking change is intentional and documented.
- Keep mod-specific gameplay and content in the consuming mods.

## Validation

Run `build` before proposing a change. It compiles all three loaders, runs shared unit tests and checks source boundaries. Add focused tests for behaviour changes. Changes to loader integration or client UI also need appropriate runtime checks; compilation alone is not proof of in-game compatibility. Describe which loaders and environments you actually tested.

Keep changes focused and explain the problem, resulting behaviour, validation and any compatibility impact in the pull request. State runtime checks that have not been performed. For a bug report, include the PinkLib and Minecraft versions, loader and version, reproduction steps and relevant log excerpts. Remove credentials and other private details before sharing logs.

PinkLib is licensed under GPLv3. Preserve third-party licence notices and attribution. See [LICENSE](LICENSE) for the full terms.

## Files to version

Keep source, resources, tests, build scripts, documentation and the Gradle wrapper, including its JAR. Dependency lockfiles and verification metadata should be committed if introduced.

Do not commit generated builds, caches, IDE state, development worlds, logs, credentials or local deployment files. Keep local investigation notes and backups in ignored `tmp/` or `internal/`. Do not ignore whole resource trees or every JAR: source resources and the Gradle wrapper must remain available to a fresh checkout.

## Java style

Use the project EditorConfig with four-space indentation and a 120-column soft limit. Reformat touched Java files and optimise imports before submitting; avoid unrelated formatting changes. Use explicit imports and same-line opening braces. Leave a blank line after class, method and constructor opening braces, and after a completed control-flow block when another statement follows. Put `catch`, `finally` and `else` on the next line.

Describe each class briefly in Javadoc, focusing on its responsibility and any important contract. Keep implementation comments short and factual. Prefer ordinary loops and named methods where they are equivalent; preserve callback timing, captured values and lazy evaluation when reviewing existing code. Expand nested conditional expressions into readable branches. A simple ternary is fine; use an explicit if/else when a conditional spans multiple lines. Prefer clear multi-line code over dense one-liners.

## Releases

Release tags use `<minecraft>-<version>`, for example `26.2-0.3.2`. These identify a specific PinkLib release and are distinct from Minecraft maintenance branches. Keep published tags and artifact contents unchanged; fixes require a new library version.

The library version is set by `mod_version` in `gradle.properties`. Version bumps and release tags are coordinated by the maintainer; ordinary contributions do not need their own bump or tag.

Run `./gradlew stageRelease` to build, test and stage the eight binary/source JARs in `build/releases/<minecraft>-<version>/`. This task only prepares local files; it does not publish them. Use `./gradlew clean stageRelease` if old versions or filenames remain in build output directories. Install only the binary JAR for the chosen loader; the common and source JARs are development artifacts.

See [README.md](README.md#publishing-and-consumers) for artifact names and dependency URL configuration. Dependency revisions such as `0.3.2-mc26.2` are separate from release tags such as `26.2-0.3.2`.
