package agentcraft.dreamland.expansion.content.scenery;

import agentcraft.dreamland.expansion.registry.ExParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Blossoming crowns of the weeping plums: petals fall all day. */
public class BlossomLeavesBlock extends LeavesBlock {

	public BlossomLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		super.animateTick(state, level, pos, random);
		if (random.nextInt(9) == 0 && !level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())) {
			level.addParticle(ExParticles.PLUM_PETAL.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
		}
	}
}
