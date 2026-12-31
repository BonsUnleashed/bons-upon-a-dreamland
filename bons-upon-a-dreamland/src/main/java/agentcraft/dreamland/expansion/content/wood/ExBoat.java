package agentcraft.dreamland.expansion.content.wood;

import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExEntities;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/** Boat of a Dreamland wood (#24). The wood index selects the item, texture and model; physics are vanilla. */
public class ExBoat extends Boat {

	private static final EntityDataAccessor<Integer> WOOD = SynchedEntityData.defineId(ExBoat.class, EntityDataSerializers.INT);
	/** Vanilla variant used only where vanilla code asks for planks (a boat smashed by a fall). */
	static final Boat.Type[] CLOSEST_VANILLA = { Boat.Type.DARK_OAK, Boat.Type.BIRCH, Boat.Type.MANGROVE };

	public ExBoat(EntityType<? extends Boat> type, Level level) {
		super(type, level);
	}

	public ExBoat(Level level, double x, double y, double z, int wood) {
		this(ExEntities.BOAT.get(), level);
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
		this.setVariant(CLOSEST_VANILLA[Math.floorMod(wood, CLOSEST_VANILLA.length)]);
	}

	@Override
	public Item getDropItem() {
		return ExItems.BOAT[getWood()].get();
	}

	/** A boat smashed by a fall drops its variant's planks: swap the stand-in vanilla planks for the Dreamland ones. */
	@Override
	public ItemEntity spawnAtLocation(ItemLike item, int offset) {
		return super.spawnAtLocation(planks(item, getVariant(), getWood()), offset);
	}

	static ItemLike planks(ItemLike item, Boat.Type variant, int wood) {
		if (item != null && item.asItem() == variant.getPlanks().asItem()) {
			Item own = ForgeRegistries.ITEMS.getValue(new ResourceLocation("dreamland", ExBlocks.WOOD_NAMES[wood] + "_planks"));
			if (own != null && own != Items.AIR) {
				return own;
			}
		}
		return item;
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putString("DreamlandWood", ExBlocks.WOOD_NAMES[getWood()]);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setWood(woodIndex(tag.getString("DreamlandWood")));
	}

	static int woodIndex(String name) {
		for (int i = 0; i < ExBlocks.WOOD_NAMES.length; i++) {
			if (ExBlocks.WOOD_NAMES[i].equals(name)) {
				return i;
			}
		}
		return 0;
	}
}
