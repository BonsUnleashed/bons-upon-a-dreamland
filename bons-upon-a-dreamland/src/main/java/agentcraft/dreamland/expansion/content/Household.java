package agentcraft.dreamland.expansion.content;

import java.lang.reflect.Method;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExFlowerPots;
import agentcraft.dreamland.expansion.registry.ExItems;
import agentcraft.dreamland.expansion.registry.ExRealms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/** 2.2: the small things a block or an item is expected to do in a Minecraft house: go into the composter, burn, stand in a pot. */
public final class Household {

	public static void setup() {
		ExFlowerPots.setup();
		compost(0.3F, "blossoming_plum_leaves", "rimed_plum_leaves", "gilded_leaves", "plum_petals", "blossom_curtain", "rime_grass", "silk_kelp", "rimed_plum_sapling", "weeping_plum_sapling", "gilded_sapling");
		compost(0.5F, "rose_lucid_fan", "teal_lucid_fan", "gold_lucid_fan", "lucid_anemone");
		compost(0.65F, "plum", "cave_carrot", "frost_flower", "lantern_pod", "mold_shelf", "avarice_truffle", "spore_sac");
		compost(0.85F, "roast_cave_carrot", "avarishroom");
		compost(1.0F, "plum_pie", "truffle_toast");
		for (String s : new String[] { "plum_birch_leaves", "tar_bark_leaves", "plum_birch_sapling", "tar_bark_sapling", "pink_crab_grass", "glow_fronds", "gold_fronds", "tar_sprouts" }) {
			compost(new ResourceLocation("dreamland", s), 0.3F);
		}
		compost(new ResourceLocation("dreamland", "opaline_marigold"), 0.65F);
		compost(new ResourceLocation("dreamland", "small_golden_cap"), 0.65F);

		DispenserBlock.registerBehavior(ExItems.GLIMMERFIN_BUCKET.get(), new Pour());
		DispenserBlock.registerBehavior(ExRealms.FROST_WATER_BUCKET.get(), new Pour());

		burn(ExBlocks.BLOSSOMING_PLUM_LEAVES.get(), 30, 60);
		burn(ExBlocks.FRUITING_PLUM_BIRCH_LEAVES.get(), 30, 60);
		burn(ExBlocks.BLOSSOM_CURTAIN.get(), 15, 60);
		burn(ExBlocks.PLUM_PETALS.get(), 60, 100);
		burn(ExBlocks.HIVE_WAX.get(), 5, 20);
		burn(ExRealms.RIMED_PLUM_LEAVES.get(), 5, 20);                                       // wet through
	}

	private static void compost(float chance, String... items) {
		for (String s : items) {
			compost(DreamlandExpansion.id(s), chance);
		}
	}

	private static void compost(ResourceLocation id, float chance) {
		Item item = ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
		if (item == null) {
			DreamlandExpansion.LOG.warn("No item {} to compost", id);
		} else if (!ComposterBlock.COMPOSTABLES.containsKey((ItemLike) item)) {
			ComposterBlock.COMPOSTABLES.put(item, chance);
		}
	}

	/** FireBlock.setFlammable: private, and Forge offers no other way for a block that is not a class of its own. */
	private static final Method SET_FLAMMABLE = ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class);

	private static void burn(Block block, int catches, int burns) {
		try {
			SET_FLAMMABLE.invoke(Blocks.FIRE, block, catches, burns);
		} catch (ReflectiveOperationException e) {
			DreamlandExpansion.LOG.warn("{} will not burn", block, e);
		}
	}

	/** A dispenser empties a bucket in front of itself, as it does with vanilla's; where it cannot, it drops the bucket. */
	private static final class Pour extends DefaultDispenseItemBehavior {
		private final DefaultDispenseItemBehavior drop = new DefaultDispenseItemBehavior();

		@Override
		protected ItemStack execute(BlockSource source, ItemStack stack) {
			DispensibleContainerItem bucket = (DispensibleContainerItem) stack.getItem();
			BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
			Level level = source.getLevel();
			if (!bucket.emptyContents(null, level, front, null, stack)) {
				return drop.dispense(source, stack);
			}
			bucket.checkExtraContent(null, level, stack, front);
			return new ItemStack(Items.BUCKET);
		}
	}

	private Household() {
	}
}
