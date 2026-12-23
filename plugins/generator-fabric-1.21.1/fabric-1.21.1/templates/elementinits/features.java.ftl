<#-- @formatter:off -->
<#assign hasStructureFeatureClass = w.getElementsOfType("feature")?filter(e -> e.getMetadata("has_nbt_structure")??)?size != 0>

package ${package}.init;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.RandomPatchFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
<#if hasStructureFeatureClass>
import ${package}.world.features.StructureFeature;
import ${package}.world.features.configurations.StructureFeatureConfiguration;
</#if>

import java.util.function.Predicate;

public class ${JavaModName}Features {

	public static void load() {
		<#list w.getGElementsOfType("feature") as feature>
			register("${feature.getModElement().getRegistryName()}", new ${feature.getModElement().getName()}Feature()<#if feature.hasPlacedFeature()>,
				${feature.getModElement().getName()}Feature.GENERATE_BIOMES, GenerationStep.Decoration.${generator.map(feature.generationStep, "generationsteps")?upper_case}</#if>);
		</#list>

		<#list w.getGElementsOfType('plant')?filter(e -> e.generateFeature) as feature>
			register("${feature.getModElement().getRegistryName()}", new RandomPatchFeature(RandomPatchConfiguration.CODEC),
				${feature.getModElement().getName()}Block.GENERATE_BIOMES, GenerationStep.Decoration.VEGETAL_DECORATION);
		</#list>

		<#list w.getGElementsOfType('block')?filter(e -> e.generateFeature) as feature>
			BiomeModifications.addFeature(
				<#if feature.restrictionBiomes?has_content>
					context -> {
						<#list feature.restrictionBiomes as restrictionBiome>
							<#if restrictionBiome.getUnmappedValue().startsWith("#")>
	if (context.hasTag(TagKey.create(Registries.BIOME, ResourceLocation.parse("${restrictionBiome.getUnmappedValue()?substring(1)?replace('mod:', modid + ':')}")))) return true;
<#elseif restrictionBiome.getUnmappedValue().startsWith("TAG:")>
	if (context.hasTag(TagKey.create(Registries.BIOME, ResourceLocation.parse("${restrictionBiome.getUnmappedValue()?substring(4)?replace('mod:', modid + ':')}")))) return true;
<#elseif restrictionBiome.getUnmappedValue().startsWith("CUSTOM:")>
	if (context.getBiomeKey().equals(ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(${JavaModName}.MODID, "${w.getWorkspace().getModElementByName(restrictionBiome.getUnmappedValue()?substring(7)).getRegistryName()}")))) return true;
<#else>
	if (context.getBiomeKey().equals(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("${generator.map(restrictionBiome.getUnmappedValue(), "biomes")}")))) return true;
</#if>

						</#list>
						return false;
					}
				<#else>
					BiomeSelectors.all()
				</#if>,

				GenerationStep.Decoration.UNDERGROUND_ORES,
				ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(${JavaModName}.MODID, "${feature.getModElement().getRegistryName()}"))
			);
		</#list>
		<#if hasStructureFeatureClass>
			register("structure_feature", new StructureFeature(StructureFeatureConfiguration.CODEC));
		</#if>
	}

	private static void register(String registryname, Feature feature, Predicate<BiomeSelectionContext> biomes, GenerationStep.Decoration stage) {
		register(registryname, feature);
		BiomeModifications.addFeature(biomes, stage, ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(${JavaModName}.MODID, registryname)));
	}

	private static void register(String registryname, Feature feature) {
		Registry.register(BuiltInRegistries.FEATURE, ResourceLocation.fromNamespaceAndPath(${JavaModName}.MODID, registryname), feature);
	}
}
<#-- @formatter:on -->
