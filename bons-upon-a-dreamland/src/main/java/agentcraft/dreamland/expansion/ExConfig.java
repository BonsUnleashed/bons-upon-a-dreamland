package agentcraft.dreamland.expansion;

import net.minecraftforge.common.ForgeConfigSpec;

/** dreamland_expansion-common.toml (both sides) and dreamland_expansion-client.toml (client only). */
public final class ExConfig {

	public static final ForgeConfigSpec COMMON_SPEC;
	public static final ForgeConfigSpec CLIENT_SPEC;

	public static final ForgeConfigSpec.BooleanValue SHADE_SPAWNS;
	public static final ForgeConfigSpec.BooleanValue SHADE_HUNTS;
	public static final ForgeConfigSpec.IntValue WARD_RADIUS;
	public static final ForgeConfigSpec.BooleanValue WARD_CLEANS_AIR;
	public static final ForgeConfigSpec.IntValue BUMBLE_TAME_CHANCE;
	public static final ForgeConfigSpec.BooleanValue OPAL_SHELL_GRAZING;
	public static final ForgeConfigSpec.BooleanValue OOZE_SWALLOWS;
	public static final ForgeConfigSpec.BooleanValue LARVA_TENDING;
	public static final ForgeConfigSpec.BooleanValue BUMBLE_POLLINATES;
	public static final ForgeConfigSpec.BooleanValue SYMBIOTE_ABILITIES;
	public static final ForgeConfigSpec.IntValue INCUBATION_TICKS;
	public static final ForgeConfigSpec.BooleanValue FRINGES;

	/** 2.0 and 2.1: one switch per creature, large place and scenery. */
	private static final java.util.Map<String, ForgeConfigSpec.BooleanValue> SWITCHES = new java.util.LinkedHashMap<>();

	public static final ForgeConfigSpec.DoubleValue PARTICLE_SCALE;
	public static final ForgeConfigSpec.BooleanValue SPORE_STEP_CLOUDS;
	public static final ForgeConfigSpec.BooleanValue WIND_DRIFT;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("shade");
		SHADE_SPAWNS = b.comment("Shades spawn in the Toxic Jungle in the dark.").define("spawning", true);
		SHADE_HUNTS = b.comment("Shades attack players and animals that carry the Decay effect, in the dark. When false they only watch and flee.")
				.define("hunts_decayed", true);
		b.pop().push("purity");
		WARD_RADIUS = b.comment("Radius in blocks of a Purity Ward: mold and spore nodes do not spread inside it.").defineInRange("ward_radius", 12, 4, 32);
		WARD_CLEANS_AIR = b.comment("Inside a ward the Toxic Jungle air is clean: healing works and spore nodes do not apply Decay.").define("ward_cleans_air", true);
		b.pop().push("creatures");
		BUMBLE_TAME_CHANCE = b.comment("One in N honey bottles tames a calm Bumble Beast.").defineInRange("bumble_beast_tame_chance", 4, 1, 64);
		BUMBLE_POLLINATES = b.comment("Bumble Beasts pollinate plum birch leaves (fruiting leaves bear plums) and nearby crops.").define("bumble_beast_pollinates", true);
		OPAL_SHELL_GRAZING = b.comment("Opal Shells graze on opal clusters, which regrows their shell opals faster.").define("opal_shell_grazing", true);
		OOZE_SWALLOWS = b.comment("Oozes swallow items that drift close and give them back when they die.").define("ooze_swallows_items", true);
		LARVA_TENDING = b.comment("Larvae tend Hive Weavers, slowly growing their membranes.").define("larva_tends_weavers", true);
		b.pop().push("hive");
		SYMBIOTE_ABILITIES = b.comment("A Larva Symbiote fed with royal jelly gains abilities (hive sight, hive kin, brood call).").define("symbiote_abilities", true);
		b.pop().push("ancient_egg");
		INCUBATION_TICKS = b.comment("Ticks a heated Ancient Nest needs to hatch its egg (20 ticks = 1 second).").defineInRange("incubation_ticks", 12000, 200, 240000);
		b.pop().push("world");
		FRINGES = b.comment("Dreamland biomes bleed into the biomes around them (mold, tar seeps, crab grass) in newly generated chunks.").define("fringes", true);
		b.pop().comment("The creatures of 2.0 and 2.1: natural spawns and those that come with a large place. Off leaves the ones that are already there alone.").push("wildlife");
		on(b, "moldmane", "Toxic Jungle: shaggy giant with a garden of spore puffs on its back.");
		on(b, "stiltwalker", "Toxic Jungle: five blocks tall, with a glowing pod.");
		on(b, "glasswing", "Jeweled Forest: butterflies with stained-glass wings.");
		on(b, "gemfowl", "Jeweled Forest: peafowl with an opal train.");
		on(b, "mirehorn", "Tar Deltas: woolly rhinoceros that wallows in tar. Fights back when hurt.");
		on(b, "bonepicker", "Tar Deltas: carrion bird that circles above the bones.");
		on(b, "hive_drone", "Hive: carries jelly between the clusters. Attacks players who antagonized the hive.");
		on(b, "jellypot", "Hive: living jelly lantern on the ceiling.");
		on(b, "hive_queen", "Hive: the queen in the Brood Cathedral. Fights back when hurt and calls the drones.");
		on(b, "gilt_lion", "Midas Caves: the lions of the Golden Court. Fight monsters, and whoever strikes them.");
		on(b, "gildcrab", "Midas Caves: hermit crab in a geode shell.");
		on(b, "dawnhart", "Dawnic Frostfield: white stag with antlers of dawn ice.");
		on(b, "flurry", "Dawnic Frostfield: round snow bird.");
		on(b, "moonbell", "Lucid Reef: great jellyfish that floats above the sea at night.");
		on(b, "pearlmaw", "Lucid Reef: giant clam with a pearl.");
		on(b, "silkfin", "Lucid Reef: leafy sea dragon that keeps swimmers company.");
		on(b, "glimmerfin", "Lucid Reef: schools of small glowing fish.");
		on(b, "families", "Herds bring young ones along, and two animals that have been fed have one. Off: feeding only heals.");
		on(b, "friendships", "Bonepickers sit on Mirehorns, Flurries on resting Dawnharts, Glasswings on the flower in your hand.");
		b.pop().comment("Large places of 2.0, small ones of 2.2. Only affects chunks generated after the change.").push("places");
		on(b, "leviathan", "Tar Deltas: skeleton of a giant, half sunk in the ground.");
		on(b, "brood_cathedral", "Hive: the queen's hall.");
		on(b, "golden_court", "Midas Caves: throne hall with golden guests and Gilt Lions.");
		on(b, "dawn_watch", "Dawnic Frostfield: a small hut, half snowed in.");
		on(b, "divers_bell", "Lucid Reef: a diving bell on the sea floor, dry inside.");
		b.pop().comment("Scenery of 2.0 and 2.1. Only affects chunks generated after the change.").push("scenery");
		on(b, "spore_vents", "Toxic Jungle: porous terraces with vents that breathe spores and lift whoever stands above them.");
		on(b, "blossom_glades", "Jeweled Forest: groves of weeping plum trees.");
		on(b, "hoodoo_fields", "Tar Deltas: groups of tall banded stone towers.");
		on(b, "comb_pillars", "Hive: large comb pillars and curtains of jelly.");
		on(b, "kunzite_giants", "Midas Caves: giant kunzite beams and golden trees.");
		on(b, "frost_stars", "Dawnic Frostfield: star-shaped columns of dawn ice.");
		on(b, "frost_pools", "Dawnic Frostfield: pools of frost water.");
		on(b, "rime_trees", "Dawnic Frostfield: plum birches in hoarfrost.");
		on(b, "rime_arches", "Dawnic Frostfield: arches of froststone.");
		on(b, "snow_drifts", "Dawnic Frostfield: long ridges of drifted snow.");
		on(b, "frost_flowers", "Dawnic Frostfield: frost flowers, loose and round stars, pools and trees.");
		on(b, "reef_heads", "Lucid Reef: mounds of glowing coral.");
		on(b, "coral_trees", "Lucid Reef: corals that grow like trees.");
		on(b, "giant_shells", "Lucid Reef: shells of nacre, big enough to swim into.");
		on(b, "silk_kelp", "Lucid Reef: groves of silk kelp.");
		on(b, "reef_gardens", "Lucid Reef: fans and anemones on the silt.");
		on(b, "seashells", "Lucid Reef: small shells on the silt.");
		on(b, "rime_grass", "Dawnic Frostfield: patches of frosted grass.");
		on(b, "lantern_pods", "Toxic Jungle: glowing pods under the crowns.");
		on(b, "mold_shelves", "Toxic Jungle: shelves of fungus round the trunks.");
		on(b, "opal_sprouts", "Jeweled Forest: small shoots of coloured opal.");
		b.pop();
		COMMON_SPEC = b.build();

		ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
		c.push("ambience");
		PARTICLE_SCALE = c.comment("Share of the expansion's ambient particles that are shown: biome spores, pollen, motes and mist, spore clouds, ward glints (1 = all, 0 = none). Minecraft's own particle setting applies too.")
				.defineInRange("particle_scale", 1.0D, 0.0D, 1.0D);
		SPORE_STEP_CLOUDS = c.comment("Spore puffs burst into a small spore cloud when walked through.").define("spore_step_clouds", true);
		WIND_DRIFT = c.comment("Spores and pollen drift with a slowly turning wind.").define("wind_drift", true);
		c.pop();
		CLIENT_SPEC = c.build();
	}

	private static void on(ForgeConfigSpec.Builder b, String id, String what) {
		SWITCHES.put(id, b.comment(what).define(id, true));
	}

	/** World generation can ask before the config file has been read (data generation, very early worlds): then everything is on. */
	private static boolean is(String id) {
		ForgeConfigSpec.BooleanValue v = SWITCHES.get(id);
		if (v == null) return true;
		try {
			return v.get();
		} catch (IllegalStateException e) {
			return true;
		}
	}

	public static boolean creature(String id) { return is(id); }
	public static boolean place(String id) { return is(id); }
	public static boolean scenery(String id) { return is(id); }

	private ExConfig() {
	}
}
