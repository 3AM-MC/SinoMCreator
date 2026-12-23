<#-- @formatter:off -->
<#include "../procedures.java.ftl">

package ${package}.client.renderer.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT) public class ${name}Renderer implements BlockEntityRenderer<${name}BlockEntity> {

	private final CustomHierarchicalModel model;
	private final ResourceLocation texture;

	public ${name}Renderer(BlockEntityRendererProvider.Context context) {
		this.model = new CustomHierarchicalModel(context.bakeLayer(${package}.client.model.${data.customModelName.split(":")[0]}.LAYER_LOCATION));
		this.texture = ResourceLocation.parse("${data.texture.format("%s:textures/block/%s")}.png");
	}

	<#if data.animations?has_content>
	private void updateRenderState(${name}BlockEntity blockEntity) {
		int tickCount = blockEntity.getTickCount();
		<#list data.animations as animation>
			<#if hasProcedure(animation.condition)>
				blockEntity.animationState${animation?index}.animateWhen(<@procedureCode animation.condition, {
					"x": "blockEntity.getBlockPos().getX()",
					"y": "blockEntity.getBlockPos().getY()",
					"z": "blockEntity.getBlockPos().getZ()",
					"blockstate": "blockEntity.getBlockState()",
					"world": "blockEntity.getLevel()",
					"entity": "Minecraft.getInstance().player"
				}, false/>, tickCount);
			<#else>
				blockEntity.animationState${animation?index}.animateWhen(true, tickCount);
			</#if>
		</#list>
	}
	</#if>

	@Override public void render(${name}BlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource renderer, int light, int overlayLight) {
		<@javacompress>
		<#if data.animations?has_content>
		updateRenderState(blockEntity);
		</#if>
		poseStack.pushPose();
		poseStack.scale(-1, -1, 1);
		poseStack.translate(-0.5, -0.5, 0.5);
		<#if data.rotationMode != 0>
			BlockState state = blockEntity.getBlockState();
			<#if data.rotationMode != 5>
				Direction facing = state.getValue(${name}Block.FACING);
				switch (facing) {
					case NORTH -> {}
					case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
					case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90));
					case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
					<#if data.rotationMode == 2 || data.rotationMode == 4>
						case UP -> poseStack.mulPose(Axis.XN.rotationDegrees(90));
						case DOWN -> poseStack.mulPose(Axis.XN.rotationDegrees(-90));
					</#if>
				}
				<#if data.enablePitch && (data.rotationMode == 1 || data.rotationMode == 3)>
				switch (state.getValue(${name}Block.FACE)) {
					case FLOOR -> {}
					case WALL -> poseStack.mulPose(Axis.XP.rotationDegrees(90));
					case CEILING -> poseStack.mulPose(Axis.XP.rotationDegrees(180));
				};
				</#if>
			<#else>
				switch (state.getValue(${name}Block.AXIS)) {
					case X -> poseStack.mulPose(Axis.ZN.rotationDegrees(90));
					case Y -> {}
					case Z -> poseStack.mulPose(Axis.XP.rotationDegrees(90));
				}
			</#if>
		</#if>
		poseStack.translate(0, -1, 0);
		VertexConsumer builder = renderer.getBuffer(RenderType.entityCutout(texture));
		model.setupBlockEntityAnim(blockEntity, blockEntity.getTickCount() + partialTick);
		model.renderToBuffer(poseStack, builder, light, overlayLight);
		poseStack.popPose();
		</@javacompress>
	}

	private static final class CustomHierarchicalModel extends ${package}.client.model.${data.customModelName.split(":")[0]} {

		private final ModelPart root;

		private final BlockEntityHierarchicalModel animator = new BlockEntityHierarchicalModel();

		public CustomHierarchicalModel(ModelPart root) {
			super(root);
			this.root = root;
		}

		public void setupBlockEntityAnim(${name}BlockEntity blockEntity, float ageInTicks) {
			animator.setupBlockEntityAnim(blockEntity, ageInTicks);
			super.setupAnim(null, 0, 0, ageInTicks, 0, 0);
		}

		private class BlockEntityHierarchicalModel extends HierarchicalModel<Entity> {

			@Override public ModelPart root() {
				return root;
			}

			@Override public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			}

			public void setupBlockEntityAnim(${name}BlockEntity blockEntity, float ageInTicks) {
				animator.root().getAllParts().forEach(ModelPart::resetPose);
				<#list data.animations as animation>
				animator.animate(blockEntity.animationState${animation?index}, ${animation.animation}, ageInTicks, ${animation.speed}f);
				</#list>
			}

		}

	}

}
<#-- @formatter:on -->
