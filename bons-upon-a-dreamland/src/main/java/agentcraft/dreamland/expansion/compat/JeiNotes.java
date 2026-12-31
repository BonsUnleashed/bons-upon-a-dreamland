package agentcraft.dreamland.expansion.compat;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** 2.2: where a thing that has no recipe comes from. JEI finds this class itself; without JEI nobody loads it. An item gets a note by having a text jei.dreamland_expansion.(item). */
@JeiPlugin
public final class JeiNotes implements IModPlugin {

	@Override
	public ResourceLocation getPluginUid() {
		return DreamlandExpansion.id("notes");
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		ForgeRegistries.ITEMS.getEntries().forEach(e -> {
			ResourceLocation id = e.getKey().location();
			String key = "jei." + DreamlandExpansion.MODID + "." + id.getPath();
			if ((id.getNamespace().equals(DreamlandExpansion.MODID) || id.getNamespace().equals("dreamland")) && I18n.exists(key)) {
				registration.addIngredientInfo(new ItemStack(e.getValue()), VanillaTypes.ITEM_STACK, Component.translatable(key));
			}
		});
	}
}
