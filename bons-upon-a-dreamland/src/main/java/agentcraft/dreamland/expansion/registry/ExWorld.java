package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.world.feature.SporeVentFeature;
import agentcraft.dreamland.expansion.world.feature.WeepingPlumFeature;
import agentcraft.dreamland.expansion.world.feature.HoodooTowerFeature;
import agentcraft.dreamland.expansion.world.feature.CombPillarFeature;
import agentcraft.dreamland.expansion.world.feature.KunziteGiantFeature;
import agentcraft.dreamland.expansion.world.feature.GildedTreeFeature;
import agentcraft.dreamland.expansion.world.realm.FrostScenery;
import agentcraft.dreamland.expansion.world.realm.ReefScenery;
import agentcraft.dreamland.expansion.world.structure.GrandStructure;
import agentcraft.dreamland.expansion.world.structure.TunnelPiece;
import com.mojang.serialization.Codec;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.world.AvoidStructures;
import agentcraft.dreamland.expansion.world.BiomeEffectsModifier;
import agentcraft.dreamland.expansion.world.feature.*;
import agentcraft.dreamland.expansion.world.structure.LandmarkPiece;
import agentcraft.dreamland.expansion.world.structure.LandmarkStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Worldgen types: features (#11, #12, #17, #4), structures (#15), placement filters and the biome effects modifier (#5, #8). */
public final class ExWorld {

	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, DreamlandExpansion.MODID);
	public static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, DreamlandExpansion.MODID);
	public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, DreamlandExpansion.MODID);
	public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, DreamlandExpansion.MODID);
	public static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS = DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, DreamlandExpansion.MODID);

	// Toxic Jungle
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FALLEN_MOLD_LOG = FEATURES.register("fallen_mold_log", () -> new FallenLogFeature(FallenLogFeature.Kind.MOLD));
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GIANT_PUFFBALL = FEATURES.register("giant_puffball", GiantPuffballFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> MOLD_CURTAIN = FEATURES.register("mold_curtain", MoldCurtainFeature::new);
	// Jeweled Forest
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GIANT_PLUM_BIRCH = FEATURES.register("giant_plum_birch", GiantPlumBirchFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> OPAL_BOULDER = FEATURES.register("opal_boulder", OpalBoulderFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FRUITING_LEAVES = FEATURES.register("fruiting_leaves", FruitingLeavesFeature::new);
	// Tar Deltas
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> TAR_SINKHOLE = FEATURES.register("tar_sinkhole", TarSinkholeFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FALLEN_PETRIFIED_LOG = FEATURES.register("fallen_petrified_log", () -> new FallenLogFeature(FallenLogFeature.Kind.PETRIFIED));
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> TAR_HOODOO = FEATURES.register("tar_hoodoo", TarHoodooFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FOSSIL_BED = FEATURES.register("fossil_bed", FossilBedFeature::new);
	// Hive and Midas Caves
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> HIVE_COLUMN = FEATURES.register("hive_column", HiveColumnFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> KUNZITE_PILLAR = FEATURES.register("kunzite_pillar", KunzitePillarFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> MIDASHROOM_GROVE = FEATURES.register("midashroom_grove", MidashroomGroveFeature::new);
	// 2.0 scenery
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SPORE_VENTS = FEATURES.register("spore_vents", SporeVentFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> WEEPING_PLUM = FEATURES.register("weeping_plum", WeepingPlumFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> HOODOO_TOWER = FEATURES.register("hoodoo_tower", HoodooTowerFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> COMB_PILLAR = FEATURES.register("comb_pillar", CombPillarFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> KUNZITE_GIANT = FEATURES.register("kunzite_giant", KunziteGiantFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GILDED_TREE = FEATURES.register("gilded_tree", GildedTreeFeature::new);
	// 2.1 Dawnic Frostfield
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FROST_STARS = FEATURES.register("frost_stars", FrostScenery.Stars::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FROST_POOL = FEATURES.register("frost_pool", FrostScenery.Pools::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> RIME_TREE = FEATURES.register("rime_tree", FrostScenery.Trees::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> RIME_ARCH = FEATURES.register("rime_arch", FrostScenery.Arches::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SNOW_DRIFT = FEATURES.register("snow_drift", FrostScenery.Drifts::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> FROST_FLOWERS = FEATURES.register("frost_flowers", FrostScenery.Flowers::new);
	// 2.1 Lucid Reef
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> REEF_HEAD = FEATURES.register("reef_head", ReefScenery.Heads::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> CORAL_TREE = FEATURES.register("coral_tree", ReefScenery.Trees::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GIANT_SHELL = FEATURES.register("giant_shell", ReefScenery.Shells::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SILK_KELP = FEATURES.register("silk_kelp", ReefScenery.Silk::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> REEF_GARDEN = FEATURES.register("reef_garden", ReefScenery.Gardens::new);
	// 2.2 details
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> RIME_GRASS = FEATURES.register("rime_grass", FrostScenery.Grass::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SEASHELLS = FEATURES.register("seashells", ReefScenery.Seashells::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> JUNGLE_LIGHTS = FEATURES.register("jungle_lights", JungleLightsFeature::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> OPAL_SPROUTS = FEATURES.register("opal_sprouts", OpalSproutsFeature::new);
	// Fringes (#12)
	public static final RegistryObject<Feature<FringeFeature.Config>> FRINGE = FEATURES.register("fringe", FringeFeature::new);

	public static final RegistryObject<PlacementModifierType<AvoidStructures>> AVOID_STRUCTURES = PLACEMENTS.register("avoid_structures", () -> () -> AvoidStructures.CODEC);

	public static final RegistryObject<StructureType<LandmarkStructure>> LANDMARK = STRUCTURE_TYPES.register("landmark", () -> () -> LandmarkStructure.CODEC);
	public static final RegistryObject<StructurePieceType> LANDMARK_PIECE = PIECES.register("landmark", () -> LandmarkPiece::new);
	// 2.0 large places
	public static final RegistryObject<StructureType<GrandStructure>> GRAND = STRUCTURE_TYPES.register("grand", () -> () -> GrandStructure.CODEC);
	public static final RegistryObject<StructurePieceType> TUNNEL_PIECE = PIECES.register("tunnel", () -> TunnelPiece::new);

	public static final RegistryObject<Codec<BiomeEffectsModifier>> BIOME_EFFECTS = BIOME_MODIFIERS.register("biome_effects", () -> BiomeEffectsModifier.CODEC);

	private ExWorld() {
	}
}
