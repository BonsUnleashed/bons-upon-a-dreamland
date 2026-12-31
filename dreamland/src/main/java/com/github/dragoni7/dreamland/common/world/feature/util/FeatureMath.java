package com.github.dragoni7.dreamland.common.world.feature.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;

public class FeatureMath {

	public static double distance(double x, double y, double z, double xRadius, double yRadius, double zRadius) {
		return Mth.square((double)x/(xRadius)) + Mth.square((double)y/(yRadius)) + Mth.square((double)z/(zRadius));
	}

	public static float coneSlantHeight(int radius, int height) {
		return Mth.sqrt(Mth.square(radius) + Mth.square(height));
	}

	public static float coneRadius(float slantHeight, int height) {
		return Mth.sqrt(Mth.square(slantHeight) + Mth.square(height));
	}

	/** Half the width of the area a feature may write to: the 3x3 chunks around the chunk being decorated (48 blocks). */
	public static final int MAX_HALF_WIDTH = 24;

	/**
	 * 1.3.1: moves a shape whose blocks span [x - radius, x + radius - 1] (same on z) so that it lies entirely inside the
	 * area the feature may write to, and re-seats it on the surface by the height difference between the old and the new
	 * column. 1.2.0.6 placed such shapes anyway and Minecraft refused every block past that area, which left big shapes
	 * cut off flat at a chunk border. The caller caps the radius at {@link #MAX_HALF_WIDTH} first.
	 */
	public static BlockPos fitInsideWritableArea(WorldGenLevel level, BlockPos origin, int radius) {
		if (!(level instanceof WorldGenRegion region)) {
			return origin;
		}
		// the chunk being decorated is the origin's: Distant Horizons decorates a whole batch through one region,
		// whose getCenter() is the batch centre (sweep 2026-10-07)
		ChunkPos center = new ChunkPos(origin);
		int minX = center.getMinBlockX() - 16, maxX = center.getMaxBlockX() + 16;
		int minZ = center.getMinBlockZ() - 16, maxZ = center.getMaxBlockZ() + 16;
		int x = Mth.clamp(origin.getX(), minX + radius, maxX - radius + 1);
		int z = Mth.clamp(origin.getZ(), minZ + radius, maxZ - radius + 1);
		if (x == origin.getX() && z == origin.getZ()) {
			return origin;
		}
		// OCEAN_FLOOR_WG: a sphere moved onto a pond sits on its bed, not on the water
		int dy = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, origin.getX(), origin.getZ());
		return new BlockPos(x, origin.getY() + dy, z);
	}
}
