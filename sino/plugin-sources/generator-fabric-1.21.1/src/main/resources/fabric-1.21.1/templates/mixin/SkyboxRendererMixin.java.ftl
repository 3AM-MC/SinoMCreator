<#-- @formatter:off -->
package ${package}.mixin;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;

import ${package}.client.${JavaModName}SkyboxRenderer;

@Mixin(LevelRenderer.class)
public class SkyboxRendererMixin {

	@Inject(method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V",
			at = @At("RETURN"))
	private void onRenderSky(Matrix4f modelViewMatrix, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean thickenedFog, Runnable setupFog, CallbackInfo ci) {
		if (Minecraft.getInstance().player != null) {
			${JavaModName}SkyboxRenderer.renderSky(modelViewMatrix, partialTick);
		}
	}
}
<#-- @formatter:on -->
