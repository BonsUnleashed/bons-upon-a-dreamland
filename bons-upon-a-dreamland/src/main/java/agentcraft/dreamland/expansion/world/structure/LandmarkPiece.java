package agentcraft.dreamland.expansion.world.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.purity.WardIndex;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * One landmark template. Positions the template leaves out keep the terrain; air in the template clears it. After
 * placing, every column whose lowest template block is solid gets a foundation down to the ground (at most 16
 * blocks), so a surface landmark on uneven ground never floats.
 *
 * Terrain blending: Minecraft levels the terrain around a non-jigsaw piece at the bottom of its bounding box. A
 * surface landmark's template reaches below the ground (the Fossil Dig pit), so the piece reports a box that starts at
 * its ground level (groundY = first air layer above the template's ground layer) and keeps the full template box for
 * placement, foundations and the feature guard.
 */
public class LandmarkPiece extends TemplateStructurePiece {

	private final Block foundation;
	private final boolean cave;
	/** Under water: the template says itself where water is, so that its rooms stay dry. */
	private final boolean sea;
	private final int groundY;
	private final BoundingBox fullBox;

	public LandmarkPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos pos, Rotation rotation, Block foundation, boolean cave, boolean sea, int groundY) {
		super(ExWorld.LANDMARK_PIECE.get(), 0, manager, template, template.toString(), settings(rotation, sea), pos);
		this.foundation = foundation;
		this.cave = cave;
		this.sea = sea;
		this.groundY = groundY;
		this.fullBox = this.boundingBox;
		this.boundingBox = terrainBox(this.fullBox, groundY);
	}

	public LandmarkPiece(StructurePieceSerializationContext context, CompoundTag tag) {
		super(ExWorld.LANDMARK_PIECE.get(), tag, context.structureTemplateManager(), id -> settings(Rotation.valueOf(tag.getString("Rot")), tag.getBoolean("Sea")));
		this.foundation = tag.contains("Foundation") ? BuiltInRegistries.BLOCK.get(new ResourceLocation(tag.getString("Foundation"))) : null;
		this.cave = tag.getBoolean("Cave");
		this.sea = tag.getBoolean("Sea");
		this.groundY = tag.contains("GroundY") ? tag.getInt("GroundY") : Integer.MIN_VALUE;
		this.fullBox = this.boundingBox;
		this.boundingBox = terrainBox(this.fullBox, groundY);
	}

	private static BoundingBox terrainBox(BoundingBox full, int groundY) {
		if (groundY == Integer.MIN_VALUE || groundY <= full.minY() || groundY > full.maxY()) {
			return full;
		}
		return new BoundingBox(full.minX(), groundY, full.minZ(), full.maxX(), full.maxY(), full.maxZ());
	}

	/** Leaves out the residents whose switch is off, and tells a painting which wall it hangs on (it reads that from its data, not from its place). Never saved, so it needs no type of its own. */
	private static final StructureProcessor RESIDENTS = new StructureProcessor() {
		@Override
		public StructureTemplate.StructureEntityInfo processEntity(LevelReader level, BlockPos seed, StructureTemplate.StructureEntityInfo raw, StructureTemplate.StructureEntityInfo info,
				StructurePlaceSettings settings, StructureTemplate template) {
			ResourceLocation id = ResourceLocation.tryParse(info.nbt.getString("id"));
			if (id != null && id.getNamespace().equals(DreamlandExpansion.MODID) && !ExConfig.creature(id.getPath())) {
				return null;
			}
			if (info.nbt.contains("TileX")) {
				CompoundTag nbt = info.nbt.copy();
				nbt.putInt("TileX", info.blockPos.getX());
				nbt.putInt("TileY", info.blockPos.getY());
				nbt.putInt("TileZ", info.blockPos.getZ());
				return new StructureTemplate.StructureEntityInfo(info.pos, info.blockPos, nbt);
			}
			return info;
		}

		@Override
		protected StructureProcessorType<?> getType() {
			return StructureProcessorType.NOP;
		}
	};

	/**
	 * A place is built chunk by chunk. A sign, torch or ladder whose wall stands in the next chunk (or half a bed) finds nothing there yet and falls off
	 * while its own chunk is built (Gilded Vault 2026-12-28: its sign was gone). This remembers what faces somewhere, and puts back what fell off at the edge.
	 */
	private static final class OnTheWall extends StructureProcessor {
		private final List<StructureTemplate.StructureBlockInfo> facing = new ArrayList<>();

		@Override
		public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos pos, BlockPos pivot, List<StructureTemplate.StructureBlockInfo> raw,
				List<StructureTemplate.StructureBlockInfo> processed, StructurePlaceSettings settings) {
			for (StructureTemplate.StructureBlockInfo info : processed) {
				if (info.state().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
					facing.add(info);
				}
			}
			return processed;
		}

		void hangAgain(WorldGenLevel level, BoundingBox box, StructurePlaceSettings settings) {
			for (StructureTemplate.StructureBlockInfo info : facing) {
				BlockPos at = info.pos();
				if (!box.isInside(at)) {
					continue;
				}
				BlockState state = info.state().mirror(settings.getMirror()).rotate(settings.getRotation());
				Direction front = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
				if (box.isInside(at.relative(front)) && box.isInside(at.relative(front.getOpposite())) || !level.getBlockState(at).isAir()) {
					continue;
				}
				level.setBlock(at, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				BlockEntity entity = info.nbt() == null ? null : level.getBlockEntity(at);
				if (entity != null) {
					entity.load(info.nbt());
				}
			}
		}

		@Override
		protected StructureProcessorType<?> getType() {
			return StructureProcessorType.NOP;
		}
	}

	private static StructurePlaceSettings settings(Rotation rotation, boolean sea) {
		return new StructurePlaceSettings().setKeepLiquids(!sea).setRotation(rotation).setMirror(Mirror.NONE).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK).addProcessor(RESIDENTS);
	}

	/** The whole template, including the layers below the ground. */
	public BoundingBox fullBox() {
		return fullBox;
	}

	/** Where other world-generation shapes may not go: the template plus a margin around and above it. */
	public BoundingBox protectedBox() {
		return new BoundingBox(fullBox.minX() - 2, fullBox.minY(), fullBox.minZ() - 2, fullBox.maxX() + 2, fullBox.maxY() + 6, fullBox.maxZ() + 2);
	}

	public boolean isCave() {
		return cave;
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		super.addAdditionalSaveData(context, tag);
		tag.putString("Rot", this.placeSettings.getRotation().name());
		if (foundation != null) {
			tag.putString("Foundation", BuiltInRegistries.BLOCK.getKey(foundation).toString());
		}
		tag.putBoolean("Cave", cave);
		tag.putBoolean("Sea", sea);
		if (groundY != Integer.MIN_VALUE) {
			tag.putInt("GroundY", groundY);
		}
	}

	@Override
	protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
	}

	/** Per template name: does its palette hold a Purity Ward. Read from template.save, not filterBlocks (whose palette cache is not thread-safe). */
	private static final Map<String, Boolean> HAS_WARD = new ConcurrentHashMap<>();
	private static final String WARD = "dreamland_expansion:purity_ward";

	/**
	 * World generation never calls onPlace, so a ward placed with the template would not protect anything until a
	 * player re-placed it (sweep 2026-10-07: the Breathers' Camp ward). Found wards are handed to the server thread,
	 * which owns the ward index.
	 */
	private void registerWards(WorldGenLevel level, BoundingBox box) {
		if (!HAS_WARD.computeIfAbsent(this.templateName, name -> paletteHolds(this.template, WARD))) {
			return;
		}
		Block ward = ExBlocks.PURITY_WARD.get();
		List<BlockPos> found = new ArrayList<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = Math.max(fullBox.minX(), box.minX()); x <= Math.min(fullBox.maxX(), box.maxX()); x++) {
			for (int z = Math.max(fullBox.minZ(), box.minZ()); z <= Math.min(fullBox.maxZ(), box.maxZ()); z++) {
				for (int y = Math.max(fullBox.minY(), box.minY()); y <= Math.min(fullBox.maxY(), box.maxY()); y++) {
					if (level.getBlockState(pos.set(x, y, z)).is(ward)) {
						found.add(pos.immutable());
					}
				}
			}
		}
		if (!found.isEmpty()) {
			ServerLevel server = level.getLevel();
			server.getServer().execute(() -> {
				WardIndex index = WardIndex.get(server);
				found.forEach(index::add);
			});
		}
	}

	private static boolean paletteHolds(StructureTemplate template, String id) {
		CompoundTag saved = template.save(new CompoundTag());
		List<ListTag> palettes = new ArrayList<>();
		palettes.add(saved.getList("palette", Tag.TAG_COMPOUND));
		ListTag many = saved.getList("palettes", Tag.TAG_LIST);
		for (int i = 0; i < many.size(); i++) {
			palettes.add(many.getList(i));
		}
		for (ListTag palette : palettes) {
			for (int i = 0; i < palette.size(); i++) {
				if (id.equals(palette.getCompound(i).getString("Name"))) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Same placement as TemplateStructurePiece, but with its own settings object and without resetting the piece's box:
	 * chunks of one landmark can be decorated on several threads at once (C2ME), and the reported box must stay the
	 * terrain box for chunks that have not been shaped yet.
	 */
	@Override
	public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
		OnTheWall wall = new OnTheWall();
		StructurePlaceSettings placement = settings(this.placeSettings.getRotation(), sea).setBoundingBox(box).addProcessor(wall);
		this.template.placeInWorld(level, this.templatePosition, pivot, placement, random, 2);
		wall.hangAgain(level, box, placement);
		registerWards(level, box);
		if (foundation == null) {
			return;
		}
		BlockState fill = foundation.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = Math.max(fullBox.minX(), box.minX()); x <= Math.min(fullBox.maxX(), box.maxX()); x++) {
			for (int z = Math.max(fullBox.minZ(), box.minZ()); z <= Math.min(fullBox.maxZ(), box.maxZ()); z++) {
				pos.set(x, fullBox.minY(), z);
				BlockState bottom = level.getBlockState(pos);
				if (bottom.isAir() || !bottom.getFluidState().isEmpty() || !bottom.isCollisionShapeFullBlock(level, pos)) {
					continue;
				}
				for (int y = fullBox.minY() - 1; y >= fullBox.minY() - 16 && y > level.getMinBuildHeight(); y--) {
					pos.setY(y);
					BlockState below = level.getBlockState(pos);
					if (!below.isAir() && below.getFluidState().isEmpty() && !below.canBeReplaced()) {
						break;
					}
					level.setBlock(pos, fill, 2);
				}
			}
		}
	}
}
