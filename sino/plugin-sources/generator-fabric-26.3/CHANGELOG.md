# Changelog

## 2026.3-2.10.6.49

### Fixes
Fixed 3 bugs.
- Right-click interactions on blocks and items never reached the server, so procedures bound to the interaction triggers did not run and GUIs opened from them never appeared.
- GUI elements opened from an element or a procedure showed the player position instead of the position the GUI was opened at, so button actions ran on the wrong position.
- Blocks with a bound GUI did not pass the opening position to the client.

## 2026.3-2.10.5.37

### Fixes
Fixed 2 bugs.
- Procedures bound to the item use finish trigger failed to compile because the trigger produced no source file.
- Blocks with a block entity crashed the game on placement because the block entity type of the block was never registered.

## 2026.3-2.10.4.31

### New Content
- Blocks and plants expose the `minecraft:blocks_motion_no_leaves` and `minecraft:washed_away_by_fluids` block tags.

### Changes
- The generator targets MCreator 2026.3.49611, Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.169.0, Java 25, and Gradle 9.9.3.
- The plugin declares support for MCreator 2026.3 builds starting at 2026.3.49611.
- Recipe types are validated against the selected recipe type and result before code is generated.
- The dimension element no longer registers overworld carver replaceable block tags.
- Item use duration is emitted as the configured value in seconds without the previous zero clamp.

### Fixes
Fixed 6 bugs.
- Weather change procedures applied rain even when their condition input evaluated to false.
- "Is non-boss entity" procedures used an entity method that no longer exists in Minecraft 26.3, so generated workspaces did not compile.
- Strong redstone power procedures failed to compile because a local variable reused the name of a generated context parameter.
- Shears with an efficiency value above one broke blocks at base speed.
- Particles that relied on a sprite provider instead of a texture reference had no sprite assigned.
- GUI and overlay entity previews computed their bounds from the full configured size instead of half of it, so the preview was drawn off-center.

## 2026.3-2.10.3.7-beta

### New Content
- Block inventory procedures cover slot inspection, insertion, extraction, simulated result variants, item removal, slot clearing, stack limits, and damage handling through the vanilla `Container` interface.
- Block NBT procedures cover boolean, text, number, and item stack values through a persistent Fabric Data Attachment.
- Entity NBT procedures cover boolean, text, number, and item stack values through a separate persistent Fabric Data Attachment.
- Entity inventory procedures cover slot reads, slot writes, and inventory iteration for player inventories and entities implementing `Container`.
- Item NBT procedures cover boolean, text, and number values through `DataComponents.CUSTOM_DATA`.
- Item container procedures cover slot reads and writes through `DataComponents.CONTAINER` and `ItemContainerContents`.
- Utility procedures cover enchantment power lookup, fuel burn time, and piglin currency checks.

### Changes
- The generator targets MCreator 2026.3.44621, Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.166.2+26.3, Java 25, and Gradle 9.9.1.
- Base templates follow the Minecraft 26.3 block registration contract with `BlockBehaviour.Properties.setId(ResourceKey<Block>)` and `BuiltInRegistries.BLOCK`.
- Optional mod and client loader calls are emitted only when the corresponding generated types exist.

### Fixes
Fixed 3 bugs.
- MCreator export looked for `build/libs/modid-1.0.jar` while generated workspaces produced a mod-id archive name; both sides now use `modid`.
- Block registration called the removed private `Blocks.register` overload, so generated blocks failed to register.
- The mod initializer and client initializer referenced optional loader classes that were absent in generated workspaces, so those workspaces failed to compile.

