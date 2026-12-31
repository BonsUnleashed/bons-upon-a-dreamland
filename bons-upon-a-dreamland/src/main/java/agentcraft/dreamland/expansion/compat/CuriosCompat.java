package agentcraft.dreamland.expansion.compat;

import agentcraft.dreamland.expansion.content.trinket.TrinketItem;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Loaded only when Curios is installed (DreamlandExpansion checks ModList first). */
public final class CuriosCompat {

	public static void register() {
		register((TrinketItem) ExItems.OPAL_PENDANT.get());
		register((TrinketItem) ExItems.SPORE_SACHET.get());
		register((TrinketItem) ExItems.MIDAS_RING.get());
		register((TrinketItem) ExItems.DAWN_BROOCH.get());
		register((TrinketItem) ExItems.LUCID_PENDANT.get());
	}

	private static void register(TrinketItem item) {
		CuriosApi.registerCurio(item, new ICurioItem() {
			@Override
			public void curioTick(SlotContext context, ItemStack stack) {
				TrinketItem.tick(item.kind, context.entity());
			}

			@Override
			public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
				return true;
			}
		});
	}

	private CuriosCompat() {
	}
}
