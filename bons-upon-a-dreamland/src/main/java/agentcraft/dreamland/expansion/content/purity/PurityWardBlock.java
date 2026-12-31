package agentcraft.dreamland.expansion.content.purity;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Purity Ward (#18): a pure-stone pedestal holding crystalized purity. Inside its radius (config, 12) mold blocks and
 * spore nodes do not spread, and the Toxic Jungle air counts as clean (healing works, spore nodes cause no Decay).
 */
public class PurityWardBlock extends Block {

	private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(4, 3, 4, 12, 9, 12), Block.box(5, 9, 5, 11, 15, 11));

	public PurityWardBlock(Properties properties) {
		super(properties);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
		super.onPlace(state, level, pos, old, moving);
		if (level instanceof ServerLevel server && !old.is(this)) {
			WardIndex.get(server).add(pos);
			server.playSound(null, pos, ExSounds.PURITY_WARD_HUM.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
		}
	}

	/**
	 * A ward that never saw onPlace (world generation, structure and editing tools) joins the index on its first random
	 * tick; landmark pieces also register theirs when they are placed (LandmarkPiece).
	 */
	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		WardIndex.get(level).add(pos);
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
		if (level instanceof ServerLevel server && !now.is(this)) {
			WardIndex.get(server).remove(pos);
		}
		super.onRemove(state, level, pos, now, moving);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		level.addParticle(ExParticles.PURITY_GLINT.get(), pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4, pos.getY() + 0.95,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
		if (random.nextInt(4) == 0) {
			// a slow ring at the edge of the protected radius
			float angle = random.nextFloat() * Mth.TWO_PI;
			int r = ExConfig.WARD_RADIUS.get();
			level.addParticle(ExParticles.PURITY_GLINT.get(), pos.getX() + 0.5 + Mth.cos(angle) * r, pos.getY() + 0.5 + random.nextDouble() * 2,
					pos.getZ() + 0.5 + Mth.sin(angle) * r, 0, 0.01, 0);
		}
	}
}
