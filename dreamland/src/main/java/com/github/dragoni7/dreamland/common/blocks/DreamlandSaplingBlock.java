package com.github.dragoni7.dreamland.common.blocks;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.Event;

public class DreamlandSaplingBlock extends SaplingBlock {

	private final Feature<NoneFeatureConfiguration> tree;

	public DreamlandSaplingBlock(Feature<NoneFeatureConfiguration> tree, BlockBehaviour.Properties properties) {
		super(null, properties);
		this.tree = tree;
	}

	@Override
	public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource rand) {

		if (state.getValue(STAGE) == 0) {
			level.setBlock(pos, state.cycle(STAGE), UPDATE_NONE);
		}
		else {
			if (net.minecraftforge.event.ForgeEventFactory.blockGrowFeature(level, rand, pos, null).getResult() == Event.Result.DENY) {
				return;
			}

			tree.place(new FeaturePlaceContext<>(Optional.empty(), level, level.getChunkSource().getGenerator(), rand, pos, NoneFeatureConfiguration.INSTANCE));
		}
	}

}
