package agentcraft.dreamland.expansion.content.realm;

import java.util.function.Supplier;

import agentcraft.dreamland.expansion.registry.ExParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Water far below freezing that will not freeze. Whoever stays in it does: as in powder snow, leather keeps the cold out. */
public class FrostWaterBlock extends LiquidBlock {

	public FrostWaterBlock(Supplier<? extends FlowingFluid> fluid, Properties properties) {
		super(fluid, properties);
	}

	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (entity.getY() < pos.getY() + state.getFluidState().getHeight(level, pos)) {
			entity.setIsInPowderSnow(true);
		}
		super.entityInside(state, level, pos, entity);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(9) == 0 && level.getBlockState(pos.above()).isAir()) {
			level.addParticle(ExParticles.DIAMOND_DUST.get(), pos.getX() + random.nextDouble(), pos.getY() + 1.0, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
		}
	}
}