package agentcraft.dreamland.expansion.content.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IForgeShearable;

/** Blades of grass under hoarfrost, sticking out of the snow (see FrostFlowerBlock for `snowy`). */
public class RimeGrassBlock extends BushBlock implements IForgeShearable {

	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 11, 14);

	public RimeGrassBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FrostFlowerBlock.SNOWY, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FrostFlowerBlock.SNOWY);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return FrostFlowerBlock.settled(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
		return FrostFlowerBlock.follow(super.updateShape(state, side, other, level, pos, otherPos), side, level, pos);
	}

	@Override
	protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
		return FrostFlowerBlock.cold(ground);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return FrostFlowerBlock.stands(level, pos);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
