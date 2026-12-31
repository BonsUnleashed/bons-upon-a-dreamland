package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** 2.2: what hangs on a wall. Five banner patterns, each asking for its own item in the loom, and paintings of the six countries. */
public final class ExBanners {

	public static final DeferredRegister<BannerPattern> PATTERNS = DeferredRegister.create(Registries.BANNER_PATTERN, DreamlandExpansion.MODID);
	public static final DeferredRegister<PaintingVariant> PAINTINGS = DeferredRegister.create(ForgeRegistries.PAINTING_VARIANTS, DreamlandExpansion.MODID);

	public static final String[] NAMES = { "antler", "plume", "pearl", "comb", "horn" };

	static {
		for (String p : NAMES) {
			PATTERNS.register(p, () -> new BannerPattern("dlx_" + p));
		}
		// name, then blocks across and up; gen/pictures.py cuts the textures out of our own photographs of the game
		painting("dawn", 4, 2);
		painting("reef", 4, 3);
		painting("jungle", 2, 3);
		painting("glade", 3, 2);
		painting("bones", 4, 2);
		painting("court", 2, 2);
		painting("moonbell", 2, 2);
		painting("dawnhart", 2, 2);
		painting("gemfowl", 1, 1);
		painting("flurry", 1, 1);
	}

	private static void painting(String name, int wide, int high) {
		PAINTINGS.register(name, () -> new PaintingVariant(wide * 16, high * 16));
	}

	/** Which patterns an item offers in the loom. */
	public static TagKey<BannerPattern> tag(String pattern) {
		return TagKey.create(Registries.BANNER_PATTERN, DreamlandExpansion.id("pattern_item/" + pattern));
	}

	private ExBanners() {
	}
}
