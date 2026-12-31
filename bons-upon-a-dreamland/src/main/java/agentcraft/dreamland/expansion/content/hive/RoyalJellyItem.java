package agentcraft.dreamland.expansion.content.hive;

import java.util.List;

import agentcraft.dreamland.expansion.content.food.DrinkItem;
import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Royal jelly (#20): a strong drink, and the food that grows a Larva Symbiote (right-click it onto the helmet). */
public class RoyalJellyItem extends DrinkItem {

	public RoyalJellyItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack jelly, Slot slot, ClickAction action, Player player) {
		return action == ClickAction.SECONDARY && feed(jelly, slot.getItem(), player);
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack jelly, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried) {
		return false;
	}

	static boolean feed(ItemStack jelly, ItemStack helmet, Player player) {
		if (!Symbiote.isSymbiote(helmet) || Symbiote.level(helmet) >= Symbiote.MAX_LEVEL) {
			return false;
		}
		Symbiote.setLevel(helmet, Symbiote.level(helmet) + 1);
		if (!player.getAbilities().instabuild) {
			jelly.shrink(1);
			ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
			if (!player.getInventory().add(bottle)) {
				player.drop(bottle, false);
			}
		}
		player.level().playSound(null, player.blockPosition(), ExSounds.SYMBIOTE_FEED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		ExCriteria.award(player, "feed_symbiote");
		if (Symbiote.level(helmet) >= Symbiote.MAX_LEVEL) {
			ExCriteria.award(player, "symbiote_max");
		}
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("item.dreamland_expansion.royal_jelly.tooltip").withStyle(ChatFormatting.GRAY));
	}
}
