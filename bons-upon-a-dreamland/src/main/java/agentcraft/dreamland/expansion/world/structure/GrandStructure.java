package agentcraft.dreamland.expansion.world.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * The large places of 2.0 (up to about 80 x 90 x 80 blocks). A place is one voxel build cut into tiles (gen/grand.py), so
 * every chunk only walks through the tiles it touches; the tiles of a place are {@link LandmarkPiece}s with a common
 * rotation. Two ways to stand:
 *
 * <ul>
 * <li>surface: ground heights are sampled on a 5 x 5 grid over the footprint; the place stands on their median. Its
 * templates reach several blocks below the ground layer, so nothing floats and the terrain keeps its shape.</li>
 * <li>cave: the place is a complete room with its own walls. It goes where most of it lies in its biome, well below the
 * surface, and where at least one of its doors has a cave in front of it; a tunnel ({@link TunnelPiece}) joins them.</li>
 * </ul>
 */
public class GrandStructure extends Structure {

	/** A cut-out of the build: template id suffix, the offset of its corner, and whether anything stands on its lowest layer (then it gets foundations). */
	public record Tile(String id, BlockPos at, boolean base) {
		public static final Codec<Tile> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("id").forGetter(Tile::id),
				BlockPos.CODEC.fieldOf("at").forGetter(Tile::at),
				Codec.BOOL.optionalFieldOf("base", false).forGetter(Tile::base)).apply(i, Tile::new));
	}

	/** One finished build. Doors: the middle block of the doorway's sill, and which way it leads out (unit vector). */
	public record Variant(Vec3i size, List<Tile> tiles, List<BlockPos> doors, List<BlockPos> outward) {
		public static final Codec<Variant> CODEC = RecordCodecBuilder.create(i -> i.group(
				Vec3i.CODEC.fieldOf("size").forGetter(Variant::size),
				Tile.CODEC.listOf().fieldOf("tiles").forGetter(Variant::tiles),
				BlockPos.CODEC.listOf().optionalFieldOf("doors", List.of()).forGetter(Variant::doors),
				BlockPos.CODEC.listOf().optionalFieldOf("outward", List.of()).forGetter(Variant::outward)).apply(i, Variant::new));
	}

	public static final Codec<GrandStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
			settingsCodec(i),
			Codec.STRING.fieldOf("switch").forGetter(s -> s.key),
			Variant.CODEC.listOf().fieldOf("variants").forGetter(s -> s.variants),
			LandmarkStructure.Placement.CODEC.fieldOf("placement").forGetter(s -> s.placement),
			Codec.intRange(0, 40).optionalFieldOf("sink", 0).forGetter(s -> s.sink),
			Codec.intRange(0, 64).optionalFieldOf("max_slope", 12).forGetter(s -> s.maxSlope),
			Codec.INT.optionalFieldOf("min_y", -50).forGetter(s -> s.minY),
			Codec.INT.optionalFieldOf("max_y", 20).forGetter(s -> s.maxY),
			ResourceLocation.CODEC.fieldOf("foundation").forGetter(s -> s.foundation)).apply(i, GrandStructure::new));

	/** Biomes that lift their land after structures asked for its height (vanilla's badlands pillars, BWG's crag gardens): a place there would end up buried. */
	private static final TagKey<Biome> LAND_RISES_LATER = TagKey.create(Registries.BIOME, DreamlandExpansion.id("land_rises_later"));

	private final String key;
	private final List<Variant> variants;
	private final LandmarkStructure.Placement placement;
	private final int sink, maxSlope, minY, maxY;
	private final ResourceLocation foundation;

	public GrandStructure(StructureSettings settings, String key, List<Variant> variants, LandmarkStructure.Placement placement, int sink, int maxSlope, int minY, int maxY,
			ResourceLocation foundation) {
		super(settings);
		this.key = key;
		this.variants = variants;
		this.placement = placement;
		this.sink = sink;
		this.maxSlope = maxSlope;
		this.minY = minY;
		this.maxY = maxY;
		this.foundation = foundation;
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		if (!ExConfig.place(key)) {
			return Optional.empty();
		}
		RandomSource random = context.random();
		Variant v = variants.get(random.nextInt(variants.size()));
		Rotation rotation = Rotation.getRandom(random);
		boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
		int sx = turned ? v.size().getZ() : v.size().getX(), sz = turned ? v.size().getX() : v.size().getZ(), sy = v.size().getY();
		int x0 = context.chunkPos().getMiddleBlockX() - sx / 2, z0 = context.chunkPos().getMiddleBlockZ() - sz / 2;
		return placement == LandmarkStructure.Placement.SURFACE ? onSurface(context, v, rotation, x0, z0, sx, sz) : inCave(context, v, rotation, x0, z0, sx, sy, sz, random);
	}

	// ------------------------------------------------------------------------------------------------ surface

	private Optional<GenerationStub> onSurface(GenerationContext context, Variant v, Rotation rotation, int x0, int z0, int sx, int sz) {
		ChunkGenerator generator = context.chunkGenerator();
		LevelHeightAccessor height = context.heightAccessor();
		RandomState state = context.randomState();
		// cheap test first: the middle must be the biome at all
		int mx = x0 + sx / 2, mz = z0 + sz / 2;
		int my = generator.getFirstOccupiedHeight(mx, mz, Heightmap.Types.WORLD_SURFACE_WG, height, state);
		if (!inBiome(context, mx, my, mz)) {
			return Optional.empty();
		}
		int[] ground = new int[25];
		int wet = 0;
		for (int i = 0; i < 5; i++) {
			for (int k = 0; k < 5; k++) {
				int x = x0 + (sx - 1) * i / 4, z = z0 + (sz - 1) * k / 4;
				int surface = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, height, state);
				int floor = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, state);
				ground[i * 5 + k] = floor;
				if (surface != floor && ++wet > 5 || risesLater(context, x, surface, z)) {
					return Optional.empty();
				}
			}
		}
		java.util.Arrays.sort(ground);
		if (ground[22] - ground[2] > maxSlope || ground[12] < generator.getSeaLevel() - 1) {
			return Optional.empty();
		}
		int y = ground[12] + 1 - sink;
		return Optional.of(new GenerationStub(new BlockPos(mx, ground[12] + 1, mz), builder -> pieces(context.structureTemplateManager(), v, rotation, x0, y, z0, false).forEach(builder::addPiece)));
	}

	// ------------------------------------------------------------------------------------------------ cave

	private Optional<GenerationStub> inCave(GenerationContext context, Variant v, Rotation rotation, int x0, int z0, int sx, int sy, int sz, RandomSource random) {
		ChunkGenerator generator = context.chunkGenerator();
		LevelHeightAccessor height = context.heightAccessor();
		RandomState state = context.randomState();
		int[] xs = { x0 + sx / 2, x0 + sx / 5, x0 + sx * 4 / 5, x0 + sx / 5, x0 + sx * 4 / 5 }, zs = { z0 + sz / 2, z0 + sz / 5, z0 + sz / 5, z0 + sz * 4 / 5, z0 + sz * 4 / 5 };
		// is there any of the biome in this column at all? (most attempts end here)
		int lowest = Math.max(minY, generator.getMinY() + 6);
		int from = lowest + random.nextInt(8);
		int bestY = Integer.MIN_VALUE, best = 0;
		List<int[]> found = new ArrayList<>();
		for (int y = from; y <= maxY; y += 8) {
			if (!inBiome(context, xs[0], y + sy / 2, zs[0])) {
				continue;
			}
			int in = 1;
			for (int i = 1; i < 5; i++) {
				if (inBiome(context, xs[i], y + sy / 2, zs[i])) {
					in++;
				}
			}
			if (in >= 3) {
				found.add(new int[] { y, in });
			}
		}
		if (found.isEmpty()) {
			return Optional.empty();
		}
		int roof = Integer.MAX_VALUE;
		for (int i = 0; i < 5; i++) {
			roof = Math.min(roof, generator.getFirstOccupiedHeight(xs[i], zs[i], Heightmap.Types.OCEAN_FLOOR_WG, height, state));
		}
		List<TunnelPiece> bestTunnels = List.of();
		for (int[] f : found) {
			if (f[0] + sy + 10 > roof) {
				continue;
			}
			List<TunnelPiece> tunnels = tunnels(context, v, rotation, x0, f[0], z0);
			int score = tunnels.isEmpty() ? 0 : f[1] * 2 + tunnels.size();
			if (score > best) {
				best = score;
				bestY = f[0];
				bestTunnels = tunnels;
			}
		}
		if (best == 0) {
			return Optional.empty();
		}
		int y = bestY;
		List<TunnelPiece> tunnels = bestTunnels;
		return Optional.of(new GenerationStub(new BlockPos(xs[0], y + sy / 2, zs[0]), builder -> {
			// tunnels first: the room's own walls and doorways are placed over their ends
			tunnels.forEach(builder::addPiece);
			pieces(context.structureTemplateManager(), v, rotation, x0, y, z0, true).forEach(builder::addPiece);
		}));
	}

	/** For every door: the nearest open cave in front of it, at most 34 blocks away and 14 up or down. */
	private List<TunnelPiece> tunnels(GenerationContext context, Variant v, Rotation rotation, int x0, int y0, int z0) {
		ChunkGenerator generator = context.chunkGenerator();
		List<TunnelPiece> out = new ArrayList<>();
		BlockPos corner = corner(v, rotation, x0, y0, z0);
		for (int d = 0; d < v.doors().size(); d++) {
			BlockPos door = corner.offset(turn(v.doors().get(d), rotation)), dir = turn(v.outward().get(d), rotation);
			for (int s = 5; s <= 34; s += 4) {
				int x = door.getX() + dir.getX() * s, z = door.getZ() + dir.getZ() * s;
				NoiseColumn column = generator.getBaseColumn(x, z, context.heightAccessor(), context.randomState());
				int hit = Integer.MIN_VALUE;
				for (int k = 0; k <= Math.min(14, 3 + s / 2) && hit == Integer.MIN_VALUE; k++) {
					for (int sign = 1; sign >= -1; sign -= 2) {
						int y = door.getY() + k * sign;
						if (open(column, y) && open(column, y + 1) && open(column, y + 2) && !open(column, y - 1)) {
							hit = y;
							break;
						}
					}
				}
				if (hit != Integer.MIN_VALUE) {
					out.add(new TunnelPiece(door, new BlockPos(x + dir.getX() * 2, hit, z + dir.getZ() * 2), BuiltInRegistries.BLOCK.get(foundation)));
					break;
				}
			}
		}
		return out;
	}

	private static boolean open(NoiseColumn column, int y) {
		return column.getBlock(y).isAir();
	}

	static boolean risesLater(GenerationContext context, int x, int y, int z) {
		return context.biomeSource().getNoiseBiome(x >> 2, y >> 2, z >> 2, context.randomState().sampler()).is(LAND_RISES_LATER);
	}

	private static boolean inBiome(GenerationContext context, int x, int y, int z) {
		return context.validBiome().test(context.biomeSource().getNoiseBiome(x >> 2, y >> 2, z >> 2, context.randomState().sampler()));
	}

	// ------------------------------------------------------------------------------------------------ tiles

	private static BlockPos turn(BlockPos p, Rotation rotation) {
		return StructureTemplate.transform(p, Mirror.NONE, rotation, BlockPos.ZERO);
	}

	/** Where the build's own origin lands so that the turned footprint starts at x0/z0. */
	private static BlockPos corner(Variant v, Rotation rotation, int x0, int y, int z0) {
		BlockPos far = turn(new BlockPos(v.size().getX() - 1, 0, v.size().getZ() - 1), rotation);
		return new BlockPos(x0 - Math.min(0, far.getX()), y, z0 - Math.min(0, far.getZ()));
	}

	private List<LandmarkPiece> pieces(StructureTemplateManager manager, Variant v, Rotation rotation, int x0, int y, int z0, boolean cave) {
		BlockPos corner = corner(v, rotation, x0, y, z0);
		Block fill = cave ? null : BuiltInRegistries.BLOCK.get(foundation);
		List<LandmarkPiece> out = new ArrayList<>();
		for (Tile t : v.tiles()) {
			out.add(new LandmarkPiece(manager, DreamlandExpansion.id("grand/" + t.id()), corner.offset(turn(t.at(), rotation)), rotation, t.base() ? fill : null, cave, false, Integer.MIN_VALUE));
		}
		return out;
	}

	@Override
	public StructureType<?> type() {
		return ExWorld.GRAND.get();
	}

	static boolean solid(BlockState state) {
		return !state.isAir() && state.getFluidState().isEmpty();
	}

	static BoundingBox around(BlockPos a, BlockPos b, int margin) {
		return new BoundingBox(Math.min(a.getX(), b.getX()) - margin, Math.min(a.getY(), b.getY()) - margin, Math.min(a.getZ(), b.getZ()) - margin,
				Math.max(a.getX(), b.getX()) + margin, Math.max(a.getY(), b.getY()) + margin + 2, Math.max(a.getZ(), b.getZ()) + margin);
	}
}
