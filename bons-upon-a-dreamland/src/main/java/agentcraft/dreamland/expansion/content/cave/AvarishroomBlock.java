package agentcraft.dreamland.expansion.content.cave;

import com.github.dragoni7.dreamland.core.registry.DreamlandParticles;

import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import agentcraft.dreamland.expansion.registry.ExCriteria;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Avarishroom (#4, dragoni7's unused avarishroom art): a greedy Midas Caves mushroom. It pulls dropped gold toward
 * itself and eats it (or is fed by hand); every 81 gold (nine ingots) at full size it fruits an Avarice Truffle, whose
 * Luck improves loot rolls.
 */
public class AvarishroomBlock extends BaseEntityBlock {

	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);
	private static final VoxelShape[] SHAPES = { Block.box(5, 0, 5, 11, 6, 11), Block.box(4, 0, 4, 12, 9, 12), Block.box(3, 0, 3, 13, 12, 13),
			Block.box(2, 0, 2, 14, 15, 14) };

	public AvarishroomBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AGE)];
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return direction == Direction.DOWN && !this.canSurvive(state, level, pos) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
				: super.updateShape(state, direction, neighbor, level, pos, neighborPos);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		int value = AvarishroomBlockEntity.goldValue(held);
		if (value <= 0) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide && level.getBlockEntity(pos) instanceof AvarishroomBlockEntity mushroom) {
			mushroom.feed(value, held.copyWithCount(1));
			if (!player.getAbilities().instabuild) {
				held.shrink(1);
			}
			ExCriteria.award(player, "feed_avarishroom");
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(6 - state.getValue(AGE)) == 0) {
			level.addParticle(DreamlandParticles.GOLD_GLITTER.get(), pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.3 + random.nextDouble() * 0.6,
					pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.01, 0);
		}
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AvarishroomBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ExBlockEntities.AVARISHROOM.get(), AvarishroomBlockEntity::serverTick);
	}
}
