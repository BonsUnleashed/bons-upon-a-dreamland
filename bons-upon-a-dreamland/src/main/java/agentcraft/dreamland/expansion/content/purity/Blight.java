package agentcraft.dreamland.expansion.content.purity;

import java.util.Map;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** What the Toxic Jungle's blight is made of, and what purified dust turns it back into (#18). */
public final class Blight {

	private static Map<Block, Block> cleanse;

	/** blighted block -> cleansed block (Blocks.AIR removes it) */
	public static Map<Block, Block> cleanseMap() {
		if (cleanse == null) {
			cleanse = Map.of(
					DreamlandBlocks.TOXIC_GRASS.block().get(), Blocks.GRASS_BLOCK,
					DreamlandBlocks.TOXIC_DIRT.block().get(), Blocks.DIRT,
					DreamlandBlocks.WHITE_MOLD.block().get(), Blocks.MOSS_BLOCK,
					DreamlandBlocks.BLACK_MOLD.block().get(), Blocks.MOSS_BLOCK,
					DreamlandBlocks.WHITE_MOLD_CARPET.block().get(), Blocks.MOSS_CARPET,
					DreamlandBlocks.BLACK_MOLD_CARPET.block().get(), Blocks.MOSS_CARPET,
					DreamlandBlocks.DECAYED_VEGETATION.block().get(), Blocks.ROOTED_DIRT,
					DreamlandBlocks.TOXIC_VEGETATION.block().get(), Blocks.MOSS_BLOCK,
					DreamlandBlocks.SPORE_NODE.block().get(), Blocks.AIR);
		}
		return cleanse;
	}

	public static boolean isMold(Block block) {
		return block == DreamlandBlocks.WHITE_MOLD.block().get() || block == DreamlandBlocks.BLACK_MOLD.block().get()
				|| block == DreamlandBlocks.WHITE_MOLD_CARPET.block().get() || block == DreamlandBlocks.BLACK_MOLD_CARPET.block().get();
	}

	private Blight() {
	}
}
