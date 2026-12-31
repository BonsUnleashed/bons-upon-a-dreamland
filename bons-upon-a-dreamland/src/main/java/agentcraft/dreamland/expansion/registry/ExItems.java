package agentcraft.dreamland.expansion.registry;

import agentcraft.dreamland.expansion.wild.HornItem;
import agentcraft.dreamland.expansion.wild.Kind;
import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.food.DrinkItem;
import agentcraft.dreamland.expansion.content.food.SporePuffStewItem;
import agentcraft.dreamland.expansion.content.food.StackedBowlFoodItem;
import agentcraft.dreamland.expansion.content.hive.HiveSmokerItem;
import agentcraft.dreamland.expansion.content.hive.RoyalJellyItem;
import agentcraft.dreamland.expansion.content.purity.MoldCultureItem;
import agentcraft.dreamland.expansion.content.purity.SporeMeterItem;
import agentcraft.dreamland.expansion.content.trinket.TrinketItem;
import agentcraft.dreamland.expansion.content.wood.ExBoatItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExItems {

	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DreamlandExpansion.MODID);

	// ---------------------------------------------------------------- woods (#24)
	public static final RegistryObject<Item>[] SIGN = new RegistryObject[3];
	public static final RegistryObject<Item>[] HANGING_SIGN = new RegistryObject[3];
	public static final RegistryObject<Item>[] BOAT = new RegistryObject[3];
	public static final RegistryObject<Item>[] CHEST_BOAT = new RegistryObject[3];

	static {
		for (int i = 0; i < 3; i++) {
			final int wood = i;
			String n = ExBlocks.WOOD_NAMES[i];
			SIGN[i] = ITEMS.register(n + "_sign", () -> new SignItem(new Item.Properties().stacksTo(16), ExBlocks.SIGN[wood].get(), ExBlocks.WALL_SIGN[wood].get()));
			HANGING_SIGN[i] = ITEMS.register(n + "_hanging_sign", () -> new HangingSignItem(ExBlocks.HANGING_SIGN[wood].get(), ExBlocks.WALL_HANGING_SIGN[wood].get(), new Item.Properties().stacksTo(16)));
			BOAT[i] = ITEMS.register(n + "_boat", () -> new ExBoatItem(wood, false, new Item.Properties().stacksTo(1)));
			CHEST_BOAT[i] = ITEMS.register(n + "_chest_boat", () -> new ExBoatItem(wood, true, new Item.Properties().stacksTo(1)));
		}
	}

	// ---------------------------------------------------------------- food and drink (#4, #22, #20)
	public static final FoodProperties CAVE_CARROT_FOOD = new FoodProperties.Builder().nutrition(3).saturationMod(0.6F)
			.effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0), 1.0F).build();
	public static final FoodProperties AVARICE_TRUFFLE_FOOD = new FoodProperties.Builder().nutrition(2).saturationMod(0.3F).alwaysEat()
			.effect(() -> new MobEffectInstance(MobEffects.LUCK, 3600, 0), 1.0F).build();
	public static final FoodProperties PLUM_FOOD = new FoodProperties.Builder().nutrition(4).saturationMod(0.3F).build();
	public static final FoodProperties PLUM_COMPOTE_FOOD = new FoodProperties.Builder().nutrition(7).saturationMod(0.6F)
			.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F).build();
	public static final FoodProperties RISOTTO_FOOD = new FoodProperties.Builder().nutrition(10).saturationMod(0.8F)
			.effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 0), 1.0F).build();
	public static final FoodProperties SPORE_STEW_FOOD = new FoodProperties.Builder().nutrition(6).saturationMod(0.6F).alwaysEat().build();
	public static final FoodProperties ROYAL_JELLY_FOOD = new FoodProperties.Builder().nutrition(4).saturationMod(0.8F).alwaysEat()
			.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1.0F).build();
	public static final FoodProperties JELLY_MEAD_FOOD = new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).alwaysEat()
			.effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0), 1.0F).build();
	public static final FoodProperties PLUM_WINE_FOOD = new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).alwaysEat()
			.effect(() -> new MobEffectInstance(MobEffects.LUCK, 2400, 0), 1.0F)
			.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F).build();

	public static final RegistryObject<Item> CAVE_CARROT = ITEMS.register("cave_carrot", () -> new ItemNameBlockItem(ExBlocks.CAVE_CARROTS.get(), new Item.Properties().food(CAVE_CARROT_FOOD)));
	public static final RegistryObject<Item> AVARICE_TRUFFLE = ITEMS.register("avarice_truffle", () -> new Item(new Item.Properties().food(AVARICE_TRUFFLE_FOOD).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> PLUM = ITEMS.register("plum", () -> new Item(new Item.Properties().food(PLUM_FOOD)));
	public static final RegistryObject<Item> PLUM_COMPOTE = ITEMS.register("plum_compote", () -> new StackedBowlFoodItem(new Item.Properties().food(PLUM_COMPOTE_FOOD).stacksTo(16).craftRemainder(Items.BOWL)));
	public static final RegistryObject<Item> GOLDEN_CAP_RISOTTO = ITEMS.register("golden_cap_risotto", () -> new StackedBowlFoodItem(new Item.Properties().food(RISOTTO_FOOD).stacksTo(16).craftRemainder(Items.BOWL)));
	public static final RegistryObject<Item> SPORE_PUFF_STEW = ITEMS.register("spore_puff_stew", () -> new SporePuffStewItem(new Item.Properties().food(SPORE_STEW_FOOD).stacksTo(16).craftRemainder(Items.BOWL)));
	public static final RegistryObject<Item> JELLY_MEAD = ITEMS.register("jelly_mead", () -> new DrinkItem(new Item.Properties().food(JELLY_MEAD_FOOD).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
	public static final RegistryObject<Item> PLUM_WINE = ITEMS.register("plum_wine", () -> new DrinkItem(new Item.Properties().food(PLUM_WINE_FOOD).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
	public static final RegistryObject<Item> ROYAL_JELLY = ITEMS.register("royal_jelly", () -> new RoyalJellyItem(new Item.Properties().food(ROYAL_JELLY_FOOD).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).rarity(Rarity.UNCOMMON)));

	// 2.2: more to cook
	public static final FoodProperties ROAST_CAVE_CARROT_FOOD = new FoodProperties.Builder().nutrition(6).saturationMod(0.6F)
			.effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 900, 0), 1.0F).build();
	public static final FoodProperties CAVE_CARROT_SOUP_FOOD = new FoodProperties.Builder().nutrition(8).saturationMod(0.7F)
			.effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0), 1.0F).build();
	public static final FoodProperties PLUM_SORBET_FOOD = new FoodProperties.Builder().nutrition(5).saturationMod(0.3F).alwaysEat()
			.effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 900, 0), 1.0F).build();
	public static final FoodProperties PLUM_PIE_FOOD = new FoodProperties.Builder().nutrition(8).saturationMod(0.4F).build();
	public static final FoodProperties SILK_ROLL_FOOD = new FoodProperties.Builder().nutrition(7).saturationMod(0.6F)
			.effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0), 1.0F).build();
	public static final FoodProperties TRUFFLE_TOAST_FOOD = new FoodProperties.Builder().nutrition(7).saturationMod(0.7F)
			.effect(() -> new MobEffectInstance(MobEffects.LUCK, 4800, 0), 1.0F).build();
	public static final FoodProperties GLIMMERFIN_FOOD = new FoodProperties.Builder().nutrition(2).saturationMod(0.1F).build();
	public static final FoodProperties COOKED_GLIMMERFIN_FOOD = new FoodProperties.Builder().nutrition(5).saturationMod(0.6F)
			.effect(() -> new MobEffectInstance(MobEffects.GLOWING, 200, 0), 0.5F).build();
	public static final RegistryObject<Item> ROAST_CAVE_CARROT = ITEMS.register("roast_cave_carrot", () -> new Item(new Item.Properties().food(ROAST_CAVE_CARROT_FOOD)));
	public static final RegistryObject<Item> CAVE_CARROT_SOUP = ITEMS.register("cave_carrot_soup", () -> new StackedBowlFoodItem(new Item.Properties().food(CAVE_CARROT_SOUP_FOOD).stacksTo(16).craftRemainder(Items.BOWL)));
	public static final RegistryObject<Item> PLUM_SORBET = ITEMS.register("plum_sorbet", () -> new StackedBowlFoodItem(new Item.Properties().food(PLUM_SORBET_FOOD).stacksTo(16).craftRemainder(Items.BOWL)));
	public static final RegistryObject<Item> PLUM_PIE = ITEMS.register("plum_pie", () -> new Item(new Item.Properties().food(PLUM_PIE_FOOD)));
	public static final RegistryObject<Item> SILK_ROLL = ITEMS.register("silk_roll", () -> new Item(new Item.Properties().food(SILK_ROLL_FOOD)));
	public static final RegistryObject<Item> TRUFFLE_TOAST = ITEMS.register("truffle_toast", () -> new Item(new Item.Properties().food(TRUFFLE_TOAST_FOOD).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> GLIMMERFIN = ITEMS.register("glimmerfin", () -> new Item(new Item.Properties().food(GLIMMERFIN_FOOD)));
	public static final RegistryObject<Item> COOKED_GLIMMERFIN = ITEMS.register("cooked_glimmerfin", () -> new Item(new Item.Properties().food(COOKED_GLIMMERFIN_FOOD)));
	public static final RegistryObject<Item> GLIMMERFIN_BUCKET = ITEMS.register("glimmerfin_bucket", () -> new MobBucketItem(ExEntities.GLIMMERFIN, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> GLIMMERFIN_SPAWN_EGG = ITEMS.register("glimmerfin_spawn_egg", () -> new ForgeSpawnEggItem(ExEntities.GLIMMERFIN, 0x3a3f8c, 0x7ff3dd, new Item.Properties()));

	// ---------------------------------------------------------------- hive, purity, creatures, archaeology materials
	public static final RegistryObject<Item> HIVE_SMOKER = ITEMS.register("hive_smoker", () -> new HiveSmokerItem(new Item.Properties().durability(128)));
	public static final RegistryObject<Item> SPORE_METER = ITEMS.register("spore_meter", () -> new SporeMeterItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> MOLD_CULTURE = ITEMS.register("mold_culture", () -> new MoldCultureItem(new Item.Properties().stacksTo(16)));
	public static final RegistryObject<Item> OPAL_FLAKE = ITEMS.register("opal_flake", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> NECRATHENE_NUGGET = ITEMS.register("necrathene_nugget", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SPORE_SAC = ITEMS.register("spore_sac", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SPORE_POTTERY_SHERD = ITEMS.register("spore_pottery_sherd", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LARVA_POTTERY_SHERD = ITEMS.register("larva_pottery_sherd", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> OPAL_POTTERY_SHERD = ITEMS.register("opal_pottery_sherd", () -> new Item(new Item.Properties()));

	public static final RegistryObject<Item> DAWN_POTTERY_SHERD = ITEMS.register("dawn_pottery_sherd", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> PEARL_POTTERY_SHERD = ITEMS.register("pearl_pottery_sherd", () -> new Item(new Item.Properties()));

	// 2.2: banner patterns, armour trims
	static {
		for (String p : ExBanners.NAMES) {
			ITEMS.register(p + "_banner_pattern", () -> new BannerPatternItem(ExBanners.tag(p), new Item.Properties().stacksTo(1)));
		}
		for (String t : new String[] { "comb", "laurel", "fossil" }) {
			ITEMS.register(t + "_armor_trim_smithing_template", () -> SmithingTemplateItem.createArmorTrimTemplate(DreamlandExpansion.id(t)));
		}
	}

	// ---------------------------------------------------------------- trinkets (#21; Curios slots when Curios is present)
	public static final RegistryObject<Item> OPAL_PENDANT = ITEMS.register("opal_pendant", () -> new TrinketItem(TrinketItem.Kind.OPAL_PENDANT, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SPORE_SACHET = ITEMS.register("spore_sachet", () -> new TrinketItem(TrinketItem.Kind.SPORE_SACHET, new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> MIDAS_RING = ITEMS.register("midas_ring", () -> new TrinketItem(TrinketItem.Kind.MIDAS_RING, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	// 2.1
	public static final RegistryObject<Item> DAWN_BROOCH = ITEMS.register("dawn_brooch", () -> new TrinketItem(TrinketItem.Kind.DAWN_BROOCH, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> LUCID_PENDANT = ITEMS.register("lucid_pendant", () -> new TrinketItem(TrinketItem.Kind.LUCID_PENDANT, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

	// ---------------------------------------------------------------- the Shade (#1)
	public static final RegistryObject<Item> SHADE_SPAWN_EGG = ITEMS.register("shade_spawn_egg", () -> new ForgeSpawnEggItem(ExEntities.SHADE, 0x2e2638, 0xff9a2e, new Item.Properties()));

	// ---------------------------------------------------------------- 2.0: creatures
	public static final RegistryObject<Item> GEM_FEATHER = ITEMS.register("gem_feather", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> MIREHORN_HORN = ITEMS.register("mirehorn_horn", () -> new HornItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	static {
		for (Kind k : Kind.values()) {
			ITEMS.register(k.id + "_spawn_egg", () -> new ForgeSpawnEggItem(ExEntities.wild(k), k.eggA, k.eggB, new Item.Properties()));
		}
	}

	private ExItems() {
	}
}
