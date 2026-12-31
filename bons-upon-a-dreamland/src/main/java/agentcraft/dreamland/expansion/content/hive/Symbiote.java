package agentcraft.dreamland.expansion.content.hive;

import com.github.dragoni7.dreamland.core.registry.DreamlandItems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Larva Symbiote levels (#20), stored on the helmet: 0 = as Dreamland made it, 1 = hive sight (night vision inside the
 * Hive), 2 = hive kin (larvae are never antagonized by the wearer), 3 = brood call (two stronger larvae answer a hit).
 * Each level costs one royal jelly, clicked onto the helmet in the inventory.
 */
public final class Symbiote {

	public static final int MAX_LEVEL = 3;
	private static final String TAG = "DreamlandExpansion";
	private static final String LEVEL = "SymbioteLevel";

	public static boolean isSymbiote(ItemStack stack) {
		return !stack.isEmpty() && stack.is(DreamlandItems.LARVA_HELMET.get());
	}

	public static int level(ItemStack stack) {
		CompoundTag tag = stack.getTagElement(TAG);
		return tag == null ? 0 : Math.min(MAX_LEVEL, tag.getInt(LEVEL));
	}

	public static void setLevel(ItemStack stack, int level) {
		stack.getOrCreateTagElement(TAG).putInt(LEVEL, Math.max(0, Math.min(MAX_LEVEL, level)));
	}

	/** Level of the symbiote the entity wears, or -1 without one. */
	public static int worn(LivingEntity entity) {
		ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
		return isSymbiote(head) ? level(head) : -1;
	}

	private Symbiote() {
	}
}
