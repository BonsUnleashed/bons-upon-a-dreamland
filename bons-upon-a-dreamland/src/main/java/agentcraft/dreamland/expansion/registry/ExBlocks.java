package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.content.scenery.BlossomLeavesBlock;
import agentcraft.dreamland.expansion.content.scenery.CurtainBlock;
import agentcraft.dreamland.expansion.content.scenery.FigureBlock;
import agentcraft.dreamland.expansion.content.scenery.GildedLeavesBlock;
import agentcraft.dreamland.expansion.content.scenery.MoldShelfBlock;
import agentcraft.dreamland.expansion.content.scenery.SporeVentBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.GlassBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.archaeology.SuspiciousTarMudBlock;
import agentcraft.dreamland.expansion.content.cave.AvarishroomBlock;
import agentcraft.dreamland.expansion.content.cave.CaveCarrotBlock;
import agentcraft.dreamland.expansion.content.egg.AncientNestBlock;
import agentcraft.dreamland.expansion.content.food.FruitingPlumLeavesBlock;
import agentcraft.dreamland.expansion.content.hive.RoyalJellyCellBlock;
import agentcraft.dreamland.expansion.content.plant.DreamSaplingBlock;
import agentcraft.dreamland.expansion.content.purity.PurityWardBlock;
import agentcraft.dreamland.expansion.content.wood.ExSigns;
import agentcraft.dreamland.expansion.world.feature.GildedTreeFeature;
import agentcraft.dreamland.expansion.world.feature.WeepingPlumFeature;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExBlocks {

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DreamlandExpansion.MODID);

	/** Every block that has an item of the same name, in creative-tab order. */
	public static final List<RegistryObject<Block>> WITH_ITEMS = new ArrayList<>();

	// ---------------------------------------------------------------- woods: signs and hanging signs (#24)
	public static final WoodType MOLD_WOOD = WoodType.register(new WoodType(DreamlandExpansion.MODID + ":mold_wood", BlockSetType.OAK));
	public static final WoodType PLUM_BIRCH = WoodType.register(new WoodType(DreamlandExpansion.MODID + ":plum_birch", BlockSetType.OAK));
	public static final WoodType TAR_BARK = WoodType.register(new WoodType(DreamlandExpansion.MODID + ":tar_bark", BlockSetType.OAK));
	public static final WoodType[] WOOD_TYPES = { MOLD_WOOD, PLUM_BIRCH, TAR_BARK };
	public static final String[] WOOD_NAMES = { "mold_wood", "plum_birch", "tar_bark" };

	public static final RegistryObject<Block>[] SIGN = new RegistryObject[3];
	public static final RegistryObject<Block>[] WALL_SIGN = new RegistryObject[3];
	public static final RegistryObject<Block>[] HANGING_SIGN = new RegistryObject[3];
	public static final RegistryObject<Block>[] WALL_HANGING_SIGN = new RegistryObject[3];

	static {
		MapColor[] colors = { MapColor.COLOR_CYAN, MapColor.COLOR_PURPLE, MapColor.COLOR_PINK };
		for (int i = 0; i < 3; i++) {
			final WoodType type = WOOD_TYPES[i];
			final MapColor color = colors[i];
			final String n = WOOD_NAMES[i];
			SIGN[i] = BLOCKS.register(n + "_sign", () -> new ExSigns.Standing(Properties.copy(Blocks.OAK_SIGN).mapColor(color), type));
			final RegistryObject<Block> standing = SIGN[i];
			WALL_SIGN[i] = BLOCKS.register(n + "_wall_sign", () -> new ExSigns.Wall(Properties.copy(Blocks.OAK_WALL_SIGN).mapColor(color).lootFrom(standing), type));
			HANGING_SIGN[i] = BLOCKS.register(n + "_hanging_sign", () -> new ExSigns.Ceiling(Properties.copy(Blocks.OAK_HANGING_SIGN).mapColor(color), type));
			final RegistryObject<Block> ceiling = HANGING_SIGN[i];
			WALL_HANGING_SIGN[i] = BLOCKS.register(n + "_wall_hanging_sign", () -> new ExSigns.WallHanging(Properties.copy(Blocks.OAK_WALL_HANGING_SIGN).mapColor(color).lootFrom(ceiling), type));
		}
	}

	// ---------------------------------------------------------------- stone and hive building sets (#24)
	public static final RegistryObject<Block> POROUS_STONE_STAIRS = stairs("porous_stone_stairs", () -> DreamlandBlocks.POROUS_STONE.block().get());
	public static final RegistryObject<Block> POROUS_STONE_SLAB = slab("porous_stone_slab", () -> DreamlandBlocks.POROUS_STONE.block().get());
	public static final RegistryObject<Block> POROUS_STONE_WALL = wall("porous_stone_wall", () -> DreamlandBlocks.POROUS_STONE.block().get());
	public static final RegistryObject<Block> POROUS_STONE_BRICKS = withItem("porous_stone_bricks", () -> new Block(Properties.copy(DreamlandBlocks.POROUS_STONE.block().get()).strength(1.5F, 6.0F)));
	public static final RegistryObject<Block> POROUS_STONE_BRICK_STAIRS = stairs("porous_stone_brick_stairs", () -> POROUS_STONE_BRICKS.get());
	public static final RegistryObject<Block> POROUS_STONE_BRICK_SLAB = slab("porous_stone_brick_slab", () -> POROUS_STONE_BRICKS.get());
	public static final RegistryObject<Block> POROUS_STONE_BRICK_WALL = wall("porous_stone_brick_wall", () -> POROUS_STONE_BRICKS.get());

	public static final RegistryObject<Block> PURE_STONE_STAIRS = stairs("pure_stone_stairs", () -> DreamlandBlocks.PURE_STONE.block().get());
	public static final RegistryObject<Block> PURE_STONE_SLAB = slab("pure_stone_slab", () -> DreamlandBlocks.PURE_STONE.block().get());
	public static final RegistryObject<Block> PURE_STONE_WALL = wall("pure_stone_wall", () -> DreamlandBlocks.PURE_STONE.block().get());
	public static final RegistryObject<Block> PURE_STONE_BRICKS = withItem("pure_stone_bricks", () -> new Block(Properties.copy(DreamlandBlocks.PURE_STONE.block().get()).sound(SoundType.DEEPSLATE_BRICKS)));
	public static final RegistryObject<Block> PURE_STONE_BRICK_STAIRS = stairs("pure_stone_brick_stairs", () -> PURE_STONE_BRICKS.get());
	public static final RegistryObject<Block> PURE_STONE_BRICK_SLAB = slab("pure_stone_brick_slab", () -> PURE_STONE_BRICKS.get());
	public static final RegistryObject<Block> PURE_STONE_BRICK_WALL = wall("pure_stone_brick_wall", () -> PURE_STONE_BRICKS.get());

	public static final RegistryObject<Block> DRIED_TAR_STAIRS = stairs("dried_tar_stairs", () -> DreamlandBlocks.DRIED_TAR.block().get());
	public static final RegistryObject<Block> DRIED_TAR_SLAB = slab("dried_tar_slab", () -> DreamlandBlocks.DRIED_TAR.block().get());
	public static final RegistryObject<Block> DRIED_TAR_WALL = wall("dried_tar_wall", () -> DreamlandBlocks.DRIED_TAR.block().get());
	public static final RegistryObject<Block> DRIED_TAR_BRICKS = withItem("dried_tar_bricks", () -> new Block(Properties.copy(DreamlandBlocks.DRIED_TAR.block().get()).strength(1.5F, 6.0F)));
	public static final RegistryObject<Block> DRIED_TAR_BRICK_STAIRS = stairs("dried_tar_brick_stairs", () -> DRIED_TAR_BRICKS.get());
	public static final RegistryObject<Block> DRIED_TAR_BRICK_SLAB = slab("dried_tar_brick_slab", () -> DRIED_TAR_BRICKS.get());
	public static final RegistryObject<Block> DRIED_TAR_BRICK_WALL = wall("dried_tar_brick_wall", () -> DRIED_TAR_BRICKS.get());

	public static final RegistryObject<Block> PACKED_TAR_MUD_STAIRS = stairs("packed_tar_mud_stairs", () -> DreamlandBlocks.PACKED_TAR_MUD.block().get());
	public static final RegistryObject<Block> PACKED_TAR_MUD_SLAB = slab("packed_tar_mud_slab", () -> DreamlandBlocks.PACKED_TAR_MUD.block().get());
	public static final RegistryObject<Block> PACKED_TAR_MUD_WALL = wall("packed_tar_mud_wall", () -> DreamlandBlocks.PACKED_TAR_MUD.block().get());

	public static final RegistryObject<Block> HIVE_STAIRS = stairs("hive_stairs", () -> DreamlandBlocks.HIVE_BLOCK.block().get());
	public static final RegistryObject<Block> HIVE_SLAB = slab("hive_slab", () -> DreamlandBlocks.HIVE_BLOCK.block().get());
	public static final RegistryObject<Block> HIVE_WALL = wall("hive_wall", () -> DreamlandBlocks.HIVE_BLOCK.block().get());
	public static final RegistryObject<Block> HIVE_TILES = withItem("hive_tiles", () -> new Block(Properties.copy(DreamlandBlocks.HIVE_BLOCK.block().get())));
	public static final RegistryObject<Block> HIVE_TILE_STAIRS = stairs("hive_tile_stairs", () -> HIVE_TILES.get());
	public static final RegistryObject<Block> HIVE_TILE_SLAB = slab("hive_tile_slab", () -> HIVE_TILES.get());
	public static final RegistryObject<Block> HIVE_TILE_WALL = wall("hive_tile_wall", () -> HIVE_TILES.get());

	// ---------------------------------------------------------------- lanterns (#24)
	public static final RegistryObject<Block> OPAL_LANTERN = lantern("opal_lantern", MapColor.COLOR_PURPLE);
	public static final RegistryObject<Block> KUNZITE_LANTERN = lantern("kunzite_lantern", MapColor.COLOR_PINK);
	public static final RegistryObject<Block> JELLY_LANTERN = lantern("jelly_lantern", MapColor.COLOR_CYAN);

	// ---------------------------------------------------------------- tar asphalt (#23)
	public static final RegistryObject<Block> TAR_ASPHALT = withItem("tar_asphalt", () -> new Block(asphalt()));
	public static final RegistryObject<Block> TAR_ASPHALT_STAIRS = withItem("tar_asphalt_stairs", () -> new StairBlock(() -> TAR_ASPHALT.get().defaultBlockState(), asphalt()));
	public static final RegistryObject<Block> TAR_ASPHALT_SLAB = withItem("tar_asphalt_slab", () -> new SlabBlock(asphalt()));

	// ---------------------------------------------------------------- cave crops, soils, petrified wood, Avarishroom (#4)
	public static final RegistryObject<Block> CAVE_SOIL = withItem("cave_soil", () -> new Block(Properties.copy(Blocks.ROOTED_DIRT).mapColor(MapColor.TERRACOTTA_BROWN).sound(SoundType.ROOTED_DIRT)));
	public static final RegistryObject<Block> DEEP_SOIL = withItem("deep_soil", () -> new Block(Properties.copy(Blocks.ROOTED_DIRT).mapColor(MapColor.TERRACOTTA_GRAY).strength(0.8F).sound(SoundType.ROOTED_DIRT)));
	public static final RegistryObject<Block> CAVE_CARROTS = BLOCKS.register("cave_carrots", () -> new CaveCarrotBlock(Properties.copy(Blocks.CARROTS).lightLevel(s -> s.getValue(CaveCarrotBlock.AGE) >= 7 ? 3 : 0)));
	public static final RegistryObject<Block> PETRIFIED_LOG = withItem("petrified_log", () -> new RotatedPillarBlock(petrified()));
	public static final RegistryObject<Block> PETRIFIED_WOOD = withItem("petrified_wood", () -> new RotatedPillarBlock(petrified()));
	public static final RegistryObject<Block> AVARISHROOM = withItem("avarishroom", () -> new AvarishroomBlock(Properties.of().mapColor(MapColor.GOLD)
			.sound(SoundType.FUNGUS).strength(0.6F).noOcclusion().pushReaction(PushReaction.DESTROY).randomTicks()
			.lightLevel(s -> 2 + 2 * s.getValue(AvarishroomBlock.AGE))));

	// ---------------------------------------------------------------- food (#22)
	// a state of plum birch leaves (bone meal makes it, picking reverts it): no item of its own, it drops as plum birch leaves
	public static final RegistryObject<Block> FRUITING_PLUM_BIRCH_LEAVES = BLOCKS.register("fruiting_plum_birch_leaves", () -> new FruitingPlumLeavesBlock(Properties.copy(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get())));

	// ---------------------------------------------------------------- hive progression (#20)
	public static final RegistryObject<Block> ROYAL_JELLY_CELL = withItem("royal_jelly_cell", () -> new RoyalJellyCellBlock(Properties.copy(DreamlandBlocks.HIVE_BLOCK.block().get()).randomTicks()
			.lightLevel(s -> s.getValue(RoyalJellyCellBlock.FILLED) ? 7 : 2)));

	// ---------------------------------------------------------------- purity against blight (#18)
	public static final RegistryObject<Block> PURITY_WARD = withItem("purity_ward", () -> new PurityWardBlock(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 6.0F).sound(SoundType.AMETHYST).noOcclusion()
			.lightLevel(s -> 11)));

	// ---------------------------------------------------------------- Ancient Eggs (#3)
	public static final RegistryObject<Block> ANCIENT_NEST = withItem("ancient_nest", () -> new AncientNestBlock(Properties.of().mapColor(MapColor.TERRACOTTA_PURPLE)
			.strength(1.2F, 3.0F).sound(SoundType.PACKED_MUD).noOcclusion()));

	// ---------------------------------------------------------------- tar pit archaeology (#17)
	public static final RegistryObject<Block> SUSPICIOUS_TAR_MUD = withItem("suspicious_tar_mud", () -> new SuspiciousTarMudBlock(
			() -> DreamlandBlocks.TAR_MUD.block().get(), Properties.copy(Blocks.SUSPICIOUS_GRAVEL).mapColor(MapColor.TERRACOTTA_PURPLE).sound(SoundType.SUSPICIOUS_GRAVEL),
			SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL_COMPLETED));

	// ================================================================ 2.0: large places and scenery
	public static final RegistryObject<Block> SPORE_VENT = withItem("spore_vent", () -> new SporeVentBlock(Properties.copy(DreamlandBlocks.POROUS_STONE.block().get()).randomTicks()
			.lightLevel(s -> s.getValue(SporeVentBlock.BLOWING) ? 12 : 4)));
	public static final RegistryObject<Block> MOLD_SHELF = withItem("mold_shelf", () -> new MoldShelfBlock(Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.4F).sound(SoundType.FUNGUS).lightLevel(s -> 9).noOcclusion().pushReaction(PushReaction.DESTROY)));
	public static final RegistryObject<Block> LANTERN_POD = withItem("lantern_pod", () -> new LanternBlock(Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.3F).sound(SoundType.FROGLIGHT)
			.noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(s -> 15)));

	public static final RegistryObject<Block> ROSE_OPAL_CRYSTAL = withItem("rose_opal_crystal", () -> new GlassBlock(crystal(MapColor.COLOR_PINK, 7)));
	public static final RegistryObject<Block> MINT_OPAL_CRYSTAL = withItem("mint_opal_crystal", () -> new GlassBlock(crystal(MapColor.COLOR_LIGHT_GREEN, 7)));
	public static final RegistryObject<Block> SUN_OPAL_CRYSTAL = withItem("sun_opal_crystal", () -> new GlassBlock(crystal(MapColor.COLOR_YELLOW, 7)));
	public static final RegistryObject<Block> BLOSSOMING_PLUM_LEAVES = withItem("blossoming_plum_leaves", () -> new BlossomLeavesBlock(Properties.copy(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get()).mapColor(MapColor.COLOR_PINK)));
	public static final RegistryObject<Block> BLOSSOM_CURTAIN = withItem("blossom_curtain", () -> new CurtainBlock(Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak()
			.sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY).ignitedByLava()));
	public static final RegistryObject<Block> PLUM_PETALS = withItem("plum_petals", () -> new CarpetBlock(Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().strength(0.1F)
			.sound(SoundType.PINK_PETALS).noOcclusion().pushReaction(PushReaction.DESTROY)));

	public static final RegistryObject<Block> BANDED_DROUGHT_STONE = withItem("banded_drought_stone", () -> new Block(Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.4F, 5.0F)));
	public static final RegistryObject<Block> BANDED_DROUGHT_STONE_STAIRS = stairs("banded_drought_stone_stairs", () -> BANDED_DROUGHT_STONE.get());
	public static final RegistryObject<Block> BANDED_DROUGHT_STONE_SLAB = slab("banded_drought_stone_slab", () -> BANDED_DROUGHT_STONE.get());
	public static final RegistryObject<Block> BANDED_DROUGHT_STONE_WALL = wall("banded_drought_stone_wall", () -> BANDED_DROUGHT_STONE.get());
	public static final RegistryObject<Block> WEATHERED_BONE = withItem("weathered_bone", () -> new RotatedPillarBlock(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
			.instrument(NoteBlockInstrument.XYLOPHONE).requiresCorrectToolForDrops().strength(2.0F).sound(SoundType.BONE_BLOCK)));

	public static final RegistryObject<Block> JELLY_CURTAIN = withItem("jelly_curtain", () -> new CurtainBlock(Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak()
			.sound(SoundType.HONEY_BLOCK).noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(s -> s.getValue(CurtainBlock.TIP) ? 12 : 8)));
	public static final RegistryObject<Block> BROOD_CELL = withItem("brood_cell", () -> new Block(Properties.copy(DreamlandBlocks.HIVE_BLOCK.block().get()).lightLevel(s -> 10)));
	public static final RegistryObject<Block> HIVE_WAX = withItem("hive_wax", () -> new Block(Properties.copy(DreamlandBlocks.HIVE_BLOCK.block().get()).mapColor(MapColor.COLOR_LIGHT_GRAY)));
	public static final RegistryObject<Block> HIVE_WAX_STAIRS = stairs("hive_wax_stairs", () -> HIVE_WAX.get());
	public static final RegistryObject<Block> HIVE_WAX_SLAB = slab("hive_wax_slab", () -> HIVE_WAX.get());
	public static final RegistryObject<Block> HIVE_WAX_WALL = wall("hive_wax_wall", () -> HIVE_WAX.get());

	public static final RegistryObject<Block> KUNZITE_CRYSTAL = withItem("kunzite_crystal", () -> new GlassBlock(crystal(MapColor.COLOR_PURPLE, 6)));
	public static final RegistryObject<Block> GILDED_LOG = withItem("gilded_log", () -> new RotatedPillarBlock(Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD)));
	public static final RegistryObject<Block> GILDED_LEAVES = withItem("gilded_leaves", () -> new GildedLeavesBlock(Properties.copy(Blocks.AZALEA_LEAVES).mapColor(MapColor.GOLD).lightLevel(s -> 4)));
	public static final RegistryObject<Block> GILDED_STONE = withItem("gilded_stone", () -> new Block(gilded()));
	public static final RegistryObject<Block> GILDED_STONE_STAIRS = stairs("gilded_stone_stairs", () -> GILDED_STONE.get());
	public static final RegistryObject<Block> GILDED_STONE_SLAB = slab("gilded_stone_slab", () -> GILDED_STONE.get());
	public static final RegistryObject<Block> GILDED_STONE_WALL = wall("gilded_stone_wall", () -> GILDED_STONE.get());
	public static final RegistryObject<Block> GILDED_PILLAR = withItem("gilded_pillar", () -> new RotatedPillarBlock(gilded()));
	public static final RegistryObject<Block> GILDED_KUNZITE_BRICKS = withItem("gilded_kunzite_bricks", () -> new Block(gilded().mapColor(MapColor.COLOR_PURPLE).sound(SoundType.DEEPSLATE_BRICKS)));
	public static final RegistryObject<Block> GOLDEN_GUARD = withItem("golden_guard", () -> new FigureBlock(gilded().noOcclusion(), 5, 32));
	public static final RegistryObject<Block> GOLDEN_CUPBEARER = withItem("golden_cupbearer", () -> new FigureBlock(gilded().noOcclusion(), 5, 30));
	public static final RegistryObject<Block> GOLDEN_DANCER = withItem("golden_dancer", () -> new FigureBlock(gilded().noOcclusion(), 5, 31));
	public static final RegistryObject<Block> GOLDEN_KING = withItem("golden_king", () -> new FigureBlock(gilded().noOcclusion(), 7, 30));
	public static final RegistryObject<Block> GOLDEN_HOUND = withItem("golden_hound", () -> new FigureBlock(gilded().noOcclusion(), 5, 16));

	// ================================================================ 2.2: what was missing beside them
	public static final RegistryObject<Block> WEEPING_PLUM_SAPLING = withItem("weeping_plum_sapling", () -> new DreamSaplingBlock(WeepingPlumFeature::plant, s -> false, false, sapling(MapColor.COLOR_PINK)));
	public static final RegistryObject<Block> GILDED_SAPLING = withItem("gilded_sapling", () -> new DreamSaplingBlock(GildedTreeFeature::plant,
			s -> s.is(DreamlandBlocks.GOLDEN_MOSS_BLOCK.block().get()) || s.is(ExBlocks.CAVE_SOIL.get()) || s.is(ExBlocks.DEEP_SOIL.get()), true, sapling(MapColor.GOLD).lightLevel(s -> 3)));

	public static final RegistryObject<Block> GILDED_KUNZITE_BRICK_STAIRS = stairs("gilded_kunzite_brick_stairs", () -> GILDED_KUNZITE_BRICKS.get());
	public static final RegistryObject<Block> GILDED_KUNZITE_BRICK_SLAB = slab("gilded_kunzite_brick_slab", () -> GILDED_KUNZITE_BRICKS.get());
	public static final RegistryObject<Block> GILDED_KUNZITE_BRICK_WALL = wall("gilded_kunzite_brick_wall", () -> GILDED_KUNZITE_BRICKS.get());
	public static final RegistryObject<Block> CHISELED_GILDED_STONE = withItem("chiseled_gilded_stone", () -> new Block(gilded()));
	public static final RegistryObject<Block> WEATHERED_BONE_BRICKS = withItem("weathered_bone_bricks", () -> new Block(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
			.instrument(NoteBlockInstrument.XYLOPHONE).requiresCorrectToolForDrops().strength(2.0F).sound(SoundType.BONE_BLOCK)));
	public static final RegistryObject<Block> WEATHERED_BONE_BRICK_STAIRS = stairs("weathered_bone_brick_stairs", () -> WEATHERED_BONE_BRICKS.get());
	public static final RegistryObject<Block> WEATHERED_BONE_BRICK_SLAB = slab("weathered_bone_brick_slab", () -> WEATHERED_BONE_BRICKS.get());
	public static final RegistryObject<Block> WEATHERED_BONE_BRICK_WALL = wall("weathered_bone_brick_wall", () -> WEATHERED_BONE_BRICKS.get());
	public static final RegistryObject<Block> PETRIFIED_PLANKS = withItem("petrified_planks", () -> new Block(petrified()));
	public static final RegistryObject<Block> PETRIFIED_PLANK_STAIRS = stairs("petrified_plank_stairs", () -> PETRIFIED_PLANKS.get());
	public static final RegistryObject<Block> PETRIFIED_PLANK_SLAB = slab("petrified_plank_slab", () -> PETRIFIED_PLANKS.get());

	public static final RegistryObject<Block> GILDED_PLANKS = withItem("gilded_planks", () -> new Block(golden()));
	public static final RegistryObject<Block> GILDED_STAIRS = stairs("gilded_stairs", () -> GILDED_PLANKS.get());
	public static final RegistryObject<Block> GILDED_SLAB = slab("gilded_slab", () -> GILDED_PLANKS.get());
	public static final RegistryObject<Block> GILDED_FENCE = withItem("gilded_fence", () -> new FenceBlock(golden().forceSolidOn()));
	public static final RegistryObject<Block> GILDED_FENCE_GATE = withItem("gilded_fence_gate", () -> new FenceGateBlock(golden().forceSolidOn(), WoodType.CHERRY));
	public static final RegistryObject<Block> GILDED_DOOR = BLOCKS.register("gilded_door", () -> new DoorBlock(golden().noOcclusion().pushReaction(PushReaction.DESTROY), BlockSetType.CHERRY));
	public static final RegistryObject<Block> GILDED_TRAPDOOR = withItem("gilded_trapdoor", () -> new TrapDoorBlock(golden().noOcclusion().isValidSpawn((s, l, p, t) -> false), BlockSetType.CHERRY));
	public static final RegistryObject<Block> GILDED_PRESSURE_PLATE = withItem("gilded_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
			golden().forceSolidOn().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY), BlockSetType.CHERRY));
	public static final RegistryObject<Block> GILDED_BUTTON = withItem("gilded_button", () -> new ButtonBlock(golden().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY), BlockSetType.CHERRY, 30, true));
	static {
		ExItems.ITEMS.register("gilded_door", () -> new DoubleHighBlockItem(GILDED_DOOR.get(), new Item.Properties()));
	}

	private static Properties golden() {
		return Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD);
	}

	static Properties sapling(MapColor color) {
		return Properties.of().mapColor(color).noCollission().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
	}

	private static Properties crystal(MapColor color, int light) {
		return Properties.of().mapColor(color).instrument(NoteBlockInstrument.HAT).strength(1.2F).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> light)
				.isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
	}

	/** Looks like gold, is stone: the Golden Court is not a gold mine. */
	private static Properties gilded() {
		return Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BELL).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.METAL);
	}

	// ---------------------------------------------------------------- helpers

	private static Properties asphalt() {
		return Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(1.5F, 6.0F).sound(SoundType.POLISHED_DEEPSLATE).speedFactor(1.2F);
	}

	private static Properties petrified() {
		return Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(2.0F, 6.0F).sound(SoundType.DRIPSTONE_BLOCK);
	}

	public static RegistryObject<Block> withItem(String id, Supplier<? extends Block> supplier) {
		RegistryObject<Block> block = BLOCKS.register(id, supplier);
		ExItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
		WITH_ITEMS.add(block);
		return block;
	}

	private static RegistryObject<Block> stairs(String id, Supplier<Block> base) {
		return withItem(id, () -> new StairBlock(() -> base.get().defaultBlockState(), Properties.copy(base.get())));
	}

	private static RegistryObject<Block> slab(String id, Supplier<Block> base) {
		return withItem(id, () -> new SlabBlock(Properties.copy(base.get())));
	}

	private static RegistryObject<Block> wall(String id, Supplier<Block> base) {
		return withItem(id, () -> new WallBlock(Properties.copy(base.get()).forceSolidOn()));
	}

	private static RegistryObject<Block> lantern(String id, MapColor color) {
		return withItem(id, () -> new LanternBlock(Properties.copy(Blocks.LANTERN).mapColor(color).lightLevel(s -> 15)));
	}

	private ExBlocks() {
	}
}
