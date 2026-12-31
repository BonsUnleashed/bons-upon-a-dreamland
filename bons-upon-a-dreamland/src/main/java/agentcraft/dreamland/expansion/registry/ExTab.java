package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ExTab {

	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DreamlandExpansion.MODID);

	public static final RegistryObject<CreativeModeTab> TAB = TABS.register("dreamland_expansion", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.dreamland_expansion"))
			.icon(() -> new ItemStack(ExItems.OPAL_PENDANT.get()))
			.displayItems((parameters, output) -> {
				for (RegistryObject<Item> item : ExItems.ITEMS.getEntries()) {
					output.accept(item.get());
				}
			})
			.build());

	private ExTab() {
	}
}
