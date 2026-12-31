package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Ambient and effect particles (#8). Textures: assets/dreamland_expansion/textures/particle, defined in particles/*.json. */
public final class ExParticles {

	public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, DreamlandExpansion.MODID);

	public static final RegistryObject<SimpleParticleType> DRIFTING_SPORE = TYPES.register("drifting_spore", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> SPORE_CLOUD = TYPES.register("spore_cloud", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> TAR_MIST = TYPES.register("tar_mist", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> GOLDEN_MOTE = TYPES.register("golden_mote", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> POLLEN_DRIFT = TYPES.register("pollen_drift", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> HIVE_DUST = TYPES.register("hive_dust", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> PURITY_GLINT = TYPES.register("purity_glint", () -> new SimpleParticleType(false));

	// 2.0
	public static final RegistryObject<SimpleParticleType> VENT_SPORE = TYPES.register("vent_spore", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> PLUM_PETAL = TYPES.register("plum_petal", () -> new SimpleParticleType(false));

	// 2.1
	public static final RegistryObject<SimpleParticleType> DIAMOND_DUST = TYPES.register("diamond_dust", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> LUCID_MOTE = TYPES.register("lucid_mote", () -> new SimpleParticleType(false));

	private ExParticles() {
	}
}
