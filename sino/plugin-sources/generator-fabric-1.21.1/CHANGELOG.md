# Changelog

## 2026.3-1.1.13.1761-beta

### New Content
- Custom dimensions can render custom skybox textures and custom sun and moon textures on Fabric.
- Custom fluids support tint types and custom bucket empty sounds.

### Changes
- Custom Java model layers used by block entity renderers are registered at client initialization.
- Generated workspaces use Fabric Loom 1.19-SNAPSHOT, Fabric API 0.116.19+1.21.1 and Java 25.
- Generated workspaces use Gradle 9.9.3.

### Fixes
Fixed 1 bug(s).
- Blocks with render type 4 failed to compile in generated Fabric projects.

## 2026.3-1.1.11.1751-beta

### Changes
- Network profile values `mcreatorMavenMirror` and `networkProfile` now take precedence over the matching environment variables.
- Profile names accept `public`, `china`, `russia` and `mirrors` as aliases; unknown values fail the build with the accepted values listed.
- Repository probing now reads at most 256 bytes per endpoint and treats an HTML interception page as an unavailable endpoint.
- The network profile is resolved once in the settings script and shared with the project script, which only orders repositories.
- The profile cache moved to `caches/generator-fabric-1.21.1/network-profile.properties`.
- Generated workspaces document the network profile overrides at the top of `gradle.properties`.

## 2026.3-1.1.11.134-beta

### Changes
- The plugin now supports all stable MCreator 2026.3 patch releases through the major-version compatibility entry.

## 2026.3-1.1.10.133-beta

### Fixes
Fixed 1 bug(s).
- Armor pieces with custom Java models rendered with the default humanoid armor skeleton and the material texture instead of the configured model parts and texture.

## 2026.3-1.1.9.130-beta

### Fixes
Fixed 1 bug(s).
- Custom projectile model layers were registered only after the renderer tried to bake them, leaving the client on a black screen during resource reload.

## 2026.3-1.1.8.129-beta

### Fixes
Fixed 2 bug(s).
- Custom projectiles generated a `.get()` call on a Fabric `EntityType` constant.
- Custom potion brewing recipes passed `Potion` values where Fabric expects `RegistryEntry<Potion>`.

## 2026.3-1.1.7.127-beta

### Changes
- The Gradle wrapper distribution URL returned to `https://services.gradle.org/distributions/gradle-9.9.2-bin.zip`.

### Fixes
Fixed 1 bug(s).
- Workspace conversion could stop before the network profile script was copied, because FreeMarker interpreted Gradle string interpolation in that file as template syntax.

## 2026.3-1.1.6.124-beta

### Changes
- Automatic network profile selection now keeps public Maven, Fabric and Gradle endpoints as the default and switches to China or Russia mirrors only after the public endpoints time out.
- Generated workspaces now receive the same repository configuration, including the BMCLAPI Loom mirrors for Minecraft libraries and assets when the China profile is active.
- The selected network profile is cached for 30 minutes and can be overridden with `-PnetworkProfile=official|cn|ru` or `MCREATOR_NETWORK_PROFILE`.
- The plugin build now verifies the Gradle 9.9.2 archive with SHA-256 and falls back across public and China distribution mirrors.
- The Gradle wrapper now pins the distribution checksum and uses a longer timeout with three retries.

## 2026.3-1.1.5.113-beta

### Fixes
Fixed 1 bug(s).
- GUI button procedures ran locally on the client and received the player position instead of the open menu's block position, so block-bound GUIs played the click sound without consuming inputs or producing outputs.

## 2026.3-1.1.4.111-beta

### Fixes
Fixed 10 bug(s).
- Custom entity type lookups generated invalid code because the Fabric mapping appended `.get()` to an `EntityType` constant.
- Custom living-entity model layers were not registered, so custom models had no baked layer at render time.
- Blocks with ore generation enabled did not add their placed feature to biome generation.
- Sign blocks referenced a wood type initializer that the generator did not create.
- Item and block container GUIs opened with an empty `SimpleContainer` and could lose their stored contents.
- Water mobs generated the NeoForge-only `NeoForgeMod.SWIM_SPEED` attribute and failed to compile.
- Potion immunity referenced the NeoForge-only `NeoForgeMod.POISON_DAMAGE` damage type and failed to compile.
- Underwater breathing was generated only when another mob tick option was enabled, so the setting was ignored on its own.
- Player-scoped variables could be read before their stored NBT was loaded into the player cache.
- Sword items generated a floating-point attack damage value where the sword attribute factory expects an integer.

## 2026.3-1.1.3.101

### Changes
- The template checker rejects raw comparison operators in definition conditions.

### Fixes
Fixed 3 bug(s).
- Generated workspaces failed to compile with `cannot find symbol` for the features loader because `common.features.yaml` was never loaded.
- Generated workspaces failed to compile with `cannot find symbol` for the dispense behavior loader because `common.dispensebehaviors.yaml` was never loaded.
- The enchantment power provider tag was not generated because the condition parser treated the raw `>` operator as a field name.

## 2026.3-1.1.2.97

### New Content
- Support for the official MCreator 2026.3.48716 release; the development-build version entry remains accepted.

### Changes
- Fabric API 0.116.18+1.21.1 and Gradle 9.9.2 for the generated workspace.
- Build and verification scripts resolve MCreator 2026.3 and Gradle 9.9.2 from the workspace instead of fixed machine paths.
- Trigger classification, procedure coverage and migration report match the current implementation.

### Fixes
Fixed 2 bug(s).
- The supported version list did not include the official 2026.3 build, so MCreator rejected the plugin.
- The procedure coverage document reported the event cancellation and event result blocks as unsupported even though both templates were implemented.

## 1.1.1.94-beta

### New Content
- Blocks with an enchanting power bonus greater than one provide the full configured power. The bonus is registered in a generated `XModEnchantmentPower` table and `EnchantmentMenuMixin` adds the extra levels while the enchanting table computes its costs.

### Fixes
- Plants with `generateFeature` were never placed in the world because the features initializer was only generated when the workspace contained a `feature` element.
- Custom creatures never spawned naturally because the spawn placement predicate required raw brightness above 8 during chunk generation, when light data is unavailable.

## 1.1.0.93-beta


### Fixes
- Special entity boat textures rendered as the magenta and black missing texture because the generated `ResourceLocation` omitted the `.png` extension.

## 1.0.8.92-beta

### Fixes
- Special entity boats ignored the uploaded entity texture because the vanilla `BoatRenderer` keeps hull textures in a map keyed by `Boat.Type` and reads it in `render`, so overriding `getTextureLocation` had no effect.
- Special entity texture paths omitted the `.png` extension expected at `textures/entity/boat/<registryname>.png` and `textures/entity/chest_boat/<registryname>.png`.

## 1.0.8.91-beta

### Fixes
- Workspaces with a special entity but no item extension with a dispense behaviour failed to compile because the mod initializer called the generated `DispenseBehaviors` loader while the initializer class was only generated through the item extension definition.

## 1.0.8.90-beta

### New Content
- Special entity (boat) element. It generates a boat entity that reuses the vanilla boat or raft model, a renderer with the uploaded entity texture, an item that places the boat with the vanilla placement rules, and a dispense behaviour. Boat and chest boat presets are supported; raft presets select the vanilla raft model through `Boat.Type.BAMBOO`.
- The item tag `minecraft:boats` or `minecraft:chest_boats` is generated for the boat item.

### Changes
- `FEATURE-PARITY.md` records full element parity with the Fabric 26.3 generator and documents the special entity implementation.
- The migration report no longer lists boats as unsupported and records the limits of the vanilla boat model approach.

## 1.0.7.89-beta

### New Content
- Key bind element: client key mappings with keyboard and mouse support, a client to server payload for press and release events, and generated procedure hooks for both actions. The mod initializers load the client and server key bind registries only when the workspace contains a key bind.
- Natural mob spawning for living entities. Custom mobs register their spawn entry through `BiomeModifications.addSpawn` with the configured spawn group, spawn weight, group sizes, restriction biomes and spawning condition.
- The `FEATURE-PARITY.md` report compares this generator with the Fabric 26.3 generator and groups the remaining gaps into three implementation tiers.
- The enchanting power block field adds the block to the `minecraft:enchantment_power_provider` block tag.

### Changes
- Plant generation biome restrictions accept biome tags as well as biome keys, matching the feature element.
- Key binds are documented as the new element type, with the added limitations recorded in the migration report.

### Fixes
- Plants with restricted biomes failed to compile because the plant template used `BiomeSelectors.byKeys`, which does not exist in the Fabric biome API.
- The enchanting power block field was silently ignored.
- The plant biome selector did not support biome tags.

## 1.0.6.88-beta

### Changes
- Changelog and migration report text contains no private local workspace, machine path or personal folder. Validation entries refer only to a test workspace.
- The migration report describes the portable Gradle wrapper and the repository layout without machine-specific paths.
- The delivery specification uses placeholders (`<project root>`, `<user home>`) instead of machine-specific absolute paths.

## 1.0.5.86-beta

### Changes
- Generated workspaces use the standard portable Gradle distribution URL (`https://services.gradle.org/distributions/gradle-9.8.0-bin.zip`) instead of a local absolute path. Offline development should pre-seed the Gradle wrapper cache instead of editing generated workspace files.
- The repository Gradle cache contains a pre-seeded wrapper distribution for the standard URL, so wrapper-based builds can run offline from this repository.

## 1.0.4.85-beta

### Changes
- The generated workspace Gradle wrapper file marks its hardcoded local distribution path as non-portable and documents how to restore the standard Gradle distribution URL. This only affects plugin development workspaces, not generated mod workspaces.

## 1.0.3.84-beta

### New Content
- Tools that stay in the crafting grid when crafting are generated again: the item points its vanilla crafting remainder at itself through a small generated accessor interface and a mixin that allows writing the final remainder field.

### Changes
- The damage on crafting checkbox is hidden for tools, because Fabric 1.21.1 makes the crafting remainder component based and the damage variant is not implemented; the migration report documents the limitation.

## 1.0.2.83-beta

### Fixes
- Variables classes did not always generate `loadClient()`, so a workspace that only used player scoped variables failed to compile the client initializer. The sync payload was registered only when world, map or player scopes existed, although player variables use the same sync message.
- Custom particles were mapped through the loader accessor, so spawning a custom particle did not resolve to the particle type constant itself.
- Tools generated crafting remainder overrides even though 1.21.1 makes the crafting remainder component based and `getCraftingRemainingItem()` final, so "stay in grid when crafting" and "damage on crafting" did not compile.
- The template checker accepted loader accessor calls on particle types.

## 1.0.1-beta

### Fixes
- Opening a GUI from a procedure, an item or a living entity used the loader-specific two-argument `openMenu(MenuProvider)` variant and an extra screen closing method, which failed to compile on Fabric.
- GUI tick procedures used a loader-specific player tick event instead of the server tick event with online player iteration.
- A zero usage count on a tool generated a loader-specific component modification even though the item was already created without a durability component and was therefore unbreakable.

## 1.0.0-beta

### New Content

#### Generator
- Pure Fabric generator for Minecraft 1.21.1 with Fabric Loader and Fabric API, built for the Java toolchain of the target MCreator release.
- Base templates: mod initializer, client initializer, access widener, mixin configuration and a shared trigger bus.
- Inherits the datapack templates and reuses the loader independent templates of the NeoForge generator.

#### Elements
- Block, item, tool, armor, tab, command, GUI, overlay, particle, potion, potion effect, game rule, attribute, achievement, advancement trim, banner pattern, damage type, enchantment, function, loot table, painting, structure, dimension, biome, feature and item extension.
- Living entity and projectile entity support including attributes, renderers and spawn eggs.
- Plant elements with growth, bonemeal, world generation, tints, render layers and plant block entities.
- Fluid elements with source and flowing fluids, liquid block, bucket item and client fluid rendering.
- Villager professions (point of interest and job site tag) and villager trades for villagers and the wandering trader.
- Recipes: crafting, smelting, blasting, smoking, campfire cooking, stone cutting, smithing and brewing (potion to potion mixes).

#### Procedures and Variables
- Procedure block coverage against the complete NeoForge 1.21.1 baseline. Blocks that cannot exist on Fabric emit an explicit marker and a neutral value instead of silently failing.
- Global variables (session, world and map scopes) with saved data persistence and client synchronisation.
- Player scoped variables through a Fabric data attachment.

#### Commands and Tags
- Fabric command argument templates using the build context argument, the source level getter and the Fabric fake player.
- Tags use `TagKey.create` with the vanilla registries.

#### Triggers
- 62 of 65 triggers generated through Fabric events, mixins and the cancellable trigger bus.
- Cancellable events: crop growth, sapling growth, dimension travel, critical hit, block break, block place, item pickup and related triggers.
- The remaining three triggers (`entity_grief`, `block_multiplace`, `village_siege`) are explicitly unsupported and documented in `MIGRATION-REPORT.md`.

### Changes
- All NeoForge specific code was replaced with Fabric equivalents; the migration report lists architecture decisions, verified behaviour and known limitations.
