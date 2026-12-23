# Changelog

All notable changes to the Forge 26.3 generator are recorded in this file.

## 2026.3-1.0.118.1481

### Changes

- The generator now targets MCreator `2026.3.49611`.

### Fixes

Fixed 1 bug(s).

- New and converted workspaces fail during initial setup because the workspace is compiled before MCreator generates its base sources.

## 2026.3-1.0.117.1479

### Changes

- Plugin and generated workspace Gradle wrappers use the distribution URL without a pinned SHA-256 checksum, so mirrors serving the same Gradle distribution can be used.

## 2026.3-1.0.116.1477

### Changes

- Generated Forge workspaces use the Gradle 9.9.3 wrapper distribution and its matching wrapper scripts.

## 2026.3-1.0.115.1470

### Fixes

Fixed 1 bug(s).

- Custom paintings do not appear in generated Forge 26.3 mods.

## 2026.3-1.0.114.1468

### New Content

- Generated workspaces select their dependency source profile on their own: the official hosts are probed first, and an unreachable set falls back to the fastest reachable mirror group.
- The selected profile and how it was determined are printed in the Gradle console, and the decision is reused for thirty minutes before it is probed again.

### Changes

- The source profile can be pinned with the `mcreatorMavenMirror` or `networkProfile` Gradle property, or with the `MCREATOR_MAVEN_MIRROR` or `MCREATOR_NETWORK_PROFILE` environment variable. An unknown value fails the build and lists the accepted names.
- Dependency repositories of a generated workspace are declared through dependency resolution management with content filters, so Forge, Minecraft library and Parchment artefacts follow the selected profile.

## 2026.3-1.0.113.121

### Changes

- Keybind network initialization now occurs during mod construction.

### Fixes

Fixed 1 bug(s).

- Pressing a custom keybind after joining a world triggers a client crash.

## 2026.3-1.0.113.120

### Changes

- Existing point-of-interest types are now reused for custom villager professions that use vanilla job site blocks.

### Fixes

Fixed 1 bug(s).

- Villager professions using an existing point-of-interest block, such as a furnace, do not acquire a job site.

## 2026.3-1.0.113.118

### Changes

- Updated the generator to the stable MCreator `2026.3.48716` release, Forge `66.1.9` and Gradle `9.9.2`.
- Removed duplicate imports, added the missing nullable annotation import and corrected the closing braces in the generated mod class template.

### Fixes

Fixed 1 bug(s).

- Custom villager professions were not registered on the Forge mod bus, so villager job sites and profession assignment did not work.

## 2026.3-1.0.111.114-beta

### Changes

- Raised the Forge build target from `66.1.5` to `66.1.8` in the generator metadata, workspace base and generated workspace template.
- The plugin and generated-workspace Gradle wrappers to the public Gradle distribution URL.
- Dynamic workspace-root resolution to the wrapper scripts and redirected Gradle caches to `<workspace-root>/caches/gradle`.

### Fixes

Fixed 2 bug(s).

- Plugin and generated workspace wrappers used hardcoded Gradle distribution URLs.
- Windows workspaces ignored the configured Gradle cache directory.

## 2026.3-1.0.110.111-beta

### Fixes

Fixed 3 bug(s).

- Restored particle-provider registration to the Forge bus. Forge 66.1.5's `RegisterParticleProvidersEvent` does not implement `IModBusEvent`, so the MOD bus throws before registration.
- Removed the empty mob-effect subscriber (already fixed) and retained the corrected client extension method.
- Removed the unsupported `MenuProvider` override.

## 2026.3-1.0.109.110-beta

### Fixes

Fixed 3 bug(s).

- Moved particle-provider registration to the Forge MOD event bus so `RegisterParticleProvidersEvent` runs after particle registry objects are bound.
- Removed the empty `@EventBusSubscriber` from mob effects that only implement `initializeClient`; Forge rejects subscriber classes with no listener methods.
- Removed the unsupported `MenuProvider.shouldTriggerClientSideContainerClosingOnOpen()` override.

## 2026.3-1.0.108.109-beta

### Fixes

Fixed 3 bug(s).

- Corrected the FTL expression around `effectHolder` so `generator.map(field$potion, "effects")` is evaluated instead of emitted literally.
- The missing `mappings/effects.yaml` used by potion procedure blocks.
- `SavedDataType` to Forge's zero-argument supplier plus direct Codec/DataFixTypes constructor form.

## 2026.3-1.0.107.108-beta

### Fixes

Fixed 4 bug(s).

- Replaced the unavailable FreeMarker `effectHolder` function with a generated Java helper on the mod class; procedure generation no longer aborts and missing procedure classes are emitted again.
- Removed unsupported `event.isCanceled()` / `setCancellationResult` calls from right-click block/entity/item triggers.
- Damage-source holder lookup through `registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)`.
- Client mob-effect `extractInventory` signature.

## 2026.3-1.0.106.107-beta

### Fixes

Fixed 4 bug(s).

- Removed the nonexistent Forge 26.3 `FakePlayerFactory` from command argument generation.
- Player variable capability emission when only global variables exist.
- Replaced removed `stepOn` block override with Forge 26.3 `entityInside`.
- `IClientMobEffectExtensions.extractInventory` for Forge 26.3.

## 2026.3-1.0.105.106-beta

### Fixes

Fixed 2 bug(s).

- Moved block-inventory imports out of procedure snippets into the procedure wrapper; snippets cannot contain top-level import declarations.
- Inlined the Forge item-handler lookup to avoid duplicate helper methods when multiple inventory operations are used in one procedure.

## 2026.3-1.0.104.105-beta

### Fixes

Fixed 7 bug(s).

- Forge 26.3 block `getCloneItemStack`/`onDestroyedByPlayer` signatures.
- `SavedDataType` with the required `DataFixTypes` argument.
- Block-inventory procedure helpers use Forge `IItemHandler`/`ForgeCapabilities`.
- Custom mob-effect holder conversion and `MobEffect.initializeClient`.
- `ModList.get().isLoaded(...)` to `ModList.isLoaded(...)`.
- Tool `canPerformAction` and removed removed `setNoCombineRepair` calls.
- `FakePlayerFactory` import to command generation.

## 2026.3-1.0.103.104-beta

### Fixes

Fixed 6 bug(s).

- `getCloneItemStack` and `onDestroyedByPlayer` signatures for Forge 26.3.
- `SavedDataType` construction with the required `DataFixTypes` argument.
- A holder conversion for custom mob-effect registry objects.
- The missing `FakePlayerFactory` import to command generation.
- Mob-effect client registration imports.
- Made the Forge 26.3 cancellation template a compile-safe adapter; mutable cancellation requires a dedicated listener API.

## 2026.3-1.0.102.103-beta

### Fixes

Fixed 4 bug(s).

- Explicit Forge `Mod`/`SubscribeEvent`/`Dist` imports to trigger and element templates.
- Explicit procedure event imports for `TickEvent`, `BlockEvent`, `LivingDamageEvent`, `LivingDeathEvent`, `ShieldBlockEvent` and player events.
- Replaced the NeoForge `ICancellableEvent` cancel snippet with Forge `Cancellable`.
- Adapted item crafting-remainder generation to Forge `ItemStack`/`ItemStackTemplate`; removed the removed `setNoCombineRepair` API.

## 2026.3-1.0.101.102-beta

### Fixes

Fixed 3 bug(s).

- Restored workspace base templates for `build.gradle` and `settings.gradle`; MCreator deletes these as stale during Regenerate when they are only in `workspacebase`.
- Explicit `Identifier`, `LevelBasedPermissionSet`, `Prediction`, `SwingAnimation`, `Dist` and `Cancellable` imports to procedure generation.
- Replaced the NeoForge `ICancellableEvent` reference in `_cancel_event`.

## 2026.3-1.0.100.101-beta

### Fixes

Fixed 3 bug(s).

- `subversion: 1` so switching to this generator forces workspace base regeneration.
- Unified `build.gradle`/`settings.gradle` into `workspacebase` only, matching the Fabric 26.3 generator pattern; removed duplicate workspace base templates from `base_templates`.
- Kept workspacebase gradle files inside `<#noparse>` so Groovy `${...}` interpolations are emitted unchanged.

## 2026.3-1.0.99.100-beta

### Fixes

Fixed 1 bug(s).

- Wrapped `workspacebase/build.gradle` and `workspacebase/settings.gradle` in FreeMarker `<#noparse>`. MCreator processes workspacebase files as inline templates, so Groovy `${signPath}` was aborting generator setup and leaving the old NeoForge build file in place.

## 2026.3-1.0.98.99-beta

### Fixes

Fixed 4 bug(s).

- Explicit Forge imports for command, tab, screen, dispense, fuel, keybind and network events.
- The `clientPlayer()` helper to the base Forge mod class.
- The Forge `BonemealSource` import to generated blocks.
- Replaced the remaining `NeoForgeRegistries.FLUID_TYPES` procedure with `ForgeRegistries.FLUID_TYPES`.

## 2026.3-1.0.97.98-beta

### Fixes

Fixed 2 bug(s).

- Explicit Forge imports for item/energy/fluid capabilities, `InvWrapper`, `ItemStackHandler`, fluid types and fuel events in generated element templates.
- Removed the configuration-cache-incompatible `checkForgeSources` guard; the explicit imports are the generation fix.

## 2026.3-1.0.96.97-beta

### Fixes

Fixed 2 bug(s).

- Generated base mod classes use explicit Forge imports for `Mod`, `Dist`, `FMLEnvironment` and `FMLJavaModLoadingContext`.
- A `checkForgeSources` Gradle guard that fails with a clear message if any generated Java source still contains `net.neoforged` instead of silently producing a broken jar.

## 2026.3-1.0.95.96-beta

### Fixes

Fixed 1 bug(s).

- Wrapped the workspace `build.gradle` template in FreeMarker `<#noparse>` so Groovy `${...}` interpolations are preserved and the template can overwrite a stale NeoForge build file.

## 2026.3-1.0.94.95-beta

### Fixes

Fixed 5 bug(s).

- Workspace build/settings templates so regenerating a workspace after switching generators replaces a stale NeoForge `build.gradle`.
- The generated Minecraft dependency range to `[26.3,)`.
- The missing `cmdargs` template directory, including `_call_procedure.java.ftl`, used by command procedure arguments.
- Villager trade/profession, enchantment and function elements.
- Adapted villager professions from `DeferredHolder` to Forge `RegistryObject`.

## 2026.3-1.0.93.94-beta

### New Content

- Explicit loot table, recipe, advancement, command, item-extension, villager-trade, villager-profession, enchantment and function element definitions/templates.
- Adapted command registration and villager profession registration to Forge 26.3 APIs where possible.

### Fixes

Fixed 2 bug(s).

- Replaced the NeoForge fuel component hook with a Forge `FurnaceFuelBurnTimeEvent` template.
- Removed NeoForge-only loot modifier generation from the basic loot-table element.

## 2026.3-1.0.92.93-beta

### Changes

- Replaced the item-inventory stop stub with a Forge `ItemStackHandler` capability and item `initCapabilities` hook.

## 2026.3-1.0.91.92-beta

### Fixes

Fixed 1 bug(s).

- A registered `BiomeSource` codec for the overworld wrapper, including its original source and custom biome list. This removes the unregistered direct-holder save crash while preserving runtime injection.

## 2026.3-1.0.90.91-beta

### Fixes

Fixed 1 bug(s).

- Removed the Access Transformer path that caused the Mavenizer AT processor to fail. Runtime injection now uses `UnsafeHacks` for the final `ChunkGenerator` fields and reflection for the original BiomeSource codec.

## 2026.3-1.0.88.89-beta

### Fixes

Fixed 1 bug(s).

- Corrected the access-transformer method descriptor syntax for `BiomeSource.codec()`.

## 2026.3-1.0.87.88-beta

### Fixes

Fixed 1 bug(s).

- The overworld BiomeSource wrapper now delegates `codec()` to the original BiomeSource. This prevents world saves from trying to serialize a direct, unregistered wrapper holder while preserving the runtime injected source.

## 2026.3-1.0.86.87-beta

### Fixes

Fixed 1 bug(s).

- Rebuild `ChunkGenerator.featuresPerStep` from the wrapped BiomeSource. The vanilla lazy captures the original source, so `refreshFeaturesPerStep()` alone left custom biome features out of the index map and caused `IndexOutOfBoundsException` during biome decoration.

## 2026.3-1.0.85.86-beta

### Fixes

Fixed 1 bug(s).

- Replaced the dev-run Mixin config dependency with a Forge access transformer that makes `ChunkGenerator.biomeSource` writable, then injects the overworld `BiomeSource` wrapper directly at `ServerAboutToStartEvent`.

## 2026.3-1.0.84.85-beta

### Fixes

Fixed 1 bug(s).

- Restored the conditional `[[mixins]]` block in `mods.toml` via the `fragments.mixin` context; the previous `biomes` condition was unavailable in base-template rendering and caused `mods.toml` generation to be skipped.

## 2026.3-1.0.83.84-beta

### New Content

- A Mixin accessor for `ChunkGenerator.biomeSource` and an overworld `BiomeSource` wrapper. This injects custom biomes without the private `Preset.SourceProvider` type or access transformers.

## 2026.3-1.0.82.83-beta

### Fixes

Fixed 1 bug(s).

- Removed the Java 25 Mixin/AT path again because Forge's early-window `DummyProvider` fails before the game starts. Stable datapack rendering/tree output remains enabled.

## 2026.3-1.0.81.82-beta

### Fixes

Fixed 1 bug(s).

- Captured tree resource source/target directories at configuration time so `copyTreePlacement` works with Gradle configuration cache.

## 2026.3-1.0.80.81-beta

### Fixes

Fixed 2 bug(s).

- Custom tree placed-feature resources are now copied into both merged resource output directories after `processResources`, preventing unbound placed-feature registry failures.
- The copy task also removes the vanilla oak-sapling survival predicate from custom tree placement.

## 2026.3-1.0.79.80-beta

### Fixes

Fixed 1 bug(s).

- Removed the ASM 9.8 downgrade; Forge 66 already bundles a newer ASM. Mixin compatibility is set to the supported `JAVA_21` level, with annotation processing/refmap generation retained.

## 2026.3-1.0.78.79-beta

### Fixes

Fixed 2 bug(s).

- Restored biome-injection Mixin support with `JAVA_21` compatibility and ASM 9.8 dependencies, avoiding the Mixin 0.8.7 `JAVA_25` compatibility rejection.
- Tree placement patching so custom biome tree placed-features no longer require an oak sapling to survive on custom ground blocks.

## 2026.3-1.0.77.78-beta

### Fixes

Fixed 1 bug(s).

- A post-generation `patchNetworkJava` task that scans generated `*Message.java` classes and registers them on the `SimpleChannel`. This does not depend on MCreator's GUI/keybind template collections.

## 2026.3-1.0.76.77-beta

### Fixes

Fixed 1 bug(s).

- Keybind message packets are registered unconditionally for every generated keybind, preventing invalid generated keybind packets at runtime.

## 2026.3-1.0.75.76-beta

### Fixes

Fixed 1 bug(s).

- The network channel is now generated unconditionally and its GUI/keybind loops use the base `guis`/`keybinds` collections with safe defaults. This guarantees the generated network class is recreated after a clean regeneration.

## 2026.3-1.0.74.75-beta

### Fixes

Fixed 1 bug(s).

- Network-channel generation now checks `types.guis` and iterates `types.guis`, so regenerating after removing temporary files recreates the generated network class for menu/keybind messages.

## 2026.3-1.0.73.74-beta

### Changes

- Removed the experimental Mixin/access-transformer biome injection path because Forge 26.3's bundled Mixin/ASM does not support `JAVA_25` bytecode.
- Biomes/features now use the stable datapack `configured_feature` / `placed_feature` / `forge:biome_modifier` path.
- Removed generated Mixin, AT, refmap and manifest configuration.

## 2026.3-1.0.72.73-beta

### Fixes

Fixed 2 bug(s).

- Mixin annotation processor and refmap generation to the workspace build; the mixin config now declares its refmap.
- Kept the dev-run `-Dmixin.config` argument as a fallback.

## 2026.3-1.0.71.72-beta

### Fixes

Fixed 2 bug(s).

- Feature biome modifiers now write to `data/<modid>/forge/biome_modifier` instead of the NeoForge directory path.
- Features without explicit restriction biomes now default to `#minecraft:is_overworld` using the Forge biome modifier format.

## 2026.3-1.0.70.71-beta

### Fixes

Fixed 1 bug(s).

- Mixin configuration is now passed through the ForgeGradle `minecraft.runs.configureEach` JVM arguments, covering dev client/server runs that do not use the jar manifest.

## 2026.3-1.0.69.70-beta

### Fixes

Fixed 1 bug(s).

- The generated workspace passes `-Dmixin.config=<config>` to `runClient`/`runServer`, so mixin configs are active in ForgeGradle development runs even when the run uses class directories rather than the built jar manifest.

## 2026.3-1.0.68.69-beta

### Fixes

Fixed 1 bug(s).

- Forge 26.3 discovers mixin configs from the jar manifest, not only `mods.toml`. The generated jar now sets `MixinConfigs` from any `*.mixins.json` resource.

## 2026.3-1.0.67.68-beta

### Fixes

Fixed 1 bug(s).

- `mixin.fragment.yaml`, `mixin.json.ftl` and the `[[mixins]]` mods.toml entry, so the restored biome source/preset mixins are actually loaded at runtime.

## 2026.3-1.0.66.67-beta

### Fixes

Fixed 3 bug(s).

- Restored biome source injection mixins with Forge access transformers, enabling custom biomes to participate in overworld/nether noise presets.
- The generated `META-INF/accesstransformer.cfg` and enabled `useDefaultAccessTransformer()` in the workspace build.
- Tree decorator and dimension POI listeners to use the mod bus.

## 2026.3-1.0.65.66-beta

### Fixes

Fixed 1 bug(s).

- Dimension teleporter POI registration now subscribes to the Forge mod bus. `RegisterEvent` is a mod-bus event; the previous game-bus listener never ran, leaving `poi` null when creating a portal.

## 2026.3-1.0.64.65-beta

### Fixes

Fixed 1 bug(s).

- Tree decorator `RegisterEvent` listeners now subscribe to the Forge mod bus, so generated tree-decorator types register and the biome tree feature loads.

## 2026.3-1.0.63.64-beta

### Fixes

Fixed 1 bug(s).

- Mod-constructor registry conditions now use `types.attributes`, `types.gamerules`, `types.potions`, `types.potioneffects`, `types.particles` and `types.base_features`, matching the collections MCreator actually exposes in the mod template.

## 2026.3-1.0.62.63-beta

### Fixes

Fixed 1 bug(s).

- Deferred registries are registered from the mod constructor: attributes, gamerules, potions, mob effects, particle types and feature types. This prevents unbound `Holder` access during Forge attribute registration.

## 2026.3-1.0.61.62-beta

### Fixes

Fixed 4 bug(s).

- Custom armor animation overrides to subclass `HumanoidModel` with a `HumanoidRenderState` signature and correct constructor argument order.
- Removed biome mixin generation that required private `SourceProvider` access.
- Removed the unsupported honey-bottle component event from mob effects.
- Attribute registration and `Holder` conversion for attributes and potion effects.

## 2026.3-1.0.60.61-beta

### Fixes

Fixed 5 bug(s).

- Removed generated biome mixin classes that depended on private `SourceProvider` access.
- Removed the unsupported NeoForge honey-bottle component hook from mob effects.
- Forge attribute registration and holder conversion.
- Potion `MobEffectInstance` holder conversion.
- Removed the invalid custom-armor `setupAnim` anonymous subclass; animation delegation will be reintroduced separately.

## 2026.3-1.0.59.60-beta

### Fixes

Fixed 2 bug(s).

- Corrected `RegistryObject` generic arity in attribute, feature, gamerule, particle, potion and villager templates.
- Armor animation delegation is retained while armor materials are upgraded by the post-generation task.

## 2026.3-1.0.58.59-beta

### New Content

- Element definitions and templates for biomes, dimensions, features, structures, potions, mob effects, particles, attributes and gamerules are included.
- Custom Java armor-model animation delegation in `HumanoidModel#setupAnim`.

### Changes

- Copied the datapack-backed biome/dimension/feature/structure JSON definitions and the Forge-side Java templates.
- Removed copied `DeferredHolder`/`@EventBusSubscriber` usage in favor of Forge `RegistryObject` and `@Mod.EventBusSubscriber`.

## 2026.3-1.0.57.58-beta

### Fixes

Fixed 1 bug(s).

- Per-piece armor equipment JSON files are generated directly by separate JSON templates (one file per enabled piece) instead of relying on the marker build task. The armor Java template remains stable and is upgraded after generation by `patchArmorJava`.

## 2026.3-1.0.56.57-beta

### Fixes

Fixed 1 bug(s).

- Armor generation now uses the stable single-material FTL template. A post-generation `patchArmorJava` task upgrades generated armor classes to per-piece equipment assets before compilation, so custom textures do not break MCreator's armor element generation.

## 2026.3-1.0.55.56-beta

### Fixes

Fixed 1 bug(s).

- Armor texture selection moved out of the armor FTL templates into a small marker plus `copyArmorEquipmentTextures` build task. This keeps armor Java generation intact while creating per-piece equipment assets for helmet, chestplate, leggings and boots.

## 2026.3-1.0.54.55-beta

### Fixes

Fixed 1 bug(s).

- Custom armor Java classes could be missing from generated mods.

## 2026.3-1.0.53.54-beta

### Fixes

Fixed 1 bug(s).

- Armor now has separate equipment assets per enabled piece without using template variables. Helmet custom textures no longer replace the chestplate/boots humanoid texture, and each piece binds to its matching equipment asset.

## 2026.3-1.0.52.53-beta

### Fixes

Fixed 1 bug(s).

- Restored the stable armor Java template and removed per-piece template variables that caused armor elements to fail code generation. Custom helmet model textures are applied through the single equipment asset; custom model textures are copied into the equipment texture folder.

## 2026.3-1.0.51.52-beta

### Fixes

Fixed 1 bug(s).

- Custom armor model textures now flow through per-piece Forge equipment assets. Each armor piece has its own `ArmorMaterial`/equipment asset, custom model textures are copied into `textures/entity/equipment/humanoid`, and custom model textures are used instead of the fallback "From armor" texture.

## 2026.3-1.0.50.51-beta

### New Content

- The complete `aitasks` template set, enabling MCreator AI task blocks (wander, attack, avoid, follow, doors, swim, panic, look, etc.) for living entities.
- Forge `java_models` configuration and `copy_models` / `copy_model_animations` source-setup tasks, so MCreator Java model elements generate `client.model` classes and animation classes.
- The Java model layer registry template now triggers through `hasJavaModels()`.

## 2026.3-1.0.49.50-beta

### Fixes

Fixed 1 bug(s).

- Hanging signs now use `HangingSignBlockEntity` and a typed `BlockEntityType<HangingSignBlockEntity>` instead of plain `SignBlockEntity`. This makes the client open `HangingSignEditScreen` and use the 16x16 `hanging_signs` texture path correctly.

## 2026.3-1.0.48.49-beta

### Fixes

Fixed 1 bug(s).

- Hanging-sign GUI textures are now copied to both `assets/minecraft/textures/gui/hanging_signs` and `assets/minecraft/textures/gui/signs`. The generated hanging sign block entity is a plain `SignBlockEntity`, so the game may open `SignEditScreen` and request the normal `signs` path.

## 2026.3-1.0.47.48-beta

### Fixes

Fixed 1 bug(s).

- `copySignGuiTextures` now captures its source and target `File` instances at configuration time. This makes the task compatible with Gradle's configuration cache while still copying sign GUI textures after `processResources`.

## 2026.3-1.0.46.47-beta

### Fixes

Fixed 1 bug(s).

- A post-`processResources` sign texture copy task targeting the actual ForgeGradle `build/sourceSets/main/assets` output. Both `textures/gui/signs` and `textures/gui/hanging_signs` are mirrored into `assets/minecraft`, which `SignEditScreen` and `HangingSignEditScreen` require.

## 2026.3-1.0.45.46-beta

### Fixes

Fixed 2 bug(s).

- Block-entity GUIs now bind their slots to the block entity's Forge `IItemHandler` capability instead of creating a new `ItemStackHandler`, so stored items survive closing and reopening the GUI.
- Sign editor textures are copied into `assets/minecraft/textures/gui/signs` and `assets/minecraft/textures/gui/hanging_signs`, matching `SignEditScreen` and `HangingSignEditScreen` hard-coded namespace paths.

## 2026.3-1.0.44.45-beta

### Fixes

Fixed 1 bug(s).

- Wood type names are now emitted without the `modid:` prefix. Forge 26.3 uses the wood type name directly in the sign GUI texture path, so the namespace prefix caused `Non [a-z0-9/._-] character in path of location` and disconnected the client when editing a sign.

## 2026.3-1.0.43.44-beta

### Fixes

Fixed 1 bug(s).

- Corrected the Forge 26.3 spawner schema again: each `spawners` array entry is a `SpawnerData` with `type`, `count`, and `weight` at the same level. `count` is an `IntProvider` constant or a `minecraft:uniform` object when min/max differ. This replaces the invalid `data` wrapper from 1.0.42.43.

## 2026.3-1.0.42.43-beta

### Fixes

Fixed 1 bug(s).

- Entity spawn biome modifiers now emit the Forge 26.3 weighted-list JSON shape: a `spawners` array containing `data` and `weight` objects. This prevents registry loading failures and corrupted data-pack errors when creating or opening a world.

## 2026.3-1.0.41.42-beta

### Fixes

Fixed 1 bug(s).

- The mod constructor now registers the GUI menu `DeferredRegister` and initializes the shared network channel when `types.guis` is present, preventing a missing generated menu registry object during client setup.

## 2026.3-1.0.40.41-beta

### Fixes

Fixed 1 bug(s).

- Event subscriber annotations now select the correct Forge bus. Entity renderers, entity registration, creative tabs, key mappings, sign renderers and model layers use `Bus.FORGE`; client setup classes continue to use `Bus.MOD`. This prevents `BusGroup "modBus..." requires IModBusEvent` crashes during client startup.

## 2026.3-1.0.39.40-beta

### Fixes

Fixed 1 bug(s).

- Removed the generated `DistExecutor` client branch from `MenuStateUpdateMessage`; Forge 26.3 does not expose `net.minecraftforge.fml.DistExecutor`. Menu-state packets now update the server-side sender menu.

## 2026.3-1.0.37.38-beta

### New Content

- GUI menu-state packets now update the client menu and screen accessor on the client side.
- Server-side menu state continues to update through the sender's open menu.

### Changes

- Plugin version raised to `2026.3-1.0.37.38-beta`.

## 2026.3-1.0.36.37-beta

### Fixes

Fixed 1 bug(s).

- GUI menu-state packets now pass `ServerPlayer` directly to `PacketDistributor.PLAYER.with` instead of a supplier.

## 2026.3-1.0.35.36-beta

### Changes

- The validator now rejects removed Forge APIs (`RenderGuiEvent`, `EventPriority`, `ItemStacksResourceHandler`, `getEnchantmentLevel`) in generator resources.
- Plugin version raised to `2026.3-1.0.35.36-beta`.

## 2026.3-1.0.34.35-beta

### Changes

- Missing keybind-style template messages passed generation without an error.
- Plugin version raised to `2026.3-1.0.34.35-beta`.

## 2026.3-1.0.33.34-beta

### New Content

- Forge `MenuStateUpdateMessage` over the shared `SimpleChannel`.
- GUI text field, checkbox and slider state synchronization between client and server menus.

### Changes

- Plugin version raised to `2026.3-1.0.33.34-beta`.

## 2026.3-1.0.32.33-beta

### Fixes

Fixed 1 bug(s).

- The keybind message template now includes `procedures.java.ftl` from the template root, so keybind message classes are generated.

## 2026.3-1.0.31.32-beta

### Changes

- The generator validator now rejects NeoForge references (`net.neoforged`, `neoforge:`, `NeoForgeMod`, `CommonHooks`) in generator YAML and FreeMarker resources.
- Plugin version raised to `2026.3-1.0.31.32-beta`.

## 2026.3-1.0.30.31-beta

### Fixes

Fixed 1 bug(s).

- Overlay classes now register a client setup hook so their static layer registration is guaranteed to execute.

## 2026.3-1.0.29.30-beta

### New Content

- Screen-target overlays now register through Forge `ScreenEvent.Render.Post` instead of rendering as HUD overlays.
- HUD overlays continue to use `AddGuiOverlayLayersEvent` and `ForgeLayer`.

### Changes

- Plugin version raised to `2026.3-1.0.29.30-beta`.

## 2026.3-1.0.28.29-beta

### Fixes

Fixed 2 bug(s).

- HUD overlays now register through Forge `AddGuiOverlayLayersEvent` and `ForgeLayer`; removed the removed `RenderGuiEvent`/`EventPriority` APIs.
- GUI/keybind network generation now keys off the actual `guis` collection, fixing missing generated network classes when a GUI exists without a keybind.

## 2026.3-1.0.27.28-beta

### Changes

- Living entity GUI inventories now use Forge `ItemStackHandler` and `IItemHandler`.
- Entity equipment wrappers no longer depend on NeoForge combined resource handlers.
- Plugin version raised to `2026.3-1.0.27.28-beta`.

## 2026.3-1.0.26.27-beta

### Fixes

Fixed 3 bug(s).

- Overlays now use fully qualified Forge `RenderGuiEvent` and `EventPriority` names.
- Plant crop growth now uses Forge `ForgeHooks.onCropsGrowPre` / `onCropsGrowPost`.
- Projectile knockback enchantment lookup now uses `EnchantmentHelper.getItemEnchantmentLevel`.

## 2026.3-1.0.25.26-beta

### New Content

- Forge `SimpleChannel` GUI button, slider and slot messages.
- Server-side GUI button/slider procedures now execute from the received packet.
- Slot change/take/quick-craft messages for GUI slot procedures.

### Changes

- Plugin version raised to `2026.3-1.0.25.26-beta`.

## 2026.3-1.0.24.25-beta

### New Content

- Custom armor model translucency using a translucent `RenderTypes` render type.
- Helmet, chestplate, leggings and boots custom models can select the translucent render type independently.

### Changes

- Plugin version raised to `2026.3-1.0.24.25-beta`.

## 2026.3-1.0.23.24-beta

### New Content

- Forge `ItemStackHandler`-backed GUI slots.
- `SlotItemHandler` custom slot registration and basic quick-move handling.
- Player inventory slots for container-bound GUIs.

### Changes

- GUI menus use a Forge `IItemHandler` instead of NeoForge resource handlers.
- Plugin version raised to `2026.3-1.0.23.24-beta`.

## 2026.3-1.0.22.23-beta

### New Content

- Forge `RegisterKeyMappingsEvent` keybind registration.
- Keybind press/release procedures synchronized through a Forge `SimpleChannel`.
- Keybind category support and client tick handling.

### Changes

- Plugin version raised to `2026.3-1.0.22.23-beta`.

## 2026.3-1.0.21.22-beta

### Fixes

Fixed 1 bug(s).

- Sign block entity types are created through static factory methods, removing the Java self-reference error in the generated `SIGN` and `HANGING_SIGN` initializers.

## 2026.3-1.0.20.21-beta

### New Content

- Basic GUI menu and screen generation for Forge 26.3.
- Forge `IForgeMenuType` menu registration and `MenuScreens` client registration.
- Basic background, image, label, button, checkbox, text field and slider screen rendering.
- Client-side menu state updates without NeoForge payload networking.

### Changes

- GUI container generation now uses a minimal Forge `AbstractContainerMenu` without custom slot item handlers.
- Plugin version raised to `2026.3-1.0.20.21-beta`.

## 2026.3-1.0.19.20-beta

### New Content

- Basic HUD and screen overlays using Forge `RenderGuiEvent` and `ScreenEvent`.
- Overlay image, sprite, label, item and entity-model components.
- Overlay display conditions, priority and screen-target selection.

### Changes

- Plugin version raised to `2026.3-1.0.19.20-beta`.

## 2026.3-1.0.18.19-beta

### Fixes

Fixed 1 bug(s).

- The generated model registry no longer renders an undefined `javamodels` sequence when only a special entity model layer exists.

## 2026.3-1.0.17.18-beta

### New Content

- Basic boat/raft special entity generation.
- Special entity model layer registration and renderers.
- `BoatItem` item registration for special entities.
- Dispense behavior and entity/item tags for special entities.

### Changes

- Plugin version raised to `2026.3-1.0.17.18-beta`.

## 2026.3-1.0.16.17-beta

### New Content

- Basic projectile entity generation using the 26.3 `AbstractArrow` implementation.
- Projectile item rendering, custom projectile renderer generation, hit procedures and shoot helpers.
- Projectile registration through the shared Forge entity registry.

### Changes

- Plugin version raised to `2026.3-1.0.16.17-beta`.

## 2026.3-1.0.15.16-beta

### New Content

- Basic living entity generation with Forge `EntityType`, attributes, spawn placement and renderers.
- Entity registration and client renderer registration for living entities.
- Living entity spawn eggs and Forge `forge:add_spawns` biome modifiers.
- Living entity sound, animation, AI base and attribute generation inherited from the 26.3 template set.

### Changes

- Living entity water behavior uses `ForgeMod.WATER_TYPE` / `ForgeMod.SWIM_SPEED`.
- Poison immunity uses the vanilla `DamageTypes.MAGIC` damage type.
- Plugin version raised to `2026.3-1.0.15.16-beta`.

## 2026.3-1.0.14.15-beta

### New Content

- Basic custom armor model support through Forge `IClientItemExtensions` and `HumanoidModel`.
- Helmet, chestplate, leggings and boots can use their configured MCreator model parts while retaining the equipment asset texture.

### Changes

- Plugin version raised to `2026.3-1.0.14.15-beta`.

## 2026.3-1.0.13.14-beta

### New Content

- Advanced block base support for stairs, slabs, fences, walls, fence gates, trapdoors, doors, panes, leaves, end rods, pressure plates, buttons, signs and hanging signs.
- Forge-native sign support with custom sign `BlockEntityType` registration, ticking and sign renderers.
- Forge-native `DeferredSoundType` material for custom block and plant sound events.
- Sign item generation now uses `StandingAndWallBlockItem` and `HangingSignItem`.

### Changes

- Wood types use the public 26.3 `WoodType` constructor instead of the removed registry helper.
- Wall sign and wall hanging sign blocks are registered alongside their standing variants.
- Plugin version raised to `2026.3-1.0.13.14-beta`.

## 2026.3-1.0.12.13-beta

### Changes

- The workspace `processResources` task now always runs so its generated texture copies are refreshed even when the regular resource inputs are unchanged.
- Plugin version raised to `2026.3-1.0.12.13-beta`.

## 2026.3-1.0.11.12-beta

### Changes

- The workspace resource-copy task now resolves the processed resource directory through the main source set output instead of assuming `build/resources/main`.
- Plugin version raised to `2026.3-1.0.11.12-beta`.

### Fixes

Fixed 1 bug(s).

- Fluid item textures and equipment armor textures are now copied into the ForgeGradle `build/sourceSets/main` resource output used by the client.

## 2026.3-1.0.10.11-beta

### Changes

- The workspace `processResources` resource-copy logic captures the output directory at configuration time and uses file-system operations at execution time.
- Plugin version raised to `2026.3-1.0.10.11-beta`.

### Fixes

Fixed 1 bug(s).

- The resource-copy task is now compatible with Gradle configuration cache.

## 2026.3-1.0.9.10-beta

### Changes

- Fluid resource generation now writes an item-atlas texture marker for each generated bucket.
- The workspace resource task copies the marked fluid still texture and its animation metadata into `textures/item`.
- The workspace resource task migrates legacy `textures/models/armor` files into the equipment humanoid and leggings folders.
- Plugin version raised to `2026.3-1.0.9.10-beta`.

### Fixes

Fixed 2 bug(s).

- Fluid buckets now resolve their fluid still texture from the item atlas instead of rendering a missing purple/black texture.
- Armor equipment assets now resolve generated layer textures even when the workspace still has legacy armor texture paths.

## 2026.3-1.0.8.9-beta

### Changes

- Plugin version raised to `2026.3-1.0.8.9-beta`.

### Fixes

Fixed 1 bug(s).

- The generated fluid model registry now uses the fully qualified `ModelEvent.BakeFluidModels` type, so the import formatter no longer emits an unresolved nested-class import.

## 2026.3-1.0.7.8-beta

### New Content

- Forge fluid model registration through `BakeFluidModels`, with still and flowing materials for custom fluids.
- Dynamic Forge fluid-container item models for fluid buckets.
- Equipment asset armor textures using `humanoid` and `humanoid_leggings` layer files.
- Shears attack speed attributes when a non-default attack speed is configured.

### Changes

- Armor textures are now written to `textures/entity/equipment/humanoid`; the workspace copies them into `humanoid_leggings` during resource processing.
- Fluid bucket item models now point to the generated dynamic fluid-container model.
- Plugin version raised to `2026.3-1.0.7.8-beta`.

### Fixes

Fixed 3 bug(s).

- Custom fluid blocks no longer render with missing purple/black textures.
- Fluid buckets now use the fluid-container model instead of the empty bucket model.
- Armor equipment assets now resolve the generated layer textures instead of missing texture paths.

## 2026.3-1.0.6.7-beta

### Changes

- Plugin version raised to `2026.3-1.0.6.7-beta`.

### Fixes

Fixed 1 bug(s).

- The fluid type template now closes the generated class after the protected `move` override was removed.

## 2026.3-1.0.5.6-beta

### Changes

- Fluid types no longer override `FluidType#move`; fluid movement uses Forge defaults.
- Generated workspaces do not use access transformer fragments.
- The Forge workspace base no longer enables default access-transformer processing.
- Plugin version raised to `2026.3-1.0.5.6-beta`.

### Fixes

Fixed 1 bug(s).

- Generated fluid types no longer call the protected `LivingEntity#travelInWater` method, fixing the compile failure.

## 2026.3-1.0.4.5-beta

### New Content

- Basic plant element support with plant block, block entity, configured/placed generation JSON and wood type templates.
- Tool element support for pickaxes, axes, shovels, hoes and swords.
- Armor element support for helmets, chestplates, leggings and boots with equipment assets.
- Block entity support with Forge `IItemHandler` inventory capabilities.
- Block entity energy support with Forge `EnergyStorage` and `IEnergyStorage`.
- Block entity fluid tank support with Forge `FluidTank` and `IFluidHandler`.
- Fluid element support with source/flowing registration, fluid block and bucket.
- Generated access transformer support for fluid movement hooks.

### Changes

- Block entity registration now uses `ForgeRegistries.BLOCK_ENTITY_TYPES` and `BlockEntityType` with a block set.
- Fluid registration now uses `ForgeRegistries.FLUIDS` and `ForgeRegistries.FLUID_TYPES`.
- Fluid types now register client extensions through Forge `FluidType#initializeClient`.
- Fluid bucket item models use standard vanilla item models; dynamic fluid-container rendering is not implemented.
- Plugin version raised to `2026.3-1.0.4.5-beta`.

## 2026.3-1.0.3.4-beta

### New Content

- `world_send_chat` and `entity_send_chat` procedure templates, so chat output procedures generate real code.

### Changes

- Plugin metadata description now identifies the plugin only as a Forge 26.3 generator for MCreator; credits list MCreator, Pylo and Forge.
- Plugin version raised to `2026.3-1.0.3.4-beta`.

### Fixes

Fixed 2 bug(s).

- Block items with special information now use the generated block item class, so tooltip text is displayed.
- The `player_right_click_block` trigger can now produce an observable chat message through the `world_send_chat` procedure template.

## 2026.3-1.0.2.3-beta

### Changes

- The Forge workspace base now applies the `java` plugin before `base.archivesName` is configured.
- The NeoForge-specific `MCREATOR_JVM_OPTIONS` run configuration was removed because ForgeGradle 7 does not expose the `jvmArgument` DSL.

### Fixes

Fixed 2 bug(s).

- Workspace creation no longer fails with `Could not get unknown property 'base'`.
- Workspace creation no longer fails with `Could not get unknown property 'java'` or a missing `JavaPluginExtension`.

## 2026.3-1.0.1.2-beta

### New Content

- Generator plugin scaffold with Forge 26.3 plugin metadata and a ForgeGradle 7 workspace base.
- `forge-26.3` generator directory with a datapack-only import and Forge-specific import formatting.
- Basic block, basic item, block item and custom creative tab registration for Forge `DeferredRegister` and `RegistryObject`.
- Procedure element with a Forge-compatible event parameter.
- `player_right_click_block` trigger using Forge `PlayerInteractEvent.RightClickBlock`.

### Changes

- Plugin version raised to `2026.3-1.0.1.2-beta`.
- Generator build output is written to `build/dist/generator-forge-26.3.zip`.
