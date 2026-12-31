package agentcraft.dreamland.expansion.content.hive;

import java.util.List;

import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;

import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExEffects;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Hive Smoker (#20): a puff of smoke calms the larvae in front of you and gives you a minute of Hive Calm, during which
 * breaking hive blocks does not antagonize the hive.
 */
public class HiveSmokerItem extends Item {

	public static final int CALM_TICKS = 1200;

	public HiveSmokerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			Vec3 eye = player.getEyePosition();
			Vec3 look = player.getLookAngle();
			for (int i = 1; i <= 8; i++) {
				Vec3 at = eye.add(look.scale(i * 0.6D));
				server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 2, 0.15 * i / 4, 0.1, 0.15 * i / 4, 0.01);
			}
			List<LarvaEntity> larvae = server.getEntitiesOfClass(LarvaEntity.class, player.getBoundingBox().inflate(8.0D), larva -> {
				Vec3 to = larva.position().subtract(eye).normalize();
				return to.dot(look) > 0.6D;
			});
			for (LarvaEntity larva : larvae) {
				larva.stopBeingAngry();
				larva.setTarget(null);
				server.sendParticles(ParticleTypes.SMOKE, larva.getX(), larva.getY() + 0.4, larva.getZ(), 6, 0.2, 0.1, 0.2, 0.01);
			}
			player.addEffect(new MobEffectInstance(ExEffects.HIVE_CALM.get(), CALM_TICKS, 0, false, true, true));
			server.playSound(null, player.blockPosition(), ExSounds.SMOKER_PUFF.get(), SoundSource.PLAYERS, 1.0F, 0.9F + server.random.nextFloat() * 0.2F);
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
			ExCriteria.award(player, "use_smoker");
		}
		player.getCooldowns().addCooldown(this, 20);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("item.dreamland_expansion.hive_smoker.tooltip").withStyle(ChatFormatting.GRAY));
	}
}
