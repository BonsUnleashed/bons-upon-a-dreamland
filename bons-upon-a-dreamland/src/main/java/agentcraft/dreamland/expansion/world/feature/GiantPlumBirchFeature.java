package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandWoodSets;

import agentcraft.dreamland.expansion.content.food.FruitingPlumLeavesBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Giant plum birch (#11): a rare old tree of the Jeweled Forest, a 2x2 trunk 13-19 blocks tall with flared roots,
 * three or four boughs and round crowns, a few clusters already in fruit. Leaves are persistent (the shape is too
 * large for vanilla's leaf distance of 6).
 */
public class GiantPlumBirchFeature extends Feature<NoneFeatureConfiguration> {

	public GiantPlumBirchFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		int y = FeatureUtil.ground(level, origin.getX(), origin.getZ());
		if (y == Integer.MIN_VALUE) {
			return false;
		}
		BlockPos base = new BlockPos(origin.getX(), y, origin.getZ());
		// the 2x2 footprint must stand on ground within one block
		for (int dx = 0; dx <= 1; dx++) {
			for (int dz = 0; dz <= 1; dz++) {
				BlockPos p = base.offset(dx, 0, dz);
				if (!FeatureUtil.canWrite(level, p) || !FeatureUtil.solid(level, p.below()) || !FeatureUtil.isSoft(level.getBlockState(p))) {
					return false;
				}
			}
		}
		int height = 13 + random.nextInt(7);
		// keep the crown inside the writable area
		for (BlockPos corner : new BlockPos[] { base.offset(-7, height + 4, -7), base.offset(8, height + 4, 8) }) {
			if (!FeatureUtil.canWrite(level, corner)) {
				return false;
			}
		}
		BlockState log = FeatureUtil.axis(DreamlandWoodSets.PLUM_BIRCH.log().block().get().defaultBlockState(), Direction.Axis.Y);
		BlockState wood = FeatureUtil.axis(DreamlandWoodSets.PLUM_BIRCH.wood().block().get().defaultBlockState(), Direction.Axis.Y);
		for (int h = 0; h < height; h++) {
			for (int dx = 0; dx <= 1; dx++) {
				for (int dz = 0; dz <= 1; dz++) {
					BlockPos p = base.offset(dx, h, dz);
					if (FeatureUtil.isSoft(level.getBlockState(p)) || level.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) {
						FeatureUtil.set(level, p, log);
					}
				}
			}
		}
		// flared roots on the four sides
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (random.nextInt(4) == 0) {
				continue;
			}
			BlockPos root = base.offset(d == Direction.EAST ? 2 : d == Direction.WEST ? -1 : random.nextInt(2), 0, d == Direction.SOUTH ? 2 : d == Direction.NORTH ? -1 : random.nextInt(2));
			for (int down = 0; down <= 2; down++) {
				BlockPos p = root.below(down);
				if (FeatureUtil.isSoft(level.getBlockState(p))) {
					FeatureUtil.set(level, p, wood);
				}
			}
			if (random.nextBoolean() && FeatureUtil.isSoft(level.getBlockState(root.above()))) {
				FeatureUtil.set(level, root.above(), wood);
			}
		}
		BlockState leaves = FeatureUtil.persistentLeaves(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get().defaultBlockState());
		BlockState fruit = FeatureUtil.persistentLeaves(ExBlocks.FRUITING_PLUM_BIRCH_LEAVES.get().defaultBlockState());
		BlockPos crown = base.offset(0, height, 0);
		blob(level, random, crown.offset(1, 0, 1), 4.2, 3.0, leaves, fruit);
		int boughs = 3 + random.nextInt(2);
		float start = random.nextFloat() * Mth.TWO_PI;
		for (int b = 0; b < boughs; b++) {
			float angle = start + b * Mth.TWO_PI / boughs + (random.nextFloat() - 0.5F) * 0.6F;
			int from = height - 6 + random.nextInt(4);
			int len = 4 + random.nextInt(2);
			BlockPos end = null;
			for (int i = 1; i <= len; i++) {
				BlockPos p = base.offset(1 + Math.round(Mth.cos(angle) * i), from + i / 2 + 1, 1 + Math.round(Mth.sin(angle) * i));
				Direction.Axis axis = Math.abs(Mth.cos(angle)) > Math.abs(Mth.sin(angle)) ? Direction.Axis.X : Direction.Axis.Z;
				if (FeatureUtil.isSoft(level.getBlockState(p)) || level.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) {
					FeatureUtil.set(level, p, FeatureUtil.axis(log, axis));
				}
				end = p;
			}
			if (end != null) {
				blob(level, random, end.above(), 2.8 + random.nextDouble(), 2.0, leaves, fruit);
			}
		}
		return true;
	}

	private static void blob(WorldGenLevel level, RandomSource random, BlockPos center, double r, double ry, BlockState leaves, BlockState fruit) {
		int ir = (int) Math.ceil(r), iy = (int) Math.ceil(ry);
		for (int dx = -ir; dx <= ir; dx++) {
			for (int dy = -iy; dy <= iy; dy++) {
				for (int dz = -ir; dz <= ir; dz++) {
					double v = (dx * dx + dz * dz) / (r * r) + (dy * dy) / (ry * ry);
					if (v <= 1.0 - random.nextDouble() * 0.15) {
						BlockPos p = center.offset(dx, dy, dz);
						if (FeatureUtil.isSoft(level.getBlockState(p))) {
							FeatureUtil.set(level, p, random.nextInt(18) == 0 ? FruitingPlumLeavesBlock.copyLeafState(leaves, fruit) : leaves);
						}
					}
				}
			}
		}
	}
}
