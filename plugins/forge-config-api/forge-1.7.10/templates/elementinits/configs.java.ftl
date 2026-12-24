package ${package}.init;

import ${package}.configuration.*;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

import java.io.File;

public class ${JavaModName}Configs {

	private static boolean initialized;

	public static void init(FMLPreInitializationEvent event) {
		init(event.getSuggestedConfigurationFile().getParentFile());
	}

	private static synchronized void init(File configDir) {
		if (initialized)
			return;
		initialized = true;
		<#list configs as config>
		${config.getModElement().getName()}Configuration.init(new File(configDir, "${config.file}.cfg"));
		</#list>
	}

}
