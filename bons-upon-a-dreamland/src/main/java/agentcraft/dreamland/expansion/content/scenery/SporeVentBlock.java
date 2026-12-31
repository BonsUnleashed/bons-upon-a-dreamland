package agentcraft.dreamland.expansion.content.scenery;

import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A chimney in the porous terraces. When somebody is near it breathes out every now and then: a column of glowing spores
 * that carries players, creatures and items up to ten blocks and lets them float down. Costs nothing while nobody is near:
 * only random ticks start it, and scheduled ticks run just while it blows.
 */
public class SporeVentBlock extends Block {

	public static final BooleanProperty BLOWING = BooleanProperty.create("blowing");
	private static final int LENGTH = 70, REACH = 10;

	public SporeVentBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(BLOWING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BLOWING);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(BLOWING)) {
			if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
				level.scheduleTick(pos, this, 2);          // moved or pasted in mid-breath
			}
			return;
		}
		if (random.nextInt(3) == 0 && level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, false) != null) {
			blow(state, level, pos);
		}
	}

	/** Stepping on it is an invitation too. */
	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (level instanceof ServerLevel server && entity instanceof Player && !state.getValue(BLOWING) && !entity.isSteppingCarefully() && level.random.nextInt(30) == 0) {
			blow(state, server, pos);
		}
	}

	private void blow(BlockState state, ServerLevel level, BlockPos pos) {
		if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
			return;
		}
		level.setBlock(pos, state.setValue(BLOWING, true), 2);
		level.playSound(null, pos, ExSounds.VENT_BUBBLE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.scheduleTick(pos, this, 24);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(BLOWING)) {
			return;
		}
		// the block carries no counter: the end of the breath is a chance per step, LENGTH ticks on average after the first
		if (random.nextInt(LENGTH / 2) == 0) {
			level.setBlock(pos, state.setValue(BLOWING, false), 2);
			return;
		}
		int free = 0;
		while (free < REACH && level.getBlockState(pos.above(free + 1)).getCollisionShape(level, pos.above(free + 1)).isEmpty()) {
			free++;
		}
		if (free == 0) {
			level.setBlock(pos, state.setValue(BLOWING, false), 2);
			return;
		}
		if (random.nextInt(8) == 0) {
			level.playSound(null, pos, ExSounds.VENT_BLOW.get(), SoundSource.BLOCKS, 0.9F, 0.9F + random.nextFloat() * 0.2F);
		}
		Vec3 mouth = Vec3.upFromBottomCenterOf(pos, 1.1);
		level.sendParticles(ExParticles.SPORE_CLOUD.get(), mouth.x, mouth.y, mouth.z, 2, 0.15, 0.1, 0.15, 0.02);
		level.sendParticles(ExParticles.VENT_SPORE.get(), mouth.x, mouth.y, mouth.z, 5, 0.2, 0.15, 0.2, 1.0);
		for (Entity e : level.getEntities((Entity) null, new AABB(pos.above()).inflate(0.25, 0, 0.25).expandTowards(0, free - 1, 0), e -> e instanceof LivingEntity || e instanceof ItemEntity)) {
			if (e.isSpectator() || e instanceof Player p && p.getAbilities().flying) {
				continue;
			}
			double left = 1.0 - (e.getY() - pos.getY()) / (REACH + 1.0);
			Vec3 v = e.getDeltaMovement();
			e.setDeltaMovement(v.x, Math.max(v.y, 0.18 + 0.42 * Math.max(0, left)), v.z);
			e.resetFallDistance();
			e.hurtMarked = true;
			if (e instanceof LivingEntity living) {
				living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false, true));
			}
		}
		level.scheduleTick(pos, this, 2);
	}
}
