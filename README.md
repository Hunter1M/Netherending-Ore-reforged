# Exploding Nether Ores Reforged

### Overview
A reforged continuation of the Netherending Ores concept: ores for the Nether and the End, with the classic Nether ore hazards.

- **Author:** Hunter1M
- **CurseForge Project ID:** 1768671

The internal mod ID is now `explodingnetherores`. Worlds, datapacks, and configs using the old `netherendingores` ID are not migrated.

This branch targets **Minecraft 1.21.1** with **NeoForge 21.1.259 or newer within the 21.1.x line** and **Java 21**. It is built against 21.1.259 so it remains compatible with every 21.1.x release from that version onward (including the latest 21.1.265).

### Ore Generation
Native Nether and End worldgen are included.
- **Nether:** All 26 Nether ores (plus Infested Netherrack) target the `c:netherracks` block tag and are added to the `c:is_nether` biome tag in the `underground_ores` generation step.
- **End:** All 30 End ores (including very rare buried End Ancient Debris with air-exposed blocks discarded) target the `c:end_stones` block tag and are added to the `c:is_end` biome tag in the `underground_ores` generation step.

The biome tags are important for compatibility: `c:is_nether` includes `minecraft:is_nether` and `c:is_end` includes `minecraft:is_end`, so modded Nether and End biomes receive these ores without hard dependencies. Mods that add netherrack or end stone variants can opt into `c:netherracks` or `c:end_stones` to have ores replace those variants.

Default placement values:

| Ore | Vein size | Count per chunk | Y range | Height distribution |
|---|---:|---:|---|---|
| Nether Coal | 16 | 8 | 10-118 | Uniform |
| Nether Copper | 8 | 8 | 10-118 | Uniform |
| Nether Diamond | 3 | 4 | 10-118 | Uniform |
| Nether Emerald | 2 | 3 | 10-118 | Uniform |
| Nether Iron | 8 | 8 | 10-118 | Uniform |
| Nether Lapis | 6 | 6 | 10-118 | Uniform |
| Nether Redstone | 8 | 6 | 10-118 | Uniform |
| Nether Lead | 6 | 6 | 10-118 | Uniform |
| Nether Nickel | 6 | 4 | 10-118 | Uniform |
| Nether Osmium | 7 | 8 | 10-118 | Uniform |
| Nether Ruby | 3 | 6 | 10-118 | Uniform |
| Nether Sapphire | 3 | 6 | 10-118 | Uniform |
| Nether Silver | 4 | 6 | 10-118 | Uniform |
| Nether Tin | 8 | 8 | 10-118 | Uniform |
| Nether Uranium | 2 | 3 | 10-118 | Uniform |
| Nether Yellorite | 2 | 3 | 10-118 | Uniform |
| Nether Zinc | 5 | 3 | 10-118 | Uniform |
| Nether Amethyst | 3 | 4 | 10-118 | Uniform |
| Nether Apatite | 6 | 6 | 10-118 | Uniform |
| Nether Cinnabar | 4 | 4 | 10-118 | Uniform |
| Nether Fluorite | 4 | 4 | 10-118 | Uniform |
| Nether Green Sapphire | 3 | 6 | 10-118 | Uniform |
| Nether Niter | 4 | 5 | 10-118 | Uniform |
| Nether Sulfur | 4 | 6 | 10-118 | Uniform |
| Nether Teslatite | 4 | 8 | 10-118 | Uniform |
| Nether Tungsten | 4 | 4 | 10-118 | Uniform |

These values come from the historical Netherending Ores CoFH World configs where available. Newer ores use values matched to their material family. The generated worldgen JSON is data-driven and can be overridden by datapacks.

### Conditional Mod Ores
Only the vanilla-material ores (coal, copper, diamond, emerald, iron, lapis, redstone) always generate. Every other Nether ore is gated by installed mods and/or matching common tags:

| Ore | Built-in provider checks |
|---|---|
| Nether Tin | Mekanism, NuclearCraft, Electrodynamics, IC2 / IC2 Classic / IC2: Nostalgia, Thermal Foundation, Forestry, Project Red Exploration |
| Nether Lead | Mekanism, NuclearCraft, Electrodynamics, IC2 / IC2 Classic / IC2: Nostalgia, Thermal Foundation, Immersive Engineering |
| Nether Silver | NuclearCraft, Electrodynamics, IC2 Classic / IC2: Nostalgia, Thermal Foundation, Immersive Engineering, Project Red Exploration |
| Nether Nickel | Thermal Foundation, Immersive Engineering, NuclearCraft |
| Nether Osmium | Mekanism |
| Nether Uranium | Mekanism, NuclearCraft, Electrodynamics, IC2 / IC2 Classic / IC2: Nostalgia, Extreme Reactors, Immersive Engineering |
| Nether Zinc | Create, NuclearCraft |
| Nether Yellorite | Extreme Reactors (Big Reactors) |
| Nether Apatite | Thermal Foundation, Forestry |
| Nether Cinnabar | Thermal Foundation, Thaumcraft |
| Nether Fluorite | Mekanism, NuclearCraft, Electrodynamics |
| Nether Niter | Electrodynamics, Thermal Foundation, Immersive Engineering |
| Nether Sulfur | Mekanism, NuclearCraft, Electrodynamics, Thermal Foundation, Immersive Engineering |
| Nether Ruby / Sapphire / Green Sapphire | Project Red |
| Nether Tungsten | Tag-only; enabled when a mod supplies tungsten tags |
| Nether Teslatite | BluePower, or any other mod supplying teslatite |
| Nether Amethyst | Tag-only; only when another mod adds an amethyst ore |

The gate also passes when a matching common item or block tag contains an entry from another mod. This means mods not listed above can opt in simply by adding their materials to tags such as `c:ores/tin`, `c:raw_materials/tin`, `c:gems/ruby`, `c:dusts/sulfur`, or `c:ingots/tungsten`. For example, any BuildCraft or IndustrialCraft version that registers common ore tags will enable the matching Nether ore automatically.

BuildCraft Community Edition 1.21.1 does not register metal ore tags, so no Nether ore is tied to it by default. IndustrialCraft ports that use a different mod ID or custom tags can be added to the checks once their item IDs are known.

Drop tables use the same compatibility approach: metals and tungsten prefer raw materials then ingots, sulfur/niter/cinnabar/fluorite prefer gems then dusts, green sapphire accepts peridot, yellorite accepts yellorium, and niter also accepts saltpeter (Electrodynamics and Immersive Engineering). Fluorite falls back to raw fluorite for Electrodynamics, and uranium accepts dust as a final fallback.

A few mods provide materials without adding them to common material tags. Those items are listed in small generated fallback tags with `required: false`, so they are used when the mod is present and ignored when it is not. This covers Thermal's niter, cinnabar, apatite, and sulfur, BluePower's teslatite dust, and optional fluorite items.

Vanilla-material ores match vanilla drop counts: copper drops 2-5 raw copper, lapis drops 4-9 lapis, and redstone drops 4-5 redstone. Other vanilla-material ores drop one item, with the standard Fortune ore bonus.

Ancient Debris variants use vanilla hardness, blast resistance, diamond-pickaxe requirement, sound, and map color. They still drop netherite scrap directly, and silk-touched Ancient Debris can also be smelted or blasted into scrap.

Only Nether and End ores have native generation. The Overworld and Deepslate ores are available for datapacks or worldgen mods to place.

### Drops and Tags
Ores are added to the `c:ores` block/item tags, their material-specific `c:ores/<material>` tags, the matching `c:ores_in_ground/<stone|deepslate|netherrack>` tags, `c:ore_rates/dense` or `c:ore_rates/singular`, and a per-ore tag (`explodingnetherores:<ore>`).

Nether and End ores of vanilla materials drop the matching vanilla item. Modded material ores try the matching common material tags (raw materials, ingots, gems, and dusts as appropriate), including compatibility aliases such as peridot for green sapphire and yellorium for yellorite, and fall back to dropping the ore block when no mod supplies a matching tag.

### Nether Ore Hazards

Nether ores use the classic risk/reward mechanics. Silk Touch disables both explosion priming and Zombified Piglin anger, and safely defuses an ore that was already primed.

| Difficulty | Piglin anger radius | Explosion chance per adjacent ore | Explosion power | Chain reactions |
|---|---:|---:|---:|---|
| Peaceful | Disabled | Disabled | - | - |
| Easy | 12 blocks | 9% | 1 | No |
| Normal | 24 blocks | 7.5% | 2 | Yes |
| Hard | 32 blocks | 15% | 3 | Yes |

- Breaking a Nether ore without Silk Touch angers nearby Zombified Piglins, even through walls. Switching the world to Peaceful clears their anger; switching back does not restore it.
- Only a real survival player starts the hazard. Fake players used by machines/automation, Creative players, and Spectator players do not anger Piglins or arm ores.
- This anger is local and short-lived. Only anger caused by this mod is cleared when affected Piglins are reloaded from a chunk or when the player rejoins; vanilla Piglin anger is left alone.
- Vanilla Nether gold ore, gilded blackstone, and bastion chests can still anger Piglins through vanilla mechanics; those are not controlled by this mod's ore gate.
- Regular Piglins and Piglin Brutes are separate vanilla mobs: regular Piglins attack players who are not wearing gold armor, and Brutes attack on sight.
- When this mod angers Piglins, it writes a log line containing the ore name and position, which helps distinguish it from vanilla anger.
- Every non-Silk-Touch break rolls the explosion chance for each of the 26 directly adjacent Nether ores. A primed ore plays the TNT fuse sound and explodes after 80 ticks (4 seconds), whether or not its block is still there.
- Mining with a Nether Quartz Pickaxe halves both the explosion chance and the Zombified Piglin anger radius. This works with this mod's fallback pickaxe and with Applied Energistics 2's original pickaxe.
- Mining a primed ore without Silk Touch gives one fake ore with the real ore's name and appearance. It is a separate item, so it cannot be placed, used in ore-processing recipes, or matched by `c:ores` tags. The explosion still happens.
- On Normal and Hard, explosions can prime further ores, producing chain reactions. On Easy, only the initial mining roll can prime ores.
- Nether ores use the classic low blast resistance so an explosion can destroy them and feed the next link in the chain.
- Switching the difficulty to Peaceful also defuses any armed ores.
- **Netherfish & Infested Netherrack:** Mining a Nether ore without Silk Touch has a configurable chance (default 7.5%, halved by a Nether Quartz Pickaxe) to spawn a fire-immune Netherfish whose melee hits briefly ignite the target. Infested Netherrack also generates naturally across `#c:is_nether`, releases a Netherfish when mined without Silk Touch (or drops plain Netherrack with Silk Touch), wakes nearby Infested Netherrack when hurt, and allows idle Netherfish to burrow back into Netherrack.
- Some Nether ore textures intentionally blend into netherrack and are hard to spot.

Hazard and worldgen values are configurable in `config/explodingnetherores-common.toml`: master switches (`worldgenEnabled`, `netherWorldgenEnabled`, `endWorldgenEnabled`, `hazardsEnabled`), anger ranges, explosion chances/power, chain reactions, unstable drops, and Netherfish settings (`netherfishEnabled`, `infestedNetherrackWorldgenEnabled`, `netherfishOreSpawnChance`, `netherfishIgniteSeconds`).

### Recipes
Silk-touched vanilla-material ores can be smelted or blasted into their vanilla products: iron, gold, and copper ingots, quartz, and netherite scrap. Modded-material ores are left to the installed mod's own ore-processing recipes, which normally use the `c:ores/<material>` tags.

The Nether Quartz Pickaxe is included as a fallback when Applied Energistics 2 is not installed. Its item and recipe are disabled when AE2 is present, so there is no duplicate tool. The fallback recipe uses `c:gems/quartz` and `c:rods/wooden`.

### Development

Requirements:
- Java 21
- Internet access for the first Gradle/NeoForge setup

Common commands:

```text
gradlew.bat build
gradlew.bat runClient
gradlew.bat runServer
gradlew.bat runData
gradlew.bat runGameTestServer
```

`runData` regenerates the contents of `src/generated/resources` from the providers in `org.icannt.netherendingores.datagen`. `runGameTestServer` runs the automated GameTests for hazards, unstable drops, tags, Ancient Debris parity, and the optional AE2 fallback pickaxe.

### Code License
Code license was MIT for mod versions less than 1.4 but has been changed to GNU LGPL v3.0 as classes and parts of classes from Nether Foundation is now included in the source.\
Used with permission. https://github.com/TehSeph/NetherFoundation/ \
One class in the mod is GNU LGPL v2.1 from https://github.com/slump64/IC2Magma/blob/master/src/main/java/com/lavx64/ic2magma/recipes/IC2RecipeInput.java

### Art Licensing
License for textures based off of third party assets are as per their originating licenses:\
Uses the "ore" portions only of Thermal Foundation, Extreme Reactors, Tinkers' Construct, Applied Energistics 2, Mekanism, Aether Legacy/II, Project Red & Matter Overdrive textures.\
The fallback Nether Quartz Pickaxe item texture, model, and recipe are adapted from Applied Energistics 2 (https://github.com/AppliedEnergistics/Applied-Energistics-2), licensed under LGPL-3.0.\
Uranium texture is from scratch based off vanilla iron as Industrial Craft 2 is not open source.\
Zinc texture is based off Railcraft's ore and is intended to be used for intermod integration as per license.
Other art is per "LICENSE.md"

### Code Credits
Current maintainer and author - Hunter1M\
Nether Foundation Mod Project - TehSeph\
ICannt.org Team Member - LiamEarle (PrinceCat)

### Translation Credits
Brazilian Portuguese - SAMUELPV\
Korean - mindy15963\
Russian - Mr_Krab\
Simplified Chinese - G2159687 (K W)\
Translations are ported from the original 1.12 language files. Ores added after that version fall back to English until translated.
