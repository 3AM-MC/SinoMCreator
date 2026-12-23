<#-- @formatter:off -->
package ${package}.init;

import java.util.Collections;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT) public class ${JavaModName}ArmorRenderers {

	public static void clientLoad() {
		<#assign registeredModels = []>
		<#list w.getGElementsOfType('armor') as armor>
			<#assign helmetModel = armor.enableHelmet && armor.helmetModelName != "Default" && armor.getHelmetModel()?? && armor.helmetModelPart?has_content>
			<#assign bodyModel = armor.enableBody && armor.bodyModelName != "Default" && armor.getBodyModel()?? && armor.bodyModelPart?has_content && armor.armsModelPartL?has_content && armor.armsModelPartR?has_content>
			<#assign leggingsModel = armor.enableLeggings && armor.leggingsModelName != "Default" && armor.getLeggingsModel()?? && (armor.leggingsModelPartL?has_content || armor.leggingsModelPartR?has_content)>
			<#assign bootsModel = armor.enableBoots && armor.bootsModelName != "Default" && armor.getBootsModel()?? && armor.bootsModelPartL?has_content && armor.bootsModelPartR?has_content>
			<#if helmetModel && !registeredModels?seq_contains(armor.helmetModelName)>
				<#assign registeredModels = registeredModels + [armor.helmetModelName]>
		EntityModelLayerRegistry.registerModelLayer(${package}.client.model.${armor.helmetModelName}.LAYER_LOCATION, ${package}.client.model.${armor.helmetModelName}::createBodyLayer);
			</#if>
			<#if bodyModel && !registeredModels?seq_contains(armor.bodyModelName)>
				<#assign registeredModels = registeredModels + [armor.bodyModelName]>
		EntityModelLayerRegistry.registerModelLayer(${package}.client.model.${armor.bodyModelName}.LAYER_LOCATION, ${package}.client.model.${armor.bodyModelName}::createBodyLayer);
			</#if>
			<#if leggingsModel && !registeredModels?seq_contains(armor.leggingsModelName)>
				<#assign registeredModels = registeredModels + [armor.leggingsModelName]>
		EntityModelLayerRegistry.registerModelLayer(${package}.client.model.${armor.leggingsModelName}.LAYER_LOCATION, ${package}.client.model.${armor.leggingsModelName}::createBodyLayer);
			</#if>
			<#if bootsModel && !registeredModels?seq_contains(armor.bootsModelName)>
				<#assign registeredModels = registeredModels + [armor.bootsModelName]>
		EntityModelLayerRegistry.registerModelLayer(${package}.client.model.${armor.bootsModelName}.LAYER_LOCATION, ${package}.client.model.${armor.bootsModelName}::createBodyLayer);
			</#if>
		</#list>

		<#list w.getGElementsOfType('armor') as armor>
			<#assign helmetModel = armor.enableHelmet && armor.helmetModelName != "Default" && armor.getHelmetModel()?? && armor.helmetModelPart?has_content>
			<#assign bodyModel = armor.enableBody && armor.bodyModelName != "Default" && armor.getBodyModel()?? && armor.bodyModelPart?has_content && armor.armsModelPartL?has_content && armor.armsModelPartR?has_content>
			<#assign leggingsModel = armor.enableLeggings && armor.leggingsModelName != "Default" && armor.getLeggingsModel()?? && (armor.leggingsModelPartL?has_content || armor.leggingsModelPartR?has_content)>
			<#assign bootsModel = armor.enableBoots && armor.bootsModelName != "Default" && armor.getBootsModel()?? && armor.bootsModelPartL?has_content && armor.bootsModelPartR?has_content>
			<#if helmetModel>
		ArmorRenderer.register(new ArmorRenderer() {
			private HumanoidModel<LivingEntity> armorModel;

			@Override public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity,
					EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
				if (armorModel == null) {
					${armor.helmetModelName} model = new ${armor.helmetModelName}(
							Minecraft.getInstance().getEntityModels().bakeLayer(${armor.helmetModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							"head", model.${armor.helmetModelPart},
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"left_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
				}
				contextModel.copyPropertiesTo(armorModel);
				armorModel.setAllVisible(false);
				armorModel.head.visible = true;
				ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, armorModel,
						ResourceLocation.parse("<#if armor.helmetModelTexture?has_content && armor.helmetModelTexture != "From armor">${modid}:textures/entities/${armor.helmetModelTexture}<#else>${modid}:textures/models/armor/${armor.armorTextureFile}_layer_1.png</#if>"));
			}
		}, ${JavaModName}Items.${armor.getModElement().getRegistryNameUpper()}_HELMET);
			</#if>

			<#if bodyModel>
		ArmorRenderer.register(new ArmorRenderer() {
			private HumanoidModel<LivingEntity> armorModel;

			@Override public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity,
					EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
				if (armorModel == null) {
					${armor.bodyModelName} model = new ${armor.bodyModelName}(
							Minecraft.getInstance().getEntityModels().bakeLayer(${armor.bodyModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							"head", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"body", model.${armor.bodyModelPart},
							"right_arm", model.${armor.armsModelPartR},
							"left_arm", model.${armor.armsModelPartL},
							"right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"left_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
				}
				contextModel.copyPropertiesTo(armorModel);
				armorModel.setAllVisible(false);
				armorModel.body.visible = true;
				armorModel.leftArm.visible = true;
				armorModel.rightArm.visible = true;
				ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, armorModel,
						ResourceLocation.parse("<#if armor.bodyModelTexture?has_content && armor.bodyModelTexture != "From armor">${modid}:textures/entities/${armor.bodyModelTexture}<#else>${modid}:textures/models/armor/${armor.armorTextureFile}_layer_1.png</#if>"));
			}
		}, ${JavaModName}Items.${armor.getModElement().getRegistryNameUpper()}_CHESTPLATE);
			</#if>

			<#if leggingsModel>
		ArmorRenderer.register(new ArmorRenderer() {
			private HumanoidModel<LivingEntity> armorModel;

			@Override public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity,
					EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
				if (armorModel == null) {
					${armor.leggingsModelName} model = new ${armor.leggingsModelName}(
							Minecraft.getInstance().getEntityModels().bakeLayer(${armor.leggingsModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							"head", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_leg", <#if armor.leggingsModelPartR?has_content>model.${armor.leggingsModelPartR}<#else>new ModelPart(Collections.emptyList(), Collections.emptyMap())</#if>,
							"left_leg", <#if armor.leggingsModelPartL?has_content>model.${armor.leggingsModelPartL}<#else>new ModelPart(Collections.emptyList(), Collections.emptyMap())</#if>)));
				}
				contextModel.copyPropertiesTo(armorModel);
				armorModel.setAllVisible(false);
				armorModel.leftLeg.visible = true;
				armorModel.rightLeg.visible = true;
				ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, armorModel,
						ResourceLocation.parse("<#if armor.leggingsModelTexture?has_content && armor.leggingsModelTexture != "From armor">${modid}:textures/entities/${armor.leggingsModelTexture}<#else>${modid}:textures/models/armor/${armor.armorTextureFile}_layer_2.png</#if>"));
			}
		}, ${JavaModName}Items.${armor.getModElement().getRegistryNameUpper()}_LEGGINGS);
			</#if>

			<#if bootsModel>
		ArmorRenderer.register(new ArmorRenderer() {
			private HumanoidModel<LivingEntity> armorModel;

			@Override public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity,
					EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
				if (armorModel == null) {
					${armor.bootsModelName} model = new ${armor.bootsModelName}(
							Minecraft.getInstance().getEntityModels().bakeLayer(${armor.bootsModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							"head", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
							"right_leg", model.${armor.bootsModelPartR},
							"left_leg", model.${armor.bootsModelPartL})));
				}
				contextModel.copyPropertiesTo(armorModel);
				armorModel.setAllVisible(false);
				armorModel.leftLeg.visible = true;
				armorModel.rightLeg.visible = true;
				ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, armorModel,
						ResourceLocation.parse("<#if armor.bootsModelTexture?has_content && armor.bootsModelTexture != "From armor">${modid}:textures/entities/${armor.bootsModelTexture}<#else>${modid}:textures/models/armor/${armor.armorTextureFile}_layer_1.png</#if>"));
			}
		}, ${JavaModName}Items.${armor.getModElement().getRegistryNameUpper()}_BOOTS);
			</#if>
		</#list>
	}
}
<#-- @formatter:on -->
