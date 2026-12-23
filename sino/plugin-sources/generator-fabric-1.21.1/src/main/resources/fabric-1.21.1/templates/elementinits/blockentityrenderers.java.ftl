<#-- @formatter:off -->

/*
 *    MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

@Environment(EnvType.CLIENT) public class ${JavaModName}BlockEntityRenderers {

	public static void clientLoad() {
		<#list w.getGElementsOfType('block')?filter(e -> e.renderType() == 4) as block>
		BlockEntityRenderers.register(${JavaModName}BlockEntities.${block.getModElement().getRegistryNameUpper()}, ${package}.client.renderer.block.${block.getModElement().getName()}Renderer::new);
		</#list>
	}

	// Start of user code block custom block entity renderers
	// End of user code block custom block entity renderers
}
<#-- @formatter:on -->
