package agentcraft.dreamland.expansion.world;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.registry.ExWorld;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.BiomeSpecialEffectsBuilder;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

/**
 * Sets the special effects (ambient loop, random additions, mood, music, ambient particle, grass colour) of the listed
 * biomes (#5, #8; grass colour 1.0.1). Dreamland's biomes only carried vanilla's cave mood sound; this fills in a
 * soundscape without touching their files. data/dreamland_expansion/forge/biome_modifier/*.json, type
 * dreamland_expansion:biome_effects. The biome registry is synced, so a dedicated server's values reach the clients.
 */
public record BiomeEffectsModifier(HolderSet<Biome> biomes, Optional<Holder<SoundEvent>> ambientLoop, Optional<AmbientAdditionsSettings> additions,
		Optional<AmbientMoodSettings> mood, Optional<Music> music, Optional<AmbientParticleSettings> particle, Optional<Integer> grassColor, Optional<Float> creatureChance)
		implements BiomeModifier {

	public static final Codec<BiomeEffectsModifier> CODEC = RecordCodecBuilder.create(i -> i.group(
			Biome.LIST_CODEC.fieldOf("biomes").forGetter(BiomeEffectsModifier::biomes),
			SoundEvent.CODEC.optionalFieldOf("ambient_loop").forGetter(BiomeEffectsModifier::ambientLoop),
			AmbientAdditionsSettings.CODEC.optionalFieldOf("additions").forGetter(BiomeEffectsModifier::additions),
			AmbientMoodSettings.CODEC.optionalFieldOf("mood").forGetter(BiomeEffectsModifier::mood),
			Music.CODEC.optionalFieldOf("music").forGetter(BiomeEffectsModifier::music),
			AmbientParticleSettings.CODEC.optionalFieldOf("particle").forGetter(BiomeEffectsModifier::particle),
			// same field and codec as the biome json's own grass_color (an RGB int)
			Codec.INT.optionalFieldOf("grass_color").forGetter(BiomeEffectsModifier::grassColor),
			// how often a new chunk gets a group of animals (vanilla 0.1); never lowers what another mod set
			Codec.floatRange(0F, 0.9F).optionalFieldOf("creature_chance").forGetter(BiomeEffectsModifier::creatureChance)).apply(i, BiomeEffectsModifier::new));

	@Override
	public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase != Phase.MODIFY || !biomes.contains(biome)) {
			return;
		}
		BiomeSpecialEffectsBuilder effects = builder.getSpecialEffects();
		ambientLoop.ifPresent(effects::ambientLoopSound);
		additions.ifPresent(effects::ambientAdditionsSound);
		mood.ifPresent(effects::ambientMoodSound);
		music.ifPresent(effects::backgroundMusic);
		particle.ifPresent(effects::ambientParticle);
		grassColor.ifPresent(effects::grassColorOverride);
		creatureChance.ifPresent(c -> builder.getMobSpawnSettings().creatureGenerationProbability(Math.max(c, builder.getMobSpawnSettings().getProbability())));
	}

	@Override
	public Codec<? extends BiomeModifier> codec() {
		return ExWorld.BIOME_EFFECTS.get();
	}
}
