package agentcraft.dreamland.expansion.registry;

import java.util.function.Consumer;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.realm.DawnIceBlock;
import agentcraft.dreamland.expansion.content.realm.FrostFlowerBlock;
import agentcraft.dreamland.expansion.content.realm.FrostWaterBlock;
import agentcraft.dreamland.expansion.content.realm.ReefPlantBlock;
import agentcraft.dreamland.expansion.content.plant.DreamSaplingBlock;
import agentcraft.dreamland.expansion.content.realm.RimeGrassBlock;
import agentcraft.dreamland.expansion.content.realm.RimedLeavesBlock;
import agentcraft.dreamland.expansion.content.realm.SeashellBlock;
import agentcraft.dreamland.expansion.content.realm.SilkKelpBlock;
import agentcraft.dreamland.expansion.content.scenery.CurtainBlock;
import agentcraft.dreamland.expansion.content.scenery.TelescopeBlock;
import agentcraft.dreamland.expansion.world.realm.FrostScenery;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 2.1: what the two new biomes are made of. Dawnic Frostfield: dragoni7 drew froststone, frost, permafrost, dawn ice and frost
 * water for it and never released it (LGPL-3.0 sources); the rest is ours. Lucid Reef: ours.
 */
public final class ExRealms {

	public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, DreamlandExpansion.MODID);
	public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, DreamlandExpansion.MODID);

	// ---------------------------------------------------------------- Dawnic Frostfield
	public static final RegistryObject<Block> FROSTSTONE = ExBlocks.withItem("froststone", () -> new Block(stone(MapColor.CLAY).strength(1.5F, 6.0F)));
	public static final RegistryObject<Block> FROSTSTONE_BRICKS = ExBlocks.withItem("froststone_bricks", () -> new Block(stone(MapColor.CLAY).strength(1.5F, 6.0F).sound(SoundType.DEEPSLATE_BRICKS)));
	public static final RegistryObject<Block> PERMAFROST = ExBlocks.withItem("permafrost", () -> new Block(stone(MapColor.COLOR_BLUE).strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE)));
	public static final RegistryObject<Block> FROST = ExBlocks.withItem("frost", () -> new Block(Properties.of().mapColor(MapColor.ICE).strength(0.5F).sound(SoundType.SNOW)));
	public static final RegistryObject<Block> DAWN_ICE = ExBlocks.withItem("dawn_ice", () -> new DawnIceBlock(Properties.of().mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.CHIME)
			.strength(0.6F).friction(0.98F).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 6).isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false)
			.isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
	public static final RegistryObject<Block> FROST_FLOWER = ExBlocks.withItem("frost_flower", () -> new FrostFlowerBlock(Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak()
			.sound(SoundType.AMETHYST_CLUSTER).pushReaction(PushReaction.DESTROY).lightLevel(s -> 7)));
	public static final RegistryObject<Block> RIMED_PLUM_LEAVES = ExBlocks.withItem("rimed_plum_leaves", () -> new RimedLeavesBlock(Properties.copy(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get()).mapColor(MapColor.SNOW)));
	public static final RegistryObject<Block> RIME_CURTAIN = ExBlocks.withItem("rime_curtain", () -> new CurtainBlock(Properties.of().mapColor(MapColor.ICE).noCollission().instabreak()
			.sound(SoundType.GLASS).noOcclusion().pushReaction(PushReaction.DESTROY)));
	public static final RegistryObject<Block> DAWN_LANTERN = ExBlocks.withItem("dawn_lantern", () -> new LanternBlock(Properties.copy(net.minecraft.world.level.block.Blocks.LANTERN).mapColor(MapColor.COLOR_PINK).lightLevel(s -> 15)));
	static {
		set("froststone", FROSTSTONE);
		set("froststone_brick", FROSTSTONE_BRICKS);
	}
	// 2.2
	public static final RegistryObject<Block> CHISELED_FROSTSTONE = ExBlocks.withItem("chiseled_froststone", () -> new Block(Properties.copy(FROSTSTONE_BRICKS.get())));
	public static final RegistryObject<Block> FROSTSTONE_PILLAR = ExBlocks.withItem("froststone_pillar", () -> new RotatedPillarBlock(Properties.copy(FROSTSTONE_BRICKS.get())));
	public static final RegistryObject<Block> PERMAFROST_BRICKS = ExBlocks.withItem("permafrost_bricks", () -> new Block(stone(MapColor.COLOR_BLUE).strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE_BRICKS)));
	public static final RegistryObject<Block> DAWN_ICE_BRICKS = ExBlocks.withItem("dawn_ice_bricks", () -> new DawnIceBlock(Properties.copy(DAWN_ICE.get()).strength(0.8F).friction(0.6F)));
	public static final RegistryObject<Block> RIME_GRASS = ExBlocks.withItem("rime_grass", () -> new RimeGrassBlock(Properties.of().mapColor(MapColor.ICE).noCollission().instabreak().replaceable()
			.sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY)));
	public static final RegistryObject<Block> RIMED_PLUM_SAPLING = ExBlocks.withItem("rimed_plum_sapling", () -> new DreamSaplingBlock(FrostScenery.Trees::plant, FrostFlowerBlock::cold, false, ExBlocks.sapling(MapColor.SNOW)));
	static {
		set("permafrost_brick", PERMAFROST_BRICKS);
	}
	/** Stands on the deck of the Dawn Watch and under the dome of the Opal Observatory. */
	public static final RegistryObject<Block> TELESCOPE = ExBlocks.withItem("telescope", () -> new TelescopeBlock(Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.0F).sound(SoundType.COPPER)
			.noOcclusion().pushReaction(PushReaction.DESTROY)));

	// ---------------------------------------------------------------- Lucid Reef
	public static final RegistryObject<Block> PEARL_SILT = ExBlocks.withItem("pearl_silt", () -> new Block(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND)));
	public static final RegistryObject<Block> NACRE = ExBlocks.withItem("nacre", () -> new Block(stone(MapColor.QUARTZ).strength(1.2F, 5.0F).sound(SoundType.CALCITE)));
	public static final RegistryObject<Block> NACRE_TILES = ExBlocks.withItem("nacre_tiles", () -> new Block(stone(MapColor.QUARTZ).strength(1.2F, 5.0F).sound(SoundType.CALCITE)));
	static {
		set("nacre", NACRE);
		set("nacre_tile", NACRE_TILES);
	}
	public static final RegistryObject<Block> CHISELED_NACRE = ExBlocks.withItem("chiseled_nacre", () -> new Block(Properties.copy(NACRE.get())));
	public static final RegistryObject<Block> NACRE_PILLAR = ExBlocks.withItem("nacre_pillar", () -> new RotatedPillarBlock(Properties.copy(NACRE.get())));
	public static final RegistryObject<Block> SEASHELLS = ExBlocks.withItem("seashells", () -> new SeashellBlock(Properties.of().mapColor(MapColor.QUARTZ).noCollission().instabreak().sound(SoundType.CALCITE)
			.noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(s -> 1)));
	/** Order: rose, teal, gold. The gold one is the lamp of the reef; the others give a softer light, or the nacre and the silt beside them stay black in deep water. */
	public static final String[] CORALS = { "rose", "teal", "gold" };
	private static final MapColor[] CORAL_COLORS = { MapColor.COLOR_PINK, MapColor.COLOR_CYAN, MapColor.GOLD };
	@SuppressWarnings("unchecked")
	public static final RegistryObject<Block>[] LUCID_CORAL = new RegistryObject[3], LUCID_FAN = new RegistryObject[3];
	static {
		for (int i = 0; i < 3; i++) {
			final int c = i;
			LUCID_CORAL[i] = ExBlocks.withItem(CORALS[i] + "_lucid_coral", () -> new Block(stone(CORAL_COLORS[c]).strength(1.0F, 4.0F).sound(SoundType.CORAL_BLOCK).lightLevel(s -> c == 2 ? 11 : 8)));
		}
		for (int i = 0; i < 3; i++) {
			final int c = i;
			LUCID_FAN[i] = ExBlocks.withItem(CORALS[i] + "_lucid_fan", () -> new ReefPlantBlock(plant(CORAL_COLORS[c]).lightLevel(s -> 5)));
		}
	}
	public static final RegistryObject<Block> LUCID_ANEMONE = ExBlocks.withItem("lucid_anemone", () -> new ReefPlantBlock(plant(MapColor.COLOR_PURPLE).lightLevel(s -> 10)));
	public static final RegistryObject<Block> SILK_KELP = ExBlocks.withItem("silk_kelp", () -> new SilkKelpBlock(plant(MapColor.COLOR_CYAN).lightLevel(s -> s.getValue(SilkKelpBlock.TIP) ? 10 : 0)));
	public static final RegistryObject<Block> PEARL_LAMP = ExBlocks.withItem("pearl_lamp", () -> new Block(Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BELL).strength(0.8F).sound(SoundType.FROGLIGHT).lightLevel(s -> 15)));

	// ---------------------------------------------------------------- frost water
	private static ForgeFlowingFluid.Properties frostWater() {
		return new ForgeFlowingFluid.Properties(FROST_WATER_TYPE, FROST_WATER, FROST_WATER_FLOWING).block(FROST_WATER_BLOCK).bucket(FROST_WATER_BUCKET).tickRate(8);
	}

	public static final RegistryObject<FluidType> FROST_WATER_TYPE = FLUID_TYPES.register("frost_water", () -> new FluidType(FluidType.Properties.create()
			.descriptionId("block.dreamland_expansion.frost_water").supportsBoating(true).canExtinguish(true).canDrown(true).canSwim(true).canHydrate(false).fallDistanceModifier(0F).lightLevel(7)
			.temperature(260).density(1050).viscosity(1300).pathType(BlockPathTypes.DAMAGE_OTHER).adjacentPathType(BlockPathTypes.WATER_BORDER)
			.sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)) {
		/**
		 * Animals paddle by themselves (FloatGoal) as long as the game says they can swim here. ToadLib 1.1.5 answers "no" for every creature in every
		 * fluid of a mod (its condition is the wrong way round): without this they sink to the bottom of a pool one block deep and drown.
		 */
		@Override
		public boolean move(FluidState state, LivingEntity who, Vec3 wish, double gravity) {
			if (who instanceof Mob mob && mob.getNavigation().canFloat() && !mob.canSwimInFluidType(this) && mob.getFluidTypeHeight(this) > mob.getFluidJumpThreshold() && mob.getRandom().nextFloat() < 0.8F) {
				mob.jumpInFluid(this);
			}
			return false;                                                                                    // the rest as in water
		}

		@Override
		public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
			consumer.accept(new IClientFluidTypeExtensions() {
				private static final ResourceLocation STILL = DreamlandExpansion.id("block/frost_water_still"), FLOW = DreamlandExpansion.id("block/frost_water_flow");

				@Override
				public ResourceLocation getStillTexture() {
					return STILL;
				}

				@Override
				public ResourceLocation getFlowingTexture() {
					return FLOW;
				}

				@Override
				public ResourceLocation getOverlayTexture() {
					return STILL;
				}
			});
		}
	});
	public static final RegistryObject<FlowingFluid> FROST_WATER = FLUIDS.register("frost_water", () -> new ForgeFlowingFluid.Source(frostWater()));
	public static final RegistryObject<FlowingFluid> FROST_WATER_FLOWING = FLUIDS.register("flowing_frost_water", () -> new ForgeFlowingFluid.Flowing(frostWater()));
	public static final RegistryObject<LiquidBlock> FROST_WATER_BLOCK = ExBlocks.BLOCKS.register("frost_water", () -> new FrostWaterBlock(() -> FROST_WATER.get(),
			Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).replaceable().noCollission().strength(100F).pushReaction(PushReaction.DESTROY).noLootTable().liquid().lightLevel(s -> 7)));

	// ---------------------------------------------------------------- items
	public static final RegistryObject<Item> FROST_WATER_BUCKET = ExItems.ITEMS.register("frost_water_bucket", () -> new BucketItem(() -> FROST_WATER.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	public static final RegistryObject<Item> DAWN_ANTLER = ExItems.ITEMS.register("dawn_antler", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> LUCID_PEARL = ExItems.ITEMS.register("lucid_pearl", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

	private static Properties stone(MapColor color) {
		return Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops();
	}

	private static Properties plant(MapColor color) {
		return Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.WET_GRASS).noOcclusion().pushReaction(PushReaction.DESTROY);
	}

	private static void set(String id, RegistryObject<Block> base) {
		ExBlocks.withItem(id + "_stairs", () -> new StairBlock(() -> base.get().defaultBlockState(), Properties.copy(base.get())));
		ExBlocks.withItem(id + "_slab", () -> new SlabBlock(Properties.copy(base.get())));
		ExBlocks.withItem(id + "_wall", () -> new WallBlock(Properties.copy(base.get()).forceSolidOn()));
	}

	/** Loads the class, so that everything above is in its register before the registers go to the event bus. */
	public static void init() {
	}

	private ExRealms() {
	}
}