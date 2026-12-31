package agentcraft.dreamland.expansion.content.purity;

import java.util.List;

import com.github.dragoni7.dreamland.Config;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Spore Meter (#18): reads how blighted the area around you is, and whether a Purity Ward covers you. */
public class SporeMeterItem extends Item {

	private static final int RADIUS = 12;

	public SporeMeterItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			int mold = 0, nodes = 0, ground = 0;
			Block node = DreamlandBlocks.SPORE_NODE.block().get();
			BlockPos center = player.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS / 2, -RADIUS), center.offset(RADIUS, RADIUS / 2, RADIUS))) {
				Block block = server.getBlockState(pos).getBlock();
				if (block == node) {
					nodes++;
				} else if (Blight.isMold(block)) {
					mold++;
				} else if (Blight.cleanseMap().containsKey(block)) {
					ground++;
				}
			}
			boolean warded = WardIndex.get(server).protects(server, center);
			boolean spreading = Config.MOLD_SPREAD.get() || Config.SPORE_NODE_SPREAD.get();
			MutableComponent reading = Component.translatable("item.dreamland_expansion.spore_meter.reading", mold, nodes, ground)
					.append(" ").append(Component.translatable(warded ? "item.dreamland_expansion.spore_meter.warded"
							: spreading ? "item.dreamland_expansion.spore_meter.spreading" : "item.dreamland_expansion.spore_meter.still"));
			player.displayClientMessage(reading.withStyle(warded ? ChatFormatting.AQUA : (mold + nodes > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY)), true);
			server.playSound(null, center, ExSounds.SPORE_METER_READ.get(), SoundSource.PLAYERS, 0.7F, mold + nodes > 0 ? 0.8F : 1.4F);
			ExCriteria.award(player, "read_spore_meter");
		}
		player.getCooldowns().addCooldown(this, 20);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("item.dreamland_expansion.spore_meter.tooltip").withStyle(ChatFormatting.GRAY));
	}
}
