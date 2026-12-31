package agentcraft.dreamland.expansion.world.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

/** Shared helpers for the expansion's features: writes stay inside the decorated 3x3 chunks; shapes sit on ground. */
public final class FeatureUtil {

	/** True when the position may be written by a feature decorating this region. */
	public static boolean canWrite(WorldGenLevel level, BlockPos pos) {
		if (level instanceof WorldGenRegion region) {
			ChunkPos center = region.getCenter();
			return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - center.x) <= 1 && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - center.z) <= 1
					&& !level.isOutsideBuildHeight(pos);
		}
		return !level.isOutsideBuildHeight(pos);
	}

	/** Writes inside the decorated area, never over spawners, chests, bedrock or portal frames (#features_cannot_replace). */
	public static boolean set(WorldGenLevel level, BlockPos pos, BlockState state) {
		if (!canWrite(level, pos) || level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) {
			return false;
		}
		level.setBlock(pos, state, 2);
		return true;
	}

	/**
	 * Air, cave air, plants, snow layers, mold carpets: what a shape may overwrite at ground level. Never a fluid:
	 * water, lava and tar are all "replaceable" (sweep 2026-10-07: shapes and fringes were built in rivers, lakes and
	 * the port's tar pools).
	 */
	public static boolean isSoft(BlockState state) {
		return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.FLOWERS)
				|| state.is(BlockTags.SAPLINGS) || state.is(Blocks.SNOW));
	}

	public static boolean setIfSoft(WorldGenLevel level, BlockPos pos, BlockState state) {
		return canWrite(level, pos) && isSoft(level.getBlockState(pos)) && set(level, pos, state);
	}

	/** A plant, carpet or cluster only where it can live: one placed elsewhere breaks at the first block update beside it. */
	public static boolean setPlant(WorldGenLevel level, BlockPos pos, BlockState plant) {
		return canWrite(level, pos) && plant.canSurvive(level, pos) && set(level, pos, plant);
	}

	/** The first block above solid ground at x/z (WORLD_SURFACE_WG is not updated after decoration; this is). */
	public static int surface(WorldGenLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
	}

	/**
	 * The first block above the real ground at x/z, below any canopy: walks down from the top through air, plants,
	 * leaves, logs and mold until a block of #dreamland_expansion:feature_ground. Toxic Jungle crowns are solid mold
	 * blocks, so the heightmap alone would put a shape on top of the canopy. A column with water, lava or tar on the
	 * way down has no ground for a shape (MIN_VALUE): the bed of a river or a tar pool is not a place to build.
	 */
	public static int ground(WorldGenLevel level, int x, int z) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		int min = Math.max(level.getMinBuildHeight() + 1, y - 40);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
		while (y > min) {
			pos.setY(y - 1);
			BlockState state = level.getBlockState(pos);
			if (!state.getFluidState().isEmpty()) {
				return Integer.MIN_VALUE;
			}
			if (state.is(ExTags.FEATURE_GROUND)) {
				return y;
			}
			y--;
		}
		return Integer.MIN_VALUE;
	}

	public static boolean solid(WorldGenLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isFaceSturdy(level, pos, Direction.UP) && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS);
	}

	public static BlockState axis(BlockState state, Direction.Axis axis) {
		return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, axis) : state;
	}

	public static BlockState persistentLeaves(BlockState leaves) {
		return leaves.hasProperty(BlockStateProperties.PERSISTENT) ? leaves.setValue(BlockStateProperties.PERSISTENT, true) : leaves;
	}

	private FeatureUtil() {
	}
}
