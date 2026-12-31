package agentcraft.dreamland.expansion.content.trinket;

import java.util.List;

import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandParticles;

import agentcraft.dreamland.expansion.content.creature.BumbleTaming;
import agentcraft.dreamland.expansion.content.creature.CreatureGoals;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;

/**
 * Dreamland trinkets (#21). Worn in a Curios slot (necklace, charm, ring) when Curios is installed, otherwise they work
 * from the offhand. All effects run on the server.
 */
public class TrinketItem extends Item {

	public enum Kind {
		/** A wearable Opal Potion Diffuser: shares the wearer's beneficial effects with nearby players and pets. */
		OPAL_PENDANT("necklace"),
		/** Purified dust in a sachet: Decay wears off three times as fast. */
		SPORE_SACHET("charm"),
		/** Midashroom spores in a gold band: a nearby crop grows a stage every ten seconds. */
		MIDAS_RING("ring"),
		/** A splinter of dawn antler: the cold of frost water and powder snow does not reach the wearer. */
		DAWN_BROOCH("charm"),
		/** A lucid pearl on silk: breath lasts three times as long under water. */
		LUCID_PENDANT("necklace");

		public final String slot;

		Kind(String slot) {
			this.slot = slot;
		}
	}

	public final Kind kind;

	public TrinketItem(Kind kind, Properties properties) {
		super(properties);
		this.kind = kind;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		// Without Curios the trinket works from the offhand.
		if (!level.isClientSide && entity instanceof Player player && !ModList.get().isLoaded("curios") && player.getOffhandItem() == stack) {
			tick(kind, player);
		}
	}

	public static void tick(Kind kind, LivingEntity wearer) {
		if (!(wearer.level() instanceof ServerLevel level)) {
			return;
		}
		long time = level.getGameTime() + wearer.getId();
		switch (kind) {
			case OPAL_PENDANT -> {
				if (time % 100 == 0) {
					sharePotions(level, wearer);
				}
			}
			case SPORE_SACHET -> {
				if (time % 20 == 0) {
					MobEffectInstance decay = wearer.getEffect(DreamlandEffects.DECAY.get());
					if (decay != null && decay.getDuration() > 40) {
						wearer.removeEffect(DreamlandEffects.DECAY.get());
						wearer.addEffect(new MobEffectInstance(DreamlandEffects.DECAY.get(), decay.getDuration() - 40, decay.getAmplifier(), decay.isAmbient(), decay.isVisible(), decay.showIcon()));
					}
				}
			}
			case MIDAS_RING -> {
				if (time % 200 == 0) {
					growCrop(level, wearer);
				}
			}
			case DAWN_BROOCH -> {
				if (wearer.getTicksFrozen() > 0) {
					wearer.setTicksFrozen(0);
				}
			}
			case LUCID_PENDANT -> {
				// with Respiration a tick costs air only now and then: give back only as often, or breath would never end
				if (time % 3 != 0 && wearer.getRandom().nextInt(EnchantmentHelper.getRespiration(wearer) + 1) == 0 && wearer.isUnderWater() && wearer.getAirSupply() > 0 && wearer.getAirSupply() < wearer.getMaxAirSupply()) {
					wearer.setAirSupply(wearer.getAirSupply() + 1);
				}
			}
		}
	}

	/**
	 * Absorption and Health Boost are never shared: re-applying them resets them (Absorption refilled four hearts on
	 * every refresh, Health Boost took the boosted hearts away; sweep 2026-10-07).
	 */
	private static boolean shareable(MobEffectInstance effect) {
		return effect.getEffect().getCategory() == MobEffectCategory.BENEFICIAL && effect.getDuration() > 100 && effect.getEffect() != MobEffects.ABSORPTION
				&& effect.getEffect() != MobEffects.HEALTH_BOOST;
	}

	private static void sharePotions(ServerLevel level, LivingEntity wearer) {
		List<MobEffectInstance> shared = wearer.getActiveEffects().stream().filter(TrinketItem::shareable).toList();
		if (shared.isEmpty()) {
			return;
		}
		List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, wearer.getBoundingBox().inflate(8.0D), e -> e != wearer && e.isAlive()
				&& (e instanceof Player || (e instanceof TamableAnimal pet && pet.isOwnedBy(wearer)) || BumbleTaming.isOwnedBy(e, wearer.getUUID())));
		for (LivingEntity other : near) {
			for (MobEffectInstance effect : shared) {
				MobEffectInstance theirs = other.getEffect(effect.getEffect());
				if (theirs == null || (theirs.getAmplifier() <= effect.getAmplifier() && theirs.getDuration() < 120)) {
					other.addEffect(new MobEffectInstance(effect.getEffect(), Math.min(effect.getDuration(), 200), effect.getAmplifier(), true, false, true));
				}
			}
		}
		if (!near.isEmpty()) {
			level.sendParticles(DreamlandParticles.WHITE_POLLEN.get(), wearer.getX(), wearer.getY() + 1.2, wearer.getZ(), 6, 0.4, 0.3, 0.4, 0.01);
		}
	}

	private static void growCrop(ServerLevel level, LivingEntity wearer) {
		BlockPos base = wearer.blockPosition();
		for (int attempt = 0; attempt < 12; attempt++) {
			BlockPos pos = base.offset(level.random.nextInt(9) - 4, level.random.nextInt(3) - 1, level.random.nextInt(9) - 4);
			if (CreatureGoals.nudgeCrop(level, pos, level.getBlockState(pos))) {
				level.sendParticles(DreamlandParticles.GOLD_GLITTER.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.01);
				return;
			}
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
		lines.add(Component.translatable(ModList.get().isLoaded("curios") ? "item.dreamland_expansion.trinket.slot." + kind.slot
				: "item.dreamland_expansion.trinket.offhand").withStyle(ChatFormatting.DARK_GRAY));
	}
}
