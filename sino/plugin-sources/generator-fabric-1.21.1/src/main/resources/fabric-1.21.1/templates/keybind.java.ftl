<#-- @formatter:off -->
<#include "procedures.java.ftl">

package ${package}.network;

import ${package}.${JavaModName};

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.SectionPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Client to server payload carrying a key binding press or release event.
 */
public record ${name}Message(int eventType, int pressedms) implements CustomPacketPayload {

	public static final Type<${name}Message> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(${JavaModName}.MODID, "key_${registryname}"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ${name}Message> STREAM_CODEC = StreamCodec.of(
			(RegistryFriendlyByteBuf buffer, ${name}Message message) -> {
				buffer.writeInt(message.eventType);
				buffer.writeInt(message.pressedms);
			},
			(RegistryFriendlyByteBuf buffer) -> new ${name}Message(buffer.readInt(), buffer.readInt())
	);

	@Override public Type<${name}Message> type() {
		return TYPE;
	}

	public static void handleData(final ${name}Message message, final ServerPlayNetworking.Context context) {
		context.server().execute(() -> {
			<#if hasProcedure(data.onKeyPressed) || hasProcedure(data.onKeyReleased)>
			pressAction(context.player(), message.eventType, message.pressedms);
			</#if>
		});
	}

	<#if hasProcedure(data.onKeyPressed) || hasProcedure(data.onKeyReleased)>
	public static void pressAction(Player entity, int type, int pressedms) {
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();

		// security measure to prevent arbitrary chunk generation
		if (!world.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z)))
			return;

		<#if hasProcedure(data.onKeyPressed)>
		if (type == 0) {
			<@procedureOBJToCode data.onKeyPressed/>
		}
		</#if>

		<#if hasProcedure(data.onKeyReleased)>
		if (type == 1) {
			<@procedureOBJToCode data.onKeyReleased/>
		}
		</#if>
	}
	</#if>
}
<#-- @formatter:on -->
