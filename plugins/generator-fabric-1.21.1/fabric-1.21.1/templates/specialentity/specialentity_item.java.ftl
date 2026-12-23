<#-- @formatter:off -->

package ${package}.item;

import java.util.List;

import ${package}.${JavaModName};
import ${package}.entity.${name}Entity;
import ${package}.init.${JavaModName}Entities;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Places the custom boat entity. The vanilla {@code BoatItem} can only spawn vanilla boats, so this item mirrors its
 * placement rules while spawning the generated entity type.
 */
public class ${name}Item extends Item {

	public ${name}Item() {
		super(new Item.Properties());
	}

	@Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.pass(stack);
		}

		Vec3 view = player.getViewVector(1.0F);
		List<Entity> entities = level.getEntities(player,
				player.getBoundingBox().expandTowards(view.scale(5.0D)).inflate(1.0D),
				EntitySelector.NO_SPECTATORS.and(Entity::isPickable));
		if (!entities.isEmpty()) {
			Vec3 eye = player.getEyePosition();
			for (Entity entity : entities) {
				if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
					return InteractionResultHolder.pass(stack);
				}
			}
		}

		if (hit.getType() == HitResult.Type.BLOCK) {
			${name}Entity boat = new ${name}Entity(${JavaModName}Entities.${REGISTRYNAME}, level);
			boat.setPos(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
			boat.setYRot(player.getYRot());
			if (!level.noCollision(boat, boat.getBoundingBox())) {
				return InteractionResultHolder.fail(stack);
			}

			if (!level.isClientSide()) {
				level.addFreshEntity(boat);
				level.gameEvent(player, GameEvent.ENTITY_PLACE, hit.getLocation());
				stack.consume(1, player);
			}

			player.awardStat(Stats.ITEM_USED.get(this));
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		return InteractionResultHolder.pass(stack);
	}

}
<#-- @formatter:on -->
