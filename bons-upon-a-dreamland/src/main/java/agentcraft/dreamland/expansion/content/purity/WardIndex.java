package agentcraft.dreamland.expansion.content.purity;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Where the Purity Wards of a level stand (#18), saved with the level, so the mold-spread guard and the clean-air check
 * are a few distance tests instead of a block search. A ward that is gone (exploded, replaced) drops out the next time
 * a check meets it in a loaded chunk.
 */
public final class WardIndex extends SavedData {

	private static final String NAME = "dreamland_expansion_wards";
	private final LongOpenHashSet wards = new LongOpenHashSet();

	public static WardIndex get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(WardIndex::load, WardIndex::new, NAME);
	}

	private static WardIndex load(CompoundTag tag) {
		WardIndex index = new WardIndex();
		for (long pos : tag.getLongArray("Wards")) {
			index.wards.add(pos);
		}
		return index;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag.put("Wards", new LongArrayTag(wards.toLongArray()));
		return tag;
	}

	public void add(BlockPos pos) {
		if (wards.add(pos.asLong())) {
			setDirty();
		}
	}

	public void remove(BlockPos pos) {
		if (wards.remove(pos.asLong())) {
			setDirty();
		}
	}

	public int size() {
		return wards.size();
	}

	/** True when a live ward within the configured radius covers the position. */
	public boolean protects(LevelAccessor level, BlockPos pos) {
		if (wards.isEmpty()) {
			return false;
		}
		long r = ExConfig.WARD_RADIUS.get();
		long r2 = r * r;
		long stale = Long.MIN_VALUE;
		boolean covered = false;
		for (long packed : wards) {
			int x = BlockPos.getX(packed), y = BlockPos.getY(packed), z = BlockPos.getZ(packed);
			long dx = x - pos.getX(), dy = y - pos.getY(), dz = z - pos.getZ();
			if (dx * dx + dy * dy + dz * dz <= r2) {
				BlockPos ward = BlockPos.of(packed);
				if (level.hasChunkAt(ward) && !level.getBlockState(ward).is(ExBlocks.PURITY_WARD.get())) {
					stale = packed;
					continue;
				}
				covered = true;
				break;
			}
		}
		if (stale != Long.MIN_VALUE) {
			wards.remove(stale);
			setDirty();
		}
		return covered;
	}

	public static boolean protectsAt(LevelAccessor level, BlockPos pos) {
		ServerLevel server = level instanceof ServerLevel s ? s : null;
		if (server == null && level instanceof net.minecraft.world.level.WorldGenLevel gen) {
			server = gen.getLevel();
		}
		return server != null && get(server).protects(level, pos);
	}
}
