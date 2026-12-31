# Bons Upon a Dreamland 2.4.0

First public version. One file: it carries Dreamland 1.3.2 for Minecraft 1.20.1, the port of dragoni7's mod, inside it.

Everything it contains is described in README.md. The versions before this one were only ever used in our own modpack, under the working title Dreamland Expansion, so there is nothing to upgrade from. One thing differs from those private builds: the furniture pieces for the Handcrafted mod are not part of the public version.

What changed in the port against Dreamland 1.2.0.6 is in the port's own changelog.

---

The port inside the file:

# Dreamland 1.3.2 for Minecraft 1.20.1

First public version of the port. Everything below is compared with Dreamland 1.2.0.6 for Minecraft 1.19.2.

## Needed for Minecraft 1.20.1

- Biomes and features are data files now. Thirty-two placed features that 1.2.0.6 defined only in code became JSON files with the same values, so the five biomes generate as before.
- GeckoLib 4 instead of GeckoLib 3: the four creatures, two projectiles, three armor sets and the Ancient Egg were moved over.
- The necrathene breather upgrade is a 1.20 smithing recipe. It needs no template.
- The guide book is loaded the way Patchouli for 1.20 expects.
- An unused, unfinished animation file was corrected so that GeckoLib 4 can load it.

## Fixes

- The slime ball recipe had the same id as Minecraft's own and replaced it, so slime blocks could not be turned back into slime balls. It has its own id now.
- The cod and potato recipes used the same ingredients, so cod could never be crafted. Cod now comes from purifying a pufferfish.
- Double slabs drop two slabs. Plum birch and tar bark leaves drop saplings and sticks without shears. The tar bark sapling could not be obtained in survival before.
- The log tags include wood, stripped logs and stripped wood, so stripped wood can be crafted into planks.
- Bumble Beasts and Larvae save all of their data. A Bumble Beast with honey no longer gives endless bottles after a reload.
- Midashroom conversion: other players see the converted block at once.
- Tarred is applied by the server for players and mobs, and the Toxic Jungle's no-healing rule is decided by the server.
- Two messages from the client are checked by the server now. Tarred only applies to something that is really in tar, and the spore node message cannot load chunks or reach far from the player.
- Spore nodes run on the server. Before, a node stopped after one burst until a player nearby looked at it. Mold therefore also spreads near players who are not looking. The setting that turns spreading off is unchanged.
- The Ancient Egg drops itself and has a proper collision shape.
- Baby Bumble Beasts are drawn at half size.
- The Ooze, Bumble Beast and Opal Shell have their own sound events with subtitles. The sounds themselves are the same. The Antagonized, Tarred and Decay effects have names.
- Larvae look for Antagonized targets once a second instead of every tick.
- Without Patchouli the game no longer logs an error about the guide book at every start. With Patchouli you get the book on your first join, as before.
- The description of the `weight` setting said the opposite of what the setting does. A larger number makes the biomes more common.

## World generation

- Large shapes such as porous spheres are placed inside the area a feature may write to. They generate whole instead of being cut flat at chunk borders, and thousands of error lines are gone from the log. This also holds when Distant Horizons generates far terrain.
- Giant mold trees over water reach down to the ground. Before, the trunk ended at the water surface. Where the ground is more than 12 blocks below, the tree is not built. Trees on land are unchanged.
- A plum birch that could not be placed no longer leaves its bee nest behind.
- The five biomes' temperature and downfall changed by 0.003, so that each has values no other biome uses. This is below anything the game shows.

## For add-ons

- `com.github.dragoni7.dreamland.api.DreamlandHooks`: mold spread, purified air and world generation features can be asked for permission by an add-on. Without an add-on nothing changes.
