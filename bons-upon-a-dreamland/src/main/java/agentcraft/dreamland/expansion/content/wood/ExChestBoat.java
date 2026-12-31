package agentcraft.dreamland.expansion.content.wood;

import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExEntities;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** Chest boat of a Dreamland wood (#24). */
public class ExChestBoat extends ChestBoat {

	private static final EntityDataAccessor<Integer> WOOD = SynchedEntityData.defineId(ExChestBoat.class, EntityDataSerializers.INT);

	public ExChestBoat(EntityType<? extends Boat> type, Level level) {
		super(type, level);
	}

	public ExChestBoat(Level level, double x, double y, double z, int wood) {
		this(ExEntities.CHEST_BOAT.get(), level);
		this.setPos(x, y, z);
		this.xo = x;
		this.yo = y;
		this.zo = z;
		this.setWood(wood);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(WOOD, 0);
	}

	public int getWood() {
		return Math.floorMod(this.entityData.get(WOOD), ExBlocks.WOOD_NAMES.length);
	}

	public void setWood(int wood) {
		this.entityData.set(WOOD, wood);
		this.setVariant(ExBoat.CLOSEST_VANILLA[Math.floorMod(wood, ExBoat.CLOSEST_VANILLA.length)]);
	}

	@Override
	public Item getDropItem() {
		return ExItems.CHEST_BOAT[getWood()].get();
	}

	/** Fall-smashed chest boats drop their own planks too (see ExBoat). */
	@Override
	public ItemEntity spawnAtLocation(ItemLike item, int offset) {
		return super.spawnAtLocation(ExBoat.planks(item, getVariant(), getWood()), offset);
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putString("DreamlandWood", ExBlocks.WOOD_NAMES[getWood()]);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setWood(ExBoat.woodIndex(tag.getString("DreamlandWood")));
	}
}
