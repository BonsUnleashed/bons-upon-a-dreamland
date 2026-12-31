package agentcraft.dreamland.expansion.content.cave;

import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;

/**
 * Cave Carrots (#4, dragoni7's unused cave_carrot art): planted on Cave Soil or Deep Soil, they grow only in the dark
 * (light 7 or less) and twice as fast on Deep Soil. A ripe crop glows faintly.
 */
public class CaveCarrotBlock extends CropBlock {

	private static final VoxelShape[] SHAPE_BY_AGE = { Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 0, 0, 16, 4, 16),
			Block.box(0, 0, 0, 16, 5, 16), Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 7, 16), Block.box(0, 0, 0, 16, 8, 16),
			Block.box(0, 0, 0, 16, 9, 16) };

	public CaveCarrotBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return ExItems.CAVE_CARROT.get();
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return isSoil(state);
	}

	public static boolean isSoil(BlockState state) {
		return state.is(ExBlocks.CAVE_SOIL.get()) || state.is(ExBlocks.DEEP_SOIL.get());
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return isSoil(level.getBlockState(pos.below()));
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.isAreaLoaded(pos, 1) || level.getRawBrightness(pos, 0) > 7) {
			return;
		}
		int age = this.getAge(state);
		if (age < this.getMaxAge()) {
			boolean deep = level.getBlockState(pos.below()).is(ExBlocks.DEEP_SOIL.get());
			if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(deep ? 3 : 6) == 0)) {
				level.setBlock(pos, this.getStateForAge(age + 1), 2);
				ForgeHooks.onCropsGrowPost(level, pos, state);
			}
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE_BY_AGE[this.getAge(state)];
	}
}
