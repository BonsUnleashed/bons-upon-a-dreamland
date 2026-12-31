package agentcraft.dreamland.expansion.content.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Ribbons of silk that stand in the water like kelp. Only the tip is a real light; the rest is drawn bright, a forest of lamps would be costly. */
public class SilkKelpBlock extends ReefPlantBlock {

	public static final BooleanProperty TIP = BooleanProperty.create("tip");

	public SilkKelpBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected BlockState base(BlockState state) {
		return super.base(state).setValue(TIP, true);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TIP);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).is(this) || super.canSurvive(state, level, pos);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return super.getStateForPlacement(context).setValue(TIP, !context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		BlockState next = super.updateShape(state, direction, neighbor, level, pos, neighborPos);
		return direction == Direction.UP && next.is(this) ? next.setValue(TIP, !neighbor.is(this)) : next;
	}
}