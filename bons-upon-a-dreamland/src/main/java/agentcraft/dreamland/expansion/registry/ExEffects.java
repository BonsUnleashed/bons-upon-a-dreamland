package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExEffects {

	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, DreamlandExpansion.MODID);

	/** From the Hive Smoker (#20): breaking hive blocks does not antagonize the larvae while it lasts. */
	public static final RegistryObject<MobEffect> HIVE_CALM = EFFECTS.register("hive_calm", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xd9b26a) {
	});

	private ExEffects() {
	}
}
