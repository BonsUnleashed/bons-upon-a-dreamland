package agentcraft.dreamland.expansion.compat;

import java.lang.reflect.Method;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * Tells Moonlight (the library under Amendments and Supplementaries) which signs belong to the three Dreamland woods.
 * It finds a wood's parts by the namespace of its planks, and the planks are Dreamland's while the signs are ours. With
 * Amendments' own sign look (its default) a sign it does not know has writing but no board. Reflection only, so
 * nothing is needed at build time and a pack without Moonlight is untouched.
 */
public final class MoonlightWoods {

	private static final String API = "net.mehvahdjukaar.moonlight.api.set.";
	private static final String[] PARTS = { "sign", "wall_sign", "hanging_sign", "wall_hanging_sign" };

	private MoonlightWoods() {
	}

	/** From the mod constructor: finders are only taken before the registries are filled. */
	public static void register() {
		if (!ModList.get().isLoaded("moonlight")) {
			return;
		}
		try {
			Class<?> finder = Class.forName(API + "wood.WoodType$Finder");
			Class<?> wood = Class.forName(API + "wood.WoodType");
			Method simple = finder.getMethod("simple", String.class, String.class, String.class, String.class);
			Method child = finder.getMethod("childBlock", String.class, ResourceLocation.class);
			Method add = Class.forName(API + "BlockSetAPI").getMethod("addBlockTypeFinder", Class.class, Class.forName(API + "BlockType$SetFinder"));
			for (String name : new String[] { "mold_wood", "plum_birch", "tar_bark" }) {
				// the id Moonlight gives the wood by itself, so nothing that is named after it changes
				Object type = simple.invoke(null, "dreamland", name, name + "_planks", name + "_log");
				for (String part : PARTS) {
					child.invoke(type, part, DreamlandExpansion.id(name + "_" + part));
				}
				add.invoke(null, wood, type);
			}
		} catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
			DreamlandExpansion.LOG.warn("Dreamland Expansion: this Moonlight version takes no wood parts, signs may lack their board with Amendments", e);
		}
	}
}
