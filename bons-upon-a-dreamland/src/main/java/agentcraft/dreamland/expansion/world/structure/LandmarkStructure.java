package agentcraft.dreamland.expansion.world.structure;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Dreamland landmarks (#15): one template structure per start, chosen from a weighted list, placed either on the
 * surface (on the lowest of nine ground samples over its footprint, rejected on slopes steeper than max_slope or where
 * any sample is water, terrain adapted by the structure settings), on the sea floor (2.2: the same nine samples of the floor, deep enough that the
 * whole template stays under water) or in a cave pocket at least as tall as the template. Each piece then fills
 * foundations under its lowest layer so nothing floats (LandmarkPiece).
 */
public class LandmarkStructure extends Structure {

	public enum Placement implements StringRepresentable {
		SURFACE("surface"), CAVE("cave"), SEABED("seabed");

		public static final Codec<Placement> CODEC = StringRepresentable.fromEnum(Placement::values);
		private final String name;

		Placement(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public record Entry(ResourceLocation template, int weight) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
				ResourceLocation.CODEC.fieldOf("template").forGetter(Entry::template),
				Codec.intRange(1, 1000).optionalFieldOf("weight", 1).forGetter(Entry::weight)).apply(i, Entry::new));
	}

	public static final Codec<LandmarkStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
			settingsCodec(i),
			Entry.CODEC.listOf().fieldOf("templates").forGetter(s -> s.templates),
			Placement.CODEC.fieldOf("placement").forGetter(s -> s.placement),
			Codec.intRange(0, 8).optionalFieldOf("sink", 1).forGetter(s -> s.sink),
			Codec.intRange(0, 16).optionalFieldOf("max_slope", 4).forGetter(s -> s.maxSlope),
			Codec.INT.optionalFieldOf("min_y", -48).forGetter(s -> s.minY),
			Codec.INT.optionalFieldOf("max_y", 40).forGetter(s -> s.maxY),
			ResourceLocation.CODEC.optionalFieldOf("foundation").forGetter(s -> s.foundation)).apply(i, LandmarkStructure::new));

	private final List<Entry> templates;
	private final Placement placement;
	private final int sink;
	private final int maxSlope;
	private final int minY;
	private final int maxY;
	private final Optional<ResourceLocation> foundation;

	public LandmarkStructure(StructureSettings settings, List<Entry> templates, Placement placement, int sink, int maxSlope, int minY, int maxY,
			Optional<ResourceLocation> foundation) {
		super(settings);
		this.templates = templates;
		this.placement = placement;
		this.sink = sink;
		this.maxSlope = maxSlope;
		this.minY = minY;
		this.maxY = maxY;
		this.foundation = foundation;
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		RandomSource random = context.random();
		ResourceLocation template = pick(random);
		StructureTemplateManager manager = context.structureTemplateManager();
		Optional<StructureTemplate> loaded = manager.get(template);
		if (loaded.isEmpty() || !ExConfig.place(template.getPath().substring(template.getPath().lastIndexOf('/') + 1))) {
			return Optional.empty();
		}
		Rotation rotation = Rotation.getRandom(random);
		BlockPos size = new BlockPos(loaded.get().getSize(rotation));
		// The template turns about its own origin, so a rotated footprint lies on the negative side of the origin
		// (CW 90: x from -(size z - 1) to 0). Every test below covers the footprint [x0, x0 + size x) x [z0, z0 + size z),
		// and the template origin is moved so the building lands exactly there (sweep 2026-10-07: three rotations of
		// four built 14-22 blocks away from the ground that was tested).
		BoundingBox turned = loaded.get().getBoundingBox(new StructurePlaceSettings().setRotation(rotation), BlockPos.ZERO);
		ChunkPos chunk = context.chunkPos();
		int x0 = chunk.getMiddleBlockX() - size.getX() / 2, z0 = chunk.getMiddleBlockZ() - size.getZ() / 2;
		ChunkGenerator generator = context.chunkGenerator();
		LevelHeightAccessor height = context.heightAccessor();
		RandomState state = context.randomState();
		int y;
		if (placement == Placement.SURFACE) {
			// a 3 x 3 grid over the footprint: slope from the ground heights, and no water at any point (the water
			// surface and the ground below it differ there)
			int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
			for (int i = 0; i < 3; i++) {
				for (int k = 0; k < 3; k++) {
					int x = x0 + (size.getX() - 1) * i / 2, z = z0 + (size.getZ() - 1) * k / 2;
					int surface = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, height, state);
					if (surface != generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, state) || GrandStructure.risesLater(context, x, surface, z)) {
						return Optional.empty();
					}
					min = Math.min(min, surface);
					max = Math.max(max, surface);
				}
			}
			if (max - min > maxSlope || min <= generator.getSeaLevel()) {
				return Optional.empty();
			}
			y = min + 1 - sink;
		} else if (placement == Placement.SEABED) {
			int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
			for (int i = 0; i < 3; i++) {
				for (int k = 0; k < 3; k++) {
					int floor = generator.getFirstOccupiedHeight(x0 + (size.getX() - 1) * i / 2, z0 + (size.getZ() - 1) * k / 2, Heightmap.Types.OCEAN_FLOOR_WG, height, state);
					min = Math.min(min, floor);
					max = Math.max(max, floor);
				}
			}
			if (max - min > maxSlope || min < minY || max > Math.min(maxY, generator.getSeaLevel() - size.getY() - 1)) {
				return Optional.empty();
			}
			y = min + 1 - sink;
		} else {
			y = findCavePocket(generator, height, state, x0, z0, size, random);
			if (y == Integer.MIN_VALUE) {
				return Optional.empty();
			}
		}
		BlockPos pos = new BlockPos(x0 - turned.minX(), y, z0 - turned.minZ());
		// first air layer above the template's ground layer (layer sink - 1): where the terrain is levelled to
		final int groundY = placement == Placement.SURFACE ? y + sink : Integer.MIN_VALUE;
		// the biome test reads the stub position: use the middle of the landmark, not its corner
		BlockPos middle = new BlockPos(x0 + size.getX() / 2, placement == Placement.SURFACE ? groundY : y + 2, z0 + size.getZ() / 2);
		return Optional.of(new GenerationStub(middle, builder -> builder.addPiece(new LandmarkPiece(manager, template, pos, rotation,
				foundation.map(BuiltInRegistries.BLOCK::get).orElse(null), placement == Placement.CAVE, placement == Placement.SEABED, groundY))));
	}

	private ResourceLocation pick(RandomSource random) {
		int total = templates.stream().mapToInt(Entry::weight).sum();
		int roll = random.nextInt(Math.max(1, total));
		for (Entry e : templates) {
			roll -= e.weight();
			if (roll < 0) {
				return e.template();
			}
		}
		return templates.get(0).template();
	}

	/**
	 * The lowest y in [min_y, max_y] where the middle column stands on a floor in a mostly open cave and at least two
	 * corner columns also reach open air within the template's height. The templates are complete rooms (walls,
	 * floor, ceiling), so the rest of the footprint may cut into rock; this only makes sure the room meets a cave.
	 */
	private int findCavePocket(ChunkGenerator generator, LevelHeightAccessor height, RandomState state, int x0, int z0, BlockPos size, RandomSource random) {
		int[][] probes = { { x0 + size.getX() / 2, z0 + size.getZ() / 2 }, { x0 + 1, z0 + 1 }, { x0 + size.getX() - 2, z0 + 1 }, { x0 + 1, z0 + size.getZ() - 2 },
				{ x0 + size.getX() - 2, z0 + size.getZ() - 2 } };
		NoiseColumn[] columns = new NoiseColumn[probes.length];
		for (int i = 0; i < probes.length; i++) {
			columns[i] = generator.getBaseColumn(probes[i][0], probes[i][1], height, state);
		}
		int need = Math.max(4, size.getY() - 2);
		for (int y = minY; y <= maxY; y++) {
			NoiseColumn middle = columns[0];
			if (!solid(middle.getBlock(y - 1)) || !middle.getBlock(y).isAir() || air(middle, y, need) < need / 2) {
				continue;
			}
			int touching = 0;
			for (int i = 1; i < columns.length; i++) {
				if (air(columns[i], y, need) > 0) {
					touching++;
				}
			}
			if (touching >= 2) {
				return y;
			}
		}
		return Integer.MIN_VALUE;
	}

	private static boolean solid(BlockState state) {
		return !state.isAir() && state.getFluidState().isEmpty();
	}

	private static int air(NoiseColumn column, int y, int need) {
		int air = 0;
		for (int h = 0; h < need; h++) {
			if (column.getBlock(y + h).isAir()) {
				air++;
			}
		}
		return air;
	}

	@Override
	public StructureType<?> type() {
		return ExWorld.LANDMARK.get();
	}

	static Block blockOrNull(ResourceLocation id) {
		return id == null ? null : BuiltInRegistries.BLOCK.get(id);
	}
}
