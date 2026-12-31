package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Hanging mold (#11): strands of white mold dripping from the undersides of mold crowns, porous stone overhangs and
 * mold wood, with shelf fungus where they attach. Placed after the trees (top-layer step): each try walks a column
 * down from the top surface and uses the first underside with at least three blocks of air beneath it.
 */
public class MoldCurtainFeature extends Feature<NoneFeatureConfiguration> {

	public MoldCurtainFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		boolean placed = false;
		for (int attempt = 0; attempt < 24; attempt++) {
			int x = origin.getX() + random.nextInt(9) - 4, z = origin.getZ() + random.nextInt(9) - 4;
			int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			for (int y = top - 1; y > top - 28 && y > level.getMinBuildHeight() + 4; y--) {
				BlockPos p = new BlockPos(x, y, z);
				if (level.getBlockState(p).isAir() && isHost(level.getBlockState(p.above()))) {
					int clearance = 0;
					while (clearance < 12 && level.getBlockState(p.below(clearance)).isAir()) {
						clearance++;
					}
					if (clearance >= 3) {
						placed |= hang(level, random, p, clearance);
					}
					break;
				}
			}
		}
		return placed;
	}

	private static boolean isHost(BlockState state) {
		return state.is(DreamlandBlocks.WHITE_MOLD.block().get()) || state.is(DreamlandBlocks.BLACK_MOLD.block().get())
				|| state.is(DreamlandBlocks.POROUS_STONE.block().get()) || state.is(DreamlandBlocks.OVERGROWN_POROUS_STONE.block().get()) || state.is(BlockTags.LOGS);
	}

	private boolean hang(WorldGenLevel level, RandomSource random, BlockPos top, int clearance) {
		if (!FeatureUtil.canWrite(level, top)) {
			return false;
		}
		int length = Math.min(clearance - 2, 1 + random.nextInt(4));
		if (random.nextInt(3) == 0 || length <= 0) {
			BlockState shelf = DreamlandBlocks.SHELF_VEGETATION.block().get().defaultBlockState();
			return FeatureUtil.set(level, top, shelf.setValue(MultifaceBlock.getFaceProperty(Direction.UP), true));
		}
		BlockState white = DreamlandBlocks.WHITE_MOLD.block().get().defaultBlockState();
		BlockState black = DreamlandBlocks.BLACK_MOLD.block().get().defaultBlockState();
		for (int i = 0; i < length; i++) {
			FeatureUtil.set(level, top.below(i), i == length - 1 && random.nextInt(3) == 0 ? black : white);
		}
		return true;
	}
}
