package agentcraft.dreamland.expansion.content.food;

import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Spore Puff Stew (#22): a filling bowl that clears the Toxic Jungle's Decay. */
public class SporePuffStewItem extends StackedBowlFoodItem {

	public SporePuffStewItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide) {
			entity.removeEffect(DreamlandEffects.DECAY.get());
		}
		return super.finishUsingItem(stack, level, entity);
	}
}
