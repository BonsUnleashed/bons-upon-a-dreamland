package agentcraft.dreamland.expansion.client;

import java.nio.file.Path;
import java.util.List;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.hive.Symbiote;
import agentcraft.dreamland.expansion.client.particle.DriftParticle;
import agentcraft.dreamland.expansion.client.render.ExBoatRenderer;
import agentcraft.dreamland.expansion.client.render.NestEggRenderer;
import agentcraft.dreamland.expansion.client.render.ShadeRenderer;
import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import agentcraft.dreamland.expansion.registry.ExEntities;
import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExRealms;
import agentcraft.dreamland.expansion.wild.Kind;
import agentcraft.dreamland.expansion.wild.client.GlimmerfinRenderer;
import agentcraft.dreamland.expansion.wild.client.WildRenderer;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BrushableBlockRenderer;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client registration: renderers, model layers, particles, wood sheets, the built-in visuals pack, ambient effects, the
 * flowering grass colour.
 */
public final class ExClient {

	/** Vanilla's grass colormap at the Jeweled Forest's climate (0.603 / 0.603); gen/ground.py JEWELED_GRASS. */
	private static final int JEWELED_GRASS = 0x88BB66;

	public static void init(IEventBus mod, IEventBus forge) {
		mod.addListener(ExClient::setup);
		mod.addListener(ExClient::renderers);
		mod.addListener(ExClient::layers);
		mod.addListener(ExClient::particles);
		mod.addListener(ExClient::packs);
		mod.addListener(ExClient::blockColors);
		mod.addListener(ExClient::itemColors);
		mod.addListener((RegisterClientReloadListenersEvent event) -> TrimSource.register());
		forge.addListener(ExClient::tooltip);
		AmbientEffects.register(forge);
		TelescopeView.register(forge);
	}

	/**
	 * Dreamland's flowering grass is drawn as a vanilla grass block with a blossom layer (visuals pack, gen/ground.py, 1.0.1).
	 * Its grass layers take the colour a vanilla grass block has at the same spot (biome, blending, resource packs, Quark's
	 * Greener Grass), so the Jeweled Forest floor and the fringe blocks in the forests around it match their grass.
	 */
	private static void blockColors(RegisterColorHandlersEvent.Block event) {
		BlockColors colors = event.getBlockColors();
		BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
		event.register((state, level, pos, tint) -> level != null && pos != null ? colors.getColor(grass, level, pos, tint) : JEWELED_GRASS,
				DreamlandBlocks.FLOWERING_GRASS.block().get());
	}

	/** The item shows the Jeweled Forest's own grass colour (vanilla's grass block item uses a fixed colour too). */
	private static void itemColors(RegisterColorHandlersEvent.Item event) {
		event.register((stack, tint) -> tint == 0 ? JEWELED_GRASS : -1, DreamlandBlocks.FLOWERING_GRASS.item().get());
	}

	/** Larva Symbiote helmets show their level and the abilities it has unlocked (#20). */
	private static void tooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (!Symbiote.isSymbiote(stack)) {
			return;
		}
		int level = Symbiote.level(stack);
		List<Component> lines = event.getToolTip();
		lines.add(Component.translatable("item.dreamland_expansion.symbiote.level", level + "/" + Symbiote.MAX_LEVEL).withStyle(ChatFormatting.GOLD));
		for (int i = 1; i <= level; i++) {
			lines.add(Component.literal(" - ").append(Component.translatable("item.dreamland_expansion.symbiote.level." + i)).withStyle(ChatFormatting.GRAY));
		}
		if (level < Symbiote.MAX_LEVEL) {
			lines.add(Component.translatable("item.dreamland_expansion.symbiote.feed").withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	private static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			LanternLight.register();
			for (WoodType type : ExBlocks.WOOD_TYPES) {
				Sheets.addWoodType(type);
			}
			ItemBlockRenderTypes.setRenderLayer(ExRealms.FROST_WATER.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(ExRealms.FROST_WATER_FLOWING.get(), RenderType.translucent());
		});
	}

	private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ExBlockEntities.SIGN.get(), SignRenderer::new);
		event.registerBlockEntityRenderer(ExBlockEntities.HANGING_SIGN.get(), HangingSignRenderer::new);
		event.registerBlockEntityRenderer(ExBlockEntities.BRUSHABLE.get(), BrushableBlockRenderer::new);
		event.registerBlockEntityRenderer(ExBlockEntities.ANCIENT_NEST.get(), context -> new NestEggRenderer());
		event.registerEntityRenderer(ExEntities.BOAT.get(), context -> new ExBoatRenderer(context, false));
		event.registerEntityRenderer(ExEntities.CHEST_BOAT.get(), context -> new ExBoatRenderer(context, true));
		event.registerEntityRenderer(ExEntities.SHADE.get(), ShadeRenderer::new);
		event.registerEntityRenderer(ExEntities.GLIMMERFIN.get(), GlimmerfinRenderer::new);
		for (Kind k : Kind.values()) {
			event.registerEntityRenderer(ExEntities.wild(k).get(), context -> new WildRenderer(context, k));
		}
	}

	private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		for (int wood = 0; wood < ExBlocks.WOOD_NAMES.length; wood++) {
			event.registerLayerDefinition(ExBoatRenderer.layer(wood, false), BoatModel::createBodyModel);
			event.registerLayerDefinition(ExBoatRenderer.layer(wood, true), ChestBoatModel::createBodyModel);
		}
	}

	private static void particles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(ExParticles.DRIFTING_SPORE.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.SPORE));
		event.registerSpriteSet(ExParticles.SPORE_CLOUD.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.CLOUD));
		event.registerSpriteSet(ExParticles.TAR_MIST.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.TAR_MIST));
		event.registerSpriteSet(ExParticles.GOLDEN_MOTE.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.GOLDEN_MOTE));
		event.registerSpriteSet(ExParticles.POLLEN_DRIFT.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.POLLEN));
		event.registerSpriteSet(ExParticles.HIVE_DUST.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.HIVE_DUST));
		event.registerSpriteSet(ExParticles.PURITY_GLINT.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.GLINT));
		event.registerSpriteSet(ExParticles.VENT_SPORE.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.VENT));
		event.registerSpriteSet(ExParticles.PLUM_PETAL.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.PETAL));
		event.registerSpriteSet(ExParticles.DIAMOND_DUST.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.DUST));
		event.registerSpriteSet(ExParticles.LUCID_MOTE.get(), sprites -> new DriftParticle.Provider(sprites, DriftParticle.Style.REEF));
	}

	/**
	 * The visuals pack (builtin/visuals inside the jar) sits above all mod resources, so its overrides of Dreamland's
	 * own assets (glowing faces, animated textures, creature sounds) and its AmbientSounds/Presence Footsteps entries
	 * win regardless of mod order. It is required: always on.
	 */
	private static void packs(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.CLIENT_RESOURCES) {
			return;
		}
		Path path = ModList.get().getModFileById(DreamlandExpansion.MODID).getFile().findResource("builtin/visuals");
		event.addRepositorySource(consumer -> {
			Pack pack = Pack.readMetaAndCreate("builtin/" + DreamlandExpansion.MODID + "_visuals", Component.translatable("pack.dreamland_expansion.visuals"), true,
					id -> new PathPackResources(id, path, true), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
			if (pack != null) {
				consumer.accept(pack);
			}
		});
	}

	private ExClient() {
	}
}
