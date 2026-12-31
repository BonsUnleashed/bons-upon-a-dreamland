package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Opal-crusted boulder (#11): a half-buried calcite and jeweled-deepslate boulder with opal veins, opal clusters
 * growing on its top and opaline marigolds at its foot.
 */
public class OpalBoulderFeature extends Feature<NoneFeatureConfiguration> {

	public OpalBoulderFeature() {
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
		BlockPos center = new BlockPos(origin.getX(), y - 1, origin.getZ());
		double rx = 2.0 + random.nextDouble() * 1.6, ry = 1.6 + random.nextDouble() * 1.2, rz = 2.0 + random.nextDouble() * 1.6;
		int ix = (int) Math.ceil(rx), iy = (int) Math.ceil(ry), iz = (int) Math.ceil(rz);
		if (!FeatureUtil.canWrite(level, center.offset(-ix - 1, 0, -iz - 1)) || !FeatureUtil.canWrite(level, center.offset(ix + 1, 0, iz + 1))) {
			return false;
		}
		BlockState calcite = Blocks.CALCITE.defaultBlockState();
		BlockState jewel = DreamlandBlocks.JEWELED_DEEPSLATE.block().get().defaultBlockState();
		BlockState opal = DreamlandBlocks.OPAL_BLOCK.block().get().defaultBlockState();
		BlockState precious = DreamlandBlocks.PRECIOUS_OPAL_BLOCK.block().get().defaultBlockState();
		for (int dx = -ix; dx <= ix; dx++) {
			for (int dy = -iy; dy <= iy; dy++) {
				for (int dz = -iz; dz <= iz; dz++) {
					double v = (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
					if (v > 1.0) {
						continue;
					}
					BlockPos p = center.offset(dx, dy, dz);
					double vein = Math.sin(dx * 1.3 + dy * 2.1 + dz * 0.7);
					BlockState s = vein > 0.92 ? (random.nextInt(8) == 0 ? precious : opal) : random.nextInt(4) == 0 ? jewel : calcite;
					FeatureUtil.set(level, p, s);
				}
			}
		}
		// clusters on top, flowers at the foot
		for (int i = 0; i < 4 + random.nextInt(4); i++) {
			int dx = random.nextInt(2 * ix + 1) - ix, dz = random.nextInt(2 * iz + 1) - iz;
			for (int dy = iy + 1; dy >= -iy; dy--) {
				BlockPos p = center.offset(dx, dy, dz);
				if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
					if (i < 3 && dy >= 0) {
						FeatureUtil.setPlant(level, p.above(), DreamlandBlocks.OPAL_CLUSTER.block().get().defaultBlockState());
					}
					break;
				}
			}
		}
		for (int i = 0; i < 6; i++) {
			int dx = random.nextInt(2 * ix + 5) - ix - 2, dz = random.nextInt(2 * iz + 5) - iz - 2;
			int gy = FeatureUtil.ground(level, center.getX() + dx, center.getZ() + dz);
			if (gy == Integer.MIN_VALUE) {
				continue;
			}
			BlockPos p = new BlockPos(center.getX() + dx, gy, center.getZ() + dz);
			if (level.getBlockState(p).isAir()) {
				FeatureUtil.setPlant(level, p, DreamlandBlocks.OPALINE_MARIGOLD.block().get().defaultBlockState());
			}
		}
		return true;
	}
}
