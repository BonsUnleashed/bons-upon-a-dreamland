package agentcraft.dreamland.expansion.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 2.2: flower pots for every small plant of Dreamland, the port's own included (it has none). */
public final class ExFlowerPots {

	/** Plant id and the light it gives in its pot. gen/details.py POTS has the same list. */
	private static final Map<ResourceLocation, RegistryObject<Block>> POTS = new LinkedHashMap<>();
	static {
		for (String p : new String[] { "frost_flower:7", "rime_grass:0", "rimed_plum_sapling:0", "weeping_plum_sapling:0", "gilded_sapling:3", "rose_lucid_fan:5", "teal_lucid_fan:5", "gold_lucid_fan:5", "lucid_anemone:10" }) {
			pot(DreamlandExpansion.MODID, p);
		}
		for (String p : new String[] { "plum_birch_sapling:0", "tar_bark_sapling:0", "opaline_marigold:0", "pink_crab_grass:0", "glow_fronds:9", "gold_fronds:0", "small_golden_cap:0", "tar_sprouts:0", "spore_puff:0", "sponge_puff:0" }) {
			pot("dreamland", p);
		}
	}

	private static void pot(String mod, String plant) {
		String[] s = plant.split(":");
		int light = Integer.parseInt(s[1]);
		ResourceLocation id = new ResourceLocation(mod, s[0]);
		Supplier<Block> what = () -> ForgeRegistries.BLOCKS.getValue(id);
		POTS.put(id, ExBlocks.BLOCKS.register("potted_" + s[0], () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, what,
				Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(state -> light))));
	}

	/** Common setup: tells the empty pot about them. */
	public static void setup() {
		POTS.forEach((plant, pot) -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(plant, pot));
	}

	/** Loads the class before the block register goes to the event bus. */
	public static void init() {
	}

	private ExFlowerPots() {
	}
}
