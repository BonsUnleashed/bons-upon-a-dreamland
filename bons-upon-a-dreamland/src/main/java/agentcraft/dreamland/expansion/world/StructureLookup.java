package agentcraft.dreamland.expansion.world;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Structure starts referenced by a chunk, read only from chunks the level actually holds. During world generation a
 * feature sees only the region around the chunk being decorated, while a big structure's start chunk can lie further
 * away than that; StructureManager.startsForStructure fetches every referenced start chunk unconditionally and crashes
 * the game ("We are asking a region for a chunk out of bound", client tour 2026-10-07 04:27). getChunk(..., false)
 * returns null instead of throwing and logs nothing; a start the region cannot see is skipped.
 */
public final class StructureLookup {

	private StructureLookup() {
	}

	public static void startsReferencedBy(LevelReader level, int chunkX, int chunkZ, Predicate<Structure> filter, Consumer<StructureStart> out) {
		ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.STRUCTURE_REFERENCES, false);
		if (chunk == null) {
			return;
		}
		for (Map.Entry<Structure, LongSet> entry : chunk.getAllReferences().entrySet()) {
			if (!filter.test(entry.getKey())) {
				continue;
			}
			for (long ref : entry.getValue()) {
				ChunkAccess startChunk = level.getChunk(ChunkPos.getX(ref), ChunkPos.getZ(ref), ChunkStatus.STRUCTURE_STARTS, false);
				if (startChunk == null) {
					continue;
				}
				StructureStart start = startChunk.getStartForStructure(entry.getKey());
				if (start != null && start.isValid()) {
					out.accept(start);
				}
			}
		}
	}
}
