package agentcraft.dreamland.expansion;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import agentcraft.dreamland.expansion.client.ExClient;
import agentcraft.dreamland.expansion.compat.MoonlightWoods;
import agentcraft.dreamland.expansion.content.ExEvents;
import agentcraft.dreamland.expansion.content.Household;
import agentcraft.dreamland.expansion.registry.*;
import agentcraft.dreamland.expansion.world.realm.Realms;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(DreamlandExpansion.MODID)
public final class DreamlandExpansion {

	public static final String MODID = "dreamland_expansion";
	public static final Logger LOG = LogUtils.getLogger();

	public DreamlandExpansion() {
		IEventBus mod = FMLJavaModLoadingContext.get().getModEventBus();
		MoonlightWoods.register();
		ExRealms.init();
		ExFlowerPots.init();
		ExRealms.FLUID_TYPES.register(mod);
		ExRealms.FLUIDS.register(mod);
		ExBlocks.BLOCKS.register(mod);
		ExItems.ITEMS.register(mod);
		ExBlockEntities.TYPES.register(mod);
		ExEntities.TYPES.register(mod);
		ExSounds.SOUNDS.register(mod);
		ExParticles.TYPES.register(mod);
		ExEffects.EFFECTS.register(mod);
		ExWorld.FEATURES.register(mod);
		ExWorld.PLACEMENTS.register(mod);
		ExWorld.STRUCTURE_TYPES.register(mod);
		ExWorld.PIECES.register(mod);
		ExWorld.BIOME_MODIFIERS.register(mod);
		ExLoot.MODIFIERS.register(mod);
		ExPots.PATTERNS.register(mod);
		ExBanners.PATTERNS.register(mod);
		ExBanners.PAINTINGS.register(mod);
		ExTab.TABS.register(mod);

		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ExConfig.COMMON_SPEC, MODID + "-common.toml");
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ExConfig.CLIENT_SPEC, MODID + "-client.toml");

		mod.addListener(this::commonSetup);
		mod.addListener(ExEntities::attributes);
		mod.addListener(ExEntities::spawnPlacements);
		ExEvents.register(mod, MinecraftForge.EVENT_BUS);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			ExClient.init(mod, MinecraftForge.EVENT_BUS);
		}
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			ExCriteria.register();
			ExEvents.commonSetup();
			Realms.setup();
			Household.setup();
		});
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MODID, path);
	}
}
