package agentcraft.dreamland.expansion.content.purity;

import java.util.List;

import com.github.dragoni7.dreamland.api.DreamlandHooks;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.data.DreamlandBlockTags;

import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mold Culture (#18): for players who want mold. Sets a block that mold can grow on to white mold (black mold while
 * sneaking); the mold then spreads by Dreamland's own rules. Refuses inside a Purity Ward.
 */
public class MoldCultureItem extends Item {

	public MoldCultureItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState target = level.getBlockState(pos);
		if (!target.is(DreamlandBlockTags.MOLD_SPREADABLES) || !DreamlandHooks.canMoldSpread(level, pos)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			Player player = context.getPlayer();
			boolean black = player != null && player.isShiftKeyDown();
			server.setBlock(pos, (black ? DreamlandBlocks.BLACK_MOLD : DreamlandBlocks.WHITE_MOLD).block().get().defaultBlockState(), 3);
			server.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.4, 0.2, 0.4, 0.01);
			server.playSound(null, pos, ExSounds.MOLD_CULTURE_APPLY.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			ItemStack stack = context.getItemInHand();
			if (player == null || !player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			if (player != null) {
				ExCriteria.award(player, "culture_mold");
			}
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("item.dreamland_expansion.mold_culture.tooltip").withStyle(ChatFormatting.GRAY));
	}
}
