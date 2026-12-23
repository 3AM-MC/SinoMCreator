<#-- @formatter:off -->

/*
 *	MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

<#list keybinds as keybind>
import ${package}.network.${keybind.getModElement().getName()}Message;
</#list>

public class ${JavaModName}KeyMappingsServer {

	public static void serverLoad() {
		<#list keybinds as keybind>
		PayloadTypeRegistry.playC2S().register(${keybind.getModElement().getName()}Message.TYPE, ${keybind.getModElement().getName()}Message.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(${keybind.getModElement().getName()}Message.TYPE, ${keybind.getModElement().getName()}Message::handleData);
		</#list>
	}
}
<#-- @formatter:on -->
