package agentcraft.dreamland.expansion.content.archaeology;

import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Vanilla's brushable block entity, saved under this mod's type (1.20.1's brushable type only lists sand and gravel). */
public class TarBrushableBlockEntity extends BrushableBlockEntity {

	public TarBrushableBlockEntity(BlockPos pos, BlockState state) {
		super(pos, state);
	}

	@Override
	public BlockEntityType<?> getType() {
		return ExBlockEntities.BRUSHABLE.get();
	}
}
