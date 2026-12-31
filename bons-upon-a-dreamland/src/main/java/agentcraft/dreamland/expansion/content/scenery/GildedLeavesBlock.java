package agentcraft.dreamland.expansion.content.scenery;

import agentcraft.dreamland.expansion.registry.ExParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Leaves of the golden trees in the Midas Caves: motes of gold drift out of them. */
public class GildedLeavesBlock extends LeavesBlock {

	public GildedLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		super.animateTick(state, level, pos, random);
		if (random.nextInt(14) == 0 && level.getBlockState(pos.below()).isAir()) {
			level.addParticle(ExParticles.GOLDEN_MOTE.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0, -0.01, 0);
		}
	}
}
