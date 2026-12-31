package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Sound events; their sounds are vanilla recordings re-pitched and layered in assets/dreamland_expansion/sounds.json. */
public final class ExSounds {

	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DreamlandExpansion.MODID);

	// biome soundscapes (#5)
	public static final RegistryObject<SoundEvent> TOXIC_JUNGLE_LOOP = reg("ambient.toxic_jungle.loop");
	public static final RegistryObject<SoundEvent> TOXIC_JUNGLE_ADDITIONS = reg("ambient.toxic_jungle.additions");
	public static final RegistryObject<SoundEvent> TOXIC_JUNGLE_MOOD = reg("ambient.toxic_jungle.mood");
	public static final RegistryObject<SoundEvent> JEWELED_FOREST_LOOP = reg("ambient.jeweled_forest.loop");
	public static final RegistryObject<SoundEvent> JEWELED_FOREST_ADDITIONS = reg("ambient.jeweled_forest.additions");
	public static final RegistryObject<SoundEvent> TAR_DELTAS_LOOP = reg("ambient.tar_deltas.loop");
	public static final RegistryObject<SoundEvent> TAR_DELTAS_ADDITIONS = reg("ambient.tar_deltas.additions");
	public static final RegistryObject<SoundEvent> TAR_DELTAS_MOOD = reg("ambient.tar_deltas.mood");
	public static final RegistryObject<SoundEvent> HIVE_LOOP = reg("ambient.hive.loop");
	public static final RegistryObject<SoundEvent> HIVE_ADDITIONS = reg("ambient.hive.additions");
	public static final RegistryObject<SoundEvent> HIVE_MOOD = reg("ambient.hive.mood");
	public static final RegistryObject<SoundEvent> MIDAS_CAVES_LOOP = reg("ambient.midas_caves.loop");
	public static final RegistryObject<SoundEvent> MIDAS_CAVES_ADDITIONS = reg("ambient.midas_caves.additions");
	public static final RegistryObject<SoundEvent> MIDAS_CAVES_MOOD = reg("ambient.midas_caves.mood");

	// the Shade (#1)
	public static final RegistryObject<SoundEvent> SHADE_AMBIENT = reg("entity.shade.ambient");
	public static final RegistryObject<SoundEvent> SHADE_HURT = reg("entity.shade.hurt");
	public static final RegistryObject<SoundEvent> SHADE_DEATH = reg("entity.shade.death");
	public static final RegistryObject<SoundEvent> SHADE_HISS = reg("entity.shade.hiss");
	public static final RegistryObject<SoundEvent> SHADE_INHALE = reg("entity.shade.inhale");
	public static final RegistryObject<SoundEvent> SHADE_STEP = reg("entity.shade.step");
	public static final RegistryObject<SoundEvent> SHADE_FADE = reg("entity.shade.fade");

	// native creatures (#19)
	public static final RegistryObject<SoundEvent> OPAL_SHELL_AMBIENT = reg("entity.opal_shell.ambient");
	public static final RegistryObject<SoundEvent> OPAL_SHELL_GRAZE = reg("entity.opal_shell.graze");
	public static final RegistryObject<SoundEvent> BUMBLE_BEAST_POLLINATE = reg("entity.bumble_beast.pollinate");
	public static final RegistryObject<SoundEvent> OOZE_SWALLOW = reg("entity.ooze.swallow");
	public static final RegistryObject<SoundEvent> LARVA_TEND = reg("entity.larva.tend");

	// blocks and items
	public static final RegistryObject<SoundEvent> NEST_CRACK = reg("block.ancient_nest.crack");
	public static final RegistryObject<SoundEvent> NEST_HATCH = reg("block.ancient_nest.hatch");
	public static final RegistryObject<SoundEvent> AVARISHROOM_FEED = reg("block.avarishroom.feed");
	public static final RegistryObject<SoundEvent> AVARISHROOM_FRUIT = reg("block.avarishroom.fruit");
	public static final RegistryObject<SoundEvent> PURITY_WARD_HUM = reg("block.purity_ward.hum");
	public static final RegistryObject<SoundEvent> SPORE_PUFF_BURST = reg("block.spore_puff.burst");
	public static final RegistryObject<SoundEvent> ROYAL_JELLY_FILL = reg("block.royal_jelly_cell.fill");
	public static final RegistryObject<SoundEvent> SMOKER_PUFF = reg("item.hive_smoker.puff");
	public static final RegistryObject<SoundEvent> CLEANSE = reg("item.purified_dust.cleanse");
	public static final RegistryObject<SoundEvent> MOLD_CULTURE_APPLY = reg("item.mold_culture.apply");
	public static final RegistryObject<SoundEvent> SPORE_METER_READ = reg("item.spore_meter.read");
	public static final RegistryObject<SoundEvent> SYMBIOTE_FEED = reg("item.larva_symbiote.feed");

	// the creatures and vents of 2.0 (looked up by name: Kind, WildAnimal.sound)
	static {
		for (String s : new String[] { "entity.moldmane.ambient", "entity.moldmane.hurt", "entity.moldmane.death", "entity.stiltwalker.ambient", "entity.stiltwalker.hurt", "entity.stiltwalker.death", "entity.glasswing.hurt", "entity.glasswing.death", "entity.gemfowl.ambient", "entity.gemfowl.hurt", "entity.gemfowl.death", "entity.mirehorn.ambient", "entity.mirehorn.hurt", "entity.mirehorn.death", "entity.bonepicker.ambient", "entity.bonepicker.hurt", "entity.bonepicker.death", "entity.hive_drone.ambient", "entity.hive_drone.hurt", "entity.hive_drone.death", "entity.jellypot.ambient", "entity.jellypot.hurt", "entity.jellypot.death", "entity.hive_queen.ambient", "entity.hive_queen.hurt", "entity.hive_queen.death", "entity.gildcrab.ambient", "entity.gildcrab.hurt", "entity.gildcrab.death", "entity.gilt_lion.ambient", "entity.gilt_lion.hurt", "entity.gilt_lion.death", "entity.stiltwalker.flare", "entity.gemfowl.display", "entity.hive_queen.call", "entity.gilt_lion.wake",
				// 2.1
				"entity.dawnhart.ambient", "entity.dawnhart.hurt", "entity.dawnhart.death", "entity.flurry.ambient", "entity.flurry.hurt", "entity.flurry.death", "entity.moonbell.ambient", "entity.moonbell.hurt", "entity.moonbell.death", "entity.pearlmaw.ambient", "entity.pearlmaw.hurt", "entity.pearlmaw.death", "entity.silkfin.ambient", "entity.silkfin.hurt", "entity.silkfin.death",
				"entity.dawnhart.dawn", "entity.flurry.sneeze", "entity.moonbell.bounce", "entity.pearlmaw.shut", "entity.pearlmaw.open", "entity.silkfin.dance",
				"ambient.dawnic_frostfield.loop", "ambient.dawnic_frostfield.additions", "ambient.lucid_reef.loop", "ambient.lucid_reef.additions", "ambient.lucid_reef.mood" }) {
			reg(s);
		}
	}
	public static final RegistryObject<SoundEvent> HORN = reg("item.mirehorn_horn.blow");
	public static final RegistryObject<SoundEvent> VENT_BLOW = reg("block.spore_vent.blow");
	public static final RegistryObject<SoundEvent> VENT_BUBBLE = reg("block.spore_vent.bubble");

	private static RegistryObject<SoundEvent> reg(String name) {
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(DreamlandExpansion.id(name)));
	}

	private ExSounds() {
	}
}
