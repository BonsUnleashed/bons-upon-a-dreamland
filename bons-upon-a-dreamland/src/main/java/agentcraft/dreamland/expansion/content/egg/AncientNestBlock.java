package agentcraft.dreamland.expansion.content.egg;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Ancient Nest (#3): a bed of tar mud and bone that holds one Ancient Egg. Kept warm (lit campfire, fire, lava or
 * magma within two blocks) the egg hatches a baby Opal Shell or Bumble Beast; a Bumble Beast hatchling is tame to the
 * player who set the egg. Sneak-use with an empty hand takes the egg back out.
 */
public class AncientNestBlock extends BaseEntityBlock {

	public static final BooleanProperty EGG = BooleanProperty.create("egg");
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

	public AncientNestBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(EGG, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EGG);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		boolean hasEgg = state.getValue(EGG);
		if (!hasEgg && held.is(DreamlandBlocks.ANCIENT_EGG.item().get())) {
			if (!level.isClientSide) {
				level.setBlock(pos, state.setValue(EGG, true), 3);
				if (level.getBlockEntity(pos) instanceof AncientNestBlockEntity nest) {
					nest.setEgg(player.getUUID());
				}
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.TURTLE_LAY_EGG, SoundSource.BLOCKS, 1.0F, 0.8F);
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (hasEgg && held.isEmpty() && player.isShiftKeyDown()) {
			if (!level.isClientSide) {
				level.setBlock(pos, state.setValue(EGG, false), 3);
				if (level.getBlockEntity(pos) instanceof AncientNestBlockEntity nest) {
					nest.clearEgg();
				}
				Block.popResource(level, pos.above(), new ItemStack(DreamlandBlocks.ANCIENT_EGG.item().get()));
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
		// not when moved: Create contraptions lift the nest with its egg and put both back (that was one free egg per
		// assemble and disassemble; sweep 2026-10-07)
		if (!moving && !now.is(this) && state.getValue(EGG) && !level.isClientSide) {
			Block.popResource(level, pos, new ItemStack(DreamlandBlocks.ANCIENT_EGG.item().get()));
		}
		super.onRemove(state, level, pos, now, moving);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AncientNestBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ExBlockEntities.ANCIENT_NEST.get(), AncientNestBlockEntity::serverTick);
	}
}
