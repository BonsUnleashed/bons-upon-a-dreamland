# Porting notes: Dreamland 1.2.0.6 (Minecraft 1.19.2) to 1.3.2 (Minecraft 1.20.1)

This is a modified version of Dreamland by dragoni7. It was changed by BonsUnleashed between 2026-10-06 and 2026-12-29,
starting from the 1.2.0.6 release source (github.com/dragoni7/Dreamland-1.19.2, commit 376492f). The unfinished Dawnic
Frostfield of the upstream development branch is not part of this port.

What changed for players is in CHANGELOG.md. This file lists every source file that differs from 1.2.0.6;
all other files are unchanged.

## Build

- New ForgeGradle 6 build (build.gradle, settings.gradle, gradle.properties, Gradle 8.8 wrapper), Java 17.
- The datagen package of 1.2.0.6 and its code-registered world generation classes are kept under `reference/` for
  comparison. Minecraft 1.20.1 loads biomes and features from data files only, so they are not compiled.

## Changed files (99)

- `src/main/java/com/github/dragoni7/dreamland/Config.java`
- `src/main/java/com/github/dragoni7/dreamland/Dreamland.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/AncientEggModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/BreatherHelmetArmorModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/BumbleBeastModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/LarvaModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/LarvaSymbioteArmorModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/NecratheneArmorModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/OozeModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/OpalShellModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/model/TarBallModel.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/AncientEggRender.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/BreatherHelmetRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/BumbleBeastEyeFeatureRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/BumbleBeastRender.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/LarvaEyesFeatureRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/LarvaRender.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/LarvaSymbioteRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/NecratheneArmorRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/OozeRender.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/OpalShellRender.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/TarBallRender.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/AncientEggBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/ClaySoilGrassBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/DreamlandSaplingBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/DreamlandSpreadingGrassBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/HiveWeaverBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/MidashroomBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/MoldBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/OozeBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/OpalDiffuserBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/SmallGoldenCapBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/SporeNodeBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/TarSproutsBlock.java`
- `src/main/java/com/github/dragoni7/dreamland/common/blocks/tiles/AncientEggTile.java`
- `src/main/java/com/github/dragoni7/dreamland/common/effects/EffectDecay.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/mobs/BumbleBeastEntity.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/mobs/LarvaEntity.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/mobs/OozeEntity.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/mobs/OpalShellEntity.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/projectiles/TarBall.java`
- `src/main/java/com/github/dragoni7/dreamland/common/entities/projectiles/ThrownHiveJelly.java`
- `src/main/java/com/github/dragoni7/dreamland/common/items/BreatherHelmetArmorItem.java`
- `src/main/java/com/github/dragoni7/dreamland/common/items/LarvaSymbioteArmorItem.java`
- `src/main/java/com/github/dragoni7/dreamland/common/items/NecratheneArmorItem.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/biome/BiomeKeys.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/generation/MoldWoodTree.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/generation/PlumBirchTree.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/generation/Sphere.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/generation/SurfaceLake.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/util/FeatureBuilder.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/util/FeatureBuilderInput.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/util/FeatureMath.java`
- `src/main/java/com/github/dragoni7/dreamland/core/event/DreamlandClientEventHandler.java`
- `src/main/java/com/github/dragoni7/dreamland/core/event/DreamlandEventHandler.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandArmorMaterials.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandBlocks.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandFluids.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandItems.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandSoundEvents.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandWoodSets.java`
- `src/main/java/com/github/dragoni7/dreamland/network/Networking.java`
- `src/main/java/com/github/dragoni7/dreamland/network/PacketApplyTarred.java`
- `src/main/java/com/github/dragoni7/dreamland/network/PacketUpateSporeNode.java`
- `src/main/java/com/github/dragoni7/dreamland/util/BlockItemSet.java`
- `src/main/java/com/github/dragoni7/dreamland/util/WoodSet.java`
- `src/main/resources/META-INF/mods.toml`
- `src/main/resources/assets/dreamland/animations/shade.anim.json`
- `src/main/resources/assets/dreamland/lang/en_us.json`
- `src/main/resources/assets/dreamland/sounds.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/cobbled_kunzite_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/kunzite_brick_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/mold_wood_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/opal_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/plum_birch_leaves.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/plum_birch_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/precious_opal_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/tar_bark_leaves.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/tar_bark_slab.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/tar_mud_brick_slab.json`
- `src/main/resources/data/dreamland/loot_tables/grant_book_on_first_join.json`
- `src/main/resources/data/dreamland/patchouli_books/dreamland_guide_book/book.json`
- `src/main/resources/data/dreamland/tags/blocks/mold_wood_logs.json`
- `src/main/resources/data/dreamland/tags/blocks/plum_birch_logs.json`
- `src/main/resources/data/dreamland/tags/blocks/tar_bark_logs.json`
- `src/main/resources/data/dreamland/tags/items/mold_wood_logs.json`
- `src/main/resources/data/dreamland/tags/items/plum_birch_logs.json`
- `src/main/resources/data/dreamland/tags/items/tar_bark_logs.json`
- `src/main/resources/data/dreamland/worldgen/biome/hive.json`
- `src/main/resources/data/dreamland/worldgen/biome/jeweled_forest.json`
- `src/main/resources/data/dreamland/worldgen/biome/midas_caves.json`
- `src/main/resources/data/dreamland/worldgen/biome/tar_deltas.json`
- `src/main/resources/data/dreamland/worldgen/biome/toxic_jungle.json`
- `src/main/resources/data/minecraft/recipes/breather_helmet_smithing.json`
- `src/main/resources/data/minecraft/tags/blocks/logs.json`
- `src/main/resources/data/minecraft/tags/blocks/logs_that_burn.json`
- `src/main/resources/data/minecraft/tags/items/logs.json`
- `src/main/resources/data/minecraft/tags/items/logs_that_burn.json`
- `src/main/resources/pack.mcmeta`

## Added files (74)

- `src/main/java/com/github/dragoni7/dreamland/api/DreamlandHooks.java`
- `src/main/resources/META-INF/COPYING.GPL-3.0.txt`
- `src/main/resources/META-INF/LICENSE.txt`
- `src/main/resources/META-INF/NOTICE.txt`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/categories/biomes.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/categories/blocks.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/categories/items.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/categories/mobs.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/biomes/hive.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/biomes/jeweled_forest.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/biomes/midas_caves.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/biomes/tar_deltas.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/biomes/toxic_jungle.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/budding_gold.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/fossilized_egg.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/hive_weaver.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/kunzite_point.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/midashroom.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/mold.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/necrathene_ore.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/opal_potion_diffuser.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/purified_dust.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/purity_ore.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/spore_node.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/blocks/tar.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/breather_helmet.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/hive_jelly.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/larva_symbiote_helmet.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/necrathene_armor.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/opal.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/items/precious_opal.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/mobs/bumblebeast.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/mobs/larva.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/mobs/ooze.json`
- `src/main/resources/assets/dreamland/patchouli_books/dreamland_guide_book/en_us/entries/mobs/opal_shell.json`
- `src/main/resources/data/dreamland/advancements/recipes/food/cod_from_pufferfish.json`
- `src/main/resources/data/dreamland/advancements/recipes/misc/slime_ball_from_ooze.json`
- `src/main/resources/data/dreamland/loot_tables/blocks/ancient_egg.json`
- `src/main/resources/data/dreamland/recipes/cod_from_pufferfish.json`
- `src/main/resources/data/dreamland/recipes/slime_ball_from_ooze.json`
- `src/main/resources/data/dreamland/tags/items/guide_book.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/decayed_vegetation.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/filled_hive_block.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/glowing_mold_wood.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_copper.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_copper_large.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_diamond.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_diamond_large.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_gold.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_gold_lower.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_iron_middle.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_iron_upper.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_lapis.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_redstone.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/hive_redstone_lower.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_copper_large_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_copper_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_diamond_large_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_diamond_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_emerald_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_iron_middle_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_iron_small_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_iron_upper_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_lapis_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_redstone_lower_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/kunzite_redstone_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/mold_growth.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/necrathene_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/placed_mold_puff_tree.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/porous_stone_underground.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/purity_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/tar_soil_ore.json`
- `src/main/resources/data/dreamland/worldgen/placed_feature/toxic_vegetation.json`
- `src/main/resources/data/minecraft/tags/blocks/replaceable_by_trees.json`

## Removed files (53)

31 Patchouli book files moved from data/ to assets/ (Patchouli for 1.20 loads books from resource packs). The others:

- `src/main/java/com/github/dragoni7/dreamland/client/render/BumbleBeastEyeEntityRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/client/render/LarvaEyesEntityRenderer.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/biome/DreamlandBiomeFeatures.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/biome/DreamlandOverworldBiomes.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/DreamlandConfiguredFeatures.java`
- `src/main/java/com/github/dragoni7/dreamland/common/world/feature/DreamlandFeaturePlacements.java`
- `src/main/java/com/github/dragoni7/dreamland/core/registry/DreamlandBiomes.java`
- `src/main/java/com/github/dragoni7/dreamland/data/AddBiomeTags.java`
- `src/main/java/com/github/dragoni7/dreamland/data/AddBlockTags.java`
- `src/main/java/com/github/dragoni7/dreamland/data/AddFluidTags.java`
- `src/main/java/com/github/dragoni7/dreamland/data/AddItemTags.java`
- `src/main/java/com/github/dragoni7/dreamland/data/BaseLootTableProvider.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DataGenerators.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DreamlandBlockStates.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DreamlandItemModels.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DreamlandLanguageProvider.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DreamlandLootTables.java`
- `src/main/java/com/github/dragoni7/dreamland/data/DreamlandRecipes.java`
- `src/main/resources/data/minecraft/advancements/recipes/food/cod.json`
- `src/main/resources/data/minecraft/advancements/recipes/misc/slime_ball.json`
- `src/main/resources/data/minecraft/recipes/cod.json`
- `src/main/resources/data/minecraft/recipes/slime_ball.json`
