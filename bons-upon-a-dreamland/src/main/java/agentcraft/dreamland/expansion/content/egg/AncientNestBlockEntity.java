package agentcraft.dreamland.expansion.content.egg;

import java.util.UUID;

import com.github.dragoni7.dreamland.core.registry.DreamlandEntities;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.content.creature.BumbleTaming;
import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import agentcraft.dreamland.expansion.registry.ExCriteria;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AncientNestBlockEntity extends BlockEntity implements GeoBlockEntity {

	private static final RawAnimation REST = RawAnimation.begin().thenLoop("animation.ancient_nest_egg.rest");
	private static final RawAnimation WARM = RawAnimation.begin().thenLoop("animation.ancient_nest_egg.warm");
	private static final RawAnimation HATCHING = RawAnimation.begin().thenLoop("animation.ancient_nest_egg.hatching");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private int progress;
	private boolean warm;
	private UUID setter;
	/** The server's incubation time, sent with the progress: a client's own config may differ. 0 = not received. */
	private int syncedTotal;

	public AncientNestBlockEntity(BlockPos pos, BlockState state) {
		super(ExBlockEntities.ANCIENT_NEST.get(), pos, state);
	}

	public void setEgg(UUID player) {
		setter = player;
		progress = 0;
		sync();
	}

	public void clearEgg() {
		setter = null;
		progress = 0;
		warm = false;
		sync();
	}

	/** 0..1 for the renderer's animation choice; synced to clients. */
	public float progress() {
		int total = syncedTotal > 0 ? syncedTotal : ExConfig.INCUBATION_TICKS.get();
		return total <= 0 ? 0 : Math.min(1.0F, progress / (float) total);
	}

	/** The egg reaches about a block above the nest: Forge's default box (the 5-pixel collision shape) culled it. */
	@Override
	public AABB getRenderBoundingBox() {
		return new AABB(worldPosition, worldPosition.offset(1, 2, 1));
	}

	public boolean warm() {
		return warm;
	}

	public boolean hasEgg() {
		return getBlockState().getValue(AncientNestBlock.EGG);
	}

	public static boolean heated(Level level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
			BlockState s = level.getBlockState(p);
			if ((s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE)) && CampfireBlock.isLitCampfire(s)) {
				return true;
			}
			if (s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE) || s.is(Blocks.MAGMA_BLOCK) || s.getFluidState().is(FluidTags.LAVA)) {
				return true;
			}
		}
		return false;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, AncientNestBlockEntity nest) {
		if (!state.getValue(AncientNestBlock.EGG) || !(level instanceof ServerLevel server)) {
			return;
		}
		if (level.getGameTime() % 20 == 0) {
			boolean nowWarm = heated(level, pos);
			if (nowWarm != nest.warm) {
				nest.warm = nowWarm;
				nest.sync();
			}
		}
		if (!nest.warm) {
			return;
		}
		nest.progress++;
		int total = ExConfig.INCUBATION_TICKS.get();
		if (nest.progress % 200 == 0) {
			nest.sync();
			if (nest.progress > total * 3 / 4) {
				server.playSound(null, pos, ExSounds.NEST_CRACK.get(), SoundSource.BLOCKS, 0.7F, 0.9F + server.random.nextFloat() * 0.2F);
			}
		}
		if (nest.progress % 40 == 0) {
			server.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.25, 0.1, 0.25, 0.01);
		}
		if (nest.progress >= total) {
			nest.hatch(server, pos, state);
		}
	}

	private void hatch(ServerLevel level, BlockPos pos, BlockState state) {
		boolean bumble = level.random.nextFloat() < 0.4F;
		Mob baby = bumble ? DreamlandEntities.BUMBLE_BEAST.get().create(level) : DreamlandEntities.OPAL_SHELL.get().create(level);
		if (baby != null) {
			baby.moveTo(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
			baby.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.BREEDING, null, null);
			if (baby instanceof AgeableMob ageable) {
				ageable.setAge(AgeableMob.BABY_START_AGE);
			}
			baby.setPersistenceRequired();
			Player owner = setter == null ? null : level.getPlayerByUUID(setter);
			if (bumble && setter != null) {
				BumbleTaming.tame(baby, setter);
			}
			level.addFreshEntity(baby);
			if (owner != null) {
				ExCriteria.award(owner, "hatch_egg");
			}
		}
		level.sendParticles(ParticleTypes.EGG_CRACK, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 20, 0.3, 0.2, 0.3, 0.05);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 8, 0.4, 0.3, 0.4, 0.02);
		level.playSound(null, pos, ExSounds.NEST_HATCH.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.setBlock(pos, state.setValue(AncientNestBlock.EGG, false), 3);
		clearEgg();
	}

	private void sync() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putInt("Progress", progress);
		tag.putBoolean("Warm", warm);
		if (setter != null) {
			tag.putUUID("Setter", setter);
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		progress = tag.getInt("Progress");
		warm = tag.getBoolean("Warm");
		setter = tag.hasUUID("Setter") ? tag.getUUID("Setter") : null;
		syncedTotal = tag.getInt("Total");
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("Progress", progress);
		tag.putBoolean("Warm", warm);
		tag.putInt("Total", ExConfig.INCUBATION_TICKS.get());
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "egg", 5, state -> {
			float p = progress();
			state.getController().setAnimation(p > 0.75F ? HATCHING : warm ? WARM : REST);
			return PlayState.CONTINUE;
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
