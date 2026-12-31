package agentcraft.dreamland.expansion.content.plant;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.OakTreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/** A sapling of one of this mod's own trees: grows into the same shape that world generation builds, but takes nothing away from what stands around it. */
public class DreamSaplingBlock extends SaplingBlock {

	@FunctionalInterface
	public interface Tree {
		/** Builds the tree with its foot at `at`, or does nothing and answers false when there is no room. */
		boolean grow(WorldGenLevel level, RandomSource random, BlockPos at);
	}

	private final Tree tree;
	private final Predicate<BlockState> soil;
	private final boolean dark;

	/** soil: besides dirt and farmland. dark: grows without light, for the trees of the caves. */
	public DreamSaplingBlock(Tree tree, Predicate<BlockState> soil, boolean dark, Properties properties) {
		super(new OakTreeGrower(), properties);                                                      // never asked: advanceTree is ours
		this.tree = tree;
		this.soil = soil;
		this.dark = dark;
	}

	@Override
	protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
		return ground.is(BlockTags.DIRT) || super.mayPlaceOn(ground, level, pos) || soil.test(ground);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return mayPlaceOn(below, level, pos.below()) && below.isFaceSturdy(level, pos.below(), Direction.UP) || super.canSurvive(state, level, pos);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.isAreaLoaded(pos, 1)) {
			return;
		}
		if ((dark || level.getMaxLocalRawBrightness(pos.above()) >= 9) && random.nextInt(7) == 0) {
			advanceTree(level, pos, state, random);
		}
	}

	@Override
	public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
		if (state.getValue(STAGE) == 0) {
			level.setBlock(pos, state.cycle(STAGE), 4);
			return;
		}
		// flowers, crops and other saplings round about; tall grass may go, as with every tree
		Map<BlockPos, BlockState> garden = new HashMap<>();
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-9, -2, -9), pos.offset(9, 14, 9))) {
			BlockState s = level.getBlockState(p);
			if (s.getBlock() instanceof BushBlock && !s.canBeReplaced() && !p.equals(pos)) {
				garden.put(p.immutable(), s);
			}
		}
		level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), 4);
		if (!tree.grow(level, random, pos)) {
			level.setBlock(pos, state, 4);
			return;
		}
		garden.forEach((p, s) -> {
			if (level.getBlockState(p).getBlock() != s.getBlock()) {
				level.setBlock(p, s, 2 | 16);
			}
		});
	}
}
