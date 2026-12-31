package agentcraft.dreamland.expansion.world.feature;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ExTags {

	/** Natural ground a feature may stand on (dirt, stone, sand and the Dreamland grounds); not mold, logs or leaves. */
	public static final TagKey<Block> FEATURE_GROUND = BlockTags.create(DreamlandExpansion.id("feature_ground"));

	private ExTags() {
	}
}
