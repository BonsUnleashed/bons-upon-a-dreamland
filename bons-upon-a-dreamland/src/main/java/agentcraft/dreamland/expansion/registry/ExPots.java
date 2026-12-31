package agentcraft.dreamland.expansion.registry;

import java.util.Map;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Decorated pot patterns for the Dreamland sherds (#17; two more in 2.2). The pattern texture of key dreamland_expansion:X is
 * assets/dreamland_expansion/textures/entity/decorated_pot/X.png; the sherd item -> pattern mapping is added to
 * vanilla's lookup by a small mixin (DecoratedPotPatternsMixin), the one place 1.20.1 has no Forge hook.
 */
public final class ExPots {

	public static final DeferredRegister<String> PATTERNS = DeferredRegister.create(Registries.DECORATED_POT_PATTERNS, DreamlandExpansion.MODID);

	public static final RegistryObject<String> SPORE = PATTERNS.register("spore_pottery_pattern", () -> "spore_pottery_pattern");
	public static final RegistryObject<String> LARVA = PATTERNS.register("larva_pottery_pattern", () -> "larva_pottery_pattern");
	public static final RegistryObject<String> OPAL = PATTERNS.register("opal_pottery_pattern", () -> "opal_pottery_pattern");

	public static final RegistryObject<String> DAWN = PATTERNS.register("dawn_pottery_pattern", () -> "dawn_pottery_pattern");
	public static final RegistryObject<String> PEARL = PATTERNS.register("pearl_pottery_pattern", () -> "pearl_pottery_pattern");

	/** Built on first use (the items exist by then); the pot renderer asks four times per pot per frame. */
	private static volatile Map<Item, ResourceKey<String>> byItem;

	public static ResourceKey<String> patternFor(Item item) {
		Map<Item, ResourceKey<String>> map = byItem;
		if (map == null) {
			map = Map.of(ExItems.SPORE_POTTERY_SHERD.get(), SPORE.getKey(), ExItems.LARVA_POTTERY_SHERD.get(), LARVA.getKey(),
					ExItems.OPAL_POTTERY_SHERD.get(), OPAL.getKey(), ExItems.DAWN_POTTERY_SHERD.get(), DAWN.getKey(), ExItems.PEARL_POTTERY_SHERD.get(), PEARL.getKey());
			byItem = map;
		}
		return map.get(item);
	}

	private ExPots() {
	}
}
