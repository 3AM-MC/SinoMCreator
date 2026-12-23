# Minecraft Fabric 1.21.1 Generator

An MCreator generator plugin that produces Fabric 1.21.1 mod projects. The generator definitions are
derived from the NeoForge 1.21.1 set, with every loader-specific construct replaced by a Fabric or
vanilla equivalent. The plugin contains generator definitions only; it ships no Java runtime code.

## Compatibility

| Component | Version |
| --- | --- |
| MCreator | 2026.3 (all stable patch releases) |
| Minecraft | 1.21.1 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |
| Fabric Loom | 1.19-SNAPSHOT |
| Generated mod bytecode | Java 25 |
| Plugin project toolchain | Java 25 |

## Installation

1. Build or download `generator-fabric-1.21.1.zip`.
2. In MCreator, open `Preferences` and switch to `Manage plugins`.
3. Choose `Load plugin from file` and select the archive.
4. Restart MCreator and create a workspace with the `Minecraft Fabric 1.21.1 Generator` generator.

The archive contains `plugin.json`, `LICENSE` and the `fabric-1.21.1/` generator definitions at the
archive root. MCreator reads the generator version from the packaged `plugin.json`.

## Building from source

```text
./gradlew buildPlugin
```

The archive is written to `build/dist/generator-fabric-1.21.1.zip`. `build.gradle` resolves the
MCreator installation from `mcreator_path` in `gradle.properties`, from `-Pmcreator_path=<path>` or
from the `MCREATOR_PATH` environment variable.

## Network profiles

Generated workspaces and this plugin project share one network selection step. The profile decides
the Gradle plugin repositories and the project dependency repositories, so a single choice governs
every resolution layer.

| Profile | Behaviour |
| --- | --- |
| `auto` | Probes the official endpoints; keeps the official sources when they answer, otherwise picks the fastest reachable regional mirror |
| `official` | Public sources only, no mirror is contacted |
| `cn` | China mirrors, then the public sources as fallback |
| `ru` | Russia mirror, then the public sources as fallback |

Selection priority, highest first: Gradle property `mcreatorMavenMirror`, Gradle property
`networkProfile`, environment variable `MCREATOR_MAVEN_MIRROR`, environment variable
`MCREATOR_NETWORK_PROFILE`, then `auto`. Accepted aliases: `public` for `official`, `china` for
`cn`, `russia` for `ru`, `mirrors` for `auto`.

Probing uses a two-second connect and read timeout against a real metadata file from each source and
rejects HTML interception pages. In `auto` mode the result is cached for thirty minutes in
`<gradle-user-home>/caches/generator-fabric-1.21.1/network-profile.properties`. Delete that file to
force a fresh probe, for example after the network recovers. Forced profiles never read or write the
cache.

Every build prints one line stating the selected profile and where the decision came from:

```text
[network] profile=cn (probed)
```

The source is one of `forced`, `cached`, `probed` or `fallback`. `fallback` means the automatic probe
failed on every candidate, so the official sources stay in place and the real dependency error is
surfaced instead of a silent mirror substitution.

## Generator coverage

- `FEATURE-PARITY.md` lists element and feature support against the NeoForge 1.21.1 generator.
- `PROCEDURE-COVERAGE.md` lists procedure template support.
- `TRIGGER-CLASSIFICATION.md` lists trigger transport and the triggers without a Fabric callback.

## License

CC BY-NC 4.0. See `LICENSE`. The generator definitions are based on the official
[Fabric-Generator-MCreator](https://github.com/FabricMC/fabric-example-mod) project and the MCreator
2026.3 NeoForge generator.
