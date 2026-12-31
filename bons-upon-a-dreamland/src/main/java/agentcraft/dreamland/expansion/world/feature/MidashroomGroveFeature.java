package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.content.cave.AvarishroomBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Midashroom grove (#11, #4): a carpet of golden moss with one or two Midashrooms, golden caps and gold fronds; in
 * one grove of six a young Avarishroom. Origin: an air block on a cave floor with at least three blocks of air.
 */
public class MidashroomGroveFeature extends Feature<NoneFeatureConfiguration> {

	public MidashroomGroveFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos center = context.origin();
		if (!level.getBlockState(center).isAir() || !FeatureUtil.solid(level, center.below()) || !level.getBlockState(center.above(2)).isAir()) {
			return false;
		}
		BlockState moss = DreamlandBlocks.GOLDEN_MOSS_BLOCK.block().get().defaultBlockState();
		BlockState carpet = DreamlandBlocks.GOLDEN_MOSS_CARPET.block().get().defaultBlockState();
		int r = 3 + random.nextInt(2);
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (dx * dx + dz * dz > r * r + random.nextInt(3)) {
					continue;
				}
				for (int dy = 2; dy >= -2; dy--) {
					BlockPos p = center.offset(dx, dy, dz);
					if (level.getBlockState(p).isAir() && FeatureUtil.solid(level, p.below()) && FeatureUtil.canWrite(level, p)) {
						FeatureUtil.set(level, p.below(), moss);
						int roll = random.nextInt(12);
						if (roll < 3) {
							FeatureUtil.setPlant(level, p, carpet);
						} else if (roll < 5) {
							FeatureUtil.setPlant(level, p, DreamlandBlocks.GOLD_FRONDS.block().get().defaultBlockState());
						} else if (roll < 6) {
							FeatureUtil.setPlant(level, p, DreamlandBlocks.SMALL_GOLDEN_CAP.block().get().defaultBlockState());
						}
						break;
					}
				}
			}
		}
		int shrooms = 1 + random.nextInt(2);
		for (int i = 0; i < shrooms; i++) {
			BlockPos p = center.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
			if (level.getBlockState(p).canBeReplaced() && level.getBlockState(p.above()).isAir() && FeatureUtil.solid(level, p.below())) {
				FeatureUtil.set(level, p, DreamlandBlocks.MIDASHROOM.block().get().defaultBlockState());
			}
		}
		if (random.nextInt(6) == 0) {
			BlockPos p = center.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
			if (level.getBlockState(p).canBeReplaced() && FeatureUtil.solid(level, p.below())) {
				FeatureUtil.setPlant(level, p, ExBlocks.AVARISHROOM.get().defaultBlockState().setValue(AvarishroomBlock.AGE, random.nextInt(2)));
			}
		}
		return true;
	}
}
