package com.github.dragoni7.dreamland.core.registry;

import com.github.dragoni7.dreamland.Dreamland;
import com.github.dragoni7.dreamland.util.DreamlandLoc;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class DreamlandSoundEvents {

	public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Dreamland.MODID);
	
	public static final RegistryObject<SoundEvent> HIVE_BLOCK_BREAK = register("hive_block_break");
	public static final RegistryObject<SoundEvent> HIVE_BLOCK_STEP = register("hive_block_step");
	public static final RegistryObject<SoundEvent> HIVE_JELLY_BREAK = register("hive_jelly_break");
	public static final RegistryObject<SoundEvent> HIVE_JELLY_STEP = register("hive_jelly_step");
	public static final RegistryObject<SoundEvent> LARVA_AMBIENT = register("larva_ambient");
	public static final RegistryObject<SoundEvent> LARVA_HIT = register("larva_hit");
	public static final RegistryObject<SoundEvent> LARVA_DIE = register("larva_die");
	// 1.3.1: events for the mobs that used vanilla events directly, so resource packs and add-ons can give them their
	// own voices without touching the vanilla mobs. Defaults in sounds.json reproduce the 1.2.0.6 sounds exactly.
	public static final RegistryObject<SoundEvent> OOZE_AMBIENT = register("entity.ooze.ambient");
	public static final RegistryObject<SoundEvent> OOZE_HURT = register("entity.ooze.hurt");
	public static final RegistryObject<SoundEvent> OOZE_DEATH = register("entity.ooze.death");
	public static final RegistryObject<SoundEvent> BUMBLE_BEAST_AMBIENT = register("entity.bumble_beast.ambient");
	public static final RegistryObject<SoundEvent> BUMBLE_BEAST_HURT = register("entity.bumble_beast.hurt");
	public static final RegistryObject<SoundEvent> BUMBLE_BEAST_DEATH = register("entity.bumble_beast.death");
	public static final RegistryObject<SoundEvent> OPAL_SHELL_STEP = register("entity.opal_shell.step");
	public static final RegistryObject<SoundEvent> OPAL_SHELL_HURT = register("entity.opal_shell.hurt");
	public static final RegistryObject<SoundEvent> OPAL_SHELL_DEATH = register("entity.opal_shell.death");
	
	private static RegistryObject<SoundEvent> register(String name) {
		return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(DreamlandLoc.createLoc(name)));
	}
}
