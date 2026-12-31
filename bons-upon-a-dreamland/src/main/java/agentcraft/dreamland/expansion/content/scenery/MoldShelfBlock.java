package agentcraft.dreamland.expansion.content.scenery;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A half-round bracket of fungus on the side of a trunk or wall, in the lower or the upper half of its block; one can climb them. */
public final class MoldShelfBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {

	public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final Map<Direction, VoxelShape> LOW = shapes(0), HIGH = shapes(8);

	public MoldShelfBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(HALF, Half.BOTTOM).setValue(WATERLOGGED, false));
	}

	private static Map<Direction, VoxelShape> shapes(double y) {
		Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
		for (Direction side : Direction.Plane.HORIZONTAL) {
			out.put(side, Shapes.or(part(side, 0, 0, 5, y), part(side, 1, 5, 8, y), part(side, 2, 8, 10, y), part(side, 4, 10, 12, y)));
		}
		return out;
	}

	/** One strip of the half disc: `in` narrower on both sides, from z0 to z1 away from the wall. */
	private static VoxelShape part(Direction side, double in, double z0, double z1, double y) {
		return switch (side) {
			case SOUTH -> Block.box(in, y + 1, z0, 16 - in, y + 8, z1);
			case NORTH -> Block.box(in, y + 1, 16 - z1, 16 - in, y + 8, 16 - z0);
			case EAST -> Block.box(z0, y + 1, in, z1, y + 8, 16 - in);
			default -> Block.box(16 - z1, y + 1, in, 16 - z0, y + 8, 16 - in);
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, WATERLOGGED);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (state.getValue(HALF) == Half.TOP ? HIGH : LOW).get(state.getValue(FACING));
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction out = state.getValue(FACING);
		BlockPos wall = pos.relative(out.getOpposite());
		return level.getBlockState(wall).isFaceSturdy(level, wall, out, SupportType.CENTER);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Direction face = context.getClickedFace();
		boolean high = face == Direction.DOWN || face != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5;
		BlockState state = defaultBlockState().setValue(HALF, high ? Half.TOP : Half.BOTTOM).setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
		for (Direction look : context.getNearestLookingDirections()) {
			if (look.getAxis().isHorizontal()) {
				BlockState at = state.setValue(FACING, look.getOpposite());
				if (at.canSurvive(context.getLevel(), pos)) {
					return at;
				}
			}
		}
		return null;
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos other) {
		if (direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return state;
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}
}