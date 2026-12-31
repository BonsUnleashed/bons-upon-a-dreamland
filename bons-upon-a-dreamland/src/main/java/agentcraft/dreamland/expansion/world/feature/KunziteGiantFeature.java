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
 * Kunzite giants (2.0, no. 21): bundles of slanting crystal beams, up to 28 blocks long and three thick, that spring from
 * one spot of the cave floor and run across the cave until they meet rock, like the selenite of Naica.
 */
public class KunziteGiantFeature extends Feature<NoneFeatureConfiguration> {

	public KunziteGiantFeature() {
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
		if (!level.getBlockState(floor).isAir() || !FeatureUtil.solid(level, floor.below())) {
			return false;
		}
		int open = 0;
		while (open < 12 && level.getBlockState(floor.above(open)).isAir()) {
			open++;
		}
		if (open < 6) {
			return false;
		}
		int beams = 3 + random.nextInt(4);
		double start = random.nextDouble() * Math.PI * 2;
		boolean any = false;
		for (int i = 0; i < beams; i++) {
			double a = start + Math.PI * 2 * i / beams + (random.nextDouble() - 0.5), up = i == 0 ? 1.4 : 0.35 + random.nextDouble() * 1.1;
			double len = Math.sqrt(1 + up * up);
			any |= beam(level, random, floor, Math.cos(a) / len, up / len, Math.sin(a) / len, 10 + random.nextInt(19), i == 0 ? 1.7 : 0.8 + random.nextDouble() * 0.9);
		}
		if (any) {
			BlockState kunzite = DreamlandBlocks.KUNZITE_STONE.block().get().defaultBlockState();
			for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) if (dx * dx + dz * dz <= 5 + random.nextInt(5)) {
				BlockPos p = floor.offset(dx, 0, dz);
				if (FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p)) && FeatureUtil.solid(level, p.below())) FeatureUtil.set(level, p, kunzite);
			}
		}
		return any;
	}

	/** Grows until it has gone two blocks into rock, or ends in a point in mid-air when its length is used up. */
	private static boolean beam(WorldGenLevel level, RandomSource random, BlockPos from, double vx, double vy, double vz, int length, double r) {
		BlockState crystal = ExBlocks.KUNZITE_CRYSTAL.get().defaultBlockState();
		int inRock = 0;
		boolean any = false;
		for (double s = -1.5; s < length; s += 0.5) {
			double cx = from.getX() + 0.5 + vx * s, cy = from.getY() + 0.5 + vy * s, cz = from.getZ() + 0.5 + vz * s;
			BlockPos c = BlockPos.containing(cx, cy, cz);
			if (!FeatureUtil.canWrite(level, c)) {
				break;
			}
			BlockState at = level.getBlockState(c);
			if (s > 3 && !at.isAir() && !at.is(crystal.getBlock()) && ++inRock > 4) {
				break;
			}
			double radius = Math.min(r, (length - s) * 0.35 + 0.35);
			int ir = (int) Math.ceil(radius);
			for (int dx = -ir; dx <= ir; dx++) for (int dy = -ir; dy <= ir; dy++) for (int dz = -ir; dz <= ir; dz++) {
				double px = c.getX() + dx + 0.5 - cx, py = c.getY() + dy + 0.5 - cy, pz = c.getZ() + dz + 0.5 - cz, along = px * vx + py * vy + pz * vz;
				if (px * px + py * py + pz * pz - along * along > radius * radius) {
					continue;
				}
				BlockPos p = c.offset(dx, dy, dz);
				if (FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p))) {
					any |= FeatureUtil.set(level, p, crystal);
				}
			}
		}
		return any;
	}
}
