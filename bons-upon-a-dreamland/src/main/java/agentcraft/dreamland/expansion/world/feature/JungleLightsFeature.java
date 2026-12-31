package agentcraft.dreamland.expansion.world.feature;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.scenery.MoldShelfBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Toxic Jungle (2.2): pods that glow under the crowns, singly or on a short strand of mold, and shelves of fungus winding up a trunk. */
public class JungleLightsFeature extends Feature<NoneFeatureConfiguration> {

	public JungleLightsFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos o = context.origin();
		boolean any = false;
		if (ExConfig.scenery("lantern_pods") && Groves.at(level.getSeed(), 191, o.getX(), o.getZ(), 44) > 0.42) {
			int pods = 2 + random.nextInt(4);
			for (int i = 0; i < 22 && pods > 0; i++) {
				if (pod(level, random, o.getX() + random.nextInt(13) - 6, o.getZ() + random.nextInt(13) - 6)) {
					pods--;
					any = true;
				}
			}
		}
		if (ExConfig.scenery("mold_shelves")) {
			for (int i = 0; i < 40; i++) {
				if (shelves(level, random, o.getX() + random.nextInt(15) - 7, o.getZ() + random.nextInt(15) - 7)) {
					return true;
				}
			}
		}
		return any;
	}

	private static boolean pod(WorldGenLevel level, RandomSource random, int x, int z) {
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		for (int y = top - 1; y > top - 28 && y > level.getMinBuildHeight() + 6; y--) {
			BlockPos p = new BlockPos(x, y, z);
			BlockState above = level.getBlockState(p.above());
			if (!level.getBlockState(p).isAir() || !(above.is(DreamlandBlocks.WHITE_MOLD.block().get()) || above.is(DreamlandBlocks.BLACK_MOLD.block().get()) || above.is(BlockTags.LOGS))) {
				continue;
			}
			int strand = random.nextInt(4);
			for (int k = 0; k < strand + 5; k++) {
				if (!level.getBlockState(p.below(k)).isAir()) {
					return false;                                                                    // the pod hangs free, four blocks above whatever is below
				}
			}
			for (int k = 0; k < strand; k++) {
				FeatureUtil.set(level, p.below(k), DreamlandBlocks.WHITE_MOLD.block().get().defaultBlockState());
			}
			return FeatureUtil.set(level, p.below(strand), ExBlocks.LANTERN_POD.get().defaultBlockState().setValue(LanternBlock.HANGING, true));
		}
		return false;
	}

	/** Half a dozen shelves round one trunk, each a little higher than the last: a stair for something small. */
	private static boolean shelves(WorldGenLevel level, RandomSource random, int x, int z) {
		int y = FeatureUtil.ground(level, x, z);
		if (y == Integer.MIN_VALUE || !level.getBlockState(new BlockPos(x, y + 2, z)).is(BlockTags.LOGS)) {
			return false;
		}
		BlockState shelf = ExBlocks.MOLD_SHELF.get().defaultBlockState();
		Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		int set = 0, halves = 3 + random.nextInt(4), want = 4 + random.nextInt(5);
		for (int i = 0; i < 24 && set < want; i++) {
			BlockPos trunk = new BlockPos(x, y + halves / 2, z);
			if (!level.getBlockState(trunk).is(BlockTags.LOGS)) {
				break;
			}
			// out of the wood on this side: giant trunks are several blocks thick
			BlockPos p = trunk;
			for (int k = 0; k < 5 && level.getBlockState(p).is(BlockTags.LOGS); k++) {
				p = p.relative(side);
			}
			if (!p.equals(trunk) && level.getBlockState(p).isAir() && FeatureUtil.canWrite(level, p)) {
				BlockState s = shelf.setValue(MoldShelfBlock.FACING, side).setValue(MoldShelfBlock.HALF, halves % 2 == 0 ? Half.BOTTOM : Half.TOP);
				FeatureUtil.set(level, p, s);
				BlockPos wing = p.relative(random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise());
				if (random.nextInt(3) > 0 && level.getBlockState(wing).isAir() && level.getBlockState(wing.relative(side.getOpposite())).is(BlockTags.LOGS)) {
					FeatureUtil.set(level, wing, s);
				}
				set++;
			}
			side = side.getClockWise();
			halves += 1 + random.nextInt(2);
		}
		return set > 0;
	}
}
