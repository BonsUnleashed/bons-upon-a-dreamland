package agentcraft.dreamland.expansion.content.hive;

import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;

import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExItems;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Royal Jelly Cell (#20): a brood cell of the Hive Heart. Bottle it for royal jelly; it refills while larvae live
 * within eight blocks.
 */
public class RoyalJellyCellBlock extends Block {

	public static final BooleanProperty FILLED = BooleanProperty.create("filled");

	public RoyalJellyCellBlock(Properties properties) {
		super(properties);
		// placed cells start empty: a full default turned "bottle, mine, place again" into endless royal jelly
		// (sweep 2026-10-07); the Hive Heart template sets filled=true itself
		this.registerDefaultState(this.stateDefinition.any().setValue(FILLED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILLED);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		if (!state.getValue(FILLED) || !held.is(Items.GLASS_BOTTLE)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(ExItems.ROYAL_JELLY.get())));
			level.setBlock(pos, state.setValue(FILLED, false), 3);
			level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 0.9F);
			ExCriteria.award(player, "bottle_royal_jelly");
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(FILLED) && random.nextInt(3) == 0 && !level.getEntitiesOfClass(LarvaEntity.class, new AABB(pos).inflate(8.0D)).isEmpty()) {
			level.setBlock(pos, state.setValue(FILLED, true), 3);
			level.playSound(null, pos, ExSounds.ROYAL_JELLY_FILL.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(FILLED) && random.nextInt(8) == 0) {
			level.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
		}
	}
}
