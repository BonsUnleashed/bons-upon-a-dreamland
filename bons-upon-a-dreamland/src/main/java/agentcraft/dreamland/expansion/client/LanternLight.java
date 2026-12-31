package agentcraft.dreamland.expansion.client;

import java.lang.reflect.Proxy;

import com.mojang.logging.LogUtils;

import agentcraft.dreamland.expansion.registry.ExEntities;
import agentcraft.dreamland.expansion.wild.Kind;
import agentcraft.dreamland.expansion.wild.WildAnimal;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModList;

/**
 * A Stiltwalker's lantern pod lights the ground around it when the dynamic light mod RyoamicLights is installed (2.2.1).
 * That mod knows no colours; a shader pack with coloured block light can add them. Called by reflection: no dependency.
 * The light sits at the pod, not at the eyes: see Creatures.Stiltwalker#ryoamicLights$getDynamicLightY.
 */
final class LanternLight {
	private static final int LEVEL = 12;
	private static final String API = "org.thinkingstudio.ryoamiclights.api.";

	private LanternLight() {
	}

	static void register() {
		if (!ModList.get().isLoaded("ryoamiclights")) {
			return;
		}
		try {
			Class<?> handler = Class.forName(API + "DynamicLightHandler");
			Object ours = Proxy.newProxyInstance(handler.getClassLoader(), new Class<?>[] { handler }, (self, method, args) -> switch (method.getName()) {
				case "getLuminance" -> args[0] instanceof WildAnimal animal && animal.isAlive() && animal.lit() ? LEVEL : 0;
				case "isWaterSensitive" -> false;
				case "equals" -> self == args[0];
				case "hashCode" -> System.identityHashCode(self);
				case "toString" -> "Stiltwalker lantern";
				default -> null;
			});
			Class.forName(API + "DynamicLightHandlers").getMethod("registerDynamicLightHandler", EntityType.class, handler)
					.invoke(null, ExEntities.wild(Kind.STILTWALKER).get(), ours);
			LogUtils.getLogger().info("Dreamland Expansion: Stiltwalker lanterns light their surroundings (RyoamicLights)");
		} catch (ReflectiveOperationException | LinkageError e) {
			LogUtils.getLogger().warn("Dreamland Expansion: RyoamicLights has changed, Stiltwalker lanterns stay without light: {}", e.toString());
		}
	}
}
