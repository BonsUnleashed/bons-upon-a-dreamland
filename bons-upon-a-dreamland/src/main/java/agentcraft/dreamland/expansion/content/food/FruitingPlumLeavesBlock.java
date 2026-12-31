package agentcraft.dreamland.expansion.content.food;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Plum birch leaves in fruit (#22): the plum birch was named for plums it never had. Bumble Beasts pollinate plum
 * birch leaves into fruit, bone meal does too; picking returns the leaves to normal.
 */
public class FruitingPlumLeavesBlock extends LeavesBlock {

	public FruitingPlumLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!level.isClientSide) {
			int plums = 1 + level.random.nextInt(3);
			Block.popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(ExItems.PLUM.get(), plums));
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
			level.setBlock(pos, plain(state), 2);
			ExCriteria.award(player, "pick_plums");
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/** No item of its own: pick-block gives plum birch leaves. */
	@Override
	public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
		return new ItemStack(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get());
	}

	/** The ordinary plum birch leaves with this block's distance, persistence and waterlogging. */
	public static BlockState plain(BlockState fruiting) {
		return copyLeafState(fruiting, DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get().defaultBlockState());
	}

	public static BlockState copyLeafState(BlockState from, BlockState to) {
		return to.setValue(DISTANCE, from.getValue(DISTANCE)).setValue(PERSISTENT, from.getValue(PERSISTENT)).setValue(WATERLOGGED, from.getValue(WATERLOGGED));
	}
}
