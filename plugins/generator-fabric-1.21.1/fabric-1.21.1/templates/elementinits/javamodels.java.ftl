<#-- @formatter:off -->

/*
 *    MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

@Environment(EnvType.CLIENT) public class ${JavaModName}Models {

	public static void clientLoad() {
		<#list javamodels as model>
		EntityModelLayerRegistry.registerModelLayer(${package}.client.model.${model.getReadableName()}.LAYER_LOCATION, ${package}.client.model.${model.getReadableName()}::createBodyLayer);
		</#list>
	}

	// Start of user code block custom models
	// End of user code block custom models
}
<#-- @formatter:on -->
