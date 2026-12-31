package agentcraft.dreamland.expansion.world.realm;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.realm.SeashellBlock;
import agentcraft.dreamland.expansion.content.realm.SilkKelpBlock;
import agentcraft.dreamland.expansion.registry.ExRealms;
import agentcraft.dreamland.expansion.world.AvoidStructures;
import agentcraft.dreamland.expansion.world.feature.FeatureUtil;
import agentcraft.dreamland.expansion.world.feature.Groves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Lucid Reef: coral heads, coral trees, shells of giants and small ones, groves of silk kelp, gardens on the silt. Water only. */
public final class ReefScenery {

	/** A mound of living coral: one tall dome with smaller ones leaning against it, seams of nacre between them, specks of gold that light it. */
	public static final class Heads extends RealmFeature {
		public Heads() {
			super("reef_heads");
		}

		private record Dome(double x, double z, double r, double h, int colour) {
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			double field = Groves.at(level.getSeed(), 173, o.getX(), o.getZ(), 80);
			int y = bed(level, o.getX(), o.getZ(), 9);
			if (y == NONE || field < 0.30) {
				return false;
			}
			int room = level.getSeaLevel() - 5 - y, main = colour(level, o.getX(), o.getZ());
			double r = 2.4 + field * 3.2 + random.nextDouble(), h = Math.min(room, 2.6 + field * 5.5 + random.nextDouble() * 2.5);
			long salt = random.nextLong();
			int n = 3 + random.nextInt(3) + (int) (field * 3);
			double turn = random.nextDouble() * Math.PI * 2;
			Dome[] domes = new Dome[n + 1];
			domes[0] = new Dome(0, 0, r * 0.82, h, main);
			for (int i = 0; i < n; i++) {
				double a = turn + i * Math.PI * 2 / n + random.nextDouble() * 0.5, d = r * (0.62 + random.nextDouble() * 0.35);
				domes[i + 1] = new Dome(Math.cos(a) * d, Math.sin(a) * d, r * (0.34 + random.nextDouble() * 0.26), h * (0.30 + random.nextDouble() * 0.45), random.nextInt(4) == 0 ? 1 - main : main);
			}
			BlockState seam = ExRealms.NACRE.get().defaultBlockState();
			int ir = (int) Math.ceil(r * 1.7 + 1);
			for (int dx = -ir; dx <= ir; dx++) for (int dz = -ir; dz <= ir; dz++) for (int dy = -3; dy <= h + 1; dy++) {
				double best = 9, second = 9;
				int colour = main;
				for (Dome d : domes) {
					double w = Math.max(0, dy - d.h * 0.45) / (d.h * 0.62);                       // upright below, round above
					double v = (Mth.square(dx - d.x) + Mth.square(dz - d.z)) / (d.r * d.r) * (dy > d.h * 0.25 ? 1 : 1.18) + w * w;
					if (v < best) {
						second = best;
						best = v;
						colour = d.colour;
					} else if (v < second) {
						second = v;
					}
				}
				if (best > 1) {
					continue;
				}
				BlockState s = second < 1.35 && second - best < 0.30 ? seam
						: best > 0.55 && Groves.at(salt, 9, dx + dy * 1.7, dz - dy * 1.3, 2.2) > 0.86 ? coral(2) : coral(colour);
				BlockPos p = o.atY(y).offset(dx, dy, dz);
				if (dy < 0) found(level, p, s); else reef(level, p, s);
			}
			dress(level, random, o, ir + 2, 26 + (int) (field * 30), main);
			return true;
		}
	}

	/** Fans and anemones on whatever has an upper side round here. */
	private static void dress(WorldGenLevel level, RandomSource random, BlockPos o, int radius, int tries, int main) {
		for (int i = 0; i < tries; i++) {
			int x = o.getX() + random.nextInt(radius * 2 + 1) - radius, z = o.getZ() + random.nextInt(radius * 2 + 1) - radius;
			if (!FeatureUtil.canWrite(level, new BlockPos(x, o.getY(), z))) {
				continue;
			}
			int y = RealmFeature.bed(level, x, z, 4);
			if (y != RealmFeature.NONE) {
				RealmFeature.grow(level, new BlockPos(x, y, z), RealmFeature.fan(random, main));
			}
		}
	}

	/** Coral that grows like a tree: a stem, boughs that fork, a lamp at every end. Up to about eighteen blocks. */
	public static final class Trees extends RealmFeature {
		public Trees() {
			super("coral_trees");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			int y = bed(level, o.getX(), o.getZ(), 14);
			if (y == NONE || Groves.at(level.getSeed(), 177, o.getX(), o.getZ(), 90) < 0.42) {
				return false;
			}
			int main = colour(level, o.getX(), o.getZ());
			double height = Math.min(level.getSeaLevel() - 6 - y, 9 + random.nextInt(9));
			for (int d = 1; d <= 3; d++) {
				for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
					if (dx * dx + dz * dz <= 5) found(level, o.atY(y - d).offset(dx, 0, dz), ExRealms.NACRE.get().defaultBlockState());
				}
			}
			bough(level, random, o.getX() + 0.5, y - 1, o.getZ() + 0.5, random.nextDouble() * Math.PI * 2, 0.12, height * 0.5, 1.0 + height * 0.055, 0, main);
			dress(level, random, o, 6, 18, main);
			return true;
		}

		private static void bough(WorldGenLevel level, RandomSource random, double x, double y, double z, double yaw, double out, double length, double thick, int depth, int main) {
			double steps = Math.max(1, length * 1.6), step = length / steps;
			for (int s = 0; s < steps; s++) {
				double t = s / steps, lean = out + t * 0.18;
				x += Math.cos(yaw) * lean * step;
				z += Math.sin(yaw) * lean * step;
				y += Math.sqrt(Math.max(0.1, 1 - lean * lean)) * step;
				double r = thick * (1 - 0.35 * t);
				int ir = (int) Math.ceil(r);
				for (int dx = -ir; dx <= ir; dx++) for (int dy = -ir; dy <= ir; dy++) for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dy * dy + dz * dz <= r * r + 0.15) {
						reef(level, BlockPos.containing(x + dx, y + dy, z + dz), coral(random.nextInt(14) == 0 ? 1 - main : main));
					}
				}
			}
			if (depth >= 3 || length < 1.6) {
				BlockPos tip = BlockPos.containing(x, y + 0.6, z);
				reef(level, tip, coral(2));
				reef(level, tip.above(), coral(2));
				return;
			}
			int forks = depth == 0 ? 3 + random.nextInt(2) : 2;
			double turn = random.nextDouble() * Math.PI * 2;
			for (int i = 0; i < forks; i++) {
				bough(level, random, x, y, z, depth == 0 ? turn + i * Math.PI * 2 / forks : yaw + (i == 0 ? -0.8 : 0.8) + (random.nextDouble() - 0.5) * 0.5,
						Mth.clamp(0.72 - depth * 0.14 + (random.nextDouble() - 0.5) * 0.2, 0.2, 0.9), length * (0.52 + random.nextDouble() * 0.16), Math.max(0.45, thick * 0.62), depth + 1, main);
			}
		}
	}

	/** What the giants of this sea lived in: a scallop that lies open round its pearl, an auger lying in the silt, a nautilus with its mouth on the sea floor. All can be swum into. */
	public static final class Shells extends RealmFeature {
		public Shells() {
			super("giant_shells");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			for (int i = 0; i < 10; i++) {
				if (lay(level, random, spot(random, o, i))) {
					return true;
				}
			}
			return false;
		}

		private static boolean lay(WorldGenLevel level, RandomSource random, BlockPos o) {
			int y = bed(level, o.getX(), o.getZ(), 15);
			if (y == NONE || !level.getBiome(o.atY(y)).is(Realms.REEF)) {
				return false;
			}
			for (int i = 0; i < 6; i++) {
				double a = i * Math.PI / 3;
				int n = bed(level, o.getX() + (int) (Math.cos(a) * 5), o.getZ() + (int) (Math.sin(a) * 5), 12);
				if (n == NONE || Math.abs(n - y) > 5) {
					return false;
				}
			}
			if (!AvoidStructures.free(level, o.atY(y), 13)) {
				return false;                                                                            // its room is flooded: never a diving bell or somebody's ruin
			}
			double yaw = random.nextDouble() * Math.PI * 2;
			switch (random.nextInt(3)) {
				case 0 -> scallop(level, random, o.atY(y), yaw, 12.0 + random.nextDouble() * 3.0);
				case 1 -> auger(level, random, o.atY(y), yaw, 16.0 + random.nextDouble() * 4.0);
				default -> nautilus(level, o.atY(y), yaw, 8.4 + random.nextDouble() * 1.8);
			}
			dress(level, random, o, 9, 26, colour(level, o.getX(), o.getZ()));
			strew(level, random, o, 9, 7);
			return true;
		}

		private static BlockState pale() {
			return ExRealms.NACRE.get().defaultBlockState();
		}

		private static BlockState dark() {
			return ExRealms.NACRE_TILES.get().defaultBlockState();
		}

		/** The room inside a shell: water where there was silt or a plant. */
		private static void wash(WorldGenLevel level, BlockPos p) {
			if (p.getY() < level.getSeaLevel() - 2 && FeatureUtil.canWrite(level, p) && !level.getBlockState(p).is(Blocks.WATER)) {
				FeatureUtil.set(level, p, Blocks.WATER.defaultBlockState());
			}
		}

		private static void lay(WorldGenLevel level, BlockPos p, int dy, BlockState s) {
			if (dy < 0) found(level, p, s); else reef(level, p, s);
		}

		private static final int OUT = 0, ROOM = 1, PALE = 2, DARK = 3, ROSE = 4;

		/** One valve in its own frame: c across, u up from the hinge, v out of its plane (the bowl opens towards +v). */
		private static int valve(double size, double c, double u, double v) {
			if (u >= -0.9 && u <= size * 0.13 && Math.abs(c) <= size * 0.25 && Math.abs(v) <= 0.85) {
				return DARK;                                                                             // the ears beside the hinge
			}
			double half = size / 2, rib = Math.cos(Math.atan2(c, u + size * 0.10) * 6), q = Math.hypot(c / 1.16, u - half) / half, d = q / (1 + 0.05 * rib);
			if (u < 0 || d > 1 || Math.abs(c) > 0.55 + u * 1.55) {
				return OUT;
			}
			double off = v + size * 0.24 * (1 - Math.min(1, q * q));
			if (off > 0.85) {
				return v < 0.2 ? ROOM : OUT;
			}
			return off < -0.85 ? OUT : d > 1 - 1.3 / half ? rib > -0.2 ? PALE : DARK : rib > 0.15 ? ROSE : PALE;
		}

		private static void scallop(WorldGenLevel level, RandomSource random, BlockPos o, double yaw, double size) {
			double nx = Math.cos(yaw), nz = Math.sin(yaw), gape = 0.95 + random.nextDouble() * 0.25, rise = 0.10, back = size * 0.45, deep = -size * 0.10;
			int ir = (int) Math.ceil(size * 1.1 + 2);
			for (int dx = -ir; dx <= ir; dx++) for (int dy = -5; dy <= ir + 2; dy++) for (int dz = -ir; dz <= ir; dz++) {
				double across = -dx * nz + dz * nx, ahead = dx * nx + dz * nz + back, h = dy - deep;
				int what = valve(size, across, ahead * Math.cos(rise) + h * Math.sin(rise), -ahead * Math.sin(rise) + h * Math.cos(rise));
				if (what <= ROOM) {
					double up = rise + gape;
					what = Math.max(what, valve(size, across, ahead * Math.cos(up) + h * Math.sin(up), ahead * Math.sin(up) - h * Math.cos(up)));
				}
				BlockPos p = o.offset(dx, dy, dz);
				if (what == ROOM) wash(level, p); else if (what != OUT) lay(level, p, dy, what == ROSE ? coral(0) : what == DARK ? dark() : pale());
			}
			// the pearl it never gave away
			double r = 1.45, f = size * 0.40 - back;
			BlockPos pearl = o.offset((int) Math.round(nx * f), (int) Math.round(deep + size * 0.40 * Math.sin(rise) - size * 0.24 + 0.85 + r), (int) Math.round(nz * f));
			for (BlockPos p : BlockPos.betweenClosed(pearl.offset(-2, -2, -2), pearl.offset(2, 2, 2))) {
				if (p.distSqr(pearl) <= r * r + 0.1) lay(level, p, p.getY() - o.getY(), ExRealms.PEARL_LAMP.get().defaultBlockState());
			}
		}

		/** A tall cone of whorls that toppled into the silt: one rose band winds up to the tip; the thick end is hollow and open. */
		private static void auger(WorldGenLevel level, RandomSource random, BlockPos o, double yaw, double length) {
			double r0 = length * 0.25, tilt = 0.42 + random.nextDouble() * 0.40, nx = Math.cos(yaw), nz = Math.sin(yaw), pitch = length / 4.4;
			double ax = nx * Math.cos(tilt), ay = Math.sin(tilt), az = nz * Math.cos(tilt);                 // towards the tip; (-nz, 0, nx) and b are across it
			double bx = ay * nx, by = az * -nz - ax * nx, bz = -ay * -nz;
			double cx = -nx * length * 0.36, cy = r0 * 0.35, cz = -nz * length * 0.36;                       // the middle of the thick end
			int ir = (int) Math.ceil(length * 0.75 + 2);
			for (int dx = -ir; dx <= ir; dx++) for (int dy = -6; dy <= (int) length + 1; dy++) for (int dz = -ir; dz <= ir; dz++) {
				double qx = dx - cx, qy = dy - cy, qz = dz - cz, t = qx * ax + qy * ay + qz * az;
				if (t > length || t < -r0 * 0.8) {
					continue;
				}
				double u = -qx * nz + qz * nx, v = qx * bx + qy * by + qz * bz, d = Math.hypot(u, v);
				double wind = Mth.frac(t / pitch - Math.atan2(v, u) / (Math.PI * 2));                      // across a whorl, 0 = the seam
				double env = t > 0 ? 0.75 + r0 * (1 - t / length) : (0.75 + r0) * Math.sqrt(Math.max(0, 1 - Mth.square(t / (r0 * 0.8))));
				double rad = env > 1.8 ? env * (1 - 0.20 * Math.pow(Math.abs(2 * wind - 1), 2.2)) : env;
				if (d > rad) {
					continue;
				}
				BlockPos p = o.offset(dx, dy, dz);
				if (t < r0 * 0.8 && d < rad - 1.25 || t < r0 * 0.35 && v < -r0 * 0.10 && Math.abs(u) < r0 * 0.70) {
					wash(level, p);
				} else {
					lay(level, p, dy, wind > 0.28 && wind < 0.66 ? coral(0) : pale());
				}
			}
			BlockPos light = o.offset((int) Math.round(cx + bx * (r0 - 1.6)), (int) Math.round(cy + by * (r0 - 1.6)), (int) Math.round(cz + bz * (r0 - 1.6)));
			lay(level, light, light.getY() - o.getY(), ExRealms.PEARL_LAMP.get().defaultBlockState());
		}

		/** A closed spiral: every whorl lies against the one before it; only the last quarter turn, behind the mouth, is hollow. */
		private static void nautilus(WorldGenLevel level, BlockPos o, double yaw, double size) {
			double nx = Math.cos(yaw), nz = Math.sin(yaw), turn = Math.PI * 2, grow = 0.19, turns = 2.81 * turn, step = Math.exp(-grow * turn);   // outer edge = size * e^(grow * (angle - turns))
			double lift = size * 0.94 - 1.6;                                                                      // lies in the silt, not on it
			int ir = (int) Math.ceil(size) + 1;
			for (int dx = -ir; dx <= ir; dx++) for (int dy = -5; dy <= (int) (lift + size * 0.65) + 1; dy++) for (int dz = -ir; dz <= ir; dz++) {
				double along = dx * nx + dz * nz, side = Math.abs(-dx * nz + dz * nx), up = dy - lift;
				double r = Math.hypot(along, up), at = Math.atan2(up, along);
				at += at < 0 ? turn * 3 : turn * 2;
				if (at > turns) at -= turn;
				double out = size * Math.exp(grow * (at - turns));
				if (r > out) {
					continue;
				}
				boolean last = true;
				while (r < out * step && out > 1) {
					out *= step;
					last = false;
				}
				double half = out * (1 - step) / 2, t = Mth.clamp((r - out * (1 + step) / 2) / half, -1, 1), w = half * 1.02;   // t across the whorl: -1 inside, 1 outside
				if (side > Math.max(0.6, w * Math.sqrt(Math.max(0, 1 - t * t * (last && t > 0 ? 1 : 0.80))))) {
					continue;
				}
				BlockPos p = o.offset(dx, dy, dz);
				if (last && at > turns - 2.1 && Math.hypot(t, side / w) * half < half - 1.15) {
					wash(level, p);
				} else {
					boolean band = last && (at > turns - 0.13 || at < turns - 0.75 && t > -0.15 && Math.cos(at * 6) > 0.15);
					lay(level, p, dy, band ? coral(0) : t < -0.72 ? dark() : pale());
				}
			}
			// a light on the floor of the living chamber, well inside
			double in = turns - 1.5, deep = size * Math.exp(-grow * 1.5) - 1.9;
			BlockPos light = BlockPos.containing(o.getX() + 0.5 + nx * Math.cos(in) * deep, o.getY() + lift + Math.sin(in) * deep + 0.5, o.getZ() + 0.5 + nz * Math.cos(in) * deep);
			lay(level, light, light.getY() - o.getY(), ExRealms.PEARL_LAMP.get().defaultBlockState());
		}
	}

	/** Small shells on the silt. */
	private static void strew(WorldGenLevel level, RandomSource random, BlockPos o, int radius, int tries) {
		for (int i = 0; i < tries && ExConfig.scenery("seashells"); i++) {
			int x = o.getX() + random.nextInt(radius * 2 + 1) - radius, z = o.getZ() + random.nextInt(radius * 2 + 1) - radius;
			if (FeatureUtil.canWrite(level, new BlockPos(x, o.getY(), z))) {
				int y = RealmFeature.bed(level, x, z, 3);
				if (y != RealmFeature.NONE && (level.getBlockState(new BlockPos(x, y - 1, z)).is(ExRealms.PEARL_SILT.get()) || level.getBlockState(new BlockPos(x, y - 1, z)).is(BlockTags.SAND))) {
					RealmFeature.grow(level, new BlockPos(x, y, z), ExRealms.SEASHELLS.get().defaultBlockState().setValue(SeashellBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)));
				}
			}
		}
	}

	public static final class Seashells extends RealmFeature {
		public Seashells() {
			super("seashells");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			strew(level, random, o, 4, 2 + random.nextInt(4));
			return true;
		}
	}

	/** Groves of silk that reach for the surface. */
	public static final class Silk extends RealmFeature {
		public Silk() {
			super("silk_kelp");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			if (Groves.at(level.getSeed(), 181, o.getX(), o.getZ(), 60) < 0.50) {
				return false;
			}
			int stems = 4 + random.nextInt(6);
			boolean any = false;
			for (int i = 0; i < stems; i++) {
				int x = o.getX() + (int) Math.round(random.nextGaussian() * 2.6), z = o.getZ() + (int) Math.round(random.nextGaussian() * 2.6);
				if (!FeatureUtil.canWrite(level, new BlockPos(x, o.getY(), z))) {
					continue;
				}
				int y = bed(level, x, z, 6);
				if (y != NONE) {
					any |= stem(level, new BlockPos(x, y, z), (int) ((level.getSeaLevel() - 2 - y) * (0.45 + random.nextDouble() * 0.5)));
				}
			}
			return any;
		}

		static boolean stem(WorldGenLevel level, BlockPos p, int height) {
			BlockState silk = ExRealms.SILK_KELP.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
			if (height < 2 || !silk.canSurvive(level, p)) {
				return false;
			}
			int n = 0;
			while (n < height && wet(level.getBlockState(p.above(n)))) {
				n++;
			}
			for (int i = 0; i < n; i++) {
				FeatureUtil.set(level, p.above(i), silk.setValue(SilkKelpBlock.TIP, i == n - 1));
			}
			return n > 0;
		}
	}

	/** Loose gardens on the silt between the heads. */
	public static final class Gardens extends RealmFeature {
		public Gardens() {
			super("reef_gardens");
		}

		@Override
		boolean build(WorldGenLevel level, RandomSource random, BlockPos o) {
			dress(level, random, o, 5, 14, colour(level, o.getX(), o.getZ()));
			return true;
		}
	}

	private ReefScenery() {
	}
}