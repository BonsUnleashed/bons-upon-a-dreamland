package agentcraft.dreamland.expansion.content.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * A bowl of food that stacks (16): eating one keeps the rest of the stack and hands back an empty bowl, as the drinks
 * do with their bottles. Vanilla's BowlFoodItem replaces the whole hand with one bowl, which deleted the other 15
 * bowls of a stack (sweep 2026-10-07).
 */
public class StackedBowlFoodItem extends Item {

	public StackedBowlFoodItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if (entity instanceof Player player && player.getAbilities().instabuild) {
			return result;
		}
		if (result.isEmpty()) {
			return new ItemStack(Items.BOWL);
		}
		if (entity instanceof Player player) {
			ItemStack bowl = new ItemStack(Items.BOWL);
			if (!player.getInventory().add(bowl)) {
				player.drop(bowl, false);
			}
		}
		return result;
	}
}
