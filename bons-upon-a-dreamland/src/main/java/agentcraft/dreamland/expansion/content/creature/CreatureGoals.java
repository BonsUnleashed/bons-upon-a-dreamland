package agentcraft.dreamland.expansion.content.creature;

import java.util.EnumSet;
import java.util.List;

import com.github.dragoni7.dreamland.common.blocks.HiveWeaverBlock;
import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.OozeEntity;
import com.github.dragoni7.dreamland.common.entities.mobs.OpalShellEntity;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandItems;
import com.github.dragoni7.dreamland.core.registry.DreamlandParticles;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.food.FruitingPlumLeavesBlock;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Goals added to Dreamland's own creatures (#19), injected when they join a level (CreatureEvents).
 *
 * Timing: Minecraft asks canUse/canContinueToUse only every other tick, but ticks a goal that requiresUpdateEveryTick
 * every tick, also after canContinueToUse would have said no (KNOWLEDGE 2026-10-06). So cooldowns are game-time
 * stamps (a counter in canUse runs at half speed), and every tick() first checks that its goal still has a target:
 * a tick that clears the target can be followed by one more tick before the goal is stopped (sweep 2026-10-07: that
 * second tick was a NullPointerException, i.e. a server crash, in Pollinate and TendWeaver).
 */
public final class CreatureGoals {

	// ------------------------------------------------------------------------------------------ Opal Shell

	/** Opal Shells walk to an opal cluster and graze on it; a full graze regrows one shell opal. */
	public static final class GrazeOpal extends Goal {
		private final OpalShellEntity shell;
		private BlockPos cluster;
		private long nextTry;
		private int walking;
		private int grazing;
		private boolean done;

		public GrazeOpal(OpalShellEntity shell) {
			this.shell = shell;
			this.nextTry = shell.level().getGameTime() + 200 + shell.getRandom().nextInt(400);
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			long now = shell.level().getGameTime();
			if (!ExConfig.OPAL_SHELL_GRAZING.get() || shell.isBaby() || shell.getOpalAmount() >= 4 || now < nextTry) {
				return false;
			}
			nextTry = now + 600 + shell.getRandom().nextInt(600);
			cluster = find(shell, DreamlandBlocks.OPAL_CLUSTER.block().get().defaultBlockState(), 10, 3);
			return cluster != null;
		}

		@Override
		public boolean canContinueToUse() {
			return cluster != null && !done && shell.level().getBlockState(cluster).is(DreamlandBlocks.OPAL_CLUSTER.block().get());
		}

		@Override
		public void start() {
			walking = 0;
			grazing = 0;
			done = false;
			shell.getNavigation().moveTo(cluster.getX() + 0.5, cluster.getY(), cluster.getZ() + 0.5, 1.0D);
		}

		@Override
		public void tick() {
			if (cluster == null || done) {
				return;
			}
			shell.getLookControl().setLookAt(Vec3.atCenterOf(cluster));
			double d = shell.position().distanceToSqr(Vec3.atBottomCenterOf(cluster));
			if (d > 2.9D) {
				if (shell.getNavigation().isDone()) {
					shell.getNavigation().moveTo(cluster.getX() + 0.5, cluster.getY(), cluster.getZ() + 0.5, 1.0D);
				}
				if (++walking > 200) {
					done = true; // could not reach it
				}
				return;
			}
			shell.getNavigation().stop();
			grazing++;
			if (grazing % 20 == 0 && shell.level() instanceof ServerLevel server) {
				server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(DreamlandItems.OPAL.get())), cluster.getX() + 0.5, cluster.getY() + 0.5,
						cluster.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.05);
				server.playSound(null, cluster, ExSounds.OPAL_SHELL_GRAZE.get(), SoundSource.NEUTRAL, 0.6F, 0.9F + server.random.nextFloat() * 0.3F);
			}
			if (grazing >= 80) {
				shell.setOpalAmount(Math.min(4, shell.getOpalAmount() + 1));
				done = true;
			}
		}

		@Override
		public void stop() {
			cluster = null;
			walking = 0;
			grazing = 0;
			done = false;
		}
	}

	/** Opal Shells were silent in Dreamland; now they chirp now and then (about every 25 seconds). */
	public static final class Chirp extends Goal {
		private final LivingEntity mob;

		public Chirp(LivingEntity mob) {
			this.mob = mob;
		}

		@Override
		public boolean canUse() {
			// asked every other tick
			return mob.getRandom().nextInt(250) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		@Override
		public void start() {
			mob.playSound(ExSounds.OPAL_SHELL_AMBIENT.get(), 0.5F, 0.9F + mob.getRandom().nextFloat() * 0.3F);
		}
	}

	// ------------------------------------------------------------------------------------------ Bumble Beast

	/** A tame Bumble Beast told to stay holds its position (not in water: there it swims, as a sitting wolf does). */
	public static final class Stay extends Goal {
		private final BumbleBeastEntity beast;

		public Stay(BumbleBeastEntity beast) {
			this.beast = beast;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return BumbleTaming.isTame(beast) && BumbleTaming.isStaying(beast) && beast.getTarget() == null && !beast.isInWaterOrBubble();
		}

		@Override
		public void start() {
			beast.getNavigation().stop();
		}
	}

	/** A tame Bumble Beast follows its owner, and catches up by teleporting when left far behind (same level only). */
	public static final class FollowOwner extends Goal {
		private final BumbleBeastEntity beast;
		private Player owner;
		private int repath;

		public FollowOwner(BumbleBeastEntity beast) {
			this.beast = beast;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			if (!BumbleTaming.isTame(beast) || BumbleTaming.isStaying(beast) || beast.getTarget() != null) {
				return false;
			}
			owner = BumbleTaming.ownerPlayer(beast);
			return owner != null && !owner.isSpectator() && owner.level() == beast.level() && beast.distanceToSqr(owner) > 36.0D;
		}

		@Override
		public boolean canContinueToUse() {
			// a player keeps the same object through a portal: compare levels, or the beast chases the other
			// dimension's coordinates (sweep 2026-10-07)
			return owner != null && owner.isAlive() && owner.level() == beast.level() && !BumbleTaming.isStaying(beast) && beast.getTarget() == null
					&& beast.distanceToSqr(owner) > 9.0D;
		}

		@Override
		public void tick() {
			if (owner == null || owner.level() != beast.level()) {
				return;
			}
			beast.getLookControl().setLookAt(owner, 10.0F, beast.getMaxHeadXRot());
			if (--repath > 0) {
				return;
			}
			repath = 10;
			if (beast.distanceToSqr(owner) > 576.0D) {
				teleportNear(owner);
			} else {
				beast.getNavigation().moveTo(owner, 1.2D);
			}
		}

		/** As vanilla's FollowOwnerGoal: never on a lead or ridden, only onto walkable ground that is not leaves. */
		private void teleportNear(Player player) {
			if (beast.isLeashed() || beast.isPassenger()) {
				return;
			}
			BlockPos base = player.blockPosition();
			for (int i = 0; i < 10; i++) {
				BlockPos pos = base.offset(beast.getRandom().nextInt(7) - 3, beast.getRandom().nextInt(3) - 1, beast.getRandom().nextInt(7) - 3);
				if (canTeleportTo(pos)) {
					beast.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, beast.getYRot(), beast.getXRot());
					beast.getNavigation().stop();
					return;
				}
			}
		}

		private boolean canTeleportTo(BlockPos pos) {
			if (WalkNodeEvaluator.getBlockPathTypeStatic(beast.level(), pos.mutable()) != BlockPathTypes.WALKABLE
					|| beast.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
				return false;
			}
			return beast.level().noCollision(beast, beast.getBoundingBox().move(Vec3.atBottomCenterOf(pos).subtract(beast.position())));
		}

		@Override
		public void stop() {
			owner = null;
			beast.getNavigation().stop();
		}
	}

	/** A tame Bumble Beast turns on whatever hurt its owner, or whatever its owner attacked, in the last five seconds. */
	public static final class DefendOwner extends TargetGoal {
		private static final int RECENT = 100;
		private final BumbleBeastEntity beast;
		private LivingEntity attacker;
		// one stamp per source, as vanilla's two goals have (one shared stamp made an old victim look new)
		private int lastHurtBy = Integer.MIN_VALUE;
		private int lastHurt = Integer.MIN_VALUE;

		public DefendOwner(BumbleBeastEntity beast) {
			super(beast, false);
			this.beast = beast;
			this.setFlags(EnumSet.of(Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			if (!BumbleTaming.isTame(beast)) {
				return false;
			}
			Player owner = BumbleTaming.ownerPlayer(beast);
			if (owner == null) {
				return false;
			}
			LivingEntity hurtBy = owner.getLastHurtByMob();
			int hurtByTime = owner.getLastHurtByMobTimestamp();
			if (hurtBy != null && hurtByTime != lastHurtBy && owner.tickCount - hurtByTime < RECENT && valid(hurtBy, owner)) {
				attacker = hurtBy;
				lastHurtBy = hurtByTime;
				return true;
			}
			LivingEntity hurt = owner.getLastHurtMob();
			int hurtTime = owner.getLastHurtMobTimestamp();
			if (hurt != null && hurtTime != lastHurt && owner.tickCount - hurtTime < RECENT && valid(hurt, owner)) {
				attacker = hurt;
				lastHurt = hurtTime;
				return true;
			}
			return false;
		}

		private boolean valid(LivingEntity target, Player owner) {
			return target != beast && !BumbleTaming.isOwnedBy(target, owner.getUUID()) && this.canAttack(target, TargetingConditions.DEFAULT);
		}

		@Override
		public void start() {
			beast.setTarget(attacker);
			beast.setPersistentAngerTarget(attacker.getUUID());
			beast.startPersistentAngerTimer();
			super.start();
		}
	}

	/**
	 * Bumble Beasts pollinate: they visit plum birch trees and set some of their leaves into fruit, and nudge crops
	 * they pass. Wild and tame alike, every two to four minutes.
	 */
	public static final class Pollinate extends Goal {
		private final BumbleBeastEntity beast;
		private BlockPos leaves;
		private long nextTry;
		private int time;

		public Pollinate(BumbleBeastEntity beast) {
			this.beast = beast;
			this.nextTry = beast.level().getGameTime() + 600 + beast.getRandom().nextInt(1800);
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			long now = beast.level().getGameTime();
			if (!ExConfig.BUMBLE_POLLINATES.get() || beast.getTarget() != null || BumbleTaming.isStaying(beast) || now < nextTry) {
				return false;
			}
			nextTry = now + 2400 + beast.getRandom().nextInt(2400);
			leaves = findLeaves();
			return leaves != null;
		}

		private BlockPos findLeaves() {
			BlockState plumLeaves = DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get().defaultBlockState();
			BlockPos base = beast.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(base.offset(-8, 1, -8), base.offset(8, 10, 8))) {
				if (beast.level().getBlockState(pos).is(plumLeaves.getBlock())) {
					return pos.immutable();
				}
			}
			return null;
		}

		@Override
		public boolean canContinueToUse() {
			return leaves != null && time < 300 && beast.getTarget() == null;
		}

		@Override
		public void start() {
			time = 0;
			beast.getNavigation().moveTo(leaves.getX() + 0.5, beast.getY(), leaves.getZ() + 0.5, 1.0D);
		}

		@Override
		public void tick() {
			if (leaves == null) {
				return;
			}
			time++;
			double dx = beast.getX() - (leaves.getX() + 0.5), dz = beast.getZ() - (leaves.getZ() + 0.5);
			if (dx * dx + dz * dz > 16.0D) {
				if (beast.getNavigation().isDone() && time % 20 == 0) {
					beast.getNavigation().moveTo(leaves.getX() + 0.5, beast.getY(), leaves.getZ() + 0.5, 1.0D);
				}
				return;
			}
			if (beast.level() instanceof ServerLevel server) {
				pollinate(server);
			}
			leaves = null;
		}

		private void pollinate(ServerLevel level) {
			BlockState plum = DreamlandBlocks.PLUM_BIRCH_LEAVES.block().get().defaultBlockState();
			int fruited = 0;
			for (BlockPos pos : BlockPos.betweenClosed(leaves.offset(-4, -3, -4), leaves.offset(4, 4, 4))) {
				BlockState state = level.getBlockState(pos);
				if (state.is(plum.getBlock()) && level.random.nextInt(6) == 0) {
					level.setBlock(pos, FruitingPlumLeavesBlock.copyLeafState(state, ExBlocks.FRUITING_PLUM_BIRCH_LEAVES.get().defaultBlockState()), 2);
					level.sendParticles(DreamlandParticles.WHITE_POLLEN.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.4, 0.4, 0.4, 0.01);
					if (++fruited >= 3) {
						break;
					}
				}
			}
			BlockPos base = beast.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(base.offset(-3, -1, -3), base.offset(3, 1, 3))) {
				if (level.random.nextInt(3) == 0) {
					nudgeCrop(level, pos, level.getBlockState(pos));
				}
			}
			level.playSound(null, beast.blockPosition(), ExSounds.BUMBLE_BEAST_POLLINATE.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
		}

		@Override
		public void stop() {
			leaves = null;
			time = 0;
		}
	}

	// ------------------------------------------------------------------------------------------ Ooze

	public static final String SWALLOWED = "DreamlandExpansionSwallowed";
	private static final int MAX_SWALLOWED = 9;

	/** An Ooze swallows items that drift within reach (checked once a second) and keeps them until it dies. */
	public static final class Swallow extends Goal {
		private final OozeEntity ooze;
		private long nextCheck;

		public Swallow(OozeEntity ooze) {
			this.ooze = ooze;
		}

		@Override
		public boolean canUse() {
			if (!ExConfig.OOZE_SWALLOWS.get() || !ooze.isAlive()) {
				return false;
			}
			long now = ooze.level().getGameTime();
			if (now < nextCheck) {
				return false;
			}
			nextCheck = now + 20;
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		@Override
		public void start() {
			if (!(ooze.level() instanceof ServerLevel level)) {
				return;
			}
			ListTag list = ooze.getPersistentData().getList(SWALLOWED, Tag.TAG_COMPOUND);
			if (list.size() < MAX_SWALLOWED) {
				List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, ooze.getBoundingBox().inflate(2.0D), e -> e.isAlive() && !e.hasPickUpDelay());
				for (ItemEntity item : items) {
					if (list.size() >= MAX_SWALLOWED) {
						break;
					}
					list.add(item.getItem().save(new CompoundTag()));
					level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, item.getItem()), item.getX(), item.getY() + 0.2, item.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
					item.discard();
					level.playSound(null, ooze.blockPosition(), ExSounds.OOZE_SWALLOW.get(), SoundSource.HOSTILE, 1.0F, 0.8F + level.random.nextFloat() * 0.3F);
				}
				ooze.getPersistentData().put(SWALLOWED, list);
				if (!list.isEmpty()) {
					// an Ooze carrying items never despawns, or the items would vanish with it (sweep 2026-10-07)
					ooze.setPersistenceRequired();
				}
			}
			// what it holds sometimes shows through the tar
			if (!list.isEmpty() && level.random.nextInt(4) == 0) {
				ItemStack shown = ItemStack.of(list.getCompound(level.random.nextInt(list.size())));
				if (!shown.isEmpty()) {
					level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, shown), ooze.getX(), ooze.getY() + 0.8, ooze.getZ(), 2, 0.25, 0.3, 0.25, 0.0);
				}
			}
		}
	}

	// ------------------------------------------------------------------------------------------ Larva

	/** Larvae tend Hive Weavers: a third of the visits grows the weaver one level, as hive jelly would. */
	public static final class TendWeaver extends Goal {
		private final LarvaEntity larva;
		private BlockPos weaver;
		private long nextTry;
		private int time;

		public TendWeaver(LarvaEntity larva) {
			this.larva = larva;
			this.nextTry = larva.level().getGameTime() + 400 + larva.getRandom().nextInt(800);
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canUse() {
			long now = larva.level().getGameTime();
			if (!ExConfig.LARVA_TENDING.get() || larva.isAngry() || larva.getTarget() != null || now < nextTry) {
				return false;
			}
			nextTry = now + 1200 + larva.getRandom().nextInt(1200);
			BlockState any = DreamlandBlocks.HIVE_WEAVER.block().get().defaultBlockState();
			BlockPos base = larva.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(base.offset(-12, -4, -12), base.offset(12, 4, 12))) {
				BlockState state = larva.level().getBlockState(pos);
				if (state.is(any.getBlock()) && state.getValue(HiveWeaverBlock.LEVEL) < HiveWeaverBlock.MAX_LEVEL) {
					weaver = pos.immutable();
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return weaver != null && time < 300 && !larva.isAngry() && larva.getTarget() == null;
		}

		@Override
		public void start() {
			time = 0;
			larva.getNavigation().moveTo(weaver.getX() + 0.5, weaver.getY(), weaver.getZ() + 0.5, 1.0D);
		}

		@Override
		public void tick() {
			if (weaver == null) {
				return;
			}
			time++;
			larva.getLookControl().setLookAt(Vec3.atCenterOf(weaver));
			if (larva.position().distanceToSqr(Vec3.atCenterOf(weaver)) > 4.0D) {
				if (larva.getNavigation().isDone() && time % 20 == 0) {
					larva.getNavigation().moveTo(weaver.getX() + 0.5, weaver.getY(), weaver.getZ() + 0.5, 1.0D);
				}
				return;
			}
			larva.getNavigation().stop();
			if (!(larva.level() instanceof ServerLevel level)) {
				return;
			}
			if (time % 20 == 0) {
				level.sendParticles(ParticleTypes.DRIPPING_HONEY, weaver.getX() + 0.5, weaver.getY() + 1.0, weaver.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.0);
				level.playSound(null, weaver, ExSounds.LARVA_TEND.get(), SoundSource.HOSTILE, 0.6F, 1.0F + level.random.nextFloat() * 0.2F);
			}
			if (time >= 100) {
				BlockState state = level.getBlockState(weaver);
				if (state.getBlock() instanceof HiveWeaverBlock block && level.random.nextInt(3) == 0) {
					block.grow(state, level, weaver);
				}
				weaver = null;
			}
		}

		@Override
		public void stop() {
			weaver = null;
			time = 0;
		}
	}

	// ------------------------------------------------------------------------------------------ helpers

	/**
	 * One growth stage for a crop (Bumble Beasts, the Midas Ring). A crop whose only property is its age gets exactly
	 * one stage; a crop with more state (Supplementaries flax, Immersive Engineering hemp: two-block crops) gets one
	 * extra random tick instead, so it grows by its own rules and keeps its halves (getStateForAge resets every other
	 * property to the default).
	 */
	public static boolean nudgeCrop(ServerLevel level, BlockPos pos, BlockState state) {
		if (!(state.getBlock() instanceof CropBlock crop) || !(state.getBlock() instanceof BonemealableBlock) || crop.isMaxAge(state)) {
			return false;
		}
		if (state.getProperties().size() == 1) {
			level.setBlock(pos, crop.getStateForAge(crop.getAge(state) + 1), 2);
		} else {
			state.randomTick(level, pos, level.random);
		}
		return true;
	}

	static BlockPos find(LivingEntity mob, BlockState target, int horizontal, int vertical) {
		BlockPos base = mob.blockPosition();
		BlockPos best = null;
		double bestD = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(base.offset(-horizontal, -vertical, -horizontal), base.offset(horizontal, vertical, horizontal))) {
			if (mob.level().getBlockState(pos).is(target.getBlock())) {
				double d = pos.distSqr(base);
				if (d < bestD) {
					bestD = d;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	static AABB around(BlockPos pos, double r) {
		return new AABB(pos).inflate(r);
	}

	private CreatureGoals() {
	}
}
