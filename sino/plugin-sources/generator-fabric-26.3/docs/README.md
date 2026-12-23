# Minecraft Fabric 26.3 Generator

This repository contains a resource generator plugin for MCreator that targets Fabric and Minecraft 26.3.

The plugin is based on the official Fabric-Generator-MCreator project and adds procedure block coverage that was previously available only in the NeoForge generator.

## Compatibility

| Component | Version |
| --- | --- |
| Plugin | 2026.3-2.10.6.49 |
| MCreator | 2026.3.49611 |
| Supported MCreator versions | 2026.3.x (2026.3.49611 and later) |
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.0+26.3 |
| Java | 25 |
| Gradle | 9.9.3 |

## Installation

1. Obtain or build a packaged `generator-fabric-26.3.zip`.
2. Copy the ZIP into the MCreator `plugins` directory.
3. Start MCreator and create a workspace with the Minecraft Fabric 26.3 generator.
4. Add Fabric API 0.169.0+26.3 to the generated project dependencies when running the mod.

## Building

The plugin is built with Gradle 9.9.3 and Java 25. Run `gradlew jar` in the plugin branch root; the ZIP is written to `build/libs/generator-fabric-26.3.zip`.

The plugin declares its version through the `pluginVersion` and `pluginRevision` properties in `gradle.properties`. The archive only contains `plugin.json`, `LICENSE`, and the generator directory.

The Gradle wrapper downloads its distribution from `services.gradle.org`; generated workspaces resolve Fabric Loader and Fabric API from `maven.fabricmc.net` and Minecraft libraries from the standard Mojang repositories.

## Procedure Coverage

The plugin adds 43 procedure templates that were missing from the Fabric generator:

- Block inventory: insert, extract, inspect, modify, clear, damage, and simulation-aware result procedures.
- Block NBT: boolean, text, number, and item stack get/set procedures.
- Entity NBT: boolean, text, number, and item stack get/set procedures.
- Entity inventory: slot get/set and inventory iteration.
- Item NBT: boolean, text, and number get/set procedures.
- Item containers: slot get/set procedures using `DataComponents.CONTAINER`.
- Utility procedures: fuel burn time, piglin currency check, and enchantment power bonus.

## Known Limitations

- Block inventories require a block entity. The block generator creates one when the inventory option is enabled.
- Block and entity NBT use Fabric Data Attachment persistence. Entity NBT is not automatically synchronized to clients.
- Entity inventory access supports players and entities that expose a vanilla `Container`. Other entities use `SlotAccess` where available.
- Item container access uses vanilla item components and is limited to 256 slots.
- The NeoForge energy and fluid tank procedure groups are not implemented because the supplied Fabric resources do not provide an equivalent storage API.

## Credits and License

Generator maintained for this distribution by LitQA and the Moegirl Deepseek project.

Based on Fabric-Generator-MCreator by Goldorion, NerdyPuzzle, Spectrall, and contributors. The generator also reuses structure and templates from the official MCreator NeoForge generator.

This distribution is released under CC BY-NC 4.0. Because the generator is derived from MCreator generator content distributed under GNU GPL version 3.0, the complete GPL text and its template exception ship in `LICENSE` and continue to govern those inherited parts.

## Source

Sources are published in this repository: `plugin.json` and `CHANGELOG.md` at the branch root, `docs/README.md` for this document, and `src/main/resources/fabric-26.3/` for the generator definitions, templates, and procedures.
