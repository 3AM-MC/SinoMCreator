<#-- @formatter:off -->

package ${package}.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ChestRaftModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

import org.joml.Quaternionf;

import ${package}.entity.${name}Entity;

/**
 * Renders the custom boat with the vanilla boat or raft model and the uploaded entity texture.
 */
@Environment(EnvType.CLIENT)
public class ${name}Renderer extends EntityRenderer<${name}Entity> {

	private final ListModel<Boat> model;
	private final ResourceLocation texture;

	public ${name}Renderer(EntityRendererProvider.Context context) {
		super(context);
		this.texture = ResourceLocation.parse("${modid}:textures/entity/<#if data.isBoatChestVariant()>chest_boat<#else>boat</#if>/${registryname}.png");
		this.model = new <#if data.isBoatChestVariant()><#if data.isAnyRaft()>ChestRaftModel<#else>ChestBoatModel</#if><#else><#if data.isAnyRaft()>RaftModel<#else>BoatModel</#if></#if>(
				context.bakeLayer(ModelLayers.<#if data.isBoatChestVariant()>createChestBoatModelName<#else>createBoatModelName</#if>(Boat.Type.<#if data.isAnyRaft()>BAMBOO<#else>OAK</#if>)));
	}

	@Override public void render(${name}Entity entity, float entityYaw, float partialTicks, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.375F, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		float hurtTime = (float) entity.getHurtTime() - partialTicks;
		float damage = entity.getDamage() - partialTicks;
		if (damage < 0.0F) {
			damage = 0.0F;
		}
		if (hurtTime > 0.0F) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurtTime) * hurtTime * damage / 10.0F * (float) entity.getHurtDir()));
		}
		float bubbleAngle = entity.getBubbleAngle(partialTicks);
		if (!Mth.equal(bubbleAngle, 0.0F)) {
			poseStack.mulPose(new Quaternionf().setAngleAxis(bubbleAngle * (float) Math.PI / 180.0F, 1.0F, 0.0F, 1.0F));
		}
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
		this.model.setupAnim(entity, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
		VertexConsumer vertexConsumer = buffer.getBuffer(this.model.renderType(this.texture));
		this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
		if (!entity.isUnderWater() && this.model instanceof WaterPatchModel waterPatchModel) {
			VertexConsumer waterBuffer = buffer.getBuffer(RenderType.waterMask());
			waterPatchModel.waterPatch().render(poseStack, waterBuffer, packedLight, OverlayTexture.NO_OVERLAY);
		}
		poseStack.popPose();
		super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	@Override public ResourceLocation getTextureLocation(${name}Entity entity) {
		return this.texture;
	}

}
<#-- @formatter:on -->
