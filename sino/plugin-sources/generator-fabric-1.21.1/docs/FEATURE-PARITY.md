# Feature Parity Report

This report compares the Fabric 1.21.1 generator with the Fabric 26.3 generator that is bundled with the
target MCreator release. It lists the remaining feature gaps, groups them by implementation risk and records
the tier 1 work that is shipped with this release.

Reference packs used for the audit:

- `generator-fabric-26.3-2026.3` (official Fabric generator for MCreator 2026.3, Minecraft 1.21.11).
- `generator-1.21.1` (the base `neoforge-1.21.1` and `datapack-1.21.1` generators imported by this generator).
- `Fabric-Generator-MCreator-1.21.8-2026.1-2.6.1` (community Fabric generator, used to check Fabric specific
  implementations that already exist for a nearby Minecraft version).

## Coverage Snapshot

| Area | Fabric 1.21.1 | Fabric 26.3 | Status |
| --- | --- | --- | --- |
| Element definitions | 37 | 37 | Full parity. `keybind` and `specialentity` are added by this release. |
| Procedure templates | 562 | 484 files | No procedure block is missing. The 26.3 tree is smaller because shared support templates live once under `utils/`; this generator keeps the 1.21.1 layout with root level templates plus `utils/` duplicates. |
| Trigger templates | 62 | 65 | Three triggers are documented as unsupported: `entity_grief`, `block_multiplace`, `village_siege`. |
| Parsed templates | 766 | - | `CheckTemplates`: 0 failures. |
| YAML definitions | 55 | - | `ValidateYaml`: 0 failures. |

The definition files of an imported generator are not merged into the importing generator, so every element type
that should appear in the workspace must be shipped locally. This is why the element definition list is the first
place to look for missing features, not the inherited template tree.

## Tier 1 - Portable With Native APIs (Delivered)

These items do not need a mixin or an access widener and use native Fabric 1.21.1 APIs.

### Key bindings (`keybind` element)

- `keybind.definition.yaml` declares the message class, the client init class and the server init class.
- `templates/keybind.java.ftl` emits a `CustomPacketPayload` record with two integer fields (`eventType` and
  `pressedms`) and a `pressAction` method. The action guards chunk loading with
  `world.getChunkSource().hasChunk(...)` before running the press or release procedure.
- `templates/elementinits/keybindings.java.ftl` creates the client `KeyMapping` constants, registers them with
  `KeyBindingHelper.registerKeyBinding`, sends the payload with `ClientPlayNetworking.send` and consumes clicks
  from `ClientTickEvents.END_CLIENT_TICK` while no screen is open.
- `templates/elementinits/keybindings_server.java.ftl` registers the payload with `PayloadTypeRegistry.playC2S()`
  and `ServerPlayNetworking.registerGlobalReceiver`.
- Key values use the GLFW constants (`GLFW.GLFW_KEY_*` and `GLFW.GLFW_MOUSE_BUTTON_*` for mouse bindings) through
  the inherited `keybuttons` mapping. `mod.java.ftl` calls the server loader and `mod_client.java.ftl` calls the
  client loader only when the workspace contains a key bind.

### Natural mob spawning

`livingentity.java.ftl` now emits a `GENERATE_BIOMES` predicate built from `restrictionBiomes` (biome keys or
biome tags) and calls `BiomeModifications.addSpawn(...)` in `init()` with the configured spawn group, weight and
group sizes. Spawning conditions are attached as an additional predicate. `MobCategory.MISC` is skipped because
the Fabric biome API refuses to add spawn entries for it.

Previously only `SpawnPlacements.register(...)` was emitted, so custom mobs never entered biome spawn lists even
though the workspace exposes spawn weight, group size and restriction biome fields.

The generic creature spawn predicate also checks `MobSpawnType.ignoresLightRequirements(reason)` before testing
the raw brightness, matching the vanilla animal spawn rule. Without this check a CREATURE mob could never pass
the spawn placement test during chunk generation, because light data is not available yet at that stage.

### Plant biome restrictions

`plant.java.ftl` emitted `BiomeSelectors.byKeys(...)`, which does not exist in the Fabric biome API. The template
now uses `includeByKey(...)` for biome keys and `tag(...)` for biome tags, matching the feature template. This
fixes a compile failure for plants that restrict their generation biomes.

Feature initializers are now generated for every workspace through the generator's `base_templates`. Previously the
`elementinits/features.java.ftl` template was declared only by `feature.definition.yaml`, so a workspace that
contained only a plant with `generateFeature` received the configured and placed feature JSON files but no
`XModFeatures` class and no `BiomeModifications.addFeature` call. Such plants generated no world feature at all.

### Enchanting power

Blocks with `enchantPowerBonus > 0` are added to the `minecraft:enchantment_power_provider` block tag by the
block definition. Values greater than one are registered in a generated `XModEnchantmentPower` table and the
`EnchantmentMenuMixin` adds the extra power while the enchanting table computes its costs, so a block can provide
more than one level of enchanting power.

### Special entities (`specialentity` element)

Minecraft 1.21.1 cannot extend `Boat.Type`, so the element does not add a new boat variant. Instead it generates a
concrete entity that extends `Boat` (or `ChestBoat` for chest variants) and reuses the vanilla boat or raft model:

- `specialentity.java.ftl` extends `Boat` or `ChestBoat`, uses the vanilla entity constructors, sets
  `Boat.Type.BAMBOO` for raft presets so the vanilla raft model is selected, returns the generated item from
  `getDropItem()`, and exposes the optional tick and player-collision procedures.
- `specialentity_renderer.java.ftl` renders the vanilla `BoatModel`, `ChestBoatModel`, `RaftModel` or
  `ChestRaftModel` directly with the uploaded entity texture, reproducing the vanilla hull transform, damage
  tilt, bubble angle, water patch and `setupAnim` call. Wrapping `BoatRenderer` is not enough: it stores the
  texture in a per variant map built from `Boat.Type` and `render` reads that map, so overriding
  `getTextureLocation` never changes the hull texture. MCreator copies the uploaded texture to
  `textures/entity/boat/<registryname>.png` or `textures/entity/chest_boat/<registryname>.png`, which is the
  path the renderer uses.
- `specialentity_item.java.ftl` copies the vanilla `BoatItem` placement logic (POV hit result, entity collision
  check, `noCollision` test, server-side spawn, game event and stack consumption) and spawns the generated entity.
- The dispense behaviour is an inline `DefaultDispenseItemBehavior` mirroring the vanilla boat dispense behaviour,
  because `BoatDispenseItemBehavior` can only spawn vanilla boats. The item tag is `minecraft:boats` for regular
  and `minecraft:chest_boats` for chest variants.
- Item textures are selected with the standard item texture selector, so the generated item model points at the
  existing `textures/item` asset.

## Tier 2 - Mixin Or Additional Assets

These items are feasible but need a mixin, an access widener entry or additional model and texture assets.

- **Sign and hanging sign block models.** The 26.3 generator inherits dedicated sign state and model JSON
  templates from its NeoForge pack. This generator falls back to the generic block state and particle model
  templates, so signs have wrong models and hanging signs are incomplete. Porting the JSON templates plus the
  wood type access widener is the main work.
- **Enchanting power greater than one.** Implementing values above one requires the `EnchantmentMenu` injection
  that the 26.3 generator uses to scale the enchantment list, plus an access widener for
  `EnchantmentMenu#getEnchantmentList`.
- **Dungeon spawning (`spawnInDungeons`).** Requires the `MonsterRoomFeature.randomEntityId` access transformer
  and a data map equivalent; the field is currently ignored.
- **Shears and fishing behaviour.** The 26.3 tool support uses a `SheepMixin` for shears drops and a
  `shouldStopFishing` access widener. Vanilla 1.21.1 has no Fabric event for these paths.
- **Shield blocking model and animation.** Damage blocking works, but the item is rendered as a plain handheld
  item. A vanilla style shield needs a `builtin/entity` model, a shield special renderer and a dedicated texture
  layout.
- **Custom GUI item rendering.** Per item GUI textures rely on the NeoForge model loader; a Fabric replacement
  needs a custom item renderer or a generated GUI texture atlas.
- **Loot modifiers.** Datapack style loot modifiers can be approximated with Fabric `LootTableEvents.MODIFY`, but
  the element model for global loot modifiers is loader specific and needs a dedicated design.

## Tier 3 - High Risk Or Not Reproducible On 1.21.1

- **Data driven item models and equipment assets.** The 1.21.2+ equipment asset system, the 1.21.4+ item model
  definitions and the 1.21.11 trim palettes are client resource formats that do not exist in 1.21.1. Their
  templates are version bound and are not ported.
- **Custom armor rendering.** Custom armor models are generated through Fabric `ArmorRenderer`, including
  model-layer registration and per-part textures. Extra armor layers, glow, translucency and piglin neutral
  behaviour are not generated.
- **OBJ and custom item models.** NeoForge model loaders have no Fabric counterpart in 1.21.1.
- **Dynamic fluid buckets.** Without the NeoForge `fluid_container` model loader, buckets fall back to the
  vanilla bucket icon.
- **Brewing with arbitrary items.** The 1.21.1 brewing builder requires a potion as input; item based brewing
  recipes are rejected by vanilla and are emitted as a marker comment instead.
- **Dimension timelines and skyboxes.** These are 1.21.11 dimension features with no 1.21.1 equivalent.
- **Three unsupported triggers.** `entity_grief`, `block_multiplace` and `village_siege` have no stable Fabric
  or vanilla hook; they are documented in the migration report and their procedures are not generated.

## Intentional Replacements (Not Gaps)

The following 26.3 files are absent because the 1.21.1 generator uses native code registries instead of the
newer data driven systems. They are not missing features:

- `elementinits/flammable.json`, `transformables.json`, `compostable*` and `fuels*` are replaced by
  `FlammableBlockRegistry`, `CompostingChanceRegistry` and `FuelRegistry` calls.
- `potion/potion_recipe.json` is replaced by the Fabric `FabricBrewingRecipeRegistryBuilder` registration.
- The 26.3 shared `utils/` procedure support templates are duplicated at the root of this generator's
  `procedures/` tree.
- `json/model_item*.json.ftl` and the `items/` asset templates belong to the 1.21.4+ item model system.

## Verification

- `tools/check-templates.ps1`: 771 templates parsed, 0 failures.
- YAML validation: 55 definitions loaded, 0 failures.
- Static checks cover template includes, loader-only APIs, menu calls, particle accessors and generated
  workspace wrapper portability.
- Generated workspaces target Java 25 and Fabric API 0.116.19. Resource-level behaviour such as models,
  textures and language keys still requires client-side testing.
