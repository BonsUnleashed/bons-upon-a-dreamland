package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Hoodoo fields (2.0, no. 12): banded stone towers 12 to 30 blocks tall with overhanging caps, the strata level across the
 * whole field so that neighbours belong together; every third pair is joined by a natural arch. Gathered in fields by Groves noise.
 */
public class HoodooTowerFeature extends Feature<NoneFeatureConfiguration> {

	public HoodooTowerFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos o = context.origin();
		double field = Groves.at(level.getSeed(), 121, o.getX(), o.getZ(), 110);
		if (!ExConfig.scenery("hoodoo_fields") || field < 0.55) {
			return false;
		}
		int big = 12 + (int) ((field - 0.55) / 0.45 * 14) + random.nextInt(6);
		int first = tower(level, random, o.getX(), o.getZ(), big, 2.2 + random.nextDouble() * 1.8);
		if (first == Integer.MIN_VALUE) {
			return false;
		}
		int more = 1 + random.nextInt(3);
		for (int i = 0; i < more; i++) {
			double a = random.nextDouble() * Math.PI * 2, d = 6 + random.nextDouble() * 5;
			int x = o.getX() + (int) (Math.cos(a) * d), z = o.getZ() + (int) (Math.sin(a) * d);
			int h = (int) (big * (0.4 + random.nextDouble() * 0.45));
			int base = tower(level, random, x, z, h, 1.3 + random.nextDouble() * 1.3);
			if (i == 0 && base != Integer.MIN_VALUE && random.nextInt(3) == 0 && h > 8) {
				arch(level, o.getX(), first + (int) (big * 0.5), o.getZ(), x, base + (int) (h * 0.8), z);
			}
		}
		return true;
	}

	/** Strata depend on the height alone, bent a little by slow noise. */
	private static BlockState stratum(WorldGenLevel level, int x, int y, int z) {
		int band = Math.floorMod((int) Math.floor(y + Groves.at(level.getSeed(), 7, x, z, 40) * 6), 11);
		return switch (band) {
			case 0, 1 -> DreamlandBlocks.DRIED_TAR.block().get().defaultBlockState();
			case 4 -> DreamlandBlocks.PACKED_TAR_MUD.block().get().defaultBlockState();
			case 7, 8 -> net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE.defaultBlockState();
			default -> ExBlocks.BANDED_DROUGHT_STONE.get().defaultBlockState();
		};
	}

	private static int tower(WorldGenLevel level, RandomSource random, int x, int z, int height, double r) {
		int y = FeatureUtil.ground(level, x, z);
		if (y == Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		long salt = random.nextLong();
		for (int h = -3; h <= height; h++) {
			double t = Mth.clamp(h / (double) height, 0, 1);
			// wide foot, waist at two thirds, then the cap
			double shape = h < height - 2 ? 1.25 - 0.95 * t + 0.35 * Math.pow(Math.max(0, 1 - t * 4), 2) : h == height ? 0.85 : 1.15;
			boolean cap = h >= height - 2;
			double radius = Math.max(0.75, r * shape) + (cap ? 0.5 : (Groves.at(salt, 3, 0, h, 2.5) - 0.5) * 0.9);
			int ir = (int) Math.ceil(radius + 0.6);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz) + (Groves.at(salt, 5, dx * 3 + 50, dz * 3 + h, 6) - 0.5) * 0.8;
					if (d > radius) {
						continue;
					}
					BlockPos p = new BlockPos(x + dx, y + h, z + dz);
					if (h >= 0 && (!FeatureUtil.canWrite(level, p) || !FeatureUtil.isSoft(level.getBlockState(p)))) {
						continue;
					}
					FeatureUtil.set(level, p, cap ? DreamlandBlocks.DRIED_TAR.block().get().defaultBlockState() : stratum(level, p.getX(), p.getY(), p.getZ()));
				}
			}
		}
		return y;
	}

	private static void arch(WorldGenLevel level, int x0, int y0, int z0, int x1, int y1, int z1) {
		int steps = (int) Math.ceil(Math.hypot(x1 - x0, z1 - z0)) * 2;
		for (int s = 0; s <= steps; s++) {
			double t = s / (double) steps, y = y0 + (y1 - y0) * t + Math.sin(Math.PI * t) * 2.5;
			for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 0; dy++) for (int dz = -1; dz <= 1; dz++) {
				if (Math.abs(dx) + Math.abs(dz) == 2) continue;
				BlockPos p = BlockPos.containing(x0 + (x1 - x0) * t + dx + 0.5, y + dy, z0 + (z1 - z0) * t + dz + 0.5);
				if (FeatureUtil.canWrite(level, p)) FeatureUtil.setIfSoft(level, p, stratum(level, p.getX(), p.getY(), p.getZ()));
			}
		}
	}
}
