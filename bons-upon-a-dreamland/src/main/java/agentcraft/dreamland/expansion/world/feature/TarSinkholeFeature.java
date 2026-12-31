package agentcraft.dreamland.expansion.world.feature;

import java.util.ArrayList;
import java.util.List;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tar sinkhole (#11): a round pit of tar with a tar-mud rim and the ribs of something that did not get out, curving
 * up out of the tar. Placed only on near-level ground; the bowl is sealed with tar mud so the tar cannot run.
 */
public class TarSinkholeFeature extends Feature<NoneFeatureConfiguration> {

	public TarSinkholeFeature() {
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
		int r = 3 + random.nextInt(3);
		BlockPos center = new BlockPos(origin.getX(), y - 1, origin.getZ());
		// level ground: every rim column within one block of the center
		for (int a = 0; a < 16; a++) {
			float angle = a * Mth.TWO_PI / 16;
			int x = center.getX() + Math.round(Mth.cos(angle) * (r + 1)), z = center.getZ() + Math.round(Mth.sin(angle) * (r + 1));
			int g = FeatureUtil.ground(level, x, z);
			if (g == Integer.MIN_VALUE || Math.abs(g - y) > 1 || !FeatureUtil.canWrite(level, new BlockPos(x, y, z))) {
				return false;
			}
		}
		BlockState tar = DreamlandFluids.TAR_BLOCK.get().defaultBlockState();
		BlockState mud = DreamlandBlocks.TAR_MUD.block().get().defaultBlockState();
		BlockState packed = DreamlandBlocks.PACKED_TAR_MUD.block().get().defaultBlockState();
		List<BlockPos> filled = new ArrayList<>();
		int depth = 2 + random.nextInt(2);
		for (int dx = -r - 1; dx <= r + 1; dx++) {
			for (int dz = -r - 1; dz <= r + 1; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > r + 1.3) {
					continue;
				}
				BlockPos top = center.offset(dx, 0, dz);
				if (d <= r) {
					int hole = Math.max(1, (int) Math.round(depth * (1.0 - (d / (r + 0.5)) * (d / (r + 0.5)))));
					// clear above the surface, fill the bowl with tar, seal its floor and walls
					for (int up = 1; up <= 3; up++) {
						BlockPos p = top.above(up);
						if (!level.getBlockState(p).isAir() && FeatureUtil.isSoft(level.getBlockState(p))) {
							FeatureUtil.set(level, p, Blocks.AIR.defaultBlockState());
						}
					}
					for (int down = 0; down < hole; down++) {
						if (FeatureUtil.set(level, top.below(down), tar)) {
							filled.add(top.below(down));
						}
					}
					FeatureUtil.set(level, top.below(hole), packed);
				} else {
					// rim: tar mud flush with the ground, sealing the pit
					FeatureUtil.set(level, top, random.nextInt(3) == 0 ? packed : mud);
					FeatureUtil.set(level, top.below(), packed);
				}
			}
		}
		// seal: every side of the bowl that is not tar or solid ground (a cave just under the surface, a slope) gets
		// packed tar mud, so the tar never runs (sweep 2026-10-07: only the floor and the outer rim were sealed)
		for (BlockPos p : filled) {
			for (BlockPos n : new BlockPos[] { p.north(), p.south(), p.east(), p.west(), p.below() }) {
				BlockState s = level.getBlockState(n);
				if (!s.is(tar.getBlock()) && !FeatureUtil.solid(level, n)) {
					FeatureUtil.set(level, n, packed);
				}
			}
		}
		// ribs: two or three bone arcs rising from the tar
		BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
		Direction.Axis along = random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z;
		int ribs = 2 + random.nextInt(2);
		for (int i = 0; i < ribs; i++) {
			int offset = -ribs + 1 + i * 2;
			for (int h = 0; h <= 3; h++) {
				int spread = h < 2 ? 2 : 1;
				for (int side = -1; side <= 1; side += 2) {
					BlockPos p = along == Direction.Axis.X ? center.offset(offset, h + 1, side * spread) : center.offset(side * spread, h + 1, offset);
					FeatureUtil.set(level, p, bone.setValue(RotatedPillarBlock.AXIS, h < 2 ? Direction.Axis.Y : along == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X));
				}
			}
		}
		// a few dried crusts floating on the tar
		for (int i = 0; i < 3; i++) {
			BlockPos p = center.offset(random.nextInt(2 * r - 1) - r + 1, 0, random.nextInt(2 * r - 1) - r + 1);
			if (level.getBlockState(p).is(tar.getBlock()) && random.nextInt(2) == 0) {
				FeatureUtil.set(level, p, DreamlandBlocks.DRIED_TAR.block().get().defaultBlockState());
			}
		}
		return true;
	}
}
