package agentcraft.dreamland.expansion.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.registry.ExWorld;
import agentcraft.dreamland.expansion.world.structure.GrandStructure;
import agentcraft.dreamland.expansion.world.structure.LandmarkPiece;
import agentcraft.dreamland.expansion.world.structure.LandmarkStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Placement filter: skip a feature where any structure piece comes within `margin` blocks (at most 16) horizontally
 * and 8 blocks vertically of the placement position. Keeps the larger new shapes (sinkholes, hoodoos, pillars, giant
 * trees, cave columns) out of villages, our landmarks and other mods' buildings. Tests each piece's box against the
 * whole area (nine probe points missed small houses between them; sweep 2026-10-07). Reads only chunks the generating
 * region holds (StructureLookup).
 */
public final class AvoidStructures extends PlacementFilter {

	public static final Codec<AvoidStructures> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.intRange(0, 16).optionalFieldOf("margin", 8).forGetter(f -> f.margin)).apply(i, AvoidStructures::new));

	private static final int VERTICAL = 8;

	private final int margin;

	public AvoidStructures(int margin) {
		this.margin = margin;
	}

	@Override
	protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
		return free(context.getLevel(), pos, margin);
	}

	/** The same question for a feature that looks for its spot itself: no piece of any structure within `margin` blocks (8 up and down). */
	public static boolean free(WorldGenLevel level, BlockPos pos, int margin) {
		return free(level, pos, margin, VERTICAL, s -> true);
	}

	/**
	 * Whether a geode or a fossil lens round `pos` would cut into a place of ours. Those grow after the buildings of the chunks beside them, so one
	 * that starts next door goes right through the walls (Hive Heart 2026-12-28: a sky slime geode and a fossil took 384 of 1707 blocks).
	 */
	public static boolean cutsIntoOurs(WorldGenLevel level, BlockPos pos) {
		return !free(level, pos, 16, 16, s -> s instanceof LandmarkStructure || s instanceof GrandStructure);
	}

	private static boolean free(WorldGenLevel level, BlockPos pos, int margin, int vertical, Predicate<Structure> which) {
		BoundingBox area = new BoundingBox(pos.getX() - margin, pos.getY() - vertical, pos.getZ() - margin, pos.getX() + margin, pos.getY() + vertical,
				pos.getZ() + margin);
		boolean[] hit = { false };
		List<StructureStart> seen = new ArrayList<>();
		for (int cx = SectionPos.blockToSectionCoord(area.minX()); cx <= SectionPos.blockToSectionCoord(area.maxX()) && !hit[0]; cx++) {
			for (int cz = SectionPos.blockToSectionCoord(area.minZ()); cz <= SectionPos.blockToSectionCoord(area.maxZ()) && !hit[0]; cz++) {
				StructureLookup.startsReferencedBy(level, cx, cz, which, start -> {
					if (hit[0] || seen.stream().anyMatch(s -> s == start)) {
						return;
					}
					seen.add(start);
					for (StructurePiece piece : start.getPieces()) {
						BoundingBox b = piece instanceof LandmarkPiece landmark ? landmark.fullBox() : piece.getBoundingBox();
						if (b.intersects(area)) {
							hit[0] = true;
							return;
						}
					}
				});
			}
		}
		return !hit[0];
	}

	@Override
	public PlacementModifierType<?> type() {
		return ExWorld.AVOID_STRUCTURES.get();
	}
}
