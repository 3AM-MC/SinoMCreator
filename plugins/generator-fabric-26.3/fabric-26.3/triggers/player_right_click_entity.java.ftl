<#include "procedures.java.ftl">
public ${name}Procedure() {
	UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
		<#assign dependenciesCode>
			<@procedureDependenciesCode dependencies, {
			"x": "entity.getX()",
			"y": "entity.getY()",
			"z": "entity.getZ()",
			"world": "level",
			"entity": "entity",
			"sourceentity": "player"
			}/>
		</#assign>
		if (hand == player.getUsedItemHand())
		    execute(${dependenciesCode});
		boolean result = eventResult;
		eventResult = true;
		// The client must always pass so the interaction reaches the server; only the server may cancel it
		if (level.isClientSide())
			return InteractionResult.PASS;
		return result ? InteractionResult.PASS : InteractionResult.FAIL;
	});
}
