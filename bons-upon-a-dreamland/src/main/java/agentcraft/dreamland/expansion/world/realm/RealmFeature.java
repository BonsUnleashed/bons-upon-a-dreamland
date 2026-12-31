package agentcraft.dreamland.expansion.world.realm;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExRealms;
import agentcraft.dreamland.expansion.world.feature.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Scenery of the two new biomes: one switch each, and the few questions they all ask of land and sea. */
abstract class RealmFeature extends Feature<NoneFeatureConfiguration> {

	static final int NONE = Integer.MIN_VALUE;
	private final String id;

	RealmFeature(String id) {
		super(NoneFeatureConfiguration.CODEC);
		this.id = id;
	}

	@Override
	public final boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return ExConfig.scenery(id) && build(context.level(), context.random(), context.origin());
	}

	abstract boolean build(WorldGenLevel level, RandomSource random, BlockPos origin);

	/** The place the game chose, then others in the same chunk: whatever is built there stays inside the decorated area up to a radius of 16. */
	static BlockPos spot(RandomSource random, BlockPos o, int i) {
		return i == 0 ? o : new BlockPos((o.getX() & ~15) + random.nextInt(16), o.getY(), (o.getZ() & ~15) + random.nextInt(16));
	}

	// ---------------------------------------------------------------- land

	/** Highest minus lowest ground of a ring, or a large number when a column has none (water, a hole). */
	static int slope(WorldGenLevel level, int x, int z, double r, int parts) {
		int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
		for (int i = 0; i < parts; i++) {
			double a = i * Math.PI * 2 / parts;
			int y = FeatureUtil.ground(level, x + (int) Math.round(Math.cos(a) * r), z + (int) Math.round(Math.sin(a) * r));
			if (y == NONE) {
				return 999;
			}
			lo = Math.min(lo, y);
			hi = Math.max(hi, y);
		}
		return hi - lo;
	}

	static void flowers(WorldGenLevel level, RandomSource random, int x, int z, int radius, int count) {
		for (int i = 0; i < count && ExConfig.scenery("frost_flowers"); i++) {
			int fx = x + random.nextInt(radius * 2 + 1) - radius, fz = z + random.nextInt(radius * 2 + 1) - radius;
			int y = FeatureUtil.ground(level, fx, fz);
			BlockPos p = new BlockPos(fx, y, fz);
			if (y != NONE && FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p))) {
				FeatureUtil.setPlant(level, p, agentcraft.dreamland.expansion.content.realm.FrostFlowerBlock.awaiting(ExRealms.FROST_FLOWER.get().defaultBlockState(), level, p));
			}
		}
	}

	// ---------------------------------------------------------------- sea

	static boolean wet(BlockState s) {
		return s.getFluidState().is(FluidTags.WATER) && (s.is(Blocks.WATER) || s.canBeReplaced() || s.is(Blocks.SEAGRASS) || s.is(Blocks.TALL_SEAGRASS) || s.is(Blocks.KELP) || s.is(Blocks.KELP_PLANT)
				|| s.getBlock() instanceof agentcraft.dreamland.expansion.content.realm.ReefPlantBlock);
	}

	/** The first water block above the sea floor, or NONE when less than `depth` blocks of water stand over it. */
	static int bed(WorldGenLevel level, int x, int z, int depth) {
		int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
		return y <= level.getSeaLevel() - depth && y > level.getMinBuildHeight() + 4 && wet(level.getBlockState(new BlockPos(x, y, z))) ? y : NONE;
	}

	/** Builds only into water, and never up to the surface. */
	static boolean reef(WorldGenLevel level, BlockPos p, BlockState state) {
		return p.getY() < level.getSeaLevel() - 2 && FeatureUtil.canWrite(level, p) && wet(level.getBlockState(p)) && FeatureUtil.set(level, p, state);
	}

	/** Foundations: into the floor as well. */
	static void found(WorldGenLevel level, BlockPos p, BlockState state) {
		if (p.getY() < level.getSeaLevel() - 2 && FeatureUtil.canWrite(level, p)) {
			FeatureUtil.set(level, p, state);
		}
	}

	static boolean grow(WorldGenLevel level, BlockPos p, BlockState plant) {
		return p.getY() < level.getSeaLevel() - 1 && FeatureUtil.canWrite(level, p) && level.getBlockState(p).is(Blocks.WATER) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)
				&& FeatureUtil.set(level, p, plant.setValue(BlockStateProperties.WATERLOGGED, true));
	}

	static BlockState coral(int colour) {
		return ExRealms.LUCID_CORAL[colour].get().defaultBlockState();
	}

	static BlockState fan(RandomSource random, int colour) {
		return random.nextInt(4) == 0 ? ExRealms.LUCID_ANEMONE.get().defaultBlockState() : ExRealms.LUCID_FAN[random.nextInt(3) == 0 ? random.nextInt(3) : colour].get().defaultBlockState();
	}

	/** Rose here, teal over there: the colour of a stretch of reef, gold only as an accent. */
	static int colour(WorldGenLevel level, int x, int z) {
		return agentcraft.dreamland.expansion.world.feature.Groves.at(level.getSeed(), 171, x, z, 70) < 0.5 ? 0 : 1;
	}
}