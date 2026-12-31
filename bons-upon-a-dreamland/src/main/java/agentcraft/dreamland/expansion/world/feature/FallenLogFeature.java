package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandWoodSets;

import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A fallen trunk lying on the ground (#11): mold wood overgrown with mold and spore puffs in the Toxic Jungle,
 * half-buried petrified wood in the Tar Deltas (#4). The log follows the ground by at most one block per step and is
 * abandoned on rougher ground, so it never hangs in the air.
 */
public class FallenLogFeature extends Feature<NoneFeatureConfiguration> {

	public enum Kind {
		MOLD, PETRIFIED
	}

	private final Kind kind;

	public FallenLogFeature(Kind kind) {
		super(NoneFeatureConfiguration.CODEC);
		this.kind = kind;
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
		int length = kind == Kind.MOLD ? 4 + random.nextInt(4) : 3 + random.nextInt(4);
		int[] ys = new int[length];
		int prev = FeatureUtil.ground(level, origin.getX(), origin.getZ());
		if (prev == Integer.MIN_VALUE) {
			return false;
		}
		for (int i = 0; i < length; i++) {
			BlockPos column = origin.relative(dir, i);
			int y = FeatureUtil.ground(level, column.getX(), column.getZ());
			BlockPos at = new BlockPos(column.getX(), y, column.getZ());
			if (y == Integer.MIN_VALUE || Math.abs(y - prev) > 1 || !FeatureUtil.canWrite(level, at) || !FeatureUtil.isSoft(level.getBlockState(at))
					|| !FeatureUtil.solid(level, at.below())) {
				return false;
			}
			ys[i] = y;
			prev = y;
		}
		BlockState log = kind == Kind.MOLD ? DreamlandWoodSets.MOLD_WOOD.log().block().get().defaultBlockState()
				: ExBlocks.PETRIFIED_LOG.get().defaultBlockState();
		log = FeatureUtil.axis(log, dir.getAxis());
		for (int i = 0; i < length; i++) {
			BlockPos column = origin.relative(dir, i);
			// petrified trunks lie half sunk: every other segment one block down
			int sink = kind == Kind.PETRIFIED && random.nextInt(3) == 0 ? 1 : 0;
			BlockPos pos = new BlockPos(column.getX(), ys[i] - sink, column.getZ());
			if (kind == Kind.PETRIFIED && i > 0 && i < length - 1 && random.nextInt(6) == 0) {
				continue; // a gap where the trunk broke
			}
			FeatureUtil.set(level, pos, log);
			decorate(level, random, pos.above(), dir);
		}
		return true;
	}

	private void decorate(WorldGenLevel level, RandomSource random, BlockPos above, Direction dir) {
		if (!FeatureUtil.canWrite(level, above) || !level.getBlockState(above).isAir()) {
			return;
		}
		// plants only where they can live (spore puffs do not grow on logs, tar sprouts only on tar mud)
		if (kind == Kind.MOLD) {
			int roll = random.nextInt(10);
			if (roll < 4) {
				FeatureUtil.setPlant(level, above, DreamlandBlocks.WHITE_MOLD_CARPET.block().get().defaultBlockState());
			} else if (roll < 6) {
				FeatureUtil.setPlant(level, above, DreamlandBlocks.SPORE_PUFF.block().get().defaultBlockState());
			} else if (roll < 7) {
				FeatureUtil.setPlant(level, above, DreamlandBlocks.BLACK_MOLD_CARPET.block().get().defaultBlockState());
			}
			// shelf fungus on the side of the log
			BlockPos side = above.below().relative(dir.getClockWise());
			if (random.nextInt(4) == 0 && FeatureUtil.canWrite(level, side) && level.getBlockState(side).isAir()) {
				BlockState shelf = DreamlandBlocks.SHELF_VEGETATION.block().get().defaultBlockState();
				if (shelf.hasProperty(MultifaceBlock.getFaceProperty(dir.getCounterClockWise()))) {
					FeatureUtil.setPlant(level, side, shelf.setValue(MultifaceBlock.getFaceProperty(dir.getCounterClockWise()), true));
				}
			}
		} else if (random.nextInt(5) == 0) {
			FeatureUtil.setPlant(level, above, DreamlandBlocks.TAR_SPROUTS.block().get().defaultBlockState());
		}
	}
}
