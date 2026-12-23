# Trigger Classification (Fabric 1.21.1)

Baseline: the 65 triggers of `neoforge-1.21.1`. Tiers: **1 No mixin, trivial**, **2 Mixin, simple**, **3 Mixin, moderate**, **4 Hard or impossible**. Status `Implemented` = the Fabric hook matches the trigger semantics, `Implemented (approximate)` = generated with a documented semantic difference, `Unsupported` = no template is shipped.

| # | Trigger | NeoForge event | Fabric approach | Tier | Status | Notes |
|---|---|---|---|---|---|---|
| 1 | `minecraft_world_loaded` | LevelEvent.Load | ServerLifecycleEvents.SERVER_STARTED | 1 | Implemented (approximate) | Fires once when the server starts; the `world` dependency is the overworld, not each level. |
| 2 | `minecraft_world_unloaded` | LevelEvent.Unload | ServerLifecycleEvents.SERVER_STOPPED | 1 | Implemented (approximate) | Fires once when the server stops. |
| 3 | `mod_load` | FMLCommonSetupEvent | ModInitializer class initialization | 1 | Implemented | Runs during common mod initialization. |
| 4 | `mod_clientload` | FMLClientSetupEvent | ClientModInitializer, guarded by `EnvType.CLIENT` | 1 | Implemented | Runs only on the physical client. |
| 5 | `mod_serverload` | FMLDedicatedServerSetupEvent | ServerLifecycleEvents.SERVER_STARTING | 1 | Implemented | Runs when the integrated or dedicated server starts. |
| 6 | `block_break` | BlockEvent.BreakEvent | PlayerBlockBreakEvents.AFTER | 1 | Implemented (approximate) | Fires after the block is broken; cancellation is not supported. |
| 7 | `entity_dies` | LivingDeathEvent | ServerLivingEntityEvents.AFTER_DEATH | 1 | Implemented (approximate) | Fires after death; cancellation is not supported. |
| 8 | `entity_attacked` | LivingIncomingDamageEvent | ServerLivingEntityEvents.ALLOW_DAMAGE | 1 | Implemented | Fires before damage is applied and can deny it. |
| 9 | `entity_pre_hurt` | LivingDamageEvent.Pre | ServerLivingEntityEvents.ALLOW_DAMAGE | 1 | Implemented (approximate) | Uses the same hook as `entity_attacked`; `amount` is pre-mitigation and there is no separate post-mitigation event. |
| 10 | `entity_blocks` | LivingShieldBlockEvent | `LivingEntityMixin#hurt` + `isDamageSourceBlocked` | 2 | Implemented (approximate) | Both `originalblockedamount` and `blockedamount` report the incoming amount before shield reduction. |
| 11 | `player_right_click_block` | PlayerInteractEvent.RightClickBlock | UseBlockCallback.EVENT | 1 | Implemented | |
| 12 | `player_right_click_item` | PlayerInteractEvent.RightClickItem | UseItemCallback.EVENT | 1 | Implemented | |
| 13 | `player_right_click_entity` | PlayerInteractEvent.EntityInteract | UseEntityCallback.EVENT | 1 | Implemented | |
| 14 | `player_left_click_block` | PlayerInteractEvent.LeftClickBlock | AttackBlockCallback.EVENT | 1 | Implemented | |
| 15 | `bonemeal_used` | BonemealEvent | UseBlockCallback.EVENT + `BonemealableBlock` check | 1 | Implemented (approximate) | Derived from the block interaction callback; Fabric has no dedicated bone meal event. |
| 16 | `bucket_filled` | PlayerInteractEvent.RightClickItem | UseItemCallback.EVENT + bucket check | 1 | Implemented (approximate) | Fires whenever a bucket is used, not only when fluid is collected successfully. |
| 17 | `chat_sent` | ServerChatEvent | ServerMessageEvents.CHAT_MESSAGE | 1 | Implemented | |
| 18 | `player_log_in` | PlayerEvent.PlayerLoggedInEvent | ServerPlayConnectionEvents.JOIN | 1 | Implemented | |
| 19 | `player_log_out` | PlayerEvent.PlayerLoggedOutEvent | ServerPlayConnectionEvents.DISCONNECT | 1 | Implemented | |
| 20 | `player_respawn` | PlayerEvent.PlayerRespawnEvent | ServerPlayerEvents.AFTER_RESPAWN | 1 | Implemented (approximate) | `endconquered` is always reported as false. |
| 21 | `player_ticks` | PlayerTickEvent.Post | ServerTickEvents.END_SERVER_TICK + player loop | 1 | Implemented | One procedure call per online player per server tick. |
| 22 | `entity_ticks` | EntityTickEvent.Pre | ServerTickEvents.END_WORLD_TICK + `getAllEntities()` loop | 1 | Implemented (approximate) | Iterates all loaded entities once per level tick; there is no pre-tick ordering. |
| 23 | `world_ticks` | LevelTickEvent.Post | ServerTickEvents.END_WORLD_TICK | 1 | Implemented | |
| 24 | `entity_joins_world` | EntityJoinLevelEvent | ServerEntityEvents.ENTITY_LOAD | 1 | Implemented | |
| 25 | `entity_spawns` | EntityJoinLevelEvent | ServerEntityEvents.ENTITY_LOAD | 1 | Implemented (approximate) | Also fires for entities loaded from disk; the spawn reason is not exposed. |
| 26 | `block_place` | BlockEvent.EntityPlaceEvent | `BlockItemMixin#place` at RETURN | 2 | Implemented (approximate) | Fires after placement and only when the placement succeeded; cancellation is not supported. |
| 27 | `item_crafted` | PlayerEvent.ItemCraftedEvent | `ResultSlotMixin#onTake` at RETURN | 2 | Implemented | |
| 28 | `item_smelted` | PlayerEvent.ItemSmeltedEvent | `FurnaceResultSlotMixin#onTake` at RETURN | 2 | Implemented | |
| 29 | `item_destroyed` | PlayerDestroyItemEvent | `ItemStackMixin#hurtAndBreak` | 2 | Implemented | |
| 30 | `player_completes_advancement` | AdvancementEvent.AdvancementEarnEvent | `PlayerAdvancementsMixin#award` at RETURN | 2 | Implemented | Fires only when the award call returns true. |
| 31 | `command_executed` | CommandEvent | `CommandManagerMixin#performCommand` at HEAD | 2 | Implemented (approximate) | Fires before the command executes; no command result or exception data is available. |
| 32 | `entity_change_equipment` | LivingEquipmentChangeEvent | ServerEntityEvents.EQUIPMENT_CHANGE | 1 | Implemented | |
| 33 | `entity_healed` | LivingHealEvent | `LivingEntityMixin#heal` at RETURN | 2 | Implemented | |
| 34 | `entity_falls` | LivingFallEvent | `LivingEntityMixin#causeFallDamage` at HEAD | 2 | Implemented | |
| 35 | `entity_jumps` | LivingEvent.LivingJumpEvent | `LivingEntityMixin#jumpFromGround` at HEAD | 2 | Implemented | |
| 36 | `entity_struck_by_lightning` | EntityStruckByLightningEvent | `EntityThunderMixin` | 2 | Implemented | |
| 37 | `entity_tamed` | AnimalTameEvent | `TamableAnimalMixin#tame` at RETURN | 2 | Implemented (approximate) | Fires after every tame attempt, including failed attempts. |
| 38 | `entity_switch_hand` | LivingSwapItemsEvent.Hands | `LivingEntityMixin#setItemInHand` at HEAD | 2 | Implemented (approximate) | Also fires when the off hand is changed by code other than a normal hand swap. |
| 39 | `entity_sets_attack_target` | LivingChangeTargetEvent | `MobMixin#setTarget` | 2 | Implemented | |
| 40 | `entity_uses_totem` | LivingUseTotemEvent | `LivingEntityMixin#checkTotemDeathProtection` at RETURN | 2 | Implemented (approximate) | Fires for every death-protection check, including checks that do not consume a totem. |
| 41 | `player_in_bed` | CanPlayerSleepEvent | `PlayerSleepMixin#startSleepInBed` at RETURN | 2 | Implemented | Fires only when the bed interaction succeeds. |
| 42 | `player_wakes_up` | PlayerWakeUpEvent | `PlayerEventsMixin#stopSleepInBed` at HEAD | 2 | Implemented | |
| 43 | `player_fishes_item` | ItemFishedEvent | `FishingHookMixin#retrieve` at HEAD | 2 | Implemented | |
| 44 | `player_use_hoe` | BlockEvent.BlockToolModificationEvent | `HoeItemMixin#useOn` at HEAD | 2 | Implemented (approximate) | Fires on hoe use before the block interaction result is known. |
| 45 | `player_useitem_start` | LivingEntityUseItemEvent.Start | `LivingEntityMixin#startUsingItem` at HEAD | 2 | Implemented | |
| 46 | `player_useitem_stop` | LivingEntityUseItemEvent.Stop | `LivingEntityMixin#stopUsingItem` at HEAD | 2 | Implemented | |
| 47 | `player_useitem_finish` | LivingEntityUseItemEvent.Finish | `LivingEntityMixin#completeUsingItem` at HEAD | 2 | Implemented | |
| 48 | `player_xp_change` | PlayerXpEvent.XpChange | `PlayerEventsMixin#giveExperiencePoints` at HEAD | 2 | Implemented | |
| 49 | `player_xp_level_change` | PlayerXpEvent.LevelChange | `PlayerEventsMixin#giveExperienceLevels` at HEAD | 2 | Implemented | |
| 50 | `entity_dropxp` | LivingExperienceDropEvent | `LivingEntityMixin#dropExperience` at HEAD | 2 | Implemented (approximate) | Both amounts are reported as zero because the reward is computed after the hook. |
| 51 | `entity_pickupxp` | PlayerXpEvent.PickupXp | `ExperienceOrbMixin#playerTouch` | 2 | Implemented | |
| 52 | `entity_item_pickup` | ItemEntityPickupEvent.Pre | `ItemEntityMixin#playerTouch` at RETURN | 2 | Implemented | Fires after the stack is removed and captures the picked-up stack. |
| 53 | `gem_dropped` | ItemTossEvent | `PlayerEventsMixin#drop` at RETURN | 2 | Implemented | |
| 54 | `gem_expired` | ItemExpireEvent | `ItemEntityMixin#tick` at RETURN | 2 | Implemented | |
| 55 | `explosion_occurs` | ExplosionEvent.Detonate | `ExplosionMixin#finalizeExplosion` at HEAD | 2 | Implemented (approximate) | Fires before the explosion affects blocks and entities; no affected-block list is exposed. |
| 56 | `farmland_trampled` | BlockEvent.FarmlandTrampleEvent | `FarmBlockMixin#fallOn` | 2 | Implemented | |
| 57 | `crop_attempts_growth` | CropGrowEvent.Pre | `CropGrowthMixin#growCrops` | 3 | Implemented (approximate) | Cancellation is supported; forcing growth (ALLOW) behaves like DEFAULT. |
| 58 | `sapling_glow` | BlockGrowFeatureEvent | `SaplingGrowthMixin#advanceTree` | 3 | Implemented (approximate) | Fires only when a tree feature is about to grow; cancellation is supported. |
| 59 | `entity_travels_to_dimension` | EntityTravelToDimensionEvent | `EntityDimensionMixin` + `ServerPlayerDimensionMixin` before `changeDimension` | 3 | Implemented (approximate) | The `dimension` dependency is the current dimension, not the target; denying skips travel. |
| 60 | `player_left_click_air` | PlayerInteractEvent.LeftClickEmpty | `MinecraftAttackMixin#startAttack` | 3 | Implemented (approximate) | Client thread only; cannot cancel the client action and does not notify the server. |
| 61 | `player_right_click_empty_hand` | PlayerInteractEvent.RightClickEmpty | `MinecraftUseItemMixin#startUseItem` + hand filter | 3 | Implemented (approximate) | Client thread only; same limitation as `player_left_click_air`. |
| 62 | `player_critical_hit` | CriticalHitEvent | `PlayerCriticalMixin#attack` | 3 | Implemented (approximate) | Reports the vanilla critical flag; denying cancels the attack, forcing a critical hit is not supported. |
| 63 | `entity_grief` | EntityMobGriefingEvent | No generic hook | 4 | Unsupported | Per-behaviour mixins would be required. |
| 64 | `block_multiplace` | BlockEvent.EntityMultiPlaceEvent | No template | 4 | Unsupported | Multi-block placement has no stable Fabric hook. |
| 65 | `village_siege` | VillageSiegeEvent | No stable hook | 4 | Unsupported | The village siege AI state machine has no stable injection point. |

Counts: 62 of 65 triggers are generated; 3 are explicitly unsupported. The unsupported triggers have no template, so procedures using them are not generated and will not compile. Each approximation is also recorded in `MIGRATION-REPORT.md`.
