package agentcraft.dreamland.expansion.world.realm;

import java.util.function.Consumer;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.registry.ExRealms;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraftforge.fml.ModList;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

/** 2.1: the ground of the two new biomes, and a place on the map for them where no other mod gives them one. */
public final class Realms {

	public static final ResourceKey<Biome> FROSTFIELD = ResourceKey.create(Registries.BIOME, DreamlandExpansion.id("dawnic_frostfield"));
	public static final ResourceKey<Biome> REEF = ResourceKey.create(Registries.BIOME, DreamlandExpansion.id("lucid_reef"));

	private static SurfaceRules.RuleSource state(Block block) {
		return SurfaceRules.state(block.defaultBlockState());
	}

	/** Only the top of the land is ours: a few blocks down the ordinary stone with its ordinary ores goes on. */
	private static SurfaceRules.RuleSource rules() {
		SurfaceRules.RuleSource rock = SurfaceRules.sequence(
				SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.09, 0.05), state(ExRealms.PERMAFROST.get())),
				SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CAVE_CHEESE, -0.012, 0.012), state(ExRealms.DAWN_ICE.get())),
				state(ExRealms.FROSTSTONE.get()));
		SurfaceRules.RuleSource frostfield = SurfaceRules.sequence(
				SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
				SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
						SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), state(Blocks.SNOW_BLOCK)), state(ExRealms.FROST.get()))),
				SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, state(ExRealms.FROST.get())),
				rock);
		SurfaceRules.RuleSource reef = SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(2, true, CaveSurface.FLOOR), state(ExRealms.PEARL_SILT.get()));
		return SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
				SurfaceRules.ifTrue(SurfaceRules.isBiome(FROSTFIELD), frostfield), SurfaceRules.ifTrue(SurfaceRules.isBiome(REEF), reef)));
	}

	/** The pack's Rare Biomes puts all Dreamland biomes into one kind of area; without it they get a TerraBlender region like Dreamland's own. */
	public static void setup() {
		SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, DreamlandExpansion.MODID, rules());
		if (!ModList.get().isLoaded("rare_biomes")) {
			Regions.register(new Area());
		}
	}

	private static final class Area extends Region {
		Area() {
			super(DreamlandExpansion.id("overworld"), RegionType.OVERWORLD, 2);
		}

		@Override
		public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
			addModifiedVanillaOverworldBiomes(mapper, builder -> {
				builder.replaceBiome(Biomes.SNOWY_PLAINS, FROSTFIELD);
				builder.replaceBiome(Biomes.ICE_SPIKES, FROSTFIELD);
				builder.replaceBiome(Biomes.WARM_OCEAN, REEF);
				builder.replaceBiome(Biomes.LUKEWARM_OCEAN, REEF);
			});
		}
	}

	private Realms() {
	}
}