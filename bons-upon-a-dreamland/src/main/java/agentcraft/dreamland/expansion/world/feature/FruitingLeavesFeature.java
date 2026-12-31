package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.content.food.FruitingPlumLeavesBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** After the Jeweled Forest's trees grow (top-layer step), about one plum birch leaf in 30 of the chunk is in fruit (#22). */
public class FruitingLeavesFeature extends Feature<NoneFeatureConfiguration> {

	public FruitingLeavesFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		ChunkPos chunk = new ChunkPos(context.origin());
		Block plum = DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get();
		BlockState fruit = ExBlocks.FRUITING_PLUM_BIRCH_LEAVES.get().defaultBlockState();
		boolean any = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
			for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
				int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
				for (int y = top; y > top - 14; y--) {
					pos.set(x, y, z);
					BlockState state = level.getBlockState(pos);
					if (state.is(plum) && random.nextInt(30) == 0) {
						level.setBlock(pos, FruitingPlumLeavesBlock.copyLeafState(state, fruit), 2);
						any = true;
					}
				}
			}
		}
		return any;
	}
}
