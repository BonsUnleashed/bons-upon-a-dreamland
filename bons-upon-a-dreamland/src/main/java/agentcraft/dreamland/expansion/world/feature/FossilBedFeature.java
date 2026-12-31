package agentcraft.dreamland.expansion.world.feature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Fossil bed (#17): a patch of tar-stained ground where bones break the surface. Under and among them lies
 * suspicious tar mud to brush (loot table dreamland_expansion:archaeology/tar_pit); now and then a fossilized egg.
 */
public class FossilBedFeature extends Feature<NoneFeatureConfiguration> {

	public static final ResourceLocation LOOT = DreamlandExpansion.id("archaeology/tar_pit");

	public FossilBedFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();
		int r = 3 + random.nextInt(3);
		BlockState mud = DreamlandBlocks.TAR_MUD.block().get().defaultBlockState();
		BlockState packed = DreamlandBlocks.PACKED_TAR_MUD.block().get().defaultBlockState();
		BlockState sus = ExBlocks.SUSPICIOUS_TAR_MUD.get().defaultBlockState();
		BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
		int placed = 0;
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (dx * dx + dz * dz > r * r + random.nextInt(3)) {
					continue;
				}
				int y = FeatureUtil.ground(level, origin.getX() + dx, origin.getZ() + dz);
				if (y == Integer.MIN_VALUE) {
					continue;
				}
				BlockPos top = new BlockPos(origin.getX() + dx, y - 1, origin.getZ() + dz);
				if (!FeatureUtil.canWrite(level, top)) {
					continue;
				}
				FeatureUtil.set(level, top, random.nextInt(3) == 0 ? packed : mud);
				for (int down = 1; down <= 2; down++) {
					BlockPos p = top.below(down);
					if (random.nextInt(4) == 0) {
						FeatureUtil.set(level, p, sus);
						if (level.getBlockEntity(p) instanceof BrushableBlockEntity brushable) {
							brushable.setLootTable(LOOT, random.nextLong());
						}
						placed++;
					} else if (random.nextInt(3) == 0) {
						FeatureUtil.set(level, p, mud);
					}
				}
				if (random.nextInt(7) == 0) {
					// a bone breaking the surface, lying along a random axis
					Direction.Axis axis = Direction.Axis.values()[random.nextInt(3)];
					FeatureUtil.set(level, top, bone.setValue(RotatedPillarBlock.AXIS, axis));
					if (axis == Direction.Axis.Y && random.nextBoolean()) {
						FeatureUtil.setIfSoft(level, top.above(), bone.setValue(RotatedPillarBlock.AXIS, axis));
					}
				} else if (random.nextInt(5) == 0) {
					FeatureUtil.set(level, top, sus);
					if (level.getBlockEntity(top) instanceof BrushableBlockEntity brushable) {
						brushable.setLootTable(LOOT, random.nextLong());
					}
					placed++;
				} else if (random.nextInt(40) == 0) {
					FeatureUtil.set(level, top, DreamlandBlocks.FOSSILIZED_EGG.block().get().defaultBlockState());
				}
			}
		}
		return placed > 0;
	}
}
