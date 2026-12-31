package com.github.dragoni7.dreamland.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Small extension points for add-ons (1.3.1). Dreamland itself registers nothing here, so without an add-on every
 * check passes and the mod behaves exactly as before.
 */
public final class DreamlandHooks {

	private static final List<BiPredicate<LevelAccessor, BlockPos>> MOLD_SPREAD_GUARDS = new CopyOnWriteArrayList<>();
	private static final List<BiPredicate<Level, BlockPos>> PURIFIED_AIR = new CopyOnWriteArrayList<>();
	private static final List<BiPredicate<WorldGenLevel, BoundingBox>> FEATURE_GUARDS = new CopyOnWriteArrayList<>();

	private DreamlandHooks() {
	}

	/** A guard returns false to stop mold blocks and spore nodes from converting the block at that position. */
	public static void addMoldSpreadGuard(BiPredicate<LevelAccessor, BlockPos> guard) {
		MOLD_SPREAD_GUARDS.add(guard);
	}

	public static boolean canMoldSpread(LevelAccessor level, BlockPos target) {
		for (BiPredicate<LevelAccessor, BlockPos> guard : MOLD_SPREAD_GUARDS) {
			if (!guard.test(level, target)) {
				return false;
			}
		}
		return true;
	}

	/** A check returns true where the air counts as clean: no decay from spore nodes, healing allowed in the Toxic Jungle. */
	public static void addPurifiedAirCheck(BiPredicate<Level, BlockPos> check) {
		PURIFIED_AIR.add(check);
	}

	public static boolean isAirPurified(Level level, BlockPos pos) {
		for (BiPredicate<Level, BlockPos> check : PURIFIED_AIR) {
			if (check.test(level, pos)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A guard returns false to cancel a Dreamland world-generation shape (spheres, hills, puff trees, combs, lakes...)
	 * whose blocks would fall inside the given box, for example to keep them out of an add-on's buildings.
	 */
	public static void addFeatureGuard(BiPredicate<WorldGenLevel, BoundingBox> guard) {
		FEATURE_GUARDS.add(guard);
	}

	public static boolean canPlaceFeature(WorldGenLevel level, BoundingBox box) {
		for (BiPredicate<WorldGenLevel, BoundingBox> guard : FEATURE_GUARDS) {
			if (!guard.test(level, box)) {
				return false;
			}
		}
		return true;
	}

	public static boolean hasFeatureGuards() {
		return !FEATURE_GUARDS.isEmpty();
	}
}
