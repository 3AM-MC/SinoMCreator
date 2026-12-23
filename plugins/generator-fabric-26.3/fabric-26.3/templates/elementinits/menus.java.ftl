<#--
 # This file is part of Fabric-Generator-MCreator.
 # Copyright (C) 2012-2020, Pylo
 # Copyright (C) 2020-2026, Pylo, opensource contributors
 # Copyright (C) 2020-2026, Goldorion, opensource contributors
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

/*
 *	MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

public class ${JavaModName}Menus {

	<#list guis as gui>
	public static ExtendedMenuType<${gui.getModElement().getName()}Menu, FriendlyByteBuf> ${gui.getModElement().getRegistryNameUpper()};
	</#list>

	<#-- Carries the GUI opening position from the server to the client, which cannot derive it otherwise -->
	public static final StreamCodec<RegistryFriendlyByteBuf, FriendlyByteBuf> SCREEN_DATA_CODEC = StreamCodec.<RegistryFriendlyByteBuf, FriendlyByteBuf>of(
			(RegistryFriendlyByteBuf buffer, FriendlyByteBuf data) -> {
				byte[] payload = new byte[data.readableBytes()];
				data.getBytes(data.readerIndex(), payload);
				buffer.writeByteArray(payload);
			}, (RegistryFriendlyByteBuf buffer) -> new FriendlyByteBuf(Unpooled.wrappedBuffer(buffer.readByteArray())));

	public static void load() {
	    <#list guis as gui>
	    ${gui.getModElement().getRegistryNameUpper()} = register("${gui.getModElement().getRegistryName()}", ${gui.getModElement().getName()}Menu::new);
	    ${gui.getModElement().getName()}Menu.screenInit();
	    </#list>

	    PayloadTypeRegistry.serverboundPlay().register(MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage.STREAM_CODEC);
	    ServerPlayNetworking.registerGlobalReceiver(MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage::handleMenuState);
	}

	public static void clientLoad() {
	    PayloadTypeRegistry.clientboundPlay().register(MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage.STREAM_CODEC);
	    ClientPlayNetworking.registerGlobalReceiver(MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage::handleClientMenuState);
	}

	public interface MenuAccessor {
		Map<String, Object> getMenuState();

		Map<Integer, Slot> getSlots();

		default void sendMenuStateUpdate(Player player, int elementType, String name, Object elementState, boolean needClientUpdate) {
			getMenuState().put(elementType + ":" + name, elementState);
			if (player instanceof ServerPlayer serverPlayer) {
				ServerPlayNetworking.send(serverPlayer, new MenuStateUpdateMessage(elementType, name, elementState));
			} else if (player.level().isClientSide()) {
				if (Minecraft.getInstance().gui.screen() instanceof ${JavaModName}Screens.FabricScreenAccessor accessor && needClientUpdate)
					accessor.updateMenuState(elementType, name, elementState);
				ClientPlayNetworking.send(new MenuStateUpdateMessage(elementType, name, elementState));
			}
		}

		default <T> T getMenuState(int elementType, String name, T defaultValue) {
			try {
				return (T) getMenuState().getOrDefault(elementType + ":" + name, defaultValue);
			} catch (ClassCastException e) {
				return defaultValue;
			}
		}
	}

	private static <M extends AbstractContainerMenu> ExtendedMenuType<M, FriendlyByteBuf> register(String registryname, ExtendedMenuType.ExtendedFactory<M, FriendlyByteBuf> factory) {
		return Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(${JavaModName}.MODID, registryname), new ExtendedMenuType<>(factory, SCREEN_DATA_CODEC));
	}

	<#-- Implemented by mod blocks bound to a GUI so menus can check at runtime whether the block at the GUI opening position is bound to them -->
	public interface BoundBlock {
		Class<? extends AbstractContainerMenu> getBoundMenuClass();
	}
}
<#-- @formatter:on -->