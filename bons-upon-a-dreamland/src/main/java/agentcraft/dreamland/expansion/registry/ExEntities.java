package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.wild.Creatures;
import agentcraft.dreamland.expansion.wild.Glimmerfin;
import agentcraft.dreamland.expansion.wild.Kind;
import agentcraft.dreamland.expansion.wild.WildAnimal;
import agentcraft.dreamland.expansion.content.wood.ExBoat;
import agentcraft.dreamland.expansion.content.wood.ExChestBoat;
import agentcraft.dreamland.expansion.entity.shade.ShadeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExEntities {

	public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DreamlandExpansion.MODID);

	// 0.7 wide: Forge's pathfinding deadlocks for mob widths 0.75-1.0 in this pack (KNOWLEDGE 2026-10-06, Timbertail).
	public static final RegistryObject<EntityType<ShadeEntity>> SHADE = TYPES.register("shade",
			() -> EntityType.Builder.of(ShadeEntity::new, MobCategory.MONSTER).sized(0.7F, 1.25F).clientTrackingRange(10).build("shade"));
	public static final RegistryObject<EntityType<ExBoat>> BOAT = TYPES.register("boat",
			() -> EntityType.Builder.<ExBoat>of(ExBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("boat"));
	public static final RegistryObject<EntityType<ExChestBoat>> CHEST_BOAT = TYPES.register("chest_boat",
			() -> EntityType.Builder.<ExChestBoat>of(ExChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("chest_boat"));

	public static final RegistryObject<EntityType<Glimmerfin>> GLIMMERFIN = TYPES.register("glimmerfin",
			() -> EntityType.Builder.<Glimmerfin>of(Glimmerfin::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.4F).clientTrackingRange(4).build("glimmerfin"));

	/** The creatures of 2.0 and 2.1 (package wild). */
	private static final java.util.Map<Kind, RegistryObject<EntityType<WildAnimal>>> WILD = new java.util.EnumMap<>(Kind.class);
	static {
		for (Kind k : Kind.values()) {
			WILD.put(k, TYPES.register(k.id, () -> EntityType.Builder.<WildAnimal>of((t, l) -> Creatures.create(k, t, l), k.category())
					.sized(k.width, k.height).clientTrackingRange(k.width > 1.3F || k.sea() || k.mode == Kind.Mode.FLY && k.width >= 1F ? 12 : 8).build(k.id)));
		}
	}

	public static RegistryObject<EntityType<WildAnimal>> wild(Kind kind) {
		return WILD.get(kind);
	}

	public static void attributes(EntityAttributeCreationEvent event) {
		event.put(SHADE.get(), ShadeEntity.attributes().build());
		event.put(GLIMMERFIN.get(), Glimmerfin.attributes().build());
		for (Kind k : Kind.values()) {
			event.put(wild(k).get(), WildAnimal.attributes(k).build());
		}
	}

	public static void spawnPlacements(SpawnPlacementRegisterEvent event) {
		event.register(SHADE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ShadeEntity::checkShadeSpawnRules,
				SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(GLIMMERFIN.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Glimmerfin::spawnRule, SpawnPlacementRegisterEvent.Operation.REPLACE);
		for (Kind k : Kind.values()) {
			event.register(wild(k).get(), k.sea() ? SpawnPlacements.Type.IN_WATER : k.mode == Kind.Mode.GROUND ? SpawnPlacements.Type.ON_GROUND : SpawnPlacements.Type.NO_RESTRICTIONS,
					Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> WildAnimal.spawnRule(k, type, level, reason, pos, random),
					SpawnPlacementRegisterEvent.Operation.REPLACE);
		}
	}

	private ExEntities() {
	}
}
