package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Spore vents (2.0, no. 4): two to four overlapping terraced cones of porous stone, like sinter round a geyser, each
 * with a chimney in the middle and mold on its steps. The cones follow the ground they stand on.
 */
public class SporeVentFeature extends Feature<NoneFeatureConfiguration> {

	public SporeVentFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		if (!ExConfig.scenery("spore_vents")) {
			return false;
		}
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos o = context.origin();
		int n = 2 + random.nextInt(3);
		double[] cx = new double[n], cz = new double[n], r = new double[n], h = new double[n];
		for (int i = 0; i < n; i++) {
			cx[i] = i == 0 ? 0 : random.nextInt(17) - 8;
			cz[i] = i == 0 ? 0 : random.nextInt(17) - 8;
			r[i] = i == 0 ? 7 + random.nextInt(4) : 3.5 + random.nextInt(4);
			h[i] = i == 0 ? 5 + random.nextInt(4) : 2 + random.nextInt(4);
		}
		int salt = random.nextInt(1 << 20);
		BlockState stone = DreamlandBlocks.POROUS_STONE.block().get().defaultBlockState(), over = DreamlandBlocks.OVERGROWN_POROUS_STONE.block().get().defaultBlockState();
		BlockState white = DreamlandBlocks.WHITE_MOLD_CARPET.block().get().defaultBlockState(), black = DreamlandBlocks.BLACK_MOLD_CARPET.block().get().defaultBlockState();
		BlockState pure = DreamlandBlocks.PURE_STONE.block().get().defaultBlockState();
		boolean any = false;
		for (int dx = -15; dx <= 15; dx++) {
			for (int dz = -15; dz <= 15; dz++) {
				double wobble = (Groves.at(salt, 1, dx, dz, 5) - 0.5) * 3.0, best = 0;
				for (int i = 0; i < n; i++) {
					double d = Math.hypot(dx - cx[i], dz - cz[i]) + wobble;
					if (d < r[i]) {
						best = Math.max(best, h[i] * Math.pow(1 - Math.max(0, d) / r[i], 0.75));
					}
				}
				int top = (int) Math.round(best);
				if (top <= 0) {
					continue;
				}
				int y = FeatureUtil.ground(level, o.getX() + dx, o.getZ() + dz);
				if (y == Integer.MIN_VALUE || Math.abs(y - o.getY()) > 9) {
					continue;
				}
				for (int k = -2; k < top; k++) {
					BlockPos p = new BlockPos(o.getX() + dx, y + k, o.getZ() + dz);
					if (k >= 0 && !FeatureUtil.isSoft(level.getBlockState(p))) {
						continue;
					}
					// a pale rim on every step: the sinter
					boolean rim = k == top - 1 && best - Math.floor(best) > 0.5;
					any |= FeatureUtil.set(level, p, rim ? pure : random.nextInt(6) == 0 ? over : stone);
				}
				if (random.nextInt(5) == 0) {
					FeatureUtil.setPlant(level, new BlockPos(o.getX() + dx, y + top, o.getZ() + dz), random.nextInt(3) == 0 ? black : white);
				}
			}
		}
		BlockState vent = ExBlocks.SPORE_VENT.get().defaultBlockState();
		for (int i = 0; i < n && any; i++) {
			int x = o.getX() + (int) cx[i], z = o.getZ() + (int) cz[i];
			int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
			BlockPos p = new BlockPos(x, y, z);
			if (!FeatureUtil.canWrite(level, p) || !level.getBlockState(p).is(stone.getBlock()) && !level.getBlockState(p).is(over.getBlock()) && !level.getBlockState(p).is(pure.getBlock())) {
				continue;
			}
			// the chimney: a short ring round the mouth
			for (int[] s : new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
				FeatureUtil.setIfSoft(level, p.offset(s[0], 1, s[1]), stone);
			}
			FeatureUtil.set(level, p.above(), vent);
			for (int k = 2; k <= 3; k++) {
				if (!level.getBlockState(p.above(k)).isAir() && FeatureUtil.isSoft(level.getBlockState(p.above(k)))) {
					FeatureUtil.set(level, p.above(k), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
				}
			}
		}
		return any;
	}
}
