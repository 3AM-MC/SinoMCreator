<#include "procedures.java.ftl">
public ${name}Procedure() {
	UseItemCallback.EVENT.register((player, level, hand) -> {
		<#assign dependenciesCode>
			<@procedureDependenciesCode dependencies, {
			"x": "player.getX()",
			"y": "player.getY()",
			"z": "player.getZ()",
			"world": "level",
			"entity": "player",
			"itemstack": "player.getItemInHand(player.getUsedItemHand())"
			}/>
		</#assign>
		if (hand == player.getUsedItemHand())
			if (player.getItemInHand(hand).getItem() == Items.BUCKET)
				execute(${dependenciesCode});
		boolean result = eventResult;
		eventResult = true;
		// The client must always pass so the interaction reaches the server; only the server may cancel it
		if (level.isClientSide())
			return InteractionResult.PASS;
		return result ? InteractionResult.PASS : InteractionResult.FAIL;
	});
}