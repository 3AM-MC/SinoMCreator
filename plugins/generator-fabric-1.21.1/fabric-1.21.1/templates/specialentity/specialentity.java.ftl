<#-- @formatter:off -->
<#include "../procedures.java.ftl">

package ${package}.entity;

/**
 * Boat or raft entity using the vanilla boat model. The vanilla {@code Boat.Type} enum cannot be extended on
 * Fabric 1.21.1, so the element reuses the closest vanilla variant: bamboo means raft, and a chest variant extends
 * {@code ChestBoat}.
 */
public class ${name}Entity extends <#if data.isBoatChestVariant()>ChestBoat<#else>Boat</#if> {

	public ${name}Entity(EntityType<? extends ${name}Entity> type, Level world) {
		super(type, world);
		<#if data.isAnyRaft()>
		this.setVariant(Boat.Type.BAMBOO);
		</#if>
	}

	@Override public Item getDropItem() {
		return ${JavaModName}Items.${REGISTRYNAME};
	}

	<#if hasProcedure(data.onTickUpdate)>
	@Override public void baseTick() {
		super.baseTick();
		<@procedureCode data.onTickUpdate, {
			"x": "this.getX()",
			"y": "this.getY()",
			"z": "this.getZ()",
			"entity": "this",
			"world": "this.level()"
		}/>
	}
	</#if>

	<#if hasProcedure(data.onPlayerCollidesWith)>
	@Override public void playerTouch(Player sourceentity) {
		super.playerTouch(sourceentity);
		<@procedureCode data.onPlayerCollidesWith, {
			"x": "this.getX()",
			"y": "this.getY()",
			"z": "this.getZ()",
			"entity": "this",
			"sourceentity": "sourceentity",
			"world": "this.level()"
		}/>
	}
	</#if>

}
<#-- @formatter:on -->
