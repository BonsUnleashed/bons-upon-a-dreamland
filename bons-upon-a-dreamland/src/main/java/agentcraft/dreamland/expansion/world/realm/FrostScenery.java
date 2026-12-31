package agentcraft.dreamland.expansion.world.realm;

import java.util.ArrayList;
import java.util.List;

import agentcraft.dreamland.expansion.content.scenery.CurtainBlock;
import agentcraft.dreamland.expansion.registry.ExRealms;
import agentcraft.dreamland.expansion.world.AvoidStructures;
import agentcraft.dreamland.expansion.world.feature.FeatureUtil;
import agentcraft.dreamland.expansion.world.feature.Groves;
import com.github.dragoni7.dreamland.core.registry.DreamlandWoodSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Dawnic Frostfield: stars of dawn ice, pools that do not freeze, trees in hoarfrost, arches with icicles, drifts laid by one wind. */
public final class FrostScenery {

	/** After dragoni7's frost star (a star-shaped column of dawn ice): here it tapers like a crystal and stands among its young. */
	public static final class Stars extends RealmFeature {
		public Stars() {
			super("frost_stars");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			double field = Groves.at(level.getSeed(), 131, o.getX(), o.getZ(), 95);
			if (field < 0.40 || slope(level, o.getX(), o.getZ(), 4, 8) > 5) {
				return false;
			}
			int big = 6 + (int) ((field - 0.40) / 0.60 * 12) + random.nextInt(5);
			if (!star(level, random, o.getX(), o.getZ(), big, 2.3 + big * 0.13, 0, 0)) {
				return false;
			}
			int more = 2 + random.nextInt(4);
			double turn = random.nextDouble() * Math.PI * 2;
			for (int i = 0; i < more; i++) {
				double a = turn + i * Math.PI * 2 / more + random.nextDouble() * 0.6, d = 4.5 + random.nextDouble() * 3.5;
				int h = Math.max(2, (int) (big * (0.18 + random.nextDouble() * 0.35)));
				// the small ones lean away from the big one
				star(level, random, o.getX() + (int) Math.round(Math.cos(a) * d), o.getZ() + (int) Math.round(Math.sin(a) * d), h, 1.35 + h * 0.16, Math.cos(a) * 0.22, Math.sin(a) * 0.22);
			}
			flowers(level, random, o.getX(), o.getZ(), 8, 5 + random.nextInt(8));
			return true;
		}

		static boolean star(WorldGenLevel level, RandomSource random, int x, int z, int height, double radius, double leanX, double leanZ) {
			int y = FeatureUtil.ground(level, x, z);
			if (y == NONE) {
				return false;
			}
			int points = height > 8 ? 6 : 4 + random.nextInt(2);
			double turn = random.nextDouble() * Math.PI, twist = (random.nextDouble() - 0.5) * 0.9;
			BlockState ice = ExRealms.DAWN_ICE.get().defaultBlockState();
			for (int h = -3; h <= height; h++) {
				double t = Mth.clamp(h / (double) height, 0, 1), r = radius * (1 - Math.pow(t, 1.5) * 0.93);
				double cx = leanX * h, cz = leanZ * h;
				int ir = (int) Math.ceil(r + 1);
				for (int dx = -ir; dx <= ir; dx++) {
					for (int dz = -ir; dz <= ir; dz++) {
						double d = Math.sqrt(dx * dx + dz * dz), a = Math.atan2(dz, dx) + turn + twist * t;
						double edge = r * (0.40 + 0.60 * Math.pow(Math.abs(Math.cos(points * a / 2)), 2.2));
						if (d > Math.max(0.55, edge)) {
							continue;
						}
						BlockPos p = new BlockPos(x + (int) Math.round(cx) + dx, y + h, z + (int) Math.round(cz) + dz);
						if (h < 0) {
							FeatureUtil.set(level, p, ExRealms.FROST.get().defaultBlockState());
						} else if (FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p))) {
							FeatureUtil.set(level, p, ice);
						}
					}
				}
			}
			return true;
		}
	}

	/** A pool of frost water, never level with a hole beside it: every side is sealed before anybody sees it. */
	public static final class Pools extends RealmFeature {
		public Pools() {
			super("frost_pools");
		}

		/** Real snowfields are hills: look all over the chunk, and let a small pool lie where a large one finds no room. */
		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			for (int i = 0; i < 12; i++) {
				if (dig(level, random, spot(random, o, i), i < 6 ? 3.0 + random.nextDouble() * 3.2 : 2.2 + random.nextDouble())) {
					return true;
				}
			}
			return false;
		}

		private static boolean dig(WorldGenLevel level, RandomSource random, BlockPos o, double r) {
			int y = FeatureUtil.ground(level, o.getX(), o.getZ());
			if (y == NONE || !level.getBiome(o.atY(y)).is(Realms.FROSTFIELD) || slope(level, o.getX(), o.getZ(), r + 1.5, 16) > 4 || slope(level, o.getX(), o.getZ(), r * 0.6, 8) > 3) {
				return false;
			}
			long salt = random.nextLong();
			int low = y, high = y;
			List<BlockPos> bowl = new ArrayList<>(), land = new ArrayList<>();                                   // land: x, its ground, z; the bowl and its bank
			int ir = (int) Math.ceil(r + 2);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz) + (Groves.at(salt, 3, dx + 40, dz + 40, 3.2) - 0.5) * 2.6;
					if (d <= r + 1.2) {
						int g = FeatureUtil.ground(level, o.getX() + dx, o.getZ() + dz);
						if (g == NONE || Math.abs(g - y) > 4 || !FeatureUtil.canWrite(level, new BlockPos(o.getX() + dx, g, o.getZ() + dz))) {
							return false;
						}
						low = Math.min(low, g);
						high = Math.max(high, g);
						land.add(new BlockPos(o.getX() + dx, g, o.getZ() + dz));
						if (d <= r) {
							bowl.add(new BlockPos(o.getX() + dx, d < r * 0.55 ? 2 : 1, o.getZ() + dz));             // y: how deep
						}
					}
				}
			}
			if (high - low > 4) {
				return false;
			}
			for (BlockPos g : land) {
				for (int up = g.getY(); up <= high + 3; up++) {
					if (!FeatureUtil.isSoft(level.getBlockState(g.atY(up)))) {
						return false;                                                                    // the foot of a star or a tree: it would be cut off
					}
				}
			}
			if (!AvoidStructures.free(level, o.atY(y), (int) Math.ceil(r) + 3)) {
				return false;
			}
			int top = low - 1;                                                                                   // the water's own layer
			for (BlockPos b : land) {                                                                            // on a slope: a step on the uphill side, not a sheer wall
				for (int up = high + 3; up > top + 2; up--) {
					BlockPos p = b.atY(up);
					if (!level.getBlockState(p).isAir()) {
						FeatureUtil.set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
			}
			BlockState water = ExRealms.FROST_WATER_BLOCK.get().defaultBlockState(), rim = ExRealms.DAWN_ICE.get().defaultBlockState(), floor = ExRealms.PERMAFROST.get().defaultBlockState();
			List<BlockPos> filled = new ArrayList<>();
			for (BlockPos b : bowl) {
				for (int up = high + 3; up > top; up--) {
					BlockPos p = new BlockPos(b.getX(), up, b.getZ());
					if (!level.getBlockState(p).isAir()) {
						FeatureUtil.set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
				for (int down = 0; down < b.getY(); down++) {
					BlockPos p = new BlockPos(b.getX(), top - down, b.getZ());
					if (FeatureUtil.set(level, p, water)) {
						filled.add(p);
					}
				}
			}
			for (BlockPos p : filled) {
				for (Direction side : Direction.values()) {
					if (side == Direction.UP) {
						continue;
					}
					BlockPos n = p.relative(side);
					if (!level.getBlockState(n).is(water.getBlock())) {
						FeatureUtil.set(level, n, side == Direction.DOWN ? floor : random.nextInt(3) == 0 ? ExRealms.FROST.get().defaultBlockState() : rim);
					}
				}
			}
			int shards = 2 + random.nextInt(3);
			for (int i = 0; i < shards; i++) {
				double a = random.nextDouble() * Math.PI * 2;
				Stars.star(level, random, o.getX() + (int) Math.round(Math.cos(a) * (r + 2)), o.getZ() + (int) Math.round(Math.sin(a) * (r + 2)), 2 + random.nextInt(3), 1.0, Math.cos(a) * 0.3, Math.sin(a) * 0.3);
			}
			flowers(level, random, o.getX(), o.getZ(), (int) r + 4, 6 + random.nextInt(6));
			return true;
		}
	}

	/** Plum birches that stopped growing one morning: a bent stem, thin boughs, leaves of hoarfrost, threads of ice. */
	public static final class Trees extends RealmFeature {
		public Trees() {
			super("rime_trees");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			if (Groves.at(level.getSeed(), 137, o.getX(), o.getZ(), 70) < 0.56) {
				return false;
			}
			int y = FeatureUtil.ground(level, o.getX(), o.getZ());
			if (y == NONE || !FeatureUtil.isSoft(level.getBlockState(new BlockPos(o.getX(), y, o.getZ())))) {
				return false;
			}
			tree(level, random, o.atY(y), 6 + random.nextInt(5));
			flowers(level, random, o.getX(), o.getZ(), 4, 3);
			return true;
		}

		/** From a sapling: only where the stem has room. */
		public static boolean plant(WorldGenLevel level, RandomSource random, BlockPos at) {
			int height = 6 + random.nextInt(4);
			for (int h = 1; h <= height + 1; h++) {
				if (!FeatureUtil.isSoft(level.getBlockState(at.above(h)))) {
					return false;
				}
			}
			tree(level, random, at, height);
			return true;
		}

		private static void tree(WorldGenLevel level, RandomSource random, BlockPos o, int height) {
			BlockState log = DreamlandWoodSets.PLUM_BIRCH.log().block().get().defaultBlockState(), wood = DreamlandWoodSets.PLUM_BIRCH.wood().block().get().defaultBlockState();
			int y = o.getY();
			double bendA = random.nextDouble() * Math.PI * 2, bend = 1.0 + random.nextDouble() * 1.8;
			double x = o.getX() + 0.5, z = o.getZ() + 0.5;
			BlockPos last = null;
			for (int h = -1; h <= height; h++) {
				double t = Math.max(0, h) / (double) height, off = Math.sin(t * Math.PI * 0.6) * bend;
				BlockPos p = BlockPos.containing(x + Math.cos(bendA) * off, y + h, z + Math.sin(bendA) * off);
				if (last != null && (last.getX() != p.getX() || last.getZ() != p.getZ())) {
					trunk(level, new BlockPos(p.getX(), p.getY() - 1, p.getZ()), wood);
					if (last.getX() != p.getX() && last.getZ() != p.getZ()) {
						trunk(level, new BlockPos(last.getX(), p.getY() - 1, p.getZ()), wood);      // no step over a corner
					}
				}
				trunk(level, p, log);
				last = p;
			}
			int boughs = 4 + random.nextInt(3);
			for (int i = 0; i < boughs; i++) {
				double a = bendA + i * Math.PI * 2 / boughs + random.nextDouble() * 0.5;
				int from = (int) (height * (0.45 + 0.5 * i / boughs)), len = 2 + random.nextInt(3);
				double off = Math.sin(from / (double) height * Math.PI * 0.6) * bend;
				double bx = x + Math.cos(bendA) * off, bz = z + Math.sin(bendA) * off;
				BlockPos end = last;
				for (int s = 1; s <= len; s++) {
					end = BlockPos.containing(bx + Math.cos(a) * s, y + from + s * 0.55, bz + Math.sin(a) * s);
					trunk(level, end, wood);
				}
				crown(level, random, end, 2);
			}
			crown(level, random, last, 2 + random.nextInt(2));
		}

		private static void trunk(WorldGenLevel level, BlockPos p, BlockState state) {
			if (FeatureUtil.canWrite(level, p) && (FeatureUtil.isSoft(level.getBlockState(p)) || level.getBlockState(p).is(ExRealms.RIMED_PLUM_LEAVES.get()))) {
				FeatureUtil.set(level, p, state);
			}
		}

		private static void crown(WorldGenLevel level, RandomSource random, BlockPos c, int r) {
			BlockState leaves = FeatureUtil.persistentLeaves(ExRealms.RIMED_PLUM_LEAVES.get().defaultBlockState());
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					for (int dy = -1; dy <= 1; dy++) {
						double d = dx * dx + dz * dz + dy * dy * 2.6;
						if (d > r * r + 0.4 || d > r * r * 0.55 && random.nextInt(3) == 0) {
							continue;
						}
						FeatureUtil.setIfSoft(level, c.offset(dx, dy, dz), leaves);
					}
				}
			}
			for (int i = 0; i < r * 3; i++) {
				BlockPos p = c.offset(random.nextInt(r * 2 + 1) - r, 0, random.nextInt(r * 2 + 1) - r);
				while (p.getY() > c.getY() - 3 && FeatureUtil.canWrite(level, p) && level.getBlockState(p).is(leaves.getBlock())) {
					p = p.below();
				}
				hang(level, p, 1 + random.nextInt(3));
			}
		}
	}

	/** Threads of ice under a leaf or a ledge. */
	static void hang(WorldGenLevel level, BlockPos p, int length) {
		BlockState curtain = ExRealms.RIME_CURTAIN.get().defaultBlockState();
		if (!FeatureUtil.canWrite(level, p) || !level.getBlockState(p).isAir() || !curtain.canSurvive(level, p)) {
			return;
		}
		for (int i = 0; i < length; i++) {
			BlockPos q = p.below(i);
			if (!level.getBlockState(q).isAir()) {
				return;
			}
			boolean end = i == length - 1 || !level.getBlockState(q.below()).isAir();
			FeatureUtil.set(level, q, curtain.setValue(CurtainBlock.TIP, end));
			if (end) {
				return;
			}
		}
	}

	/** A bow of froststone as high as a house, snow on its back and icicles under it. */
	public static final class Arches extends RealmFeature {
		public Arches() {
			super("rime_arches");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			for (int i = 0; i < 6; i++) {
				if (bow(level, random, spot(random, o, i), 5 + random.nextDouble() * 4.5)) {
					return true;
				}
			}
			return false;
		}

		private static boolean bow(WorldGenLevel level, RandomSource random, BlockPos o, double half) {
			double a = random.nextDouble() * Math.PI, rise = half * (0.85 + random.nextDouble() * 0.5), thick = 1.25 + half * 0.10;
			int x0 = o.getX() - (int) Math.round(Math.cos(a) * half), z0 = o.getZ() - (int) Math.round(Math.sin(a) * half);
			int x1 = o.getX() + (int) Math.round(Math.cos(a) * half), z1 = o.getZ() + (int) Math.round(Math.sin(a) * half);
			int y0 = FeatureUtil.ground(level, x0, z0), y1 = FeatureUtil.ground(level, x1, z1), ym = FeatureUtil.ground(level, o.getX(), o.getZ());
			if (y0 == NONE || y1 == NONE || ym == NONE || Math.abs(y0 - y1) > 6 || ym > Math.max(y0, y1) + 2 || !level.getBiome(o.atY(ym)).is(Realms.FROSTFIELD)) {
				return false;
			}
			if (!AvoidStructures.free(level, o.atY(ym), (int) Math.ceil(half) + 3)) {
				return false;
			}
			BlockState stone = ExRealms.FROSTSTONE.get().defaultBlockState(), dark = ExRealms.PERMAFROST.get().defaultBlockState();
			List<BlockPos> set = new ArrayList<>();
			int steps = (int) (half * 9);
			for (int s = 0; s <= steps; s++) {
				double t = s / (double) steps, bow = Math.sin(Math.PI * t);
				double cx = x0 + (x1 - x0) * t, cz = z0 + (z1 - z0) * t, cy = y0 + (y1 - y0) * t - 2 + (rise + 2) * Math.pow(bow, 0.62);
				double r = thick * (1.45 - 0.6 * bow) + (Groves.at(level.getSeed(), 141, s, y0, 9) - 0.5) * 0.7;
				int ir = (int) Math.ceil(r);
				for (int dx = -ir; dx <= ir; dx++) for (int dy = -ir; dy <= ir; dy++) for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dy * dy + dz * dz > r * r) {
						continue;
					}
					BlockPos p = BlockPos.containing(cx + dx + 0.5, cy + dy, cz + dz + 0.5);
					if (FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p))) {
						int band = Math.floorMod((int) Math.floor(p.getY() + Groves.at(level.getSeed(), 143, p.getX(), p.getZ(), 14) * 5), 9);
						FeatureUtil.set(level, p, band < 2 ? dark : stone);
						set.add(p);
					}
				}
			}
			for (BlockPos p : set) {
				if (level.getBlockState(p.above()).isAir() && level.getBlockState(p).isFaceSturdy(level, p, Direction.UP)) {
					FeatureUtil.set(level, p.above(), Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + random.nextInt(3)));
				}
				if (random.nextInt(4) == 0 && p.getY() > ym + 3) {
					hang(level, p.below(), 1 + random.nextInt(3));
				}
			}
			return !set.isEmpty();
		}
	}

	/** Long low ridges of snow, all lying the same way: the wind here has not turned for a very long time. */
	public static final class Drifts extends RealmFeature {
		public Drifts() {
			super("snow_drifts");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			double wind = Groves.at(level.getSeed(), 149, o.getX(), o.getZ(), 600) * 1.2 + (random.nextDouble() - 0.5) * 0.15;
			double length = 7 + random.nextDouble() * 6, width = 1.8 + random.nextDouble() * 1.6, high = 1.1 + random.nextDouble() * 1.6;
			double c = Math.cos(wind), s = Math.sin(wind);
			int ir = (int) Math.ceil(length);
			boolean any = false;
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					double u = (dx * c + dz * s) / length, v = -dx * s + dz * c;
					double side = v > 0 ? v / width : -v / (width * 1.9);                      // steep in the lee, long towards the wind
					if (Math.abs(u) >= 1 || side >= 1) {
						continue;
					}
					double h = high * (1 - u * u) * Math.pow(1 - side, 0.8);
					int layers = (int) Math.round(h * 8);
					int x = o.getX() + dx, z = o.getZ() + dz, y = FeatureUtil.ground(level, x, z);
					if (layers < 1 || y == NONE || Math.abs(y - o.getY()) > 6) {
						continue;
					}
					BlockPos p = new BlockPos(x, y, z);
					while (layers > 0 && FeatureUtil.canWrite(level, p) && FeatureUtil.isSoft(level.getBlockState(p)) && !level.getBlockState(p).is(ExRealms.FROST_FLOWER.get())) {
						FeatureUtil.set(level, p, layers >= 8 ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers));
						layers -= 8;
						p = p.above();
						any = true;
					}
				}
			}
			return any;
		}
	}

	/** Loose patches of frost flowers. */
	public static final class Flowers extends RealmFeature {
		public Flowers() {
			super("frost_flowers");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			flowers(level, random, o.getX(), o.getZ(), 5, 16);
			return true;
		}
	}

	/** Rime grass in loose patches: thick here, a few blades there, none on the open snowfields between. */
	public static final class Grass extends RealmFeature {
		public Grass() {
			super("rime_grass");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			double field = Groves.at(level.getSeed(), 151, o.getX(), o.getZ(), 38);
			if (field < 0.34) {
				return false;
			}
			BlockState grass = ExRealms.RIME_GRASS.get().defaultBlockState();
			boolean any = false;
			for (int i = 0; i < 10 + field * 34; i++) {
				int x = o.getX() + random.nextInt(7) - random.nextInt(7), z = o.getZ() + random.nextInt(7) - random.nextInt(7), y = FeatureUtil.ground(level, x, z);
				BlockPos p = new BlockPos(x, y, z);
				if (y != NONE && FeatureUtil.canWrite(level, p) && (level.getBlockState(p).isAir() || level.getBlockState(p).is(Blocks.SNOW) && level.getBlockState(p).getValue(SnowLayerBlock.LAYERS) == 1)) {
					any |= FeatureUtil.setPlant(level, p, agentcraft.dreamland.expansion.content.realm.FrostFlowerBlock.awaiting(grass, level, p));
				}
			}
			return any;
		}
	}

	private FrostScenery() {
	}
}