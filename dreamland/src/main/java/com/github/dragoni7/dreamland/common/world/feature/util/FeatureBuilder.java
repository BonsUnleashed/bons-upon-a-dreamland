package com.github.dragoni7.dreamland.common.world.feature.util;

import java.util.ArrayList;

import com.github.dragoni7.dreamland.Dreamland;
import com.github.dragoni7.dreamland.api.DreamlandHooks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class FeatureBuilder {

	// Qualification aid (1.3.1): -Ddreamland.logClippedFeatures=true logs every shape that lost blocks at the edge of
	// the writable area, with the feature class that built it. Off by default.
	private static final boolean LOG_CLIPPED = Boolean.getBoolean("dreamland.logClippedFeatures");

	private ArrayList<FeatureBuilderInput> inputs = new ArrayList<>();

	public boolean addInput(WorldGenLevel level, BlockState state, BlockPos pos) {
		return addInput(level, state, pos, false);
	}

	public boolean addInput(WorldGenLevel level, BlockState state, BlockPos pos, boolean replaceBlocks) {

		FeatureBuilderInput input = new FeatureBuilderInput(state, pos, replaceBlocks);

		if (input.canPlace(level)) {
			inputs.add(input);
			return true;
		}
		return false;
	}

	/** Places the collected blocks; false when nothing was placed (no inputs, or a feature guard refused). */
	public boolean build(WorldGenLevel level) {
		if (!inputs.isEmpty()) {
			// guards are for world generation only: saplings grown by players use this builder too
			if (level instanceof WorldGenRegion && DreamlandHooks.hasFeatureGuards() && !DreamlandHooks.canPlaceFeature(level, bounds())) {
				return false;
			}
			int clipped = 0;
			for (FeatureBuilderInput input : inputs) {
				if (canWrite(level, input.pos)) {
					level.setBlock(input.pos, input.state, 3);
				} else {
					clipped++;
				}
			}
			if (LOG_CLIPPED && clipped > 0) {
				String caller = StackWalker.getInstance().walk(s -> s.skip(1).findFirst().map(f -> f.getClassName()).orElse("?"));
				Dreamland.LOGGER.info("[dreamland-clip] {} clipped {} of {} blocks near {}", caller, clipped, inputs.size(), inputs.get(0).pos);
			}
			return true;
		}
		return false;
	}

	private BoundingBox bounds() {
		BlockPos first = inputs.get(0).pos;
		int minX = first.getX(), minY = first.getY(), minZ = first.getZ(), maxX = minX, maxY = minY, maxZ = minZ;
		for (FeatureBuilderInput input : inputs) {
			BlockPos p = input.pos;
			minX = Math.min(minX, p.getX());
			minY = Math.min(minY, p.getY());
			minZ = Math.min(minZ, p.getZ());
			maxX = Math.max(maxX, p.getX());
			maxY = Math.max(maxY, p.getY());
			maxZ = Math.max(maxZ, p.getZ());
		}
		return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	// Port fix: during world generation a feature may only write to the 3x3 chunks around the chunk being
	// decorated. Large shapes (porous spheres reach 26 blocks) reached further; Minecraft refused those blocks
	// and logged an ERROR line for each one. Skip them here instead: same terrain, no log spam. Since 1.3.1 the
	// spheres are moved inside that area first (FeatureMath.fitInsideWritableArea), so they stay whole.
	private static boolean canWrite(WorldGenLevel level, BlockPos pos) {
		if (level instanceof WorldGenRegion region) {
			ChunkPos center = region.getCenter();
			return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - center.x) <= 1
					&& Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - center.z) <= 1;
		}
		return true;
	}
}
