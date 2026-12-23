<#-- @formatter:off -->
package ${package}.mixin;

import ${package}.init.${JavaModName}EnchantmentPower;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

	@Shadow @Final private ContainerLevelAccess access;

	@Redirect(method = "slotsChanged", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentCost(Lnet/minecraft/util/RandomSource;IILnet/minecraft/world/item/ItemStack;)I"))
	private int mcreator$getEnchantmentCost(RandomSource random, int slot, int bookshelves, ItemStack stack) {
		return EnchantmentHelper.getEnchantmentCost(random, slot, bookshelves + this.mcreator$extraPower(), stack);
	}

	private int mcreator$extraPower() {
		int[] extra = {0};
		this.access.execute((level, tablePos) -> {
			for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
				BlockPos bookshelfPos = tablePos.offset(offset);
				if (EnchantingTableBlock.isValidBookShelf(level, tablePos, bookshelfPos)) {
					BlockState state = level.getBlockState(bookshelfPos);
					int power = ${JavaModName}EnchantmentPower.get(state.getBlock());
					if (power > 1) {
						extra[0] += power - 1;
					}
				}
			}
		});
		return extra[0];
	}
}
<#-- @formatter:on -->
