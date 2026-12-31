package agentcraft.dreamland.expansion.content.wood;

import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Signs and hanging signs for the three Dreamland woods (#24), with their own block entity types. */
public final class ExSigns {

	public static final class Standing extends StandingSignBlock {
		public Standing(Properties properties, WoodType type) {
			super(properties, type);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new SignEntity(pos, state);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
			return createTickerHelper(type, ExBlockEntities.SIGN.get(), SignBlockEntity::tick);
		}
	}

	public static final class Wall extends WallSignBlock {
		public Wall(Properties properties, WoodType type) {
			super(properties, type);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new SignEntity(pos, state);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
			return createTickerHelper(type, ExBlockEntities.SIGN.get(), SignBlockEntity::tick);
		}
	}

	public static final class Ceiling extends CeilingHangingSignBlock {
		public Ceiling(Properties properties, WoodType type) {
			super(properties, type);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new HangingSignEntity(pos, state);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
			return createTickerHelper(type, ExBlockEntities.HANGING_SIGN.get(), SignBlockEntity::tick);
		}
	}

	public static final class WallHanging extends WallHangingSignBlock {
		public WallHanging(Properties properties, WoodType type) {
			super(properties, type);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new HangingSignEntity(pos, state);
		}

		@Override
		public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
			return createTickerHelper(type, ExBlockEntities.HANGING_SIGN.get(), SignBlockEntity::tick);
		}
	}

	public static final class SignEntity extends SignBlockEntity {
		public SignEntity(BlockPos pos, BlockState state) {
			super(ExBlockEntities.SIGN.get(), pos, state);
		}
	}

	/** HangingSignBlockEntity has no type parameter in 1.20.1; the type is reported through getType(). */
	public static final class HangingSignEntity extends HangingSignBlockEntity {
		public HangingSignEntity(BlockPos pos, BlockState state) {
			super(pos, state);
		}

		@Override
		public BlockEntityType<?> getType() {
			return ExBlockEntities.HANGING_SIGN.get();
		}
	}

	private ExSigns() {
	}
}
