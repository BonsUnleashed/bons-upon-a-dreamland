package com.github.dragoni7.dreamland.common.blocks;

import com.github.dragoni7.dreamland.common.blocks.tiles.AncientEggTile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AncientEggBlock extends Block implements EntityBlock {

	// 1.3.1: the egg's own outline (lower 13x11x13 shell + upper 11x5x11 cap), matching geo/ancient_egg.geo.json.
	private static final VoxelShape SHAPE = Shapes.or(Block.box(1.5D, 0.0D, 1.5D, 14.5D, 11.0D, 14.5D), Block.box(2.5D, 11.0D, 2.5D, 13.5D, 16.0D, 13.5D));

	public AncientEggBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AncientEggTile(pos, state);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
