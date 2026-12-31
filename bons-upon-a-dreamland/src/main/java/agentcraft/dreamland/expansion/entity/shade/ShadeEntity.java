package agentcraft.dreamland.expansion.entity.shade;

import java.util.EnumSet;
import java.util.List;

import com.github.dragoni7.dreamland.common.blocks.SporeNodeBlock;
import com.github.dragoni7.dreamland.common.world.biome.BiomeKeys;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandParticles;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Shade (#1): dragoni7's unfinished Dreamland creature, finished as the Toxic Jungle's own. A small crested
 * scavenger of the spore haze: it inhales bursting spore nodes (which keeps the mold from spreading as fast), keeps
 * to the dark, shadows players at a distance and backs off when looked at, flees bright light and fades from sight
 * when hurt. It hunts only the weakened: anything carrying the jungle's Decay, in the dark - so a breather keeps you
 * safe from it. Config: shade.hunts_decayed = false leaves it a watcher only.
 */
public class ShadeEntity extends Monster implements GeoEntity {

	private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(ShadeEntity.class, EntityDataSerializers.BYTE);
	public static final byte STALKING = 1, INHALING = 2, POUNCING = 4, FADING = 8, ALERT = 16;

	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.shade.idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.shade.walk");
	private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.shade.run");
	private static final RawAnimation STALK = RawAnimation.begin().thenLoop("animation.shade.stalk");
	private static final RawAnimation INHALE = RawAnimation.begin().thenLoop("animation.shade.inhale");
	private static final RawAnimation POUNCE = RawAnimation.begin().thenPlay("animation.shade.pounce");
	private static final RawAnimation FADE = RawAnimation.begin().thenPlay("animation.shade.fade");
	private static final RawAnimation ALERT_LOOK = RawAnimation.begin().thenLoop("animation.shade.alert");
	private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("animation.shade.death");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private int pounceTicks;
	private int fadeTicks;

	public ShadeEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 5;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0D).add(Attributes.MOVEMENT_SPEED, 0.3D)
				.add(Attributes.ATTACK_DAMAGE, 3.0D).add(Attributes.FOLLOW_RANGE, 24.0D);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(STATE, (byte) 0);
	}

	public boolean is(byte flag) {
		return (this.entityData.get(STATE) & flag) != 0;
	}

	public void set(byte flag, boolean on) {
		byte b = this.entityData.get(STATE);
		this.entityData.set(STATE, (byte) (on ? b | flag : b & ~flag));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new FleeLightGoal(this));
		this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.35F) {
			@Override
			public void start() {
				super.start();
				ShadeEntity.this.pounce();
			}
		});
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, false));
		this.goalSelector.addGoal(4, new InhaleSporesGoal(this));
		this.goalSelector.addGoal(5, new ShadowPlayerGoal(this));
		this.goalSelector.addGoal(6, new DarkStrollGoal(this));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::isPrey));
	}

	/** Prey: anything but Shades carrying Decay, while the Shade stands in the dark and hunting is allowed. */
	private boolean isPrey(LivingEntity entity) {
		return ExConfig.SHADE_HUNTS.get() && !(entity instanceof ShadeEntity) && entity.hasEffect(DreamlandEffects.DECAY.get()) && inDark(this)
				&& !(entity instanceof Player p && (p.isCreative() || p.isSpectator()));
	}

	static boolean inDark(Entity entity) {
		BlockPos pos = entity.blockPosition();
		return entity.level().getBrightness(LightLayer.BLOCK, pos) <= 7 && (entity.level().isNight() || entity.level().getBrightness(LightLayer.SKY, pos) < 12);
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return super.canAttack(target) && (target == this.getLastHurtByMob() || isPrey(target));
	}

	void pounce() {
		pounceTicks = 12;
		set(POUNCING, true);
		this.playSound(ExSounds.SHADE_HISS.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			MobEffectInstance decay = living.getEffect(DreamlandEffects.DECAY.get());
			int extra = decay == null ? 60 : decay.getDuration() + 60;
			living.addEffect(new MobEffectInstance(DreamlandEffects.DECAY.get(), Math.min(extra, 400)), this);
		}
		if (pounceTicks <= 0) {
			pounce();
		}
		return hit;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean hurt = super.hurt(source, amount);
		if (hurt && this.isAlive() && !this.level().isClientSide && fadeTicks <= 0 && this.random.nextInt(2) == 0) {
			fade();
		}
		return hurt;
	}

	private void fade() {
		fadeTicks = 70;
		set(FADING, true);
		this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false));
		this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false));
		this.playSound(ExSounds.SHADE_FADE.get(), 1.0F, 1.0F);
		if (this.level() instanceof ServerLevel server) {
			server.sendParticles(DreamlandParticles.MOLD_SPORES.get(), this.getX(), this.getY() + 0.6, this.getZ(), 20, 0.4, 0.4, 0.4, 0.02);
			server.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 6, 0.3, 0.3, 0.3, 0.01);
		}
		// break off toward darkness
		Vec3 away = DefaultRandomPos.getPosAway(this, 12, 5, this.getLastHurtByMob() != null ? this.getLastHurtByMob().position() : this.position());
		if (away != null) {
			this.getNavigation().moveTo(away.x, away.y, away.z, 1.5D);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			if (pounceTicks > 0 && --pounceTicks == 0) {
				set(POUNCING, false);
			}
			if (fadeTicks > 0 && --fadeTicks == 0) {
				set(FADING, false);
			}
		} else if (this.random.nextInt(20) == 0 && !this.isInvisible()) {
			// faint spores trail behind it
			this.level().addParticle(DreamlandParticles.MOLD_SPORES.get(), this.getRandomX(0.6), this.getY() + 0.3 + this.random.nextDouble() * 0.6,
					this.getRandomZ(0.6), 0, 0.01, 0);
		}
	}

	public static boolean checkShadeSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
		if (!ExConfig.SHADE_SPAWNS.get() || level.getDifficulty() == Difficulty.PEACEFUL) {
			return false;
		}
		if (reason == MobSpawnType.SPAWNER || reason == MobSpawnType.SPAWN_EGG || reason == MobSpawnType.COMMAND) {
			return true;
		}
		return level.getBiome(pos).is(BiomeKeys.TOXIC_JUNGLE) && level.getBrightness(LightLayer.BLOCK, pos) <= 7
				&& Monster.isDarkEnoughToSpawn(level, pos, random) && level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), type);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ExSounds.SHADE_AMBIENT.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ExSounds.SHADE_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ExSounds.SHADE_DEATH.get();
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(ExSounds.SHADE_STEP.get(), 0.25F, 1.0F);
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	// ---------------------------------------------------------------- animation

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "main", 4, state -> {
			if (this.isDeadOrDying()) {
				return state.setAndContinue(DEATH);
			}
			if (is(FADING)) {
				return state.setAndContinue(FADE);
			}
			if (is(POUNCING)) {
				return state.setAndContinue(POUNCE);
			}
			if (is(INHALING)) {
				return state.setAndContinue(INHALE);
			}
			if (state.isMoving()) {
				if (is(STALKING)) {
					return state.setAndContinue(STALK);
				}
				return state.setAndContinue(this.getDeltaMovement().horizontalDistanceSqr() > 0.012D ? RUN : WALK);
			}
			if (is(ALERT)) {
				return state.setAndContinue(ALERT_LOOK);
			}
			return state.setAndContinue(IDLE);
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	@Override
	protected void tickDeath() {
		++this.deathTime;
		if (this.deathTime >= 30 && !this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, (byte) 60);
			this.remove(RemovalReason.KILLED);
		}
	}

	// ---------------------------------------------------------------- goals

	/** Away from bright light and from a player holding a light. */
	static final class FleeLightGoal extends Goal {
		private final ShadeEntity shade;
		private Vec3 target;
		private long nextTry;

		FleeLightGoal(ShadeEntity shade) {
			this.shade = shade;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (shade.getTarget() != null && inDark(shade)) {
				return false;
			}
			long now = shade.level().getGameTime();
			if (now < nextTry) {
				return false;
			}
			Vec3 from = null;
			if (shade.level().getBrightness(LightLayer.BLOCK, shade.blockPosition()) >= 11) {
				from = shade.position();
			} else {
				Player player = shade.level().getNearestPlayer(shade, 6.0D);
				if (player != null && (holdsLight(player.getMainHandItem()) || holdsLight(player.getOffhandItem()))) {
					from = player.position();
				}
			}
			if (from == null) {
				return false;
			}
			for (int i = 0; i < 6; i++) {
				Vec3 pos = DefaultRandomPos.getPosAway(shade, 10, 4, from);
				if (pos != null && shade.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(pos)) < 8) {
					target = pos;
					return true;
				}
			}
			// nowhere dark in reach: wait two seconds before searching again (each search is about 300 block checks)
			nextTry = now + 40;
			return false;
		}

		static boolean holdsLight(ItemStack stack) {
			return stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().getLightEmission() >= 10;
		}

		@Override
		public boolean canContinueToUse() {
			return !shade.getNavigation().isDone();
		}

		@Override
		public void start() {
			shade.set(STALKING, false);
			shade.getNavigation().moveTo(target.x, target.y, target.z, 1.4D);
		}
	}

	/** Walk to a bursting spore node and inhale the burst (the node stops sporing; the Shade heals a little). */
	static final class InhaleSporesGoal extends Goal {
		private final ShadeEntity shade;
		private BlockPos node;
		private int time;
		private long nextTry;

		InhaleSporesGoal(ShadeEntity shade) {
			this.shade = shade;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			long now = shade.level().getGameTime();
			if (shade.getTarget() != null || now < nextTry) {
				return false;
			}
			// every four seconds, 21 x 7 x 21 blocks (was 25 x 9 x 25)
			nextTry = now + 80;
			BlockPos base = shade.blockPosition();
			BlockState any = DreamlandBlocks.SPORE_NODE.block().get().defaultBlockState();
			for (BlockPos pos : BlockPos.betweenClosed(base.offset(-10, -3, -10), base.offset(10, 3, 10))) {
				BlockState state = shade.level().getBlockState(pos);
				if (state.is(any.getBlock()) && state.getValue(SporeNodeBlock.IS_SPORING)) {
					node = pos.immutable();
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return node != null && time < 160 && shade.getTarget() == null;
		}

		@Override
		public void start() {
			time = 0;
			shade.getNavigation().moveTo(node.getX() + 0.5, node.getY(), node.getZ() + 0.5, 1.1D);
		}

		@Override
		public void tick() {
			if (node == null) {
				return;
			}
			time++;
			shade.getLookControl().setLookAt(Vec3.atCenterOf(node));
			if (shade.position().distanceToSqr(Vec3.atCenterOf(node)) > 3.0D) {
				if (shade.getNavigation().isDone() && time % 20 == 0) {
					shade.getNavigation().moveTo(node.getX() + 0.5, node.getY(), node.getZ() + 0.5, 1.1D);
				}
				return;
			}
			shade.getNavigation().stop();
			if (!shade.is(INHALING)) {
				shade.set(INHALING, true);
				shade.playSound(ExSounds.SHADE_INHALE.get(), 1.0F, 1.0F);
			}
			if (shade.level() instanceof ServerLevel server) {
				if (time % 4 == 0) {
					Vec3 mouth = shade.getEyePosition();
					Vec3 from = Vec3.atCenterOf(node);
					Vec3 v = mouth.subtract(from).scale(0.12D);
					server.sendParticles(DreamlandParticles.MOLD_SPORES.get(), from.x, from.y, from.z, 0, v.x, v.y, v.z, 1.0D);
				}
				if (time % 40 == 0) {
					BlockState state = server.getBlockState(node);
					if (state.getBlock() instanceof SporeNodeBlock block && state.getValue(SporeNodeBlock.IS_SPORING)) {
						block.updateSporing(server, node, state);
						shade.heal(2.0F);
						node = null;
					}
				}
			}
		}

		@Override
		public void stop() {
			shade.set(INHALING, false);
			node = null;
			time = 0;
		}
	}

	/** Shadow a nearby player from 6-10 blocks, creeping; freeze and back off when the player looks straight at it. */
	static final class ShadowPlayerGoal extends Goal {
		private final ShadeEntity shade;
		private Player player;
		private int time;

		ShadowPlayerGoal(ShadeEntity shade) {
			this.shade = shade;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			if (shade.getTarget() != null || shade.random.nextInt(40) != 0) {
				return false;
			}
			player = shade.level().getNearestPlayer(shade, 18.0D);
			return player != null && !player.isCreative() && !player.isSpectator() && shade.distanceTo(player) > 5.0F;
		}

		@Override
		public boolean canContinueToUse() {
			return player != null && player.isAlive() && time < 600 && shade.getTarget() == null && shade.distanceTo(player) < 24.0F;
		}

		@Override
		public void start() {
			time = 0;
			shade.set(STALKING, true);
		}

		@Override
		public void tick() {
			time++;
			shade.getLookControl().setLookAt(player, 30.0F, 30.0F);
			float distance = shade.distanceTo(player);
			boolean watched = isWatched(player, shade);
			shade.set(ALERT, watched);
			if (watched) {
				if (distance < 9.0F && time % 10 == 0) {
					Vec3 away = DefaultRandomPos.getPosAway(shade, 6, 3, player.position());
					if (away != null) {
						shade.getNavigation().moveTo(away.x, away.y, away.z, 0.9D);
					}
				} else {
					shade.getNavigation().stop();
				}
				return;
			}
			if (distance > 8.0F) {
				if (time % 10 == 0) {
					shade.getNavigation().moveTo(player, 0.6D);
				}
			} else {
				shade.getNavigation().stop();
			}
		}

		static boolean isWatched(Player player, ShadeEntity shade) {
			Vec3 look = player.getViewVector(1.0F).normalize();
			Vec3 to = shade.getEyePosition().subtract(player.getEyePosition());
			double d = to.length();
			return d < 20.0D && look.dot(to.normalize()) > 1.0D - 0.04D / Math.max(1.0D, d / 4.0D) && player.hasLineOfSight(shade);
		}

		@Override
		public void stop() {
			shade.set(STALKING, false);
			shade.set(ALERT, false);
			player = null;
		}
	}

	/** Random strolls that prefer dark ground. */
	static final class DarkStrollGoal extends WaterAvoidingRandomStrollGoal {
		DarkStrollGoal(PathfinderMob mob) {
			super(mob, 0.8D);
		}

		@Override
		protected Vec3 getPosition() {
			for (int i = 0; i < 5; i++) {
				Vec3 pos = super.getPosition();
				if (pos != null && mob.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(pos)) < 8) {
					return pos;
				}
			}
			return null;
		}
	}

	/** Pack call: when a Shade takes up new prey, other Shades within 16 blocks take it up too. */
	@Override
	public void setTarget(LivingEntity target) {
		LivingEntity before = this.getTarget();
		super.setTarget(target);
		// only on a change (goals re-set the same target; a tickCount parity test fired for half the Shades only), and
		// with the target Forge's change-target event left in place
		LivingEntity prey = this.getTarget();
		if (prey != null && prey != before && !this.level().isClientSide) {
			List<ShadeEntity> pack = this.level().getEntitiesOfClass(ShadeEntity.class, this.getBoundingBox().inflate(16.0D), s -> s != this && s.getTarget() == null);
			for (ShadeEntity other : pack) {
				if (other.canAttack(prey)) {
					other.setTargetQuiet(prey);
				}
			}
		}
	}

	private void setTargetQuiet(LivingEntity target) {
		super.setTarget(target);
	}
}
