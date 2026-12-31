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
 * Comb pillars (2.0, no. 17): pillars of comb up to 34 blocks tall in the Hive's large halls, thick as a house at both
 * ends, with brood cells glowing in their sides and curtains of jelly hanging from the ceiling round them.
 */
public class CombPillarFeature extends Feature<NoneFeatureConfiguration> {

	public CombPillarFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		if (!ExConfig.scenery("comb_pillars")) {
			return false;
		}
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos floor = context.origin();
		if (!level.getBlockState(floor).isAir() || !FeatureUtil.solid(level, floor.below())) {
			return false;
		}
		int height = 0;
		while (height < 40 && level.getBlockState(floor.above(height)).isAir()) {
			height++;
		}
		if (height < 9 || height >= 36) {
			return false;
		}
		BlockState hive = DreamlandBlocks.HIVE_BLOCK.block().get().defaultBlockState(), jelly = DreamlandBlocks.HIVE_BLOCK_WITH_JELLY.block().get().defaultBlockState();
		BlockState tiles = ExBlocks.HIVE_TILES.get().defaultBlockState(), brood = ExBlocks.BROOD_CELL.get().defaultBlockState();
		double core = 1.6 + Math.min(1.6, height / 18.0) + random.nextDouble() * 0.6, flare = 2.0 + height * 0.07;
		int turn = random.nextInt(6);
		for (int h = -2; h <= height + 1; h++) {
			double end = Math.min(h, height - 1 - h), r = core + flare * Math.pow(Math.max(0, 1 - Math.max(0, end) / 6.0), 2);
			int ir = (int) Math.ceil(r);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					// six-sided like a cell of comb
					double hex = Math.max(Math.abs(dx), Math.max(Math.abs(dx * 0.5 + dz * 0.866), Math.abs(dx * 0.5 - dz * 0.866)));
					if (hex > r) {
						continue;
					}
					BlockPos p = floor.offset(dx, h, dz);
					if (!FeatureUtil.canWrite(level, p) || h >= 0 && h < height && !FeatureUtil.isSoft(level.getBlockState(p))) {
						continue;
					}
					boolean skin = hex > r - 1.0;
					boolean ring = Math.floorMod(h, 6) == 0;
					int side = Math.floorMod((int) Math.floor((Math.atan2(dz, dx) + Math.PI) / Math.PI * 3) + turn, 6);
					BlockState s = ring ? tiles : skin && end > 2 && Math.floorMod(h, 6) >= 2 && Math.floorMod(h, 6) <= 4 && (side & 1) == Math.floorMod(h / 6, 2) ? (random.nextInt(3) == 0 ? jelly : brood) : hive;
					FeatureUtil.set(level, p, s);
				}
			}
		}
		// jelly curtains from the ceiling round the head of the pillar
		BlockState curtain = ExBlocks.JELLY_CURTAIN.get().defaultBlockState();
		for (int i = 0; i < 26; i++) {
			BlockPos p = floor.offset(random.nextInt(21) - 10, height / 2, random.nextInt(21) - 10);
			if (!FeatureUtil.canWrite(level, p) || !level.getBlockState(p).isAir()) {
				continue;
			}
			int up = 0;
			while (up < 26 && level.getBlockState(p.above(up + 1)).isAir()) {
				up++;
			}
			if (up < 26) {
				WeepingPlumFeature.hang(level, p.above(up), 2 + random.nextInt(7), curtain);
			}
		}
		return true;
	}
}
