# PinkLib

PinkLib is the shared Fabric, NeoForge and Forge foundation for Minecraft mods by WhichOnesPink. It is a separately distributed mod and contains only reusable, non-domain-specific infrastructure.

## Current API

- Branded client UI theme and geometry helpers.
- Vertical and horizontal scrollbar widget.
- Non-pausing parent-aware base screen.
- Reusable validated text-entry screen.
- Generic, atomic JSON configuration files with backup and recovery reporting.
- Asynchronous native open/save dialogs with reusable file filters and safe callback dispatch to the Minecraft client thread.
- Atomic UTF-8 file replacement and size-bounded generic JSON document I/O with structured read failures.

Mod-specific gameplay, models and application screens belong in the consuming mod.

## Structure

- `common/src/main`: shared configuration, file I/O and the platform-service interface. No loader imports.
- `common/src/client`: Minecraft client screens, widgets and native file dialogs.
- `common/src/test`: loader-independent tests, including config-directory service discovery.
- `fabric/src/main`: Fabric metadata and its config-directory provider.
- `neoforge/src/main`: NeoForge metadata, entry point and its config-directory provider.
- `forge/src/main`: Forge metadata, entry point and its config-directory provider.
- `forge/src/smoke`: opt-in client and dedicated-server checks, excluded from release JARs.
- Loader modules also support `src/client/java` and `src/client/resources` when loader-specific client code is needed.

Each loader compiles the common sources into its own JAR. Install **one** matching loader JAR. The common JAR is a compile-time artifact for future multi-loader consumers, not a mod to install. Server gameplay code belongs in main so it can run on integrated and dedicated servers; client-only code belongs in client. Existing public class names and config file locations are preserved.

## Development

Use Java 25 and the included Gradle 9.5.1 wrapper. Minecraft 26.2, Loom 1.17.20, Fabric Loader 0.19.3, ModDevGradle 2.0.148, NeoForm 26.2-2 and NeoForge 26.2.0.90 are pinned in `gradle.properties`.

```powershell
.\gradlew.bat build stageRelease
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
# Dedicated-server EULA acceptance remains a manual action.
.\gradlew.bat :fabric:runServer
.\gradlew.bat :neoforge:runServer
```

Open PinkLib itself in IntelliJ when editing the library. Loader game directories live under their respective `run/client` and `run/server` folders. Common uses ModDevGradle's vanilla mode; it does not depend on Fabric or NeoForge APIs. Client source sets are separate and a boundary check guards common imports. ModDevGradle uses merged Minecraft compile dependencies, so the import check supplements rather than replaces dedicated-server validation.

On Linux and macOS, use `./gradlew` instead of `.\gradlew.bat`. PinkLib builds independently; no other mod checkout or local artifact server is required. See [CONTRIBUTING.md](CONTRIBUTING.md) for development conventions and validation.

## Publishing and consumers

`stageRelease` builds and tests all modules and stages eight JARs under `build/releases/<minecraft>-<version>/`: common, Fabric, NeoForge and Forge, each with sources. Download filenames use `PinkLib-<minecraft>-<version>-<loader>.jar`, with matching `-sources.jar` files.

Consumers should resolve a pinned artifact for their loader and Minecraft version. PinkLib is a separate required runtime mod; install its matching loader JAR alongside the consuming mod. Adding PinkLib does not automatically make a consumer compatible with every loader.

For artifact-only Gradle hosting, existing dependency coordinates use group `com.whichonespink.pinklib`, modules `pinklib-fabric`, `pinklib-neoforge`, `pinklib-forge` or `pinklib-common`, and revisions such as `0.3.2-mc26.2`. Release tags use a different order, such as `26.2-0.3.2`. The host must provide the matching compatibility filenames; the relative Ivy artifact pattern is:

```text
releases/download/<release-tag>/[artifact]-[revision](-[classifier]).[ext]
```

Replace `<release-tag>` with the pinned release tag and configure the repository base URL for the chosen host. Update both the tag and dependency revision when upgrading. Artifact-only hosting supplies no transitive dependency metadata, so consumers must declare their other dependencies explicitly.

## Forge validation

Forge 26.2-65.1.3 uses ForgeGradle 7.0.17. Gradle can provision the Java 8 launcher helper through the toolchain resolver. The library and game still use Java 25.

```powershell
.\gradlew.bat :forge:build
.\gradlew.bat :forge:runServer -PforgeSmoke
.\gradlew.bat :forge:runClient -PforgeSmoke
```

The opt-in smoke checks use `forge/build/run/server` and `forge/build/run/client`. The server fixture accepts the EULA for that test instance and binds to localhost on port 25596. The client fixture checks service discovery, the config path and text-entry validation/save behaviour, then closes. A missing completion marker fails the task. These directories are retained until `:forge:clean` and contain no authoring settings.
## Licence

PinkLib is licensed under the GNU General Public License, version 3. See [LICENSE](LICENSE) for the full terms.
