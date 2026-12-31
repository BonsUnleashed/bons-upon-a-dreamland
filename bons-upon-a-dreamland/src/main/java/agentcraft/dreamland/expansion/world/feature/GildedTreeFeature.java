package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Golden trees (2.0, no. 21): low, wide, crooked trees with leaves of gold on golden moss, wherever a Midas cave is high enough. */
public class GildedTreeFeature extends Feature<NoneFeatureConfiguration> {

	public GildedTreeFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		if (!ExConfig.scenery("kunzite_giants")) {
			return false;
		}
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos floor = context.origin();
		if (!level.getBlockState(floor).isAir() || !FeatureUtil.solid(level, floor.below()) || !FeatureUtil.canWrite(level, floor.offset(-6, 0, -6)) || !FeatureUtil.canWrite(level, floor.offset(6, 0, 6))) {
			return false;
		}
		int open = 0;
		while (open < 14 && level.getBlockState(floor.above(open)).isAir()) {
			open++;
		}
		if (open < 7) {
			return false;
		}
		BlockState moss = DreamlandBlocks.GOLDEN_MOSS_BLOCK.block().get().defaultBlockState(), carpet = DreamlandBlocks.GOLDEN_MOSS_CARPET.block().get().defaultBlockState();
		for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > 4.2 - random.nextDouble()) continue;
			for (int dy = 1; dy >= -3; dy--) {
				BlockPos p = floor.offset(dx, dy, dz);
				if (FeatureUtil.solid(level, p.below()) && FeatureUtil.isSoft(level.getBlockState(p))) {
					if (d < 3) FeatureUtil.set(level, p.below(), moss);
					if (d > 0.5 && random.nextInt(4) == 0) FeatureUtil.setPlant(level, p, carpet);
					break;
				}
			}
		}
		tree(level, random, floor, Math.min(open - 3, 4 + random.nextInt(4)));
		return true;
	}

	/** From a sapling: no moss, only the tree. */
	public static boolean plant(WorldGenLevel level, RandomSource random, BlockPos at) {
		int open = 1;
		while (open < 11 && FeatureUtil.isSoft(level.getBlockState(at.above(open)))) {
			open++;
		}
		if (open < 7) {
			return false;
		}
		tree(level, random, at, Math.min(open - 3, 4 + random.nextInt(4)));
		return true;
	}

	private static void tree(WorldGenLevel level, RandomSource random, BlockPos floor, int height) {
		BlockState log = ExBlocks.GILDED_LOG.get().defaultBlockState(), leaves = FeatureUtil.persistentLeaves(ExBlocks.GILDED_LEAVES.get().defaultBlockState());
		Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		BlockPos p = floor;
		for (int k = 0; k <= height; k++) {
			if (k == height / 2 || k == height - 1) p = p.relative(lean);
			FeatureUtil.setIfSoft(level, p.above(k), log);
			if (k == 0) for (Direction d : Direction.Plane.HORIZONTAL) if (random.nextInt(3) > 0 && FeatureUtil.solid(level, p.relative(d).below())) FeatureUtil.setIfSoft(level, p.relative(d), FeatureUtil.axis(log, d.getAxis()));
		}
		BlockPos head = p.above(height);
		pad(level, random, head, 3.2, leaves);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (random.nextInt(4) == 0) continue;
			int reach = 2 + random.nextInt(2);
			BlockPos b = head.below(1 + random.nextInt(2));
			for (int s = 1; s <= reach; s++) FeatureUtil.setIfSoft(level, b.relative(d, s), FeatureUtil.axis(log, d.getAxis()));
			pad(level, random, b.relative(d, reach).above(), 1.9 + random.nextDouble(), leaves);
		}
	}

	private static void pad(WorldGenLevel level, RandomSource random, BlockPos c, double r, BlockState leaves) {
		int ir = (int) Math.ceil(r);
		for (int dx = -ir; dx <= ir; dx++) for (int dz = -ir; dz <= ir; dz++) for (int dy = 0; dy <= 1; dy++) {
			double d = Math.sqrt(dx * dx + dz * dz) + dy * 1.3;
			if (d <= r - random.nextDouble() * 0.6) FeatureUtil.setIfSoft(level, c.offset(dx, dy, dz), leaves);
		}
	}
}
