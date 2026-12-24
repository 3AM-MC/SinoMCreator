package ${package}.init;

import ${package}.configuration.*;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ModInitializer;

public class ${JavaModName}Configs implements ModInitializer {

	@Override
	public void onInitialize() {
		<#list configs as config>
		ConfigRegistry.INSTANCE.register("${modid}", ModConfig.Type.<#if config.configType == 0>LOCAL<#elseif config.configType == 2>CLIENT<#else>SYNCED</#if>, ${config.getModElement().getName()}Configuration.SPEC, "${config.file}.toml");
		</#list>
	}

}
