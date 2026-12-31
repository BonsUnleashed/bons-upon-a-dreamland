package agentcraft.dreamland.expansion.world.feature;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Jeweled Forest (2.2): opal that comes up out of the moss like shoots, knee high to twice a man, a few together. */
public class OpalSproutsFeature extends Feature<NoneFeatureConfiguration> {

	public OpalSproutsFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos o = context.origin();
		if (!ExConfig.scenery("opal_sprouts") || Groves.at(level.getSeed(), 193, o.getX(), o.getZ(), 72) < 0.52) {
			return false;
		}
		BlockState[] opal = { ExBlocks.ROSE_OPAL_CRYSTAL.get().defaultBlockState(), ExBlocks.MINT_OPAL_CRYSTAL.get().defaultBlockState(), ExBlocks.SUN_OPAL_CRYSTAL.get().defaultBlockState() };
		int main = random.nextInt(3), shoots = 3 + random.nextInt(4);
		double turn = random.nextDouble() * Math.PI * 2;
		boolean any = false;
		for (int i = 0; i < shoots; i++) {
			double a = turn + i * Math.PI * 2 / shoots + random.nextDouble() * 0.6, d = i == 0 ? 0 : 1.4 + random.nextDouble() * 1.8;
			int x = o.getX() + (int) Math.round(Math.cos(a) * d), z = o.getZ() + (int) Math.round(Math.sin(a) * d), y = FeatureUtil.ground(level, x, z);
			if (y == Integer.MIN_VALUE || Math.abs(y - o.getY()) > 12) {
				continue;
			}
			BlockState s = opal[i % 3 == 2 ? (main + 1) % 3 : main];
			int height = i == 0 ? 2 + random.nextInt(3) : 1 + random.nextInt(2);
			BlockPos p = new BlockPos(x, y - 1, z);
			for (int k = 0; k <= height; k++) {
				if (k == 0 || FeatureUtil.isSoft(level.getBlockState(p.above(k)))) {
					any |= FeatureUtil.set(level, p.above(k), s);
				}
			}
			if (i == 0) {
				for (Direction side : Direction.Plane.HORIZONTAL) {
					BlockPos q = p.above().relative(side);
					if (random.nextInt(3) > 0 && FeatureUtil.solid(level, q.below())) {
						FeatureUtil.setIfSoft(level, q, s);
					}
				}
			}
		}
		for (int i = 0; i < 4 && any; i++) {
			int x = o.getX() + random.nextInt(9) - 4, z = o.getZ() + random.nextInt(9) - 4, y = FeatureUtil.ground(level, x, z);
			BlockPos p = new BlockPos(x, y, z);
			if (y != Integer.MIN_VALUE && FeatureUtil.canWrite(level, p) && level.getBlockState(p).isAir()) {
				FeatureUtil.setPlant(level, p, DreamlandBlocks.OPALINE_MARIGOLD.block().get().defaultBlockState());
			}
		}
		return any;
	}
}
