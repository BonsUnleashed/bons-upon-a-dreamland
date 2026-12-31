package agentcraft.dreamland.expansion.world.structure;

import agentcraft.dreamland.expansion.registry.ExWorld;
import agentcraft.dreamland.expansion.world.StructureLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/**
 * Keeps Dreamland's own world-generation shapes (puff trees, porous spires and spheres, tar hills, hive combs and
 * strands, surface lakes) out of the landmarks: they are placed after the structures and would otherwise grow out of
 * tent roofs or fill the Hive Heart. Registered as a DreamlandHooks feature guard. Reads only chunks the generating
 * region holds (StructureLookup): a landmark start the region cannot see is not checked.
 */
public final class Landmarks {

	private Landmarks() {
	}

	public static boolean allowsFeature(WorldGenLevel level, BoundingBox box) {
		boolean[] hit = { false };
		// widened by the protected margin (2): a landmark just across a chunk border is not referenced by the
		// chunks under the shape itself
		for (int cx = SectionPos.blockToSectionCoord(box.minX() - 2); cx <= SectionPos.blockToSectionCoord(box.maxX() + 2) && !hit[0]; cx++) {
			for (int cz = SectionPos.blockToSectionCoord(box.minZ() - 2); cz <= SectionPos.blockToSectionCoord(box.maxZ() + 2) && !hit[0]; cz++) {
				StructureLookup.startsReferencedBy(level, cx, cz, s -> s.type() == ExWorld.LANDMARK.get() || s.type() == ExWorld.GRAND.get(), start -> {
					for (StructurePiece piece : start.getPieces()) {
						if (piece instanceof LandmarkPiece landmark && landmark.protectedBox().intersects(box)) {
							hit[0] = true;
							return;
						}
					}
				});
			}
		}
		return !hit[0];
	}
}
