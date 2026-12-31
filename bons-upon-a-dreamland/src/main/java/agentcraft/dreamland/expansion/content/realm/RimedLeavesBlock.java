package agentcraft.dreamland.expansion.content.realm;

import agentcraft.dreamland.expansion.registry.ExParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Plum birch leaves under hoarfrost: now and then some of it lets go and glitters down. */
public class RimedLeavesBlock extends LeavesBlock {

	public RimedLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		super.animateTick(state, level, pos, random);
		if (random.nextInt(30) == 0 && level.getBlockState(pos.below()).isAir()) {
			level.addParticle(ExParticles.DIAMOND_DUST.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0, -0.02, 0);
		}
	}
}