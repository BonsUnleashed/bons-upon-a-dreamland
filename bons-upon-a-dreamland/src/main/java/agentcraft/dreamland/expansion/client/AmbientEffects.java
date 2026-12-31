package agentcraft.dreamland.expansion.client;

import java.util.HashMap;
import java.util.Map;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Client-side ambience (#8): spore puffs burst into a spore cloud under anyone walking through them, and spores sift
 * down from the underside of mold crowns. Budget: about 40 block reads per tick near the player. The particles are
 * thinned by the particle_scale setting (in DriftParticle's provider) and by Minecraft's own particle setting.
 */
public final class AmbientEffects {

	private static final Map<Integer, Long> LAST_BURST = new HashMap<>();
	private static final Map<Integer, Vec3> LAST_POS = new HashMap<>();

	public static void register(IEventBus forge) {
		forge.addListener(AmbientEffects::tick);
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		LocalPlayer me = mc.player;
		if (level == null || me == null || mc.isPaused()) {
			return;
		}
		// particle_scale and Minecraft's particle setting thin these where the particles are made (DriftParticle's
		// provider, the level's particle level); here they only skip the work when nothing would show
		if (ExConfig.PARTICLE_SCALE.get() <= 0.0D || mc.options.particles().get() == ParticleStatus.MINIMAL) {
			return;
		}
		RandomSource random = level.random;
		if (ExConfig.SPORE_STEP_CLOUDS.get()) {
			for (Player player : level.players()) {
				if (player.distanceToSqr(me) < 48 * 48) {
					stepClouds(level, player, random);
				}
			}
		}
		moldSift(level, me, random);
		if (level.getGameTime() % 600 == 0) {
			LAST_BURST.clear();
			LAST_POS.clear();
		}
	}

	private static void stepClouds(ClientLevel level, Player player, RandomSource random) {
		Vec3 now = player.position();
		Vec3 before = LAST_POS.put(player.getId(), now);
		if (before == null || before.distanceToSqr(now) < 0.01D) {
			return;
		}
		BlockState at = level.getBlockState(player.blockPosition());
		Block block = at.getBlock();
		if (block != DreamlandBlocks.SPORE_PUFF.block().get() && block != DreamlandBlocks.LARGE_SPORE_PUFF.block().get() && block != DreamlandBlocks.SPONGE_PUFF.block().get()) {
			return;
		}
		long time = level.getGameTime();
		Long last = LAST_BURST.get(player.getId());
		if (last != null && time - last < 10) {
			return;
		}
		LAST_BURST.put(player.getId(), time);
		BlockPos pos = player.blockPosition();
		for (int i = 0; i < 9; i++) {
			level.addParticle(ExParticles.SPORE_CLOUD.get(), pos.getX() + random.nextDouble(), pos.getY() + 0.1 + random.nextDouble() * 0.5, pos.getZ() + random.nextDouble(),
					(random.nextDouble() - 0.5) * 0.06, 0.02 + random.nextDouble() * 0.04, (random.nextDouble() - 0.5) * 0.06);
		}
		level.playLocalSound(pos, ExSounds.SPORE_PUFF_BURST.get(), SoundSource.BLOCKS, 0.4F, 0.8F + random.nextFloat() * 0.4F, false);
	}

	private static void moldSift(ClientLevel level, LocalPlayer me, RandomSource random) {
		Block white = DreamlandBlocks.WHITE_MOLD.block().get(), black = DreamlandBlocks.BLACK_MOLD.block().get();
		BlockPos base = me.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 40; i++) {
			pos.set(base.getX() + random.nextInt(33) - 16, base.getY() + random.nextInt(24) - 4, base.getZ() + random.nextInt(33) - 16);
			Block block = level.getBlockState(pos).getBlock();
			if ((block == white || block == black) && random.nextInt(3) == 0) {
				pos.move(0, -1, 0);
				if (level.getBlockState(pos).isAir()) {
					level.addParticle(ExParticles.DRIFTING_SPORE.get(), pos.getX() + random.nextDouble(), pos.getY() + 0.9, pos.getZ() + random.nextDouble(), 0, -0.01, 0);
				}
			}
		}
	}

	private AmbientEffects() {
	}
}
