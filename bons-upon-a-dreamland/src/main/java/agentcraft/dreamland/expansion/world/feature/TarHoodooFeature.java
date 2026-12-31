package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tar hoodoos (#11): a cluster of two to four eroded spires of dried tar banded with packed tar mud, each under a
 * wider cap of tar mud bricks, rooted into the ground.
 */
public class TarHoodooFeature extends Feature<NoneFeatureConfiguration> {

	public TarHoodooFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		int count = 2 + random.nextInt(3);
		boolean any = false;
		for (int i = 0; i < count; i++) {
			BlockPos at = i == 0 ? origin : origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
			any |= spire(level, random, at, i == 0 ? 7 + random.nextInt(6) : 4 + random.nextInt(5));
		}
		return any;
	}

	private boolean spire(WorldGenLevel level, RandomSource random, BlockPos at, int height) {
		int y = FeatureUtil.ground(level, at.getX(), at.getZ());
		if (y == Integer.MIN_VALUE) {
			return false;
		}
		BlockPos base = new BlockPos(at.getX(), y, at.getZ());
		if (!FeatureUtil.canWrite(level, base.offset(-2, 0, -2)) || !FeatureUtil.canWrite(level, base.offset(2, 0, 2))) {
			return false;
		}
		BlockState dried = DreamlandBlocks.DRIED_TAR.block().get().defaultBlockState();
		BlockState band = DreamlandBlocks.PACKED_TAR_MUD.block().get().defaultBlockState();
		BlockState cap = DreamlandBlocks.TAR_MUD_BRICKS.block().get().defaultBlockState();
		int bandOffset = random.nextInt(3);
		for (int h = -2; h < height; h++) {
			// wide foot, narrow waist, then the cap
			double radius = h < 1 ? 1.6 : h < height - 2 ? (h % 3 == 0 ? 1.1 : 0.8) : 0.5;
			int ir = (int) Math.ceil(radius);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dz * dz > radius * radius + 0.25) {
						continue;
					}
					BlockPos p = base.offset(dx, h, dz);
					if (h >= 0 && !FeatureUtil.isSoft(level.getBlockState(p)) && !level.getBlockState(p).is(dried.getBlock())) {
						continue;
					}
					FeatureUtil.set(level, p, (h + bandOffset) % 4 == 0 ? band : dried);
				}
			}
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (Math.abs(dx) + Math.abs(dz) <= 1 + random.nextInt(2)) {
					FeatureUtil.setIfSoft(level, base.offset(dx, height, dz), cap);
				}
			}
		}
		return true;
	}
}
