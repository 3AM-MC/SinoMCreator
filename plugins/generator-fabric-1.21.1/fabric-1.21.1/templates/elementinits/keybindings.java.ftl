<#-- @formatter:off -->

<#include "../procedures.java.ftl">

/*
 *	MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import org.lwjgl.glfw.GLFW;

<#list keybinds as keybind>
import ${package}.network.${keybind.getModElement().getName()}Message;
</#list>

@Environment(EnvType.CLIENT) public class ${JavaModName}KeyMappings {

	<#list keybinds as keybind>
	public static final KeyMapping ${keybind.getModElement().getRegistryNameUpper()} = new KeyMapping(
			"key.${modid}.${keybind.getModElement().getRegistryName()}",
			<#if keybind.triggerKey?starts_with("MOUSE")>
			InputConstants.Type.MOUSE, GLFW.GLFW_${keybind.triggerKey},
			<#else>
			GLFW.GLFW_KEY_${keybind.triggerKey},
			</#if>
			"key.categories.${keybind.keyBindingCategoryKey}")
			<#if hasProcedure(keybind.onKeyReleased) || hasProcedure(keybind.onKeyPressed)>
			{
				private boolean isDownOld = false;

				@Override public void setDown(boolean isDown) {
					super.setDown(isDown);

					if (isDownOld != isDown && isDown) {
						<#if hasProcedure(keybind.onKeyPressed)>
						ClientPlayNetworking.send(new ${keybind.getModElement().getName()}Message(0, 0));
						${keybind.getModElement().getName()}Message.pressAction(Minecraft.getInstance().player, 0, 0);
						</#if>

						<#if hasProcedure(keybind.onKeyReleased)>
						${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS = System.currentTimeMillis();
						</#if>
					}
					<#if hasProcedure(keybind.onKeyReleased)>
					else if (isDownOld != isDown && !isDown) {
						int dt = (int) (System.currentTimeMillis() - ${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS);
						ClientPlayNetworking.send(new ${keybind.getModElement().getName()}Message(1, dt));
						${keybind.getModElement().getName()}Message.pressAction(Minecraft.getInstance().player, 1, dt);
					}
					</#if>

					isDownOld = isDown;
				}
			}
			</#if>;
	</#list>

	<#list keybinds as keybind>
		<#if hasProcedure(keybind.onKeyReleased)>
	private static long ${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS = 0;
		</#if>
	</#list>

	public static void clientLoad() {
		<#list keybinds as keybind>
		KeyBindingHelper.registerKeyBinding(${keybind.getModElement().getRegistryNameUpper()});
		</#list>

		ClientTickEvents.END_CLIENT_TICK.register((client) -> {
			if (client.screen == null) {
				<#list keybinds as keybind>
					<#if hasProcedure(keybind.onKeyPressed) || hasProcedure(keybind.onKeyReleased)>
				${keybind.getModElement().getRegistryNameUpper()}.consumeClick();
					</#if>
				</#list>
			}
		});
	}
}
<#-- @formatter:on -->
