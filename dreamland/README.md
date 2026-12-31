# Dreamland for Minecraft 1.20.1 (Forge)

An unofficial port of **Dreamland** by **dragoni7**, with artwork contributions by oniyannasama, from Minecraft 1.19.2 to Minecraft 1.20.1. The biomes, creatures, blocks and art are theirs. The original mod is licensed under the GNU LGPL-3.0, and so is this port.

Original mod: Dreamland Biomes 1.2.0.6 for Minecraft 1.19.2. Source: github.com/dragoni7/Dreamland-1.19.2

The port is published inside the file of **Bons Upon a Dreamland**, which adds to it: github.com/BonsUnleashed/bons-upon-a-dreamland

## What is in it

Five fantasy biomes, as in 1.2.0.6:

- **Toxic Jungle**: giant black and white mold trees, spore puffs, glowing mold wood, falling spores, a fog that hurts the unprotected, and purifying crystals deep below.
- **Jeweled Forest**: plum birch trees on flowering grass, opal clusters, amethyst and calcite rocks, white pollen in the air, Opal Shells and the occasional Bumble Beast.
- **Tar Deltas**: purple tar mud, dried tar hills, tar lakes and springs, fossil bones and skeletons, and the Ooze.
- **Hive** (cave): hive blocks, hive strands and combs, jelly clusters, hive ores and the Larva.
- **Midas Caves** (cave): kunzite stone and crystals, gold geodes, golden moss and the giant Midashroom.

Plus their blocks, wood sets, armor (Breather Helmet, Larva Symbiote, Necrathene set), items, effects and the guide book.

## Requirements

- Minecraft 1.20.1 with Forge 47
- TerraBlender 3.0.1 or newer
- GeckoLib 4.2 or newer (tested with 4.8.4)
- Patchouli is optional. With it you get the guide book.

Needed on the server and on every client.

## Settings

`config/dreamland-common.toml`

- `weight` (default 2): how much room TerraBlender gives the Dreamland biomes. A larger number makes them more common. 0 switches the placement off and keeps the biomes themselves, for packs that place them another way.
- Whether mold blocks and spore nodes spread, how long the Antagonized effect lasts, and the Midashroom's gold chance.

Extra spawn rolls for the four creatures are in the server config of each world (`serverconfig/dreamland-server.toml`).

## What is different from 1.2.0.6

The port keeps the original as it was. Changes are what Minecraft 1.20.1 needs, plus bug fixes. The full list is in CHANGELOG.md, and PORTING-NOTES.md names every changed file.

## License

GNU Lesser General Public License v3.0 (LICENSE.txt, with the GPL-3.0 it builds on in COPYING.GPL-3.0.txt). The complete source of this port is in the sources archive next to the jar.
