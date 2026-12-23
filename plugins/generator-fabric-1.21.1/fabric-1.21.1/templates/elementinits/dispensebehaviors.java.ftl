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
<#include "../mcitems.ftl">
<#include "../procedures.java.ftl">

/*
 *	MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

<#assign itemextensions = w.getGElementsOfType("itemextension")?filter(e -> e.hasDispenseBehavior)>
<#assign specialentities = w.getGElementsOfType("specialentity")>
<@javacompress>
public class ${JavaModName}DispenseBehaviors {

	public static void load() {
		<#list itemextensions as extension>
		DispenserBlock.registerBehavior(${mappedMCItemToItem(extension.item)},
		<#if hasProcedure(extension.dispenseSuccessCondition)>
		new OptionalDispenseItemBehavior() {
			public ItemStack execute(BlockSource blockSource, ItemStack stack) {
				ItemStack itemstack = stack.copy();
				Level world = blockSource.level();
				Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
				int x = blockSource.pos().getX();
				int y = blockSource.pos().getY();
				int z = blockSource.pos().getZ();

				this.setSuccess(<@procedureOBJToConditionCode extension.dispenseSuccessCondition/>);

				<#if hasProcedure(extension.dispenseResultItemstack)>
					boolean success = this.isSuccess();
					<#if hasReturnValueOf(extension.dispenseResultItemstack, "itemstack")>
						return <@procedureOBJToItemstackCode extension.dispenseResultItemstack, false/>;
					<#else>
						<@procedureOBJToCode extension.dispenseResultItemstack/>
						if (success) {
							itemstack.shrink(1);
						}
						return itemstack;
					</#if>
				<#else>
					if (this.isSuccess()) {
						itemstack.shrink(1);
					}
					return itemstack;
				</#if>
			}
		}
		<#else>
		new DefaultDispenseItemBehavior() {
			public ItemStack execute(BlockSource blockSource, ItemStack itemstack) {
				<#if hasProcedure(extension.dispenseResultItemstack)>
					<#if hasReturnValueOf(extension.dispenseResultItemstack, "itemstack")>
						return <@procedureCode extension.dispenseResultItemstack, {
							"x": "blockSource.pos().getX()",
							"y": "blockSource.pos().getY()",
							"z": "blockSource.pos().getZ()",
							"itemstack": "itemstack.copy()",
							"world": "blockSource.level()",
							"direction": "blockSource.state().getValue(DispenserBlock.FACING)",
							"success": "true" <#-- Dispense success condition defaults to true if not specified -->
						}, false/>;
					<#else>
						<@procedureCode extension.dispenseResultItemstack, {
							"x": "blockSource.pos().getX()",
							"y": "blockSource.pos().getY()",
							"z": "blockSource.pos().getZ()",
							"itemstack": "itemstack.copy()",
							"world": "blockSource.level()",
							"direction": "blockSource.state().getValue(DispenserBlock.FACING)",
							"success": "true" <#-- Dispense success condition defaults to true if not specified -->
						}/>
						itemstack.shrink(1);
						return itemstack;
					</#if>
				<#else>
					itemstack.shrink(1);
					return itemstack;
				</#if>
			}
		}
		</#if>
		);
		</#list>
		<#list specialentities as entity>
		DispenserBlock.registerBehavior(${JavaModName}Items.${entity.getModElement().getRegistryNameUpper()},
				new DefaultDispenseItemBehavior() {
					@Override protected ItemStack execute(BlockSource source, ItemStack stack) {
						Direction direction = source.state().getValue(DispenserBlock.FACING);
						ServerLevel world = source.level();
						Vec3 center = source.center();
						double offset = 0.5625D + ${JavaModName}Entities.${entity.getModElement().getRegistryNameUpper()}.getWidth() / 2.0D;
						double x = center.x() + direction.getStepX() * offset;
						double y = center.y() + direction.getStepY() * 1.125D;
						double z = center.z() + direction.getStepZ() * offset;
						BlockPos pos = source.pos().relative(direction);
						double yOffset;
						if (world.getFluidState(pos).is(FluidTags.WATER)) {
							yOffset = 1.0D;
						} else if (world.getBlockState(pos).isAir() && world.getFluidState(pos.below()).is(FluidTags.WATER)) {
							yOffset = 0.0D;
						} else {
							return new DefaultDispenseItemBehavior().dispense(source, stack);
						}
						${entity.getModElement().getName()}Entity boat = new ${entity.getModElement().getName()}Entity(
								${JavaModName}Entities.${entity.getModElement().getRegistryNameUpper()}, world);
						boat.setPos(x, y + yOffset, z);
						boat.setYRot(direction.toYRot());
						world.addFreshEntity(boat);
						stack.shrink(1);
						return stack;
					}
				});
		</#list>
	}
}</@javacompress>
<#-- @formatter:on -->