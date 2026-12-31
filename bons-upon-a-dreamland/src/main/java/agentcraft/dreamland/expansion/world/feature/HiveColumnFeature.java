package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Hive column (#11): a floor-to-ceiling pillar of hive block, flared where it meets rock, glowing with jelly-filled
 * cells, jelly clusters and hive growth around its foot. Origin: an air block on a cave floor. Jelly clusters stand on
 * the ground (they have no facing and cannot hang: placed on the column's sides they floated; sweep 2026-10-07).
 */
public class HiveColumnFeature extends Feature<NoneFeatureConfiguration> {

	public HiveColumnFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos floor = context.origin();
		if (!level.getBlockState(floor).isAir() || !FeatureUtil.solid(level, floor.below())) {
			return false;
		}
		int height = 0;
		while (height < 24 && level.getBlockState(floor.above(height)).isAir()) {
			height++;
		}
		if (height < 5 || height >= 24) {
			return false;
		}
		if (!FeatureUtil.canWrite(level, floor.offset(-3, 0, -3)) || !FeatureUtil.canWrite(level, floor.offset(3, 0, 3))) {
			return false;
		}
		BlockState hive = DreamlandBlocks.HIVE_BLOCK.block().get().defaultBlockState();
		BlockState jelly = DreamlandBlocks.HIVE_BLOCK_WITH_JELLY.block().get().defaultBlockState();
		BlockState cluster = DreamlandBlocks.HIVE_JELLY_CLUSTER.block().get().defaultBlockState();
		double core = 0.9 + random.nextDouble() * 0.7;
		for (int h = -1; h <= height; h++) {
			// flare 3 blocks at both ends
			double flare = Math.max(0, 3 - Math.min(h, height - h)) * 0.55;
			double r = core + flare;
			int ir = (int) Math.ceil(r);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dz * dz > r * r + 0.3) {
						continue;
					}
					BlockPos p = floor.offset(dx, h, dz);
					if (h >= 0 && h < height && !level.getBlockState(p).isAir()) {
						continue;
					}
					FeatureUtil.set(level, p, random.nextInt(6) == 0 ? jelly : hive);
				}
			}
		}
		// jelly clusters on the ground just outside the column's flared foot
		for (int i = 0; i < 6 + random.nextInt(6); i++) {
			Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			BlockPos p = floor.relative(d.getClockWise(), random.nextInt(3) - 1);
			for (int step = 0; step < 6; step++) {
				p = p.relative(d);
				if (level.getBlockState(p).isAir()) {
					if (FeatureUtil.solid(level, p.below())) {
						FeatureUtil.set(level, p, cluster);
					}
					break;
				}
			}
		}
		// hive growth around the foot
		BlockState growth = DreamlandBlocks.HIVE_GROWTH.block().get().defaultBlockState();
		for (int i = 0; i < 10; i++) {
			BlockPos p = floor.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
			if (level.getBlockState(p).isAir() && FeatureUtil.solid(level, p.below()) && growth.canSurvive(level, p)) {
				FeatureUtil.set(level, p, growth);
			}
		}
		return true;
	}
}
