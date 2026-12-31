package agentcraft.dreamland.expansion.content.creature;

import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Nothing spawns on top of the giant mushrooms of the Toxic Jungle (2.2.1), whatever mod it comes from: creatures stood
 * thirty blocks up on the caps and could not get down. The caps are made of the same mold that covers the ground there,
 * so a spot counts as a cap when there is air or trunk under the mold. Spawners, eggs and commands are not affected.
 * Creatures that are born with new land would all land on the caps, the highest blocks there; they are set down on the
 * ground underneath instead (LandUnderCapsMixin), so that there are as many of them as before.
 */
public final class CapSpawns {
	/** The thickest cap is about 15 blocks deep at its rim. */
	private static final int DEEPEST = 20;
	/** More than the tallest trunk. */
	private static final int HIGHEST = 80;

	private CapSpawns() {
	}

	public static void onPlacement(MobSpawnEvent.SpawnPlacementCheck event) {
		MobSpawnType reason = event.getSpawnType();
		if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION && reason != MobSpawnType.PATROL && reason != MobSpawnType.REINFORCEMENT) {
			return;
		}
		if (onCap(event.getLevel(), event.getPos())) {
			event.setResult(Event.Result.DENY);
		}
	}

	/** Whether somebody standing at pos stands on the cap of a giant mushroom. */
	public static boolean onCap(BlockGetter level, BlockPos pos) {
		BlockPos.MutableBlockPos p = pos.mutable().move(Direction.DOWN);
		if (!isMold(level.getBlockState(p))) {
			return false;
		}
		for (int i = 0; i < DEEPEST; i++) {
			BlockState state = level.getBlockState(p.move(Direction.DOWN));
			if (!isMold(state)) {
				return state.getCollisionShape(level, p).isEmpty() || isTrunk(state);
			}
		}
		return false;
	}

	/** The first free spot on the ground under the cap that pos stands on; null when pos is on no cap, or a trunk or nothing is underneath. */
	@Nullable
	public static BlockPos groundUnder(BlockGetter level, BlockPos pos) {
		BlockPos at = pos;
		for (int caps = 0; caps < 4 && onCap(level, at); caps++) {
			BlockPos.MutableBlockPos p = at.mutable().move(Direction.DOWN);
			while (isMold(level.getBlockState(p))) {
				p.move(Direction.DOWN);
			}
			for (int i = 0; i < HIGHEST && level.getBlockState(p).getCollisionShape(level, p).isEmpty(); i++) {
				p.move(Direction.DOWN);
			}
			BlockState ground = level.getBlockState(p);
			if (isTrunk(ground) || ground.getCollisionShape(level, p).isEmpty()) {
				return null;
			}
			at = p.above().immutable();
		}
		return at == pos || onCap(level, at) ? null : at;
	}

	/**
	 * Where a creature of new land is set down when top is the highest spot of its column. On a cap: the ground underneath.
	 * When that is a trunk, or too low for the creature, the answer is a spot inside the cap: the game sees that nothing
	 * can stand there and tries a spot beside it. (A spot that is only too tight it would try four times and give up.)
	 */
	public static BlockPos landing(LevelReader level, EntityType<?> type, BlockPos top) {
		if (!onCap(level, top)) {
			return top;
		}
		BlockPos ground = groundUnder(level, top);
		if (ground != null) {
			// the same place inside the chunk that the game is going to use
			double w = type.getWidth();
			int west = top.getX() & ~15, north = top.getZ() & ~15;
			double x = Mth.clamp(top.getX(), west + w, west + 16.0 - w), z = Mth.clamp(top.getZ(), north + w, north + 16.0 - w);
			if (level.noCollision(type.getAABB(x, ground.getY(), z))) {
				return ground;
			}
		}
		return top.below();
	}

	/** Whether a giant mushroom is the first thing above pos: shade, but still outdoors. */
	public static boolean underCap(BlockGetter level, BlockPos pos) {
		BlockPos.MutableBlockPos p = pos.mutable();
		for (int i = 0; i < HIGHEST; i++) {
			BlockState state = level.getBlockState(p.move(Direction.UP));
			if (!state.getCollisionShape(level, p).isEmpty()) {
				return isMold(state);
			}
		}
		return false;
	}

	private static boolean isMold(BlockState state) {
		return state.is(DreamlandBlocks.BLACK_MOLD.block().get()) || state.is(DreamlandBlocks.WHITE_MOLD.block().get());
	}

	/** Mold wood in every form: log, wood, stripped, glowing. */
	private static boolean isTrunk(BlockState state) {
		var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
		return id != null && id.getNamespace().equals("dreamland") && id.getPath().contains("mold_wood");
	}
}
