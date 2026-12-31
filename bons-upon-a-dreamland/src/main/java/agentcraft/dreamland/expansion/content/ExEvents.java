package agentcraft.dreamland.expansion.content;

import java.util.Map;

import com.github.dragoni7.dreamland.api.DreamlandHooks;
import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.OozeEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.OpalShellEntity;
import com.github.dragoni7.dreamland.common.world.biome.BiomeKeys;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandEntities;
import com.github.dragoni7.dreamland.core.registry.DreamlandItems;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.creature.BumbleTaming;
import agentcraft.dreamland.expansion.content.creature.CapSpawns;
import agentcraft.dreamland.expansion.content.creature.CreatureGoals;
import agentcraft.dreamland.expansion.content.food.FruitingPlumLeavesBlock;
import agentcraft.dreamland.expansion.content.hive.Symbiote;
import agentcraft.dreamland.expansion.content.purity.Blight;
import agentcraft.dreamland.expansion.content.purity.WardIndex;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExEffects;
import agentcraft.dreamland.expansion.registry.ExItems;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

/** Common (both sides) game events of the expansion. Client-only effects live in client.ExClient. */
public final class ExEvents {

	/** Persistent-data key of a brood-call larva: the game time it leaves at. */
	private static final String BROOD = "DreamlandExpansionBrood";

	public static void register(IEventBus mod, IEventBus forge) {
		forge.addListener(ExEvents::onJoin);
		forge.addListener(ExEvents::onInteractEntity);
		forge.addListener(ExEvents::onRightClickBlock);
		forge.addListener(ExEvents::onDrops);
		forge.addListener(ExEvents::onEffectApplicable);
		forge.addListener(ExEvents::onChangeTarget);
		forge.addListener(ExEvents::onHurt);
		forge.addListener(ExEvents::onPlayerTick);
		forge.addListener(ExEvents::onLivingTick);
		forge.addListener(ExEvents::onExperience);
		forge.addListener(ExEvents::onFuel);
		forge.addListener(CapSpawns::onPlacement);
	}

	/** Called once from common setup. */
	public static void commonSetup() {
		DreamlandHooks.addMoldSpreadGuard((level, pos) -> !WardIndex.protectsAt(level, pos));
		DreamlandHooks.addPurifiedAirCheck((level, pos) -> ExConfig.WARD_CLEANS_AIR.get() && level instanceof ServerLevel && WardIndex.protectsAt(level, pos));
		DreamlandHooks.addFeatureGuard(agentcraft.dreamland.expansion.world.structure.Landmarks::allowsFeature);
		if (ModList.get().isLoaded("curios")) {
			agentcraft.dreamland.expansion.compat.CuriosCompat.register();
		}
	}

	// ------------------------------------------------------------------------------------------ creatures (#19)

	private static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide()) {
			return;
		}
		Entity entity = event.getEntity();
		if (entity instanceof OpalShellEntity shell) {
			shell.goalSelector.addGoal(5, new CreatureGoals.GrazeOpal(shell));
			shell.goalSelector.addGoal(8, new CreatureGoals.Chirp(shell));
		} else if (entity instanceof BumbleBeastEntity beast) {
			beast.goalSelector.addGoal(1, new CreatureGoals.Stay(beast));
			beast.goalSelector.addGoal(2, new CreatureGoals.FollowOwner(beast));
			beast.goalSelector.addGoal(3, new CreatureGoals.Pollinate(beast));
			beast.targetSelector.addGoal(0, new CreatureGoals.DefendOwner(beast));
		} else if (entity instanceof OozeEntity ooze) {
			ooze.goalSelector.addGoal(3, new CreatureGoals.Swallow(ooze));
		} else if (entity instanceof LarvaEntity larva) {
			larva.goalSelector.addGoal(3, new CreatureGoals.TendWeaver(larva));
		}
	}

	private static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
		Player player = event.getEntity();
		ItemStack held = event.getItemStack();
		Entity target = event.getTarget();
		Level level = event.getLevel();
		// brush an Opal Shell for opal flakes (shears still cut whole opals, as in Dreamland)
		if (target instanceof OpalShellEntity shell && held.getItem() instanceof BrushItem && !shell.isBaby()) {
			long now = level.getGameTime();
			long until = shell.getPersistentData().getLong("DreamlandExpansionBrushed");
			if (now >= until) {
				if (!level.isClientSide) {
					shell.getPersistentData().putLong("DreamlandExpansionBrushed", now + 6000);
					shell.spawnAtLocation(new ItemStack(ExItems.OPAL_FLAKE.get(), 1 + level.random.nextInt(2)), 0.5F);
					level.playSound(null, shell.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1.0F, 1.2F);
					((ServerLevel) level).sendParticles(ParticleTypes.ELECTRIC_SPARK, shell.getX(), shell.getY() + 0.6, shell.getZ(), 8, 0.3, 0.2, 0.3, 0.05);
					held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
					ExCriteria.award(player, "brush_opal_shell");
				}
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
			}
			return;
		}
		if (!(target instanceof BumbleBeastEntity beast)) {
			return;
		}
		// tame with honey bottles
		if (held.is(Items.HONEY_BOTTLE) && !BumbleTaming.isTame(beast) && !beast.isAngry()) {
			if (!level.isClientSide) {
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
					ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
					if (!player.getInventory().add(bottle)) {
						player.drop(bottle, false);
					}
				}
				ServerLevel server = (ServerLevel) level;
				if (server.random.nextInt(ExConfig.BUMBLE_TAME_CHANCE.get()) == 0) {
					BumbleTaming.tame(beast, player.getUUID());
					server.sendParticles(ParticleTypes.HEART, beast.getX(), beast.getY() + 1.4, beast.getZ(), 7, 0.5, 0.4, 0.5, 0.02);
					ExCriteria.award(player, "tame_bumble_beast");
				} else {
					server.sendParticles(ParticleTypes.SMOKE, beast.getX(), beast.getY() + 1.4, beast.getZ(), 7, 0.5, 0.4, 0.5, 0.02);
				}
				server.playSound(null, beast.blockPosition(), SoundEvents.HONEY_DRINK, SoundSource.NEUTRAL, 1.0F, 0.7F);
			}
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
			return;
		}
		// the owner tells it to stay or follow. Main hand only: the client cannot see who owns the beast, so it also
		// sends the off-hand click, and handling both toggled the state twice (sweep 2026-10-07)
		if (event.getHand() == InteractionHand.MAIN_HAND && held.isEmpty() && player.isShiftKeyDown() && BumbleTaming.isOwnedBy(beast, player.getUUID())) {
			if (!level.isClientSide) {
				boolean stay = !BumbleTaming.isStaying(beast);
				BumbleTaming.setStaying(beast, stay);
				beast.getNavigation().stop();
				player.displayClientMessage(Component.translatable(stay ? "message.dreamland_expansion.bumble_stays" : "message.dreamland_expansion.bumble_follows",
						beast.getDisplayName()), true);
			}
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		}
	}

	private static void onDrops(LivingDropsEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof LarvaEntity && entity.getPersistentData().contains(BROOD)) {
			// brood-call larvae are summoned help, not loot (else a caged mob farms symbiotes and XP)
			event.setCanceled(true);
			return;
		}
		if (entity instanceof OozeEntity ooze && ooze.getPersistentData().contains(CreatureGoals.SWALLOWED)) {
			ListTag list = ooze.getPersistentData().getList(CreatureGoals.SWALLOWED, Tag.TAG_COMPOUND);
			for (int i = 0; i < list.size(); i++) {
				ItemStack stack = ItemStack.of(list.getCompound(i));
				if (!stack.isEmpty()) {
					event.getDrops().add(new ItemEntity(ooze.level(), ooze.getX(), ooze.getY() + 0.5, ooze.getZ(), stack));
				}
			}
			ooze.getPersistentData().remove(CreatureGoals.SWALLOWED);
		}
	}

	private static void onExperience(LivingExperienceDropEvent event) {
		if (event.getEntity() instanceof LarvaEntity && event.getEntity().getPersistentData().contains(BROOD)) {
			event.setDroppedExperience(0);
		}
	}

	private static void onLivingTick(LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof LarvaEntity larva && larva.tickCount % 20 == 0 && larva.level() instanceof ServerLevel level
				&& larva.getPersistentData().contains(BROOD) && level.getGameTime() > larva.getPersistentData().getLong(BROOD)) {
			level.sendParticles(ParticleTypes.POOF, larva.getX(), larva.getY() + 0.3, larva.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
			larva.discard();
			return;
		}
		if (entity instanceof BumbleBeastEntity beast && !beast.level().isClientSide && beast.tickCount % 20 == 0 && BumbleTaming.isTame(beast)) {
			// never stay angry at the owner (an accidental hit)
			if (beast.getPersistentAngerTarget() != null && beast.getPersistentAngerTarget().equals(BumbleTaming.owner(beast))) {
				beast.stopBeingAngry();
				beast.setTarget(null);
			}
		}
	}

	// ------------------------------------------------------------------------------------------ hive (#20)

	private static void onEffectApplicable(MobEffectEvent.Applicable event) {
		if (event.getEffectInstance().getEffect() == DreamlandEffects.ANTAGONIZED.get()) {
			LivingEntity entity = event.getEntity();
			if (entity.hasEffect(ExEffects.HIVE_CALM.get()) || (ExConfig.SYMBIOTE_ABILITIES.get() && Symbiote.worn(entity) >= 2)) {
				event.setResult(Event.Result.DENY);
			}
		}
	}

	private static void onChangeTarget(LivingChangeTargetEvent event) {
		LivingEntity target = event.getNewTarget();
		if (target == null) {
			return;
		}
		LivingEntity mob = event.getEntity();
		if (mob instanceof LarvaEntity && (target.hasEffect(ExEffects.HIVE_CALM.get())
				|| (ExConfig.SYMBIOTE_ABILITIES.get() && Symbiote.worn(target) >= 2 && target.getLastHurtMob() == null))) {
			event.setCanceled(true);
		} else if (mob instanceof BumbleBeastEntity beast && BumbleTaming.isOwnedBy(beast, target.getUUID())) {
			event.setCanceled(true);
		}
	}

	private static void onHurt(LivingHurtEvent event) {
		LivingEntity target = event.getEntity();
		if (!(target.level() instanceof ServerLevel level) || !ExConfig.SYMBIOTE_ABILITIES.get() || Symbiote.worn(target) < 3) {
			return;
		}
		if (event.getSource().getEntity() instanceof LivingEntity attacker && !(attacker instanceof LarvaEntity)
				&& level.getEntitiesOfClass(LarvaEntity.class, target.getBoundingBox().inflate(16.0D, 10.0D, 16.0D)).size() <= 5) {
			// brood call: a second, stronger larva answers (Dreamland's own symbiote already sends one)
			LarvaEntity larva = DreamlandEntities.LARVA.get().create(level);
			if (larva != null) {
				larva.getPersistentData().putLong(BROOD, level.getGameTime() + 600);   // answers for 30 s, then leaves
				larva.moveTo(target.getX(), target.getY(), target.getZ(), level.random.nextFloat() * 360F, 0);
				larva.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0));
				larva.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 0));
				larva.setTarget(attacker);
				level.addFreshEntity(larva);
			}
		}
	}

	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		Player player = event.player;
		if (event.phase != TickEvent.Phase.END || player.level().isClientSide || player.tickCount % 40 != 0 || !ExConfig.SYMBIOTE_ABILITIES.get()) {
			return;
		}
		if (Symbiote.worn(player) >= 1 && player.level().getBiome(player.blockPosition()).is(BiomeKeys.HIVE)) {
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
		}
	}

	// ------------------------------------------------------------------------------------------ purity (#18) and food (#22)

	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		ItemStack held = event.getItemStack();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		Player player = event.getEntity();
		// purified dust cleanses blighted ground in a 3x3 patch
		if (held.is(DreamlandBlocks.PURIFIED_DUST.item().get()) && Blight.cleanseMap().containsKey(state.getBlock())) {
			if (level instanceof ServerLevel server) {
				Map<Block, Block> cleanse = Blight.cleanseMap();
				int cleaned = 0;
				for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
					Block to = cleanse.get(server.getBlockState(p).getBlock());
					if (to != null) {
						server.setBlock(p, to == Blocks.AIR ? Blocks.AIR.defaultBlockState() : to.defaultBlockState(), 3);
						server.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.01);
						cleaned++;
					}
				}
				if (cleaned > 0) {
					server.playSound(null, pos, ExSounds.CLEANSE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
					if (!player.getAbilities().instabuild) {
						held.shrink(1);
					}
					ExCriteria.award(player, "cleanse_ground");
				}
			}
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
			return;
		}
		// bone meal sets plum birch leaves into fruit
		if (held.is(Items.BONE_MEAL) && state.is(DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get())) {
			if (!level.isClientSide) {
				if (level.random.nextInt(3) == 0) {
					level.setBlock(pos, FruitingPlumLeavesBlock.copyLeafState(state, ExBlocks.FRUITING_PLUM_BIRCH_LEAVES.get().defaultBlockState()), 3);
				}
				level.levelEvent(1505, pos, 0);
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
			}
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		}
	}

	// ------------------------------------------------------------------------------------------ tech (#23)

	private static void onFuel(FurnaceFuelBurnTimeEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.is(DreamlandItems.TAR_BUCKET.get())) {
			event.setBurnTime(16000);
		} else if (stack.is(DreamlandBlocks.DRIED_TAR.item().get())) {
			event.setBurnTime(1200);
		}
	}

	private ExEvents() {
	}
}
