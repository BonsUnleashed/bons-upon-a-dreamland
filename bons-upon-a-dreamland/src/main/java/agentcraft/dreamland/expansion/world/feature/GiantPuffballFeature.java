package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandWoodSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Giant spore puff (#11): a squat mold stalk carrying a wide dome of white mold flecked with black, its crown dotted
 * with spore puffs and glow fronds. The Toxic Jungle's equivalent of a giant mushroom.
 */
public class GiantPuffballFeature extends Feature<NoneFeatureConfiguration> {

	public GiantPuffballFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		int y0 = FeatureUtil.ground(level, origin.getX(), origin.getZ());
		if (y0 == Integer.MIN_VALUE) {
			return false;
		}
		BlockPos base = new BlockPos(origin.getX(), y0, origin.getZ());
		if (!FeatureUtil.solid(level, base.below()) || !FeatureUtil.isSoft(level.getBlockState(base))) {
			return false;
		}
		int stalk = 2 + random.nextInt(3);
		double rx = 2.6 + random.nextDouble() * 1.2, ry = 1.6 + random.nextDouble() * 0.8;
		int r = (int) Math.ceil(rx);
		// room check: the dome must be in open air
		for (BlockPos p : BlockPos.betweenClosed(base.offset(-r, stalk, -r), base.offset(r, stalk + (int) Math.ceil(ry * 2), r))) {
			if (!FeatureUtil.canWrite(level, p) || !FeatureUtil.isSoft(level.getBlockState(p))) {
				return false;
			}
		}
		BlockState stem = FeatureUtil.axis(DreamlandWoodSets.MOLD_WOOD.wood().block().get().defaultBlockState(), Direction.Axis.Y);
		for (int i = 0; i < stalk; i++) {
			FeatureUtil.set(level, base.above(i), stem);
		}
		BlockState white = DreamlandBlocks.WHITE_MOLD.block().get().defaultBlockState();
		BlockState black = DreamlandBlocks.BLACK_MOLD.block().get().defaultBlockState();
		BlockPos center = base.above(stalk);
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				for (int dy = 0; dy <= (int) Math.ceil(ry * 2); dy++) {
					double v = (dx * dx + dz * dz) / (rx * rx) + ((dy - ry * 0.4) * (dy - ry * 0.4)) / (ry * ry);
					if (v <= 1.0) {
						BlockPos p = center.offset(dx, dy, dz);
						FeatureUtil.set(level, p, random.nextInt(7) == 0 ? black : white);
					}
				}
			}
		}
		// crown
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (random.nextInt(3) != 0) {
					continue;
				}
				for (int dy = (int) Math.ceil(ry * 2) + 1; dy >= 0; dy--) {
					BlockPos p = center.offset(dx, dy, dz);
					if (!level.getBlockState(p).isAir()) {
						BlockPos top = p.above();
						if (level.getBlockState(top).isAir()) {
							FeatureUtil.setPlant(level, top, (random.nextInt(4) == 0 ? DreamlandBlocks.GLOW_FRONDS : DreamlandBlocks.SPORE_PUFF).block().get().defaultBlockState());
						}
						break;
					}
				}
			}
		}
		return true;
	}
}
