<#--
 # This file is part of Fabric-Generator-MCreator.
 # Copyright (C) 2012-2020, Pylo
 # Copyright (C) 2020-2025, Pylo, opensource contributors
 # Copyright (C) 2020-2025, Goldorion, opensource contributors
 #
 # Fabric-Generator-MCreator is free software: you can redistribute it and/or modify
 # it under the terms of the GNU General Public License as published by
 # the Free Software Foundation, either version 3 of the License, or
 # (at your option) any later version.
 #
 # Fabric-Generator-MCreator is distributed in the hope that it will be useful,
 # but WITHOUT ANY WARRANTY; without even the implied warranty of
 # MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 # GNU General Public License for more details.
 #
 # You should have received a copy of the GNU General Public License
 # along with Fabric-Generator-MCreator. If not, see <https://www.gnu.org/licenses/>.
-->

<#-- @formatter:off -->
<#include "../triggers.java.ftl">
package ${package}.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;

public class ${name}Item extends BucketItem {

	public ${name}Item(Item.Properties properties) {
		super(${JavaModName}Fluids.${REGISTRYNAME},
			properties.craftRemainder(Items.BUCKET).stacksTo(1)
			<#if data.rarity != "COMMON">.rarity(Rarity.${data.rarity})</#if>
		);
	}

	<#if data.emptySound?has_content && data.emptySound.getMappedValue()?has_content>
	@Override protected void playEmptySound(Player player, LevelAccessor level, BlockPos pos) {
		level.playSound(player, pos, BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("${data.emptySound}")), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
	}
	</#if>

	<@addSpecialInformation data.specialInformation, "item." + modid + "." + registryname + "_bucket"/>
}
<#-- @formatter:on -->