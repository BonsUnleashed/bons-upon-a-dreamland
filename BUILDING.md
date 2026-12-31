# Building Bons Upon a Dreamland

The released file is two mods in one jar. Each has its own folder here, with its own Gradle build.

| Folder | Mod id | What it is |
|---|---|---|
| `dreamland/` | `dreamland` | dragoni7's Dreamland 1.2.0.6, ported to Minecraft 1.20.1. `PORTING-NOTES.md` in it lists every changed file. |
| `bons-upon-a-dreamland/` | `dreamland_expansion` | everything that is new |

You need a Java 17 or newer JDK. Gradle fetches Java 17 for the compiler itself.

1. **The port.** Run `gradlew build` in `dreamland/`. The result is `build/libs/Dreamland-forge-1.20.1-1.3.2.jar`.
2. **Our part.** Put these four jars into a new folder `bons-upon-a-dreamland/libs`. They are not included here.

   | Jar | Where it comes from |
   |---|---|
   | `Dreamland-forge-1.20.1-1.3.2.jar` | step 1 |
   | `TerraBlender-forge-1.20.1-3.0.1.10.jar` | TerraBlender |
   | `jei-1.20.1-forge-15.71.0.224.jar` | Just Enough Items (compile time only) |
   | `Jade-1.20.1-forge-11.13.3.jar` | Jade (compile time only) |

   Then run `gradlew build` in `bons-upon-a-dreamland/`. The result is `build/libs/dreamland_expansion-1.20.1-2.4.0.jar`. A second, empty jar (`dlqa-1.jar`) belongs to our test fixture, which is not part of the mod; ignore it.
3. **The one file.** With Python 3, from this folder:

   `python make_one.py --outer <jar of step 2> --nested <jar of step 1> --out bons_upon_a_dreamland-1.20.1-2.4.0.jar`

   The script adds the port's jar unchanged as `META-INF/jarjar/Dreamland-forge-1.20.1-1.3.2.jar`, and the list Forge reads beside it.

Built this way, both jars have the same files as the released ones, byte for byte. Only their `META-INF/MANIFEST.MF` differs: it holds the time of the build.

Most files under `src/main/resources` of our part are written by generator scripts. The generated files are the ones here, and they are what the jar is built from.
