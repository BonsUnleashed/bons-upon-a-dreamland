package agentcraft.dreamland.expansion.world.structure;

import agentcraft.dreamland.expansion.registry.ExWorld;
import agentcraft.dreamland.expansion.world.feature.Groves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * A rough, walkable passage from a door of a cave place to the cave in front of it. Its floor is a ramp; whatever fluid
 * touches it is walled off with the place's own stone. Every block depends only on the two ends, so all chunks agree.
 */
public class TunnelPiece extends StructurePiece {

	private final BlockPos from, to;
	private final Block wall;

	public TunnelPiece(BlockPos from, BlockPos to, Block wall) {
		super(ExWorld.TUNNEL_PIECE.get(), 0, GrandStructure.around(from, to, 4));
		this.from = from;
		this.to = to;
		this.wall = wall;
	}

	public TunnelPiece(StructurePieceSerializationContext context, CompoundTag tag) {
		super(ExWorld.TUNNEL_PIECE.get(), tag);
		this.from = NbtUtils.readBlockPos(tag.getCompound("From"));
		this.to = NbtUtils.readBlockPos(tag.getCompound("To"));
		this.wall = BuiltInRegistries.BLOCK.get(new ResourceLocation(tag.getString("Wall")));
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.put("From", NbtUtils.writeBlockPos(from));
		tag.put("To", NbtUtils.writeBlockPos(to));
		tag.putString("Wall", BuiltInRegistries.BLOCK.getKey(wall).toString());
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
		double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ(), length = Math.max(1, Math.hypot(dx, dz));
		BlockState stone = wall.defaultBlockState(), air = Blocks.CAVE_AIR.defaultBlockState();
		long salt = from.asLong() * 31 + to.asLong();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = Math.max(box.minX(), boundingBox.minX()); x <= Math.min(box.maxX(), boundingBox.maxX()); x++) {
			for (int z = Math.max(box.minZ(), boundingBox.minZ()); z <= Math.min(box.maxZ(), boundingBox.maxZ()); z++) {
				double rx = x - from.getX(), rz = z - from.getZ();
				double along = Mth.clamp((rx * dx + rz * dz) / (length * length), 0, 1);
				double off = Math.hypot(rx - dx * along, rz - dz * along);
				double half = 1.7 + (Groves.at(salt, 1, x, z, 4) - 0.35) * 1.6;
				if (off > half + 1.5) {
					continue;
				}
				// the ramp keeps level for two blocks at the door
				double t = Mth.clamp((along * length - 2) / Math.max(1, length - 4), 0, 1);
				int floor = (int) Math.round(Mth.lerp(t, from.getY(), to.getY()));
				double arch = half <= 0 ? 0 : Math.max(0, 1 - off * off / ((half + 0.4) * (half + 0.4)));
				int top = floor + 1 + (int) Math.round(2.4 * Math.sqrt(arch) + (Groves.at(salt, 2, x, z, 3) - 0.5));
				for (int y = floor - 2; y <= top + 2; y++) {
					p.set(x, y, z);
					if (!box.isInside(p) || level.isOutsideBuildHeight(p)) {
						continue;
					}
					BlockState at = level.getBlockState(p);
					if (at.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
						continue;
					}
					boolean inside = off <= half && y >= floor && y <= top;
					if (inside) {
						if (!at.isAir()) {
							level.setBlock(p, air, 2);
						}
					} else if (!at.getFluidState().isEmpty() || y == floor - 1 && off <= half && at.isAir()) {
						level.setBlock(p, stone, 2);
					}
				}
			}
		}
	}
}
