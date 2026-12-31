package agentcraft.dreamland.expansion.content.realm;

import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExRealms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A flower of hoarfrost with a light in its middle. Grows on snow, frost, froststone, ice and any soil.
 * Snow never falls into the cell of a plant, so every one of them would stand in a pit of its own; `snowy` lays the missing layer round its foot.
 */
public class FrostFlowerBlock extends FlowerBlock {

	public static final BooleanProperty SNOWY = BlockStateProperties.SNOWY;

	public FrostFlowerBlock(Properties properties) {
		super(() -> MobEffects.FIRE_RESISTANCE, 8, properties);
		registerDefaultState(defaultBlockState().setValue(SNOWY, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SNOWY);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return settled(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
		return follow(super.updateShape(state, side, other, level, pos, otherPos), side, level, pos);
	}

	/** The plant as it stands at pos: in snow when it takes the place of a layer or has one beside it. */
	public static BlockState settled(BlockState plant, LevelReader level, BlockPos pos) {
		return plant == null ? null : plant.setValue(SNOWY, level.getBlockState(pos).is(Blocks.SNOW) || snowRound(level, pos));
	}

	/** For the land while it is made: the snow comes last there, so ask whether it will reach this spot. */
	public static BlockState awaiting(BlockState plant, WorldGenLevel level, BlockPos pos) {
		return plant.setValue(SNOWY, !level.getBlockState(pos.below()).is(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON)
				&& level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY() && level.getBiome(pos).value().coldEnoughToSnow(pos));
	}

	static BlockState follow(BlockState state, Direction side, LevelReader level, BlockPos pos) {
		return side.getAxis().isHorizontal() && state.hasProperty(SNOWY) ? state.setValue(SNOWY, snowRound(level, pos)) : state;
	}

	/** Snow beside the plant, or beside a snowy plant next to it (two plants alone never keep each other snowy). Not where the ground carries no snow. */
	private static boolean snowRound(LevelReader level, BlockPos pos) {
		if (level.getBlockState(pos.below()).is(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON)) {
			return false;
		}
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockState n = level.getBlockState(pos.relative(d));
			if (snow(n) || (n.getBlock() instanceof FrostFlowerBlock || n.getBlock() instanceof RimeGrassBlock) && n.getValue(SNOWY) && snowBeside(level, pos.relative(d))) {
				return true;
			}
		}
		return false;
	}

	private static boolean snowBeside(LevelReader level, BlockPos pos) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (snow(level.getBlockState(pos.relative(d)))) {
				return true;
			}
		}
		return false;
	}

	private static boolean snow(BlockState state) {
		return state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK);
	}

	@Override
	protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
		return cold(ground);
	}

	/** What the plants of the Frostfield grow on. */
	public static boolean cold(BlockState ground) {
		return ground.is(BlockTags.DIRT) || ground.is(Blocks.SNOW_BLOCK) || ground.is(BlockTags.ICE) || ground.is(ExRealms.FROST.get()) || ground.is(ExRealms.FROSTSTONE.get())
				|| ground.is(ExRealms.PERMAFROST.get()) || ground.is(ExRealms.DAWN_ICE.get());
	}

	/** BushBlock asks the ground through canSustainPlant when it is Forge's default soil logic; the answer here is ours alone. */
	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return stands(level, pos);
	}

	static boolean stands(LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return cold(below) && (below.isFaceSturdy(level, pos.below(), Direction.UP) || below.is(ExRealms.DAWN_ICE.get()));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(12) == 0) {
			level.addParticle(ExParticles.DIAMOND_DUST.get(), pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.7, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.012, 0);
		}
	}
}