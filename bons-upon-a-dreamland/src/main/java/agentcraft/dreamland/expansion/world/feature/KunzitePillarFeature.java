package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Kunzite pillar (#11): a floor-to-ceiling column of kunzite stone wound with a spiral vein of gold-bearing
 * quartzite, small gold clusters growing from the vein. Origin: an air block on a cave floor.
 */
public class KunzitePillarFeature extends Feature<NoneFeatureConfiguration> {

	public KunzitePillarFeature() {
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
		while (height < 28 && level.getBlockState(floor.above(height)).isAir()) {
			height++;
		}
		if (height < 5 || height >= 28 || !FeatureUtil.canWrite(level, floor.offset(-3, 0, -3)) || !FeatureUtil.canWrite(level, floor.offset(3, 0, 3))) {
			return false;
		}
		BlockState kunzite = DreamlandBlocks.KUNZITE_STONE.block().get().defaultBlockState();
		BlockState vein = DreamlandBlocks.GOLD_BEARING_QUARTZITE.block().get().defaultBlockState();
		BlockState small = DreamlandBlocks.SMALL_GOLD_CLUSTER.block().get().defaultBlockState();
		BlockState medium = DreamlandBlocks.MEDIUM_GOLD_CLUSTER.block().get().defaultBlockState();
		double r = 1.2 + random.nextDouble() * 0.6;
		float phase = random.nextFloat() * Mth.TWO_PI;
		for (int h = -1; h <= height; h++) {
			double flare = Math.max(0, 2 - Math.min(h, height - h)) * 0.6;
			double rr = r + flare;
			int ir = (int) Math.ceil(rr);
			float angle = phase + h * 0.55F;
			int vx = Math.round(Mth.cos(angle) * (float) rr), vz = Math.round(Mth.sin(angle) * (float) rr);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dz * dz > rr * rr + 0.3) {
						continue;
					}
					BlockPos p = floor.offset(dx, h, dz);
					if (h >= 0 && h < height && !level.getBlockState(p).isAir()) {
						continue;
					}
					boolean onVein = Math.abs(dx - vx) + Math.abs(dz - vz) <= 1;
					FeatureUtil.set(level, p, onVein ? vein : kunzite);
				}
			}
			if (h > 0 && h < height - 1 && random.nextInt(3) == 0) {
				Direction d = Math.abs(vx) >= Math.abs(vz) ? (vx >= 0 ? Direction.EAST : Direction.WEST) : (vz >= 0 ? Direction.SOUTH : Direction.NORTH);
				BlockPos out = floor.offset(vx, h, vz).relative(d);
				if (level.getBlockState(out).isAir()) {
					BlockState c = random.nextInt(3) == 0 ? medium : small;
					if (c.hasProperty(BlockStateProperties.FACING)) {
						c = c.setValue(BlockStateProperties.FACING, d);
					}
					// the rounded vein point is not always on the pillar: only where the cluster has a face to grow from
					FeatureUtil.setPlant(level, out, c);
				}
			}
		}
		return true;
	}
}
