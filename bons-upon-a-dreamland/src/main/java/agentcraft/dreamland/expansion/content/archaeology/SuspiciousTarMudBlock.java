package agentcraft.dreamland.expansion.content.archaeology;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Suspicious Tar Mud (#17): brushable like suspicious gravel (four dusting stages, the find slides out), with its own
 * block entity type. Unlike sand and gravel it is mud and does not fall.
 */
public class SuspiciousTarMudBlock extends BrushableBlock {

	public SuspiciousTarMudBlock(Supplier<Block> turnsInto, Properties properties, SoundEvent brushSound, SoundEvent completedSound) {
		super(turnsInto.get(), properties, brushSound, completedSound);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TarBrushableBlockEntity(pos, state);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getBlockEntity(pos) instanceof BrushableBlockEntity brushable) {
			brushable.checkReset();
		}
	}
}
