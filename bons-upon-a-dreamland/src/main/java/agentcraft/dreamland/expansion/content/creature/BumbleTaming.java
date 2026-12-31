package agentcraft.dreamland.expansion.content.creature;

import java.util.UUID;

import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * Tame Bumble Beasts (#19). Bumble Beasts are not TamableAnimals, so the owner and the stay flag live in the entity's
 * Forge persistent data ("ForgeData"), which is saved with the entity.
 */
public final class BumbleTaming {

	private static final String OWNER = "DreamlandExpansionOwner";
	private static final String STAY = "DreamlandExpansionStay";

	public static boolean isTame(Entity entity) {
		return entity instanceof BumbleBeastEntity && entity.getPersistentData().hasUUID(OWNER);
	}

	public static UUID owner(Entity entity) {
		CompoundTag data = entity.getPersistentData();
		return data.hasUUID(OWNER) ? data.getUUID(OWNER) : null;
	}

	public static boolean isOwnedBy(Entity entity, UUID player) {
		UUID owner = isTame(entity) ? owner(entity) : null;
		return owner != null && owner.equals(player);
	}

	public static Player ownerPlayer(Mob beast) {
		UUID owner = owner(beast);
		return owner == null ? null : beast.level().getPlayerByUUID(owner);
	}

	public static void tame(Entity entity, UUID player) {
		if (entity instanceof BumbleBeastEntity beast) {
			beast.getPersistentData().putUUID(OWNER, player);
			beast.setPersistenceRequired();
			beast.stopBeingAngry();
			beast.setTarget(null);
		}
	}

	public static boolean isStaying(Entity entity) {
		return entity.getPersistentData().getBoolean(STAY);
	}

	public static void setStaying(Entity entity, boolean stay) {
		entity.getPersistentData().putBoolean(STAY, stay);
	}

	private BumbleTaming() {
	}
}
