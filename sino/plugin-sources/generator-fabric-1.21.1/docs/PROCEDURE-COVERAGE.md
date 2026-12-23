# Procedure Block Coverage Matrix (Fabric 1.21.1)

Baseline: 561 procedure templates from `neoforge-1.21.1`, plus the Fabric-only helper `utils/block_inventory/set_item.java.ftl`, for 562 shipped templates. Statuses: Adapted, Adapted (port batch), Unsupported.

| Template | Status | Implementation |
|---|---|---|
| _call_procedure.java.ftl | Adapted | existing Fabric implementation |
| _cancel_event.java.ftl | Adapted | sets `${JavaModName}Triggers.eventResult = false` for the custom trigger bus |
| _event_parameter_set.java.ftl | Unsupported | Fabric events cannot mutate an already-dispatched event parameter |
| _print.java.ftl | Adapted | existing Fabric implementation |
| _procedure_retval.java.ftl | Adapted | existing Fabric implementation |
| _return.java.ftl | Adapted | existing Fabric implementation |
| _set_event_result.java.ftl | Adapted | maps DENY to false and other results to true on `${JavaModName}Triggers.eventResult` |
| action_result_type.java.ftl | Adapted | existing Fabric implementation |
| advancement_isequalto.java.ftl | Adapted | existing Fabric implementation |
| block_add.java.ftl | Adapted | existing Fabric implementation |
| block_energy_can_extract.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_can_receive.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_check_extract.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_check_receive.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_extract.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_get_max.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_get.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_energy_receive.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| block_fluid_to_bucket.java.ftl | Adapted | existing Fabric implementation |
| block_fluidtank_check_drain.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_check_fill.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_drain.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_fill.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_get_max.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_get.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_fluidtank_tanks.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| block_inv_can_insert.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_clear_slot.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_damage_item.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_extract_items_get_result.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_extract_items.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_get_amount_inslot.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_get_item_inslot.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_get_slot_count.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_get_slot_stack_limit.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_insert_items_get_result.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_insert_items.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_remove_items.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_inv_set_items.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| block_is_fertilizable.java.ftl | Adapted | existing Fabric implementation |
| block_is_fluid_source.java.ftl | Adapted | existing Fabric implementation |
| block_is_fluid.java.ftl | Adapted | existing Fabric implementation |
| block_is_tagged_in.java.ftl | Adapted | existing Fabric implementation |
| block_is_valid_position.java.ftl | Adapted | existing Fabric implementation |
| block_is_waterloggable.java.ftl | Adapted | existing Fabric implementation |
| block_nbt_itemstack_get.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_itemstack_set.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_logic_get.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_logic_set.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_num_get.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_num_set.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_text_get.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_nbt_text_set.java.ftl | Unsupported | custom block entity data uses the NeoForge persistent data API |
| block_notify.java.ftl | Adapted | existing Fabric implementation |
| block_play_break_effect.java.ftl | Adapted | existing Fabric implementation |
| block_random_from_tag.java.ftl | Adapted | existing Fabric implementation |
| block_registry_name.java.ftl | Adapted | existing Fabric implementation |
| block_remove_drop.java.ftl | Adapted | existing Fabric implementation |
| block_remove_with_particles.java.ftl | Adapted | existing Fabric implementation |
| block_remove.java.ftl | Adapted | existing Fabric implementation |
| block_replace.java.ftl | Adapted | existing Fabric implementation |
| block_schedule_tick.java.ftl | Adapted | existing Fabric implementation |
| block_set_boolean_property.java.ftl | Adapted | existing Fabric implementation |
| block_set_direction.java.ftl | Adapted | existing Fabric implementation |
| block_set_enum_property.java.ftl | Adapted | existing Fabric implementation |
| block_set_integer_property.java.ftl | Adapted | existing Fabric implementation |
| block_simulate_right_click.java.ftl | Adapted | existing Fabric implementation |
| blockat_enchant_power_bonus.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| blockat_hardness.java.ftl | Adapted | existing Fabric implementation |
| blockat_is_side_solid.java.ftl | Adapted | existing Fabric implementation |
| blockat_is_solid.java.ftl | Adapted | existing Fabric implementation |
| blockat_lightlevel.java.ftl | Adapted | existing Fabric implementation |
| blockat_opacity.java.ftl | Adapted | existing Fabric implementation |
| blockitem_to_mcitem.java.ftl | Adapted | existing Fabric implementation |
| blockstate_from_deps.java.ftl | Adapted | existing Fabric implementation |
| blockstate_get_boolean_property.java.ftl | Adapted | existing Fabric implementation |
| blockstate_get_direction.java.ftl | Adapted | existing Fabric implementation |
| blockstate_get_enum_property.java.ftl | Adapted | existing Fabric implementation |
| blockstate_get_integer_property.java.ftl | Adapted | existing Fabric implementation |
| blockstate_with_boolean_property.java.ftl | Adapted | existing Fabric implementation |
| blockstate_with_direction.java.ftl | Adapted | existing Fabric implementation |
| blockstate_with_enum_property.java.ftl | Adapted | existing Fabric implementation |
| blockstate_with_integer_property.java.ftl | Adapted | existing Fabric implementation |
| compare_blockstates.java.ftl | Adapted | existing Fabric implementation |
| compare_dimensionids.java.ftl | Adapted | existing Fabric implementation |
| compare_directions.java.ftl | Adapted | existing Fabric implementation |
| compare_entities.java.ftl | Adapted | existing Fabric implementation |
| compare_mcblocks.java.ftl | Adapted | existing Fabric implementation |
| compare_mcitems_oredictionary.java.ftl | Adapted | existing Fabric implementation |
| compare_mcitems.java.ftl | Adapted | existing Fabric implementation |
| console_log.java.ftl | Adapted | existing Fabric implementation |
| copy_mcitem.java.ftl | Adapted | existing Fabric implementation |
| damagesource_from_type_cause_directcause.java.ftl | Adapted | existing Fabric implementation |
| damagesource_from_type_cause.java.ftl | Adapted | existing Fabric implementation |
| damagesource_from_type.java.ftl | Adapted | existing Fabric implementation |
| damagesource_get_direct_entity.java.ftl | Adapted | existing Fabric implementation |
| damagesource_get_entity.java.ftl | Adapted | existing Fabric implementation |
| damagesource_get_exhaustion.java.ftl | Adapted | existing Fabric implementation |
| damagesource_is_cause_creative.java.ftl | Adapted | existing Fabric implementation |
| damagesource_is_indirect.java.ftl | Adapted | existing Fabric implementation |
| damagesource_is_tagged_in.java.ftl | Adapted | existing Fabric implementation |
| damagesource_isequalto.java.ftl | Adapted | existing Fabric implementation |
| damagesource_scales_with_difficulty.java.ftl | Adapted | existing Fabric implementation |
| deal_damage.java.ftl | Adapted | existing Fabric implementation |
| direction_compare_axes.java.ftl | Adapted | existing Fabric implementation |
| direction_foreach_horizontal.java.ftl | Adapted | existing Fabric implementation |
| direction_foreach.java.ftl | Adapted | existing Fabric implementation |
| direction_iterator.java.ftl | Adapted | existing Fabric implementation |
| direction_offset_x.java.ftl | Adapted | existing Fabric implementation |
| direction_offset_y.java.ftl | Adapted | existing Fabric implementation |
| direction_offset_z.java.ftl | Adapted | existing Fabric implementation |
| direction_opposite.java.ftl | Adapted | existing Fabric implementation |
| direction_random.java.ftl | Adapted | existing Fabric implementation |
| direction_rotated_clockwise.java.ftl | Adapted | existing Fabric implementation |
| direction_rotated_counterclockwise.java.ftl | Adapted | existing Fabric implementation |
| empty_itemstack.java.ftl | Adapted | existing Fabric implementation |
| entity_add_achievement.java.ftl | Adapted | existing Fabric implementation |
| entity_add_exhaustion.java.ftl | Adapted | existing Fabric implementation |
| entity_add_item.java.ftl | Adapted | existing Fabric implementation |
| entity_add_modifier.java.ftl | Adapted | existing Fabric implementation |
| entity_add_potion_advanced.java.ftl | Adapted | existing Fabric implementation |
| entity_add_potion.java.ftl | Adapted | existing Fabric implementation |
| entity_add_recipe.java.ftl | Adapted | existing Fabric implementation |
| entity_add_xp_level.java.ftl | Adapted | existing Fabric implementation |
| entity_add_xp.java.ftl | Adapted | existing Fabric implementation |
| entity_allow_building.java.ftl | Adapted | existing Fabric implementation |
| entity_allow_flying.java.ftl | Adapted | existing Fabric implementation |
| entity_armor_value.java.ftl | Adapted | existing Fabric implementation |
| entity_attackcooldown_reset.java.ftl | Adapted | existing Fabric implementation |
| entity_attackcooldown.java.ftl | Adapted | existing Fabric implementation |
| entity_canusecommand.java.ftl | Adapted | existing Fabric implementation |
| entity_check_creature_type.java.ftl | Adapted | existing Fabric implementation |
| entity_check_main_hand.java.ftl | Adapted | existing Fabric implementation |
| entity_checkgamemode.java.ftl | Adapted | existing Fabric implementation |
| entity_clear_inventory.java.ftl | Adapted | existing Fabric implementation |
| entity_clearpotions.java.ftl | Adapted | existing Fabric implementation |
| entity_close_gui.java.ftl | Adapted | existing Fabric implementation |
| entity_create.java.ftl | Adapted | existing Fabric implementation |
| entity_data_integer_get.java.ftl | Adapted | existing Fabric implementation |
| entity_data_integer_set.java.ftl | Adapted | existing Fabric implementation |
| entity_data_logic_get.java.ftl | Adapted | existing Fabric implementation |
| entity_data_logic_set.java.ftl | Adapted | existing Fabric implementation |
| entity_data_string_get.java.ftl | Adapted | existing Fabric implementation |
| entity_data_string_set.java.ftl | Adapted | existing Fabric implementation |
| entity_despawn.java.ftl | Adapted | existing Fabric implementation |
| entity_dimension_id.java.ftl | Adapted | existing Fabric implementation |
| entity_direction_value.java.ftl | Adapted | existing Fabric implementation |
| entity_direction.java.ftl | Adapted | existing Fabric implementation |
| entity_disable_damage.java.ftl | Adapted | existing Fabric implementation |
| entity_execute_command_result.java.ftl | Adapted | existing Fabric implementation |
| entity_execute_command.java.ftl | Adapted | existing Fabric implementation |
| entity_extinguish.java.ftl | Adapted | existing Fabric implementation |
| entity_eyepos.java.ftl | Adapted | existing Fabric implementation |
| entity_foodlevel.java.ftl | Adapted | existing Fabric implementation |
| entity_forceplayerattack.java.ftl | Adapted | existing Fabric implementation |
| entity_get_absorption.java.ftl | Adapted | existing Fabric implementation |
| entity_get_armor_slot_item.java.ftl | Adapted | existing Fabric implementation |
| entity_get_attribute_base_value.java.ftl | Adapted | existing Fabric implementation |
| entity_get_attribute_value.java.ftl | Adapted | existing Fabric implementation |
| entity_get_controlling_passenger.java.ftl | Adapted | existing Fabric implementation |
| entity_get_fall.java.ftl | Adapted | existing Fabric implementation |
| entity_get_fire_ticks.java.ftl | Adapted | existing Fabric implementation |
| entity_get_first_passenger.java.ftl | Adapted | existing Fabric implementation |
| entity_get_fly_speed.java.ftl | Adapted | existing Fabric implementation |
| entity_get_from_uuid.java.ftl | Adapted | existing Fabric implementation |
| entity_get_id.java.ftl | Adapted | existing Fabric implementation |
| entity_get_oxygen.java.ftl | Adapted | existing Fabric implementation |
| entity_get_percent_frozen.java.ftl | Adapted | existing Fabric implementation |
| entity_get_root_vehicle.java.ftl | Adapted | existing Fabric implementation |
| entity_get_saturation.java.ftl | Adapted | existing Fabric implementation |
| entity_get_scoreboard_score.java.ftl | Adapted | existing Fabric implementation |
| entity_get_shootpower.java.ftl | Adapted | existing Fabric implementation |
| entity_get_slot.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| entity_get_spawn_x.java.ftl | Adapted | existing Fabric implementation |
| entity_get_spawn_y.java.ftl | Adapted | existing Fabric implementation |
| entity_get_spawn_z.java.ftl | Adapted | existing Fabric implementation |
| entity_get_stepheight.java.ftl | Adapted | existing Fabric implementation |
| entity_get_tickcount.java.ftl | Adapted | existing Fabric implementation |
| entity_get_ticks_frozen.java.ftl | Adapted | existing Fabric implementation |
| entity_get_use_item_ticks.java.ftl | Adapted | existing Fabric implementation |
| entity_get_use_item.java.ftl | Adapted | existing Fabric implementation |
| entity_get_uuid.java.ftl | Adapted | existing Fabric implementation |
| entity_get_walk_speed.java.ftl | Adapted | existing Fabric implementation |
| entity_getowner.java.ftl | Adapted | existing Fabric implementation |
| entity_getridingentity.java.ftl | Adapted | existing Fabric implementation |
| entity_gettargetentity.java.ftl | Adapted | existing Fabric implementation |
| entity_has_achievement.java.ftl | Adapted | existing Fabric implementation |
| entity_has_attribute.java.ftl | Adapted | existing Fabric implementation |
| entity_has_item_inventory.java.ftl | Adapted | existing Fabric implementation |
| entity_has_line_of_sight.java.ftl | Adapted | existing Fabric implementation |
| entity_has_modifier.java.ftl | Adapted | existing Fabric implementation |
| entity_has_nogravity.java.ftl | Adapted | existing Fabric implementation |
| entity_has_recipe.java.ftl | Adapted | existing Fabric implementation |
| entity_has_screen_open.java.ftl | Adapted | existing Fabric implementation |
| entity_haspotioneffect.java.ftl | Adapted | existing Fabric implementation |
| entity_health_max.java.ftl | Adapted | existing Fabric implementation |
| entity_health.java.ftl | Adapted | existing Fabric implementation |
| entity_inventory_foreach.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| entity_invulnerabletime.java.ftl | Adapted | existing Fabric implementation |
| entity_is_attack_swinging.java.ftl | Adapted | existing Fabric implementation |
| entity_is_attackable.java.ftl | Adapted | existing Fabric implementation |
| entity_is_elytra_flying.java.ftl | Adapted | existing Fabric implementation |
| entity_is_glowing.java.ftl | Adapted | existing Fabric implementation |
| entity_is_moving.java.ftl | Adapted | existing Fabric implementation |
| entity_is_swimming.java.ftl | Adapted | existing Fabric implementation |
| entity_is_tagged_in.java.ftl | Adapted | existing Fabric implementation |
| entity_is_underwater.java.ftl | Adapted | existing Fabric implementation |
| entity_isaggressive.java.ftl | Adapted | existing Fabric implementation |
| entity_isalive.java.ftl | Adapted | existing Fabric implementation |
| entity_isbeingridden.java.ftl | Adapted | existing Fabric implementation |
| entity_isblocking.java.ftl | Adapted | existing Fabric implementation |
| entity_isburning.java.ftl | Adapted | existing Fabric implementation |
| entity_ischild.java.ftl | Adapted | existing Fabric implementation |
| entity_iscreative.java.ftl | Adapted | existing Fabric implementation |
| entity_isimmunetoexplosions.java.ftl | Adapted | existing Fabric implementation |
| entity_isimmunetofire.java.ftl | Adapted | existing Fabric implementation |
| entity_isinlava.java.ftl | Adapted | existing Fabric implementation |
| entity_isinvisible.java.ftl | Adapted | existing Fabric implementation |
| entity_isinvulnerable.java.ftl | Adapted | existing Fabric implementation |
| entity_isinwall.java.ftl | Adapted | existing Fabric implementation |
| entity_isinwater_orbubblecolumn.java.ftl | Adapted | existing Fabric implementation |
| entity_isinwater.java.ftl | Adapted | existing Fabric implementation |
| entity_isinwaterrain_orbubblecolumn.java.ftl | Adapted | existing Fabric implementation |
| entity_isleashed.java.ftl | Adapted | existing Fabric implementation |
| entity_isnonboss.java.ftl | Adapted | existing Fabric implementation |
| entity_isonground.java.ftl | Adapted | existing Fabric implementation |
| entity_isriding.java.ftl | Adapted | existing Fabric implementation |
| entity_issleeping.java.ftl | Adapted | existing Fabric implementation |
| entity_issneaking.java.ftl | Adapted | existing Fabric implementation |
| entity_issprinting.java.ftl | Adapted | existing Fabric implementation |
| entity_istamed_by.java.ftl | Adapted | existing Fabric implementation |
| entity_istamed.java.ftl | Adapted | existing Fabric implementation |
| entity_iteminhand.java.ftl | Adapted | existing Fabric implementation |
| entity_iteminoffhand.java.ftl | Adapted | existing Fabric implementation |
| entity_look_angle_x.java.ftl | Adapted | existing Fabric implementation |
| entity_look_angle_y.java.ftl | Adapted | existing Fabric implementation |
| entity_look_angle_z.java.ftl | Adapted | existing Fabric implementation |
| entity_look_angle.java.ftl | Adapted | existing Fabric implementation |
| entity_look_face.java.ftl | Adapted | existing Fabric implementation |
| entity_looking_at_block.java.ftl | Adapted | existing Fabric implementation |
| entity_lookpos_x.java.ftl | Adapted | existing Fabric implementation |
| entity_lookpos_y.java.ftl | Adapted | existing Fabric implementation |
| entity_lookpos_z.java.ftl | Adapted | existing Fabric implementation |
| entity_lookpos.java.ftl | Adapted | existing Fabric implementation |
| entity_loot_table_foreach.java.ftl | Adapted | existing Fabric implementation |
| entity_makeride.java.ftl | Adapted | existing Fabric implementation |
| entity_makestopriding.java.ftl | Adapted | existing Fabric implementation |
| entity_maketamed.java.ftl | Adapted | existing Fabric implementation |
| entity_name.java.ftl | Adapted | existing Fabric implementation |
| entity_nbt_itemstack_get.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_itemstack_set.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_logic_get.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_logic_set.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_num_get.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_num_set.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_text_get.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_nbt_text_set.java.ftl | Unsupported | custom entity data uses the NeoForge persistent data API |
| entity_open_gui.java.ftl | Adapted | existing Fabric implementation |
| entity_override_fall.java.ftl | Adapted | existing Fabric implementation |
| entity_passengers_direct_foreach.java.ftl | Adapted | existing Fabric implementation |
| entity_passengers_indirect_foreach.java.ftl | Adapted | existing Fabric implementation |
| entity_pathfind_to.java.ftl | Adapted | existing Fabric implementation |
| entity_pitch.java.ftl | Adapted | existing Fabric implementation |
| entity_pos_x.java.ftl | Adapted | existing Fabric implementation |
| entity_pos_y.java.ftl | Adapted | existing Fabric implementation |
| entity_pos_z.java.ftl | Adapted | existing Fabric implementation |
| entity_pos.java.ftl | Adapted | existing Fabric implementation |
| entity_potioneffectlevel.java.ftl | Adapted | existing Fabric implementation |
| entity_potioneffectremaining.java.ftl | Adapted | existing Fabric implementation |
| entity_push.java.ftl | Adapted | existing Fabric implementation |
| entity_registry_name.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_achievement.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_item.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_modifier.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_recipe.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_specific_potion_effect.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_xp_level.java.ftl | Adapted | existing Fabric implementation |
| entity_remove_xp.java.ftl | Adapted | existing Fabric implementation |
| entity_rotate_to_face.java.ftl | Adapted | existing Fabric implementation |
| entity_run_function.java.ftl | Adapted | existing Fabric implementation |
| entity_send_chat.java.ftl | Adapted | existing Fabric implementation |
| entity_set_armor_slot_item.java.ftl | Adapted | existing Fabric implementation |
| entity_set_attribute_base_value.java.ftl | Adapted | existing Fabric implementation |
| entity_set_display_name.java.ftl | Adapted | existing Fabric implementation |
| entity_set_fire.java.ftl | Adapted | existing Fabric implementation |
| entity_set_flying.java.ftl | Adapted | existing Fabric implementation |
| entity_set_foodlevel.java.ftl | Adapted | existing Fabric implementation |
| entity_set_gamemode.java.ftl | Adapted | existing Fabric implementation |
| entity_set_health.java.ftl | Adapted | existing Fabric implementation |
| entity_set_invisible.java.ftl | Adapted | existing Fabric implementation |
| entity_set_invulnerabletime.java.ftl | Adapted | existing Fabric implementation |
| entity_set_mainhand_item.java.ftl | Adapted | existing Fabric implementation |
| entity_set_movement.java.ftl | Adapted | existing Fabric implementation |
| entity_set_nogravity.java.ftl | Adapted | existing Fabric implementation |
| entity_set_offhand_item.java.ftl | Adapted | existing Fabric implementation |
| entity_set_oxygen.java.ftl | Adapted | existing Fabric implementation |
| entity_set_rotation.java.ftl | Adapted | existing Fabric implementation |
| entity_set_saturation.java.ftl | Adapted | existing Fabric implementation |
| entity_set_scoreboard_score.java.ftl | Adapted | existing Fabric implementation |
| entity_set_slot.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| entity_set_sneaking.java.ftl | Adapted | existing Fabric implementation |
| entity_set_spawn.java.ftl | Adapted | existing Fabric implementation |
| entity_set_sprinting.java.ftl | Adapted | existing Fabric implementation |
| entity_set_stepheight.java.ftl | Adapted | existing Fabric implementation |
| entity_set_target.java.ftl | Adapted | existing Fabric implementation |
| entity_set_ticks_frozen.java.ftl | Adapted | existing Fabric implementation |
| entity_setinweb.java.ftl | Adapted | existing Fabric implementation |
| entity_size_height.java.ftl | Adapted | existing Fabric implementation |
| entity_size_width.java.ftl | Adapted | existing Fabric implementation |
| entity_stop_navigation.java.ftl | Adapted | existing Fabric implementation |
| entity_submerged_height.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| entity_swing_mainhand.java.ftl | Adapted | existing Fabric implementation |
| entity_swing_offhand.java.ftl | Adapted | existing Fabric implementation |
| entity_switch_dimension.java.ftl | Adapted | existing Fabric implementation |
| entity_vel_x.java.ftl | Adapted | existing Fabric implementation |
| entity_vel_y.java.ftl | Adapted | existing Fabric implementation |
| entity_vel_z.java.ftl | Adapted | existing Fabric implementation |
| entity_vel.java.ftl | Adapted | existing Fabric implementation |
| entity_xp_until_next_level.java.ftl | Adapted | existing Fabric implementation |
| entity_xplevel.java.ftl | Adapted | existing Fabric implementation |
| execute_command_result.java.ftl | Adapted | existing Fabric implementation |
| execute_command.java.ftl | Adapted | existing Fabric implementation |
| explode.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_blockpos_x.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_blockpos_y.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_blockpos_z.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_blockstate.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_entities_foreach.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_entity.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_itemstack.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_logic.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_message.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_number.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_resource_location.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameter_string.java.ftl | Adapted | existing Fabric implementation |
| get_command_parameters.java.ftl | Adapted | existing Fabric implementation |
| get_dimensionid.java.ftl | Adapted | existing Fabric implementation |
| get_entity_from_id.java.ftl | Adapted | existing Fabric implementation |
| get_localized_text.java.ftl | Adapted | existing Fabric implementation |
| gui_clear_slot.java.ftl | Adapted | existing Fabric implementation |
| gui_damage_item.java.ftl | Adapted | existing Fabric implementation |
| gui_get_amount_inslot.java.ftl | Adapted | existing Fabric implementation |
| gui_get_item_inslot.java.ftl | Adapted | existing Fabric implementation |
| gui_get_text_textfield.java.ftl | Adapted | existing Fabric implementation |
| gui_get_value_checkbox.java.ftl | Adapted | existing Fabric implementation |
| gui_get_value_slider.java.ftl | Adapted | existing Fabric implementation |
| gui_remove_items.java.ftl | Adapted | existing Fabric implementation |
| gui_set_checkbox.java.ftl | Adapted | existing Fabric implementation |
| gui_set_items.java.ftl | Adapted | existing Fabric implementation |
| gui_set_text_textfield.java.ftl | Adapted | existing Fabric implementation |
| gui_set_value_slider.java.ftl | Adapted | existing Fabric implementation |
| is_mod_loaded.java.ftl | Adapted | existing Fabric implementation |
| item_add_enhancement.java.ftl | Adapted | existing Fabric implementation |
| item_bucket_to_fluid.java.ftl | Adapted | existing Fabric implementation |
| item_can_be_hurt_by.java.ftl | Adapted | existing Fabric implementation |
| item_can_harvest.java.ftl | Adapted | existing Fabric implementation |
| item_can_repair.java.ftl | Adapted | existing Fabric implementation |
| item_can_smelt.java.ftl | Adapted | existing Fabric implementation |
| item_check_rarity.java.ftl | Adapted | existing Fabric implementation |
| item_cooldown_for.java.ftl | Adapted | existing Fabric implementation |
| item_damage.java.ftl | Adapted | existing Fabric implementation |
| item_enchanted_with_xp.java.ftl | Adapted | existing Fabric implementation |
| item_fuel_power.java.ftl | Adapted | existing Fabric implementation |
| item_get_cooldown.java.ftl | Adapted | existing Fabric implementation |
| item_get_damage.java.ftl | Adapted | existing Fabric implementation |
| item_get_enhancement.java.ftl | Adapted | existing Fabric implementation |
| item_get_food_value.java.ftl | Adapted | existing Fabric implementation |
| item_get_max_damage.java.ftl | Adapted | existing Fabric implementation |
| item_get_potion.java.ftl | Adapted | existing Fabric implementation |
| item_get_saturation_value.java.ftl | Adapted | existing Fabric implementation |
| item_is_cooldown.java.ftl | Adapted | existing Fabric implementation |
| item_is_empty.java.ftl | Adapted | existing Fabric implementation |
| item_is_enchantable.java.ftl | Adapted | existing Fabric implementation |
| item_is_enchanted.java.ftl | Adapted | existing Fabric implementation |
| item_is_food.java.ftl | Adapted | existing Fabric implementation |
| item_is_piglin_currency.java.ftl | Adapted | existing Fabric implementation |
| item_istype.java.ftl | Adapted | existing Fabric implementation |
| item_name.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_copy.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_itemstack_get.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_itemstack_set.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_logic_get.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_logic_set.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_num_get.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_num_set.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_text_get.java.ftl | Adapted | existing Fabric implementation |
| item_nbt_text_set.java.ftl | Adapted | existing Fabric implementation |
| item_random_from_tag.java.ftl | Adapted | existing Fabric implementation |
| item_registry_name.java.ftl | Adapted | existing Fabric implementation |
| item_set_damage.java.ftl | Adapted | existing Fabric implementation |
| item_set_display_name.java.ftl | Adapted | existing Fabric implementation |
| item_show_totemlike_animation.java.ftl | Adapted | existing Fabric implementation |
| item_smelting_result.java.ftl | Adapted | existing Fabric implementation |
| itementity_to_mcitem.java.ftl | Adapted | existing Fabric implementation |
| itemhandler_get_slot.java.ftl | Unsupported | item handler capabilities on item stacks are NeoForge only |
| itemhandler_set_slot.java.ftl | Unsupported | item handler capabilities on item stacks are NeoForge only |
| itemstack_get_count.java.ftl | Adapted | existing Fabric implementation |
| itemstack_get_max_stack_size.java.ftl | Adapted | existing Fabric implementation |
| itemstack_grow.java.ftl | Adapted | existing Fabric implementation |
| itemstack_has_enchantment.java.ftl | Adapted | existing Fabric implementation |
| itemstack_is_damageable.java.ftl | Adapted | existing Fabric implementation |
| itemstack_is_damaged.java.ftl | Adapted | existing Fabric implementation |
| itemstack_is_stackable.java.ftl | Adapted | existing Fabric implementation |
| itemstack_iterator.java.ftl | Adapted | existing Fabric implementation |
| itemstack_remove_specific_enchantment.java.ftl | Adapted | existing Fabric implementation |
| itemstack_set_count.java.ftl | Adapted | existing Fabric implementation |
| itemstack_shrink.java.ftl | Adapted | existing Fabric implementation |
| itemstack_to_mcitem.java.ftl | Adapted | existing Fabric implementation |
| logic_entity_compare.java.ftl | Adapted | existing Fabric implementation |
| logic_vector_compare.java.ftl | Adapted | existing Fabric implementation |
| loot_table_foreach.java.ftl | Adapted | existing Fabric implementation |
| math_clamp.java.ftl | Adapted | existing Fabric implementation |
| math_lerp.java.ftl | Adapted | existing Fabric implementation |
| math_random_int_between.java.ftl | Adapted | existing Fabric implementation |
| math_random_number_between.java.ftl | Adapted | existing Fabric implementation |
| mcitem_to_block.java.ftl | Adapted | existing Fabric implementation |
| move_entity.java.ftl | Adapted | existing Fabric implementation |
| place_schematic.java.ftl | Adapted | existing Fabric implementation |
| play_sound.java.ftl | Adapted | existing Fabric implementation |
| projectile_shoot_from_entity.java.ftl | Adapted | existing Fabric implementation |
| projectile_shoot_from_pos.java.ftl | Adapted | existing Fabric implementation |
| projectiles_arrow.java.ftl | Adapted | existing Fabric implementation |
| projectiles_fireball.java.ftl | Adapted | existing Fabric implementation |
| projectiles_potion.java.ftl | Adapted | existing Fabric implementation |
| projectiles_throwable.java.ftl | Adapted | existing Fabric implementation |
| provided_dimensionid.java.ftl | Adapted | existing Fabric implementation |
| registryname_to_mcitem.java.ftl | Adapted | existing Fabric implementation |
| registryname_to_mcitemblock.java.ftl | Adapted | existing Fabric implementation |
| run_function.java.ftl | Adapted | existing Fabric implementation |
| set_global_spawn.java.ftl | Adapted | existing Fabric implementation |
| set_time.java.ftl | Adapted | existing Fabric implementation |
| spawn_entity_get.java.ftl | Adapted | existing Fabric implementation |
| spawn_entity_with_rotation_velocity.java.ftl | Adapted | existing Fabric implementation |
| spawn_entity_with_rotation.java.ftl | Adapted | existing Fabric implementation |
| spawn_entity.java.ftl | Adapted | existing Fabric implementation |
| spawn_gem.java.ftl | Adapted | existing Fabric implementation |
| spawn_particle_multi.java.ftl | Adapted | existing Fabric implementation |
| spawn_particle.java.ftl | Adapted | existing Fabric implementation |
| spawn_xporb.java.ftl | Adapted | existing Fabric implementation |
| strike_lightning.java.ftl | Adapted | existing Fabric implementation |
| team_add_entity.java.ftl | Adapted | existing Fabric implementation |
| team_create_new.java.ftl | Adapted | existing Fabric implementation |
| team_delete.java.ftl | Adapted | existing Fabric implementation |
| team_get_entity_team.java.ftl | Adapted | existing Fabric implementation |
| team_get_friendlyfire.java.ftl | Adapted | existing Fabric implementation |
| team_is_deathmessage_visibility.java.ftl | Adapted | existing Fabric implementation |
| team_is_nametag_visibility.java.ftl | Adapted | existing Fabric implementation |
| team_remove_entity.java.ftl | Adapted | existing Fabric implementation |
| team_set_deathmessage_visibility.java.ftl | Adapted | existing Fabric implementation |
| team_set_friendlyfire.java.ftl | Adapted | existing Fabric implementation |
| team_set_nametag_visibility.java.ftl | Adapted | existing Fabric implementation |
| utils\_parse_double.ftl | Adapted | existing Fabric implementation |
| utils\block_inventory\can_insert.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\extract_item.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\get_item.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\get_slot_count.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\get_slot_stack_limit.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\insert_item.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_inventory\set_item.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\block_nbt\get_itemstack.java.ftl | Unsupported | no Fabric 1.21.1 equivalent |
| utils\block_nbt\get_logic.java.ftl | Unsupported | no Fabric 1.21.1 equivalent |
| utils\block_nbt\get_num.java.ftl | Unsupported | no Fabric 1.21.1 equivalent |
| utils\block_nbt\get_text.java.ftl | Unsupported | no Fabric 1.21.1 equivalent |
| utils\blockstate_props\get_direction.java.ftl | Adapted | existing Fabric implementation |
| utils\blockstate_props\property_from_string.java.ftl | Adapted | existing Fabric implementation |
| utils\blockstate_props\with_direction.java.ftl | Adapted | existing Fabric implementation |
| utils\blockstate_props\with_enum_property.java.ftl | Adapted | existing Fabric implementation |
| utils\blockstate_props\with_integer_property.java.ftl | Adapted | existing Fabric implementation |
| utils\command\get_command_parameter_blockpos.java.ftl | Adapted | existing Fabric implementation |
| utils\command\get_command_parameter_entity.java.ftl | Adapted | existing Fabric implementation |
| utils\command\get_command_parameter_item.java.ftl | Adapted | existing Fabric implementation |
| utils\command\get_command_parameter_message.java.ftl | Adapted | existing Fabric implementation |
| utils\energy\block_energy_can_extract.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\energy\block_energy_can_receive.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\energy\block_energy_check_extract.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\energy\block_energy_check_receive.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\energy\block_energy_get_max.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\energy\block_energy_get.java.ftl | Unsupported | energy storage uses a loader specific extension API |
| utils\entity\entity_checkgamemode.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_execute_command_result.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_from_uuid.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_get_scoreboard_score.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_has_item_inventory.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_has_recipe.java.ftl | Adapted | existing Fabric implementation |
| utils\entity\entity_submerged_height.java.ftl | Adapted (port batch) | Fabric implementation, compile verified |
| utils\fluidtank\block_fluidtank_check_drain.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| utils\fluidtank\block_fluidtank_check_fill.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| utils\fluidtank\block_fluidtank_get_max.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| utils\fluidtank\block_fluidtank_get.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| utils\fluidtank\block_fluidtank_tanks.java.ftl | Unsupported | fluid tanks use a loader specific extension API |
| utils\gui_get_amount_inslot.java.ftl | Adapted | existing Fabric implementation |
| utils\itemhandler_get_slot.java.ftl | Unsupported | item handler capabilities on item stacks are NeoForge only |
| utils\projectiles\arrow_weapon.java.ftl | Adapted | existing Fabric implementation |
| utils\projectiles\arrow.java.ftl | Adapted | existing Fabric implementation |
| utils\projectiles\potion.java.ftl | Adapted | existing Fabric implementation |
| utils\projectiles\projectile.java.ftl | Adapted | existing Fabric implementation |
| utils\world\data_block_direction_at.java.ftl | Adapted | existing Fabric implementation |
| utils\world\entity_in_range.java.ftl | Adapted | existing Fabric implementation |
| utils\world\execute_command_result.java.ftl | Adapted | existing Fabric implementation |
| utils\world\world_data_is_point_inside_block_collision_shape.java.ftl | Adapted | existing Fabric implementation |
| vector_distance.java.ftl | Adapted | existing Fabric implementation |
| vector_dot.java.ftl | Adapted | existing Fabric implementation |
| vector_dual_ops.java.ftl | Adapted | existing Fabric implementation |
| vector_length.java.ftl | Adapted | existing Fabric implementation |
| vector_new_vector.java.ftl | Adapted | existing Fabric implementation |
| vector_normalize.java.ftl | Adapted | existing Fabric implementation |
| vector_number_scale.java.ftl | Adapted | existing Fabric implementation |
| vector_pos_x.java.ftl | Adapted | existing Fabric implementation |
| vector_pos_y.java.ftl | Adapted | existing Fabric implementation |
| vector_pos_z.java.ftl | Adapted | existing Fabric implementation |
| wait.java.ftl | Adapted | existing Fabric implementation |
| world_data_biomeat_tag.java.ftl | Adapted | existing Fabric implementation |
| world_data_biomeat.java.ftl | Adapted | existing Fabric implementation |
| world_data_block_direction_at.java.ftl | Adapted | existing Fabric implementation |
| world_data_blockat.java.ftl | Adapted | existing Fabric implementation |
| world_data_canseesky.java.ftl | Adapted | existing Fabric implementation |
| world_data_checkdifficulty.java.ftl | Adapted | existing Fabric implementation |
| world_data_current_time.java.ftl | Adapted | existing Fabric implementation |
| world_data_dimensionid.java.ftl | Adapted | existing Fabric implementation |
| world_data_fluidat.java.ftl | Adapted | existing Fabric implementation |
| world_data_get_emitted_strong_redstone_power.java.ftl | Adapted | existing Fabric implementation |
| world_data_get_indirect_power.java.ftl | Adapted | existing Fabric implementation |
| world_data_get_redstone_power.java.ftl | Adapted | existing Fabric implementation |
| world_data_heightat.java.ftl | Adapted | existing Fabric implementation |
| world_data_is_block_powered.java.ftl | Adapted | existing Fabric implementation |
| world_data_is_chunk_loaded.java.ftl | Adapted | existing Fabric implementation |
| world_data_is_point_inside_block_collision_shape.java.ftl | Adapted | existing Fabric implementation |
| world_data_isair.java.ftl | Adapted | existing Fabric implementation |
| world_data_isday.java.ftl | Adapted | existing Fabric implementation |
| world_data_israided.java.ftl | Adapted | existing Fabric implementation |
| world_data_israining.java.ftl | Adapted | existing Fabric implementation |
| world_data_isremote.java.ftl | Adapted | existing Fabric implementation |
| world_data_isthundering.java.ftl | Adapted | existing Fabric implementation |
| world_data_isvillage.java.ftl | Adapted | existing Fabric implementation |
| world_data_light_level_specific.java.ftl | Adapted | existing Fabric implementation |
| world_data_light_level.java.ftl | Adapted | existing Fabric implementation |
| world_data_logic_getgamerule.java.ftl | Adapted | existing Fabric implementation |
| world_data_logic_setgamerule.java.ftl | Adapted | existing Fabric implementation |
| world_data_moon_phase.java.ftl | Adapted | existing Fabric implementation |
| world_data_num_getgamerule.java.ftl | Adapted | existing Fabric implementation |
| world_data_num_setgamerule.java.ftl | Adapted | existing Fabric implementation |
| world_data_number_players_server.java.ftl | Adapted | existing Fabric implementation |
| world_data_number_players_world.java.ftl | Adapted | existing Fabric implementation |
| world_data_spawn_x.java.ftl | Adapted | existing Fabric implementation |
| world_data_spawn_y.java.ftl | Adapted | existing Fabric implementation |
| world_data_spawn_z.java.ftl | Adapted | existing Fabric implementation |
| world_data_temperature.java.ftl | Adapted | existing Fabric implementation |
| world_entity_corners_foreach.java.ftl | Adapted | existing Fabric implementation |
| world_entity_inrange_exists.java.ftl | Adapted | existing Fabric implementation |
| world_entity_inrange_foreach.java.ftl | Adapted | existing Fabric implementation |
| world_entity_inrange.java.ftl | Adapted | existing Fabric implementation |
| world_entity_player_foreach.java.ftl | Adapted | existing Fabric implementation |
| world_loot_table_foreach.java.ftl | Adapted | existing Fabric implementation |
| world_make_portal.java.ftl | Adapted | existing Fabric implementation |
| world_place_feature_with_result.java.ftl | Adapted | existing Fabric implementation |
| world_place_feature.java.ftl | Adapted | existing Fabric implementation |
| world_send_chat.java.ftl | Adapted | existing Fabric implementation |
| world_set_downfall.java.ftl | Adapted | existing Fabric implementation |
| world_spawn_falling_block.java.ftl | Adapted | existing Fabric implementation |
| world_switch_world.java.ftl | Adapted | existing Fabric implementation |
| world_trigger_gameevent.java.ftl | Adapted | existing Fabric implementation |
| world_use_bonemeal.java.ftl | Adapted | existing Fabric implementation |

Counts: 486 Adapted, 26 Adapted (port batch), 50 Unsupported; 562 shipped templates in total.
