<#-- @formatter:off -->
package ${package}.init;

import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;

public class ${JavaModName}EnchantmentPower {

	private static final Map<Block, Integer> POWER = new HashMap<>();

	public static void register(Block block, int power) {
		POWER.put(block, power);
	}

	public static int get(Block block) {
		return POWER.getOrDefault(block, 1);
	}
}
<#-- @formatter:on -->
