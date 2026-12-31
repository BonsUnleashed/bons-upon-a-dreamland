package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandWoodSets;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.scenery.CurtainBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Blossom glades (2.0, no. 8): weeping plums. A leaning, forking trunk, three to five domed crowns of blossom, strands of
 * blossom hanging from their rims, and petals on the ground below. They stand together in glades (Groves noise).
 */
public class WeepingPlumFeature extends Feature<NoneFeatureConfiguration> {

	public WeepingPlumFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos o = context.origin();
		if (!ExConfig.scenery("blossom_glades") || Groves.at(level.getSeed(), 81, o.getX(), o.getZ(), 90) < 0.56) {
			return false;
		}
		int y = FeatureUtil.ground(level, o.getX(), o.getZ());
		if (y == Integer.MIN_VALUE || !FeatureUtil.isSoft(level.getBlockState(new BlockPos(o.getX(), y, o.getZ())))) {
			return false;
		}
		return grow(level, random, o.atY(y), true);
	}

	/** From a sapling: the same tree, but only into free space. */
	public static boolean plant(WorldGenLevel level, RandomSource random, BlockPos at) {
		return grow(level, random, at, false);
	}

	private static boolean grow(WorldGenLevel level, RandomSource random, BlockPos o, boolean wild) {
		int y = o.getY();
		int height = 8 + random.nextInt(5);
		for (int k = 1; k <= height && !wild; k++) {
			if (!FeatureUtil.isSoft(level.getBlockState(o.above(k)))) {
				return false;
			}
		}
		// room above: no other trunk or crown within three blocks of the stem
		for (int k = 3; k < height; k += 3) {
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (!FeatureUtil.isSoft(level.getBlockState(new BlockPos(o.getX(), y + k, o.getZ()).relative(d, 2)))) {
					return false;
				}
			}
		}
		BlockState log = DreamlandWoodSets.PLUM_BIRCH.log().block().get().defaultBlockState(), wood = DreamlandWoodSets.PLUM_BIRCH.wood().block().get().defaultBlockState();
		double lean = random.nextDouble() * Math.PI * 2, bend = 1.2 + random.nextDouble() * 2.0;
		double x = o.getX() + 0.5, z = o.getZ() + 0.5;
		for (int k = -2; k <= height; k++) {
			double t = Math.max(0, k) / (double) height, off = bend * t * t;
			BlockPos p = BlockPos.containing(x + Math.cos(lean) * off, y + k, z + Math.sin(lean) * off);
			stem(level, p, log, wild);
			if (k < height / 3) {          // a thicker, buttressed foot
				stem(level, p.relative(Direction.from2DDataValue(k & 3)), wood, wild);
				if (k <= 0) for (Direction d : Direction.Plane.HORIZONTAL) stem(level, p.relative(d), wood, wild);
			}
		}
		double tx = x + Math.cos(lean) * bend, tz = z + Math.sin(lean) * bend;
		int crowns = 3 + random.nextInt(3);
		for (int i = 0; i < crowns; i++) {
			double a = lean + Math.PI * 2 * i / crowns + (random.nextDouble() - 0.5) * 0.7, reach = i == 0 ? 0.5 : 3.2 + random.nextDouble() * 2.2;
			double ex = tx + Math.cos(a) * reach, ez = tz + Math.sin(a) * reach;
			int ey = y + height + (i == 0 ? 2 : random.nextInt(3) - 1);
			// the branch from the fork (two thirds up) to the crown
			double t0 = 0.66, fx = x + Math.cos(lean) * bend * t0 * t0, fz = z + Math.sin(lean) * bend * t0 * t0;
			int fy = y + (int) (height * t0), steps = 8;
			for (int s = 1; s <= steps && i > 0; s++) {
				double t = s / (double) steps;
				stem(level, BlockPos.containing(fx + (ex - fx) * t, fy + (ey - fy) * Math.sqrt(t), fz + (ez - fz) * t), wood, wild);
			}
			crown(level, random, ex, ey, ez, i == 0 ? 3.6 + random.nextDouble() : 2.6 + random.nextDouble() * 1.3);
		}
		petals(level, random, tx, y, tz, wild ? 9 : 5);
		return true;
	}

	private static void stem(WorldGenLevel level, BlockPos p, BlockState wood, boolean wild) {
		BlockState at = FeatureUtil.canWrite(level, p) ? level.getBlockState(p) : null;
		if (at != null && (FeatureUtil.isSoft(at) || wild && at.is(ExTags.FEATURE_GROUND) || at.is(ExBlocks.BLOSSOMING_PLUM_LEAVES.get()) || at.is(ExBlocks.BLOSSOM_CURTAIN.get()))) {
			FeatureUtil.set(level, p, wood);
		}
	}

	/** A flat dome, hollow below, with strands from its rim. */
	private static void crown(WorldGenLevel level, RandomSource random, double cx, int cy, double cz, double r) {
		BlockState leaves = FeatureUtil.persistentLeaves(ExBlocks.BLOSSOMING_PLUM_LEAVES.get().defaultBlockState());
		int ir = (int) Math.ceil(r);
		for (int dx = -ir; dx <= ir; dx++) {
			for (int dz = -ir; dz <= ir; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > r + random.nextDouble() * 0.5) {
					continue;
				}
				int top = (int) Math.round(Math.sqrt(Math.max(0, 1 - d * d / (r * r + 1))) * r * 0.72);
				int thick = d > r - 1.6 ? 2 : 1 + random.nextInt(2);
				for (int k = top; k > top - thick - 1; k--) {
					FeatureUtil.setIfSoft(level, BlockPos.containing(cx + dx, cy + k, cz + dz), leaves);
				}
				if (d > r - 1.9 && random.nextInt(5) < 3 || random.nextInt(9) == 0) {
					curtain(level, random, BlockPos.containing(cx + dx, cy + top - thick - 1, cz + dz), 2 + random.nextInt(d > r - 1.9 ? 6 : 3));
				}
			}
		}
	}

	static void curtain(WorldGenLevel level, RandomSource random, BlockPos top, int length) {
		BlockState strand = ExBlocks.BLOSSOM_CURTAIN.get().defaultBlockState();
		hang(level, top, length, strand);
	}

	/** Hangs up to `length` pieces below `top` (inclusive), stopping one block above whatever is there. */
	static void hang(WorldGenLevel level, BlockPos top, int length, BlockState strand) {
		if (!FeatureUtil.canWrite(level, top) || !strand.canSurvive(level, top)) {
			return;
		}
		int n = 0;
		while (n < length && level.getBlockState(top.below(n)).isAir() && level.getBlockState(top.below(n + 1)).isAir()) {
			n++;
		}
		for (int k = 0; k < n; k++) {
			FeatureUtil.set(level, top.below(k), strand.setValue(CurtainBlock.TIP, k == n - 1));
		}
	}

	private static void petals(WorldGenLevel level, RandomSource random, double cx, int cy, double cz, int radius) {
		BlockState petals = ExBlocks.PLUM_PETALS.get().defaultBlockState();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (random.nextDouble() > 0.75 - d * 0.085) {
					continue;
				}
				int x = (int) Math.floor(cx) + dx, z = (int) Math.floor(cz) + dz, y = FeatureUtil.ground(level, x, z);
				if (y == Integer.MIN_VALUE || Math.abs(y - cy) > 5) {
					continue;
				}
				BlockPos p = new BlockPos(x, y, z);
				if (level.getBlockState(p).isAir()) {
					FeatureUtil.setPlant(level, p, petals);
				}
			}
		}
	}
}
