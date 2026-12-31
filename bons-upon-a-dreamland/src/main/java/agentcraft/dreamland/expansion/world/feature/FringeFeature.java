package agentcraft.dreamland.expansion.world.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandFluids;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.world.StructureLookup;
import agentcraft.dreamland.expansion.world.structure.LandmarkPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/**
 * Biome fringes (#12): within `max_distance` blocks of a Dreamland biome, the surrounding biome shows signs of it,
 * densest at the border and fading out: mold carpets and spore puffs creeping over the ground and onto the jungle
 * canopy before the Toxic Jungle, crab grass, flowering undergrowth and marigolds before the Jeweled Forest, tar mud
 * and small tar seeps before the Tar Deltas.
 *
 * Distance: the world's biome source (the one that placed the slices) is sampled on a fixed 8-block lattice, shared by
 * neighbouring chunks and kept per world; each column measures its own distance to the nearest target sample, so the
 * fringe fades smoothly instead of in chunk steps. Only columns of a host biome are decorated (never the target biome,
 * a river or a beach in the same chunk), never on water, lava or tar, and never on or beside a structure piece. The
 * placement has no biome filter: the feature runs for every chunk with a host biome near it and checks per column.
 *
 * Nothing placed here spreads: the Toxic Jungle's ticking mold blocks stay inside the Toxic Jungle (sweep 2026-10-07:
 * a white mold block in a host canopy converted the logs, leaves and crops around it, beyond the fringe).
 */
public class FringeFeature extends Feature<FringeFeature.Config> {

	public enum Kind implements StringRepresentable {
		TOXIC("toxic"), JEWELED("jeweled"), TAR("tar");

		public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		private final String name;

		Kind(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public record Config(Kind kind, HolderSet<Biome> target, HolderSet<Biome> hosts, int maxDistance) implements FeatureConfiguration {
		public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
				Kind.CODEC.fieldOf("kind").forGetter(Config::kind),
				Biome.LIST_CODEC.fieldOf("target").forGetter(Config::target),
				Biome.LIST_CODEC.fieldOf("hosts").forGetter(Config::hosts),
				Codec.intRange(8, 64).optionalFieldOf("max_distance", 40).forGetter(Config::maxDistance)).apply(i, Config::new));
	}

	private static final int STEP = 8;
	private static final int CAP = 65536;
	private static final int PROBES = 28;
	/** Lattice biome samples per world, keyed by the world's RandomState (weakly: a closed world's map goes with it). */
	private static final Map<RandomState, Map<Long, Holder<Biome>>> LATTICES = Collections.synchronizedMap(new WeakHashMap<>());

	public FringeFeature() {
		super(Config.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<Config> context) {
		if (!ExConfig.FRINGES.get()) {
			return false;
		}
		WorldGenLevel level = context.level();
		Config config = context.config();
		ChunkPos chunk = new ChunkPos(context.origin());
		List<int[]> targets = targetsNear(context, chunk, config);
		if (targets.isEmpty()) {
			return false;
		}
		List<BoundingBox> structures = structureBoxes(level, chunk);
		RandomSource random = context.random();
		int max = config.maxDistance();
		boolean any = false;
		for (int i = 0; i < PROBES; i++) {
			int x = chunk.getMinBlockX() + random.nextInt(16), z = chunk.getMinBlockZ() + random.nextInt(16);
			double distance = nearest(targets, x, z);
			if (distance > max) {
				continue;
			}
			double density = Math.pow(1.0 - distance / max, 1.5);
			if (random.nextDouble() >= density) {
				continue;
			}
			int y = FeatureUtil.ground(level, x, z);
			if (y == Integer.MIN_VALUE) {
				continue;
			}
			BlockPos at = new BlockPos(x, y, z);
			Holder<Biome> biome = level.getBiome(at);
			if (!config.hosts().contains(biome) || config.target().contains(biome) || nearStructure(structures, at)) {
				continue;
			}
			any |= decorate(level, random, config.kind(), at, density);
		}
		return any;
	}

	/** Lattice points of the target biome within max_distance of any column of the chunk. */
	private static List<int[]> targetsNear(FeaturePlaceContext<Config> context, ChunkPos chunk, Config config) {
		RandomState state = ((ServerChunkCache) context.level().getLevel().getChunkSource()).randomState();
		Map<Long, Holder<Biome>> lattice = LATTICES.computeIfAbsent(state, s -> new ConcurrentHashMap<>());
		BiomeSource source = context.chunkGenerator().getBiomeSource();
		Climate.Sampler sampler = state.sampler();
		int cx = chunk.getMiddleBlockX(), cz = chunk.getMiddleBlockZ();
		int y = context.level().getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
		int reach = config.maxDistance() + 12; // + the chunk's half diagonal
		List<int[]> out = new ArrayList<>();
		for (int lx = Math.floorDiv(cx - reach, STEP); lx <= Math.floorDiv(cx + reach, STEP); lx++) {
			for (int lz = Math.floorDiv(cz - reach, STEP); lz <= Math.floorDiv(cz + reach, STEP); lz++) {
				int x = lx * STEP, z = lz * STEP;
				if ((long) (x - cx) * (x - cx) + (long) (z - cz) * (z - cz) > (long) reach * reach) {
					continue;
				}
				long key = ChunkPos.asLong(lx, lz);
				Holder<Biome> biome = lattice.get(key);
				if (biome == null) {
					biome = source.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), sampler);
					if (lattice.size() >= CAP) {
						lattice.clear();
					}
					lattice.put(key, biome);
				}
				if (config.target().contains(biome)) {
					out.add(new int[] { x, z });
				}
			}
		}
		return out;
	}

	private static double nearest(List<int[]> points, int x, int z) {
		long best = Long.MAX_VALUE;
		for (int[] p : points) {
			long dx = p[0] - x, dz = p[1] - z;
			best = Math.min(best, dx * dx + dz * dz);
		}
		return Math.sqrt(best);
	}

	/** Boxes of every structure piece in this chunk (villages, temples, wells, our landmarks, other mods' buildings). */
	private static List<BoundingBox> structureBoxes(WorldGenLevel level, ChunkPos chunk) {
		List<BoundingBox> boxes = new ArrayList<>();
		StructureLookup.startsReferencedBy(level, chunk.x, chunk.z, s -> true, start -> {
			for (StructurePiece piece : start.getPieces()) {
				BoundingBox b = piece instanceof LandmarkPiece landmark ? landmark.fullBox() : piece.getBoundingBox();
				if (b.intersects(chunk.getMinBlockX() - 1, chunk.getMinBlockZ() - 1, chunk.getMaxBlockX() + 1, chunk.getMaxBlockZ() + 1)) {
					boxes.add(b);
				}
			}
		});
		return boxes;
	}

	private static boolean nearStructure(List<BoundingBox> boxes, BlockPos pos) {
		for (BoundingBox b : boxes) {
			if (pos.getX() >= b.minX() - 1 && pos.getX() <= b.maxX() + 1 && pos.getZ() >= b.minZ() - 1 && pos.getZ() <= b.maxZ() + 1 && pos.getY() >= b.minY() - 2
					&& pos.getY() <= b.maxY() + 2) {
				return true;
			}
		}
		return false;
	}

	private static boolean decorate(WorldGenLevel level, RandomSource random, Kind kind, BlockPos at, double density) {
		BlockPos below = at.below();
		BlockState ground = level.getBlockState(below);
		BlockState here = level.getBlockState(at);
		boolean open = here.isAir() || FeatureUtil.isSoft(here);
		switch (kind) {
			case TOXIC -> {
				if (ground.is(BlockTags.DIRT) && random.nextInt(4) == 0) {
					FeatureUtil.set(level, below, (random.nextBoolean() ? DreamlandBlocks.TOXIC_GRASS : DreamlandBlocks.TOXIC_DIRT).block().get().defaultBlockState());
				}
				if (open) {
					int roll = random.nextInt(10);
					if (roll < 4) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.WHITE_MOLD_CARPET.block().get().defaultBlockState());
					} else if (roll < 6) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.SPORE_PUFF.block().get().defaultBlockState());
					} else if (roll < 7) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.BLACK_MOLD_CARPET.block().get().defaultBlockState());
					}
				}
				// mold settling on the canopy, more so near the border: a carpet on the topmost leaf (it does not spread)
				if (random.nextDouble() < density && random.nextInt(3) == 0) {
					int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
					BlockPos leaf = new BlockPos(at.getX(), top - 1, at.getZ());
					if (top - 1 > at.getY() && level.getBlockState(leaf).is(BlockTags.LEAVES) && level.getBlockState(leaf.above()).isAir()) {
						FeatureUtil.setPlant(level, leaf.above(), DreamlandBlocks.WHITE_MOLD_CARPET.block().get().defaultBlockState());
					}
				}
				return true;
			}
			case JEWELED -> {
				if (ground.is(Blocks.GRASS_BLOCK) && random.nextInt(3) == 0) {
					FeatureUtil.set(level, below, DreamlandBlocks.FLOWERING_GRASS.block().get().defaultBlockState());
				}
				if (open) {
					int roll = random.nextInt(12);
					if (roll < 5) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.PINK_CRAB_GRASS.block().get().defaultBlockState());
					} else if (roll < 7) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.FLOWERING_UNDERGROWTH.block().get().defaultBlockState());
					} else if (roll < 8) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.OPALINE_MARIGOLD.block().get().defaultBlockState());
					}
				}
				return true;
			}
			case TAR -> {
				// sand and dirt only: sandstone is what desert temples, wells and houses are built of
				if (ground.is(BlockTags.SAND) || ground.is(BlockTags.DIRT)) {
					if (random.nextInt(14) == 0 && density > 0.35 && seep(level, below)) {
						return true;
					}
					boolean loose = random.nextInt(3) != 0;
					FeatureUtil.set(level, below, (loose ? DreamlandBlocks.TAR_MUD : DreamlandBlocks.PACKED_TAR_MUD).block().get().defaultBlockState());
					if (open && random.nextInt(4) == 0) {
						FeatureUtil.setPlant(level, at, DreamlandBlocks.TAR_SPROUTS.block().get().defaultBlockState());
					}
				}
				return true;
			}
		}
		return false;
	}

	/** A one-block tar seep sealed by tar mud on all sides and below (only where all four neighbours are solid). */
	private static boolean seep(WorldGenLevel level, BlockPos pos) {
		for (BlockPos n : new BlockPos[] { pos.north(), pos.south(), pos.east(), pos.west(), pos.below() }) {
			if (!FeatureUtil.canWrite(level, n) || !FeatureUtil.solid(level, n)) {
				return false;
			}
		}
		BlockState mud = DreamlandBlocks.TAR_MUD.block().get().defaultBlockState();
		for (BlockPos n : new BlockPos[] { pos.north(), pos.south(), pos.east(), pos.west(), pos.below() }) {
			FeatureUtil.set(level, n, mud);
		}
		return FeatureUtil.set(level, pos, DreamlandFluids.TAR_BLOCK.get().defaultBlockState());
	}
}
