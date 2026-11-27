Exploding Nether Ores Reforged 2.2.0
Minecraft 1.21.1 | NeoForge 21.1.259+ | Java 21

2.2.0 adds native End ore generation, introduces the Netherfish mob and Infested Netherrack, and delivers a wide set of hazard, tag, translation, and parity bug fixes.

HIGHLIGHTS
- Added native End ore generation across all End biomes (#c:is_end) for all 30 End ores, including rare buried End Ancient Debris.
- Implemented the fire-immune Netherfish mob, Infested Netherrack block, and Netherfish Spawn Egg.
- Fixed corrupted non-English translations, Piglin anger cleanup, Wind Charge / mobGriefing explosion priming, unstable drop block interaction, and tool/tag parity issues.
- Expanded the automated GameTest suite from 7 to 15 passing tests.

END ORE GENERATION
- All 30 End ores now generate natively in #c:end_stones across #c:is_end biomes (main island, outer islands, and modded End biomes).
- End Ancient Debris generates very rarely (Y 10-55 triangle, air-exposed blocks discarded) to match vanilla Ancient Debris rarity.
- Modded End ores (including End Cobalt Ore for Tinkers' Construct / NuclearCraft / c:*/cobalt tags) share the same conditional mod and tag gates as Nether ores.
- Added separate worldgen switches in config: worldgenEnabled (master), netherWorldgenEnabled, and endWorldgenEnabled.

NETHERFISH & INFESTED NETHERRACK
- Added the Netherfish (explodingnetherores:netherfish): fire-immune Nether relative of the Silverfish (10 HP, 2 melee damage, 5 XP, arthropod tag) that briefly sets targets on fire on melee hit (default 3s, configurable).
- Mining a Nether ore without Silk Touch now has a configurable chance to spawn a Netherfish (default 7.5%, halved by a Nether Quartz Pickaxe, disabled by Silk Touch or Peaceful).
- Added Infested Netherrack (explodingnetherores:infested_netherrack) generating across #c:is_nether: visually identical to Netherrack, breaks in half the time, drops plain Netherrack with Silk Touch, and releases a Netherfish otherwise.
- Hurt Netherfish wake nearby Infested Netherrack blocks, and idle Netherfish can burrow back into Netherrack (both respect mobGriefing).
- Added the Netherfish Spawn Egg and Infested Netherrack to the creative tab, plus config options: netherfishEnabled, infestedNetherrackWorldgenEnabled, netherfishOreSpawnChance, and netherfishIgniteSeconds.

FIXES
- Fixed CP437/UTF-8 mojibake corruption in Korean, Brazilian Portuguese, Russian, and Simplified Chinese language files, and added translations for Netherfish, Infested Netherrack, and Netherfish Spawn Egg.
- Fixed Piglin ore-anger cleanup failing after 20-39 seconds of world time on chunk reload, player rejoin, and Peaceful toggles; matched rejoin cleanup strictly to the joining player and preserved vanilla anger when a player directly attacks a Piglin.
- Fixed non-destructive explosions (Wind Charges, Breeze Wind Charges, and mobGriefing=false blasts) arming and detonating Nether ores, and added the TNT prime sound when explosions chain-arm ores.
- Fixed holding an unstable ore preventing interaction with chests, doors, furnaces, and other blocks; gave unstable_* items default unstable_ore and lore components and zeroed XP on unstable drops.
- Fixed breaking Nether ores with the wrong tool or bare hand bypassing Piglin anger and explosion priming.
- Fixed Nether and End Redstone Ore requiring only a Stone Pickaxe instead of an Iron Pickaxe.
- Added missing alias tags (c:ores/yellorium, c:ores/saltpeter, c:ores/peridot) for both block and item tags.
- Tightened mod-ID worldgen gates (removed Thermal from Zinc and NuclearCraft from Osmium/Tungsten) to avoid spawning unprocessable orphan ores.
- Added vanilla-parity ore XP drops via DropExperienceBlock and removed Fortune multiplication from Ancient Debris variants.
- Added the missing particle texture on the creative tab block model and made armed ore timer entities immune to piston pushing.

TECHNICAL
- 15 automated GameTests covering End worldgen, Netherfish, Infested Netherrack, hazards, non-destructive explosions, Piglin anger tracking, Redstone harvest tier, alias tags, unstable drops, Ancient Debris, and the AE2 pickaxe fallback.
- Requires Java 21.

---

Exploding Nether Ores Reforged 2.1.0
Minecraft 1.21.1 | NeoForge 21.1.259+ | Java 21

2.1.0 is a feature and bug-fix release focused on Nether ore compatibility, hazard behavior, translations, and the optional Applied Energistics 2 tool.

HIGHLIGHTS
- Added a fallback Nether Quartz Pickaxe adapted from Applied Energistics 2.
- Ported the original 1.12 translations for five locales.
- Added complete c:ore_rates/*, c:ores_in_ground/*, and per-ore tags.
- Added 7 automated GameTests covering hazards, drops, tags, Ancient Debris, and AE2 behavior.

NETHER QUARTZ PICKAXE
- Added a fallback Nether Quartz Pickaxe using the 1.21.1 Applied Energistics 2 model, texture, and recipe. Credit: Applied Energistics 2, LGPL-3.0.
- Registered only when AE2 is not installed. With AE2 present, AE2's own pickaxe is used and the fallback recipe is disabled, so there is no duplicate item.
- Mining with the fallback pickaxe or ae2:nether_quartz_pickaxe halves the explosion chance and Zombified Piglin anger radius.
- Added to minecraft:pickaxes and c:tools/mining_tool when available.

NETHER ORE HAZARDS
- Silk Touch disables explosion priming and Piglin anger, and defuses an already primed ore.
- Only real survival players trigger hazards. Machines and fake players, Creative players, and Spectator players do not.
- Peaceful clears this mod's Piglin anger and defuses any armed ores.
- Normal and Hard allow chain reactions; Easy does not.
- Unstable drops are now dedicated unstable_<ore> items. They cannot be placed, used in ore-processing recipes, or matched by c:ores/* tags.

ORE GENERATION AND COMPATIBILITY
- Nether ores target c:netherracks and generate through c:is_nether, so modded Nether biomes and netherrack variants work without hard dependencies.
- Modded Nether ores are gated by installed mods and common tags. Other mods can opt in with tags such as c:ores/<material>, c:raw_materials/<material>, c:gems/<material>, and c:dusts/<material>.
- Added c:ores_in_ground/stone, c:ores_in_ground/deepslate, and c:ores_in_ground/netherrack tags.
- Added c:ore_rates/dense for copper, lapis, and redstone; c:ore_rates/singular for all other ores.
- Drop tables prefer raw materials, ingots, gems, and dusts as appropriate, with aliases such as peridot for green sapphire, yellorium for yellorite, and saltpeter for niter.
- Vanilla-material ores match vanilla drop counts, including the Fortune bonus.
- Ancient Debris variants now match vanilla hardness, blast resistance, diamond-pickaxe requirement, sound, and map color. They drop netherite scrap and can be smelted or blasted from Silk Touch.
- Worldgen remains data-driven and can be overridden by datapacks.

RECIPES
- Added smelting and blasting recipes for Silk-Touched vanilla-material ores: iron, gold, copper, quartz, and netherite scrap.
- Modded-material ores continue to use the installed mod's own processing recipes.

TRANSLATIONS
- Ported English (UK), Korean, Brazilian Portuguese, Russian, and Simplified Chinese from the original 1.12 language files.
- Ores added after 1.12 fall back to English until translated.

FIXES
- Fixed optional pickaxe tag entries so they do not reference a missing item when AE2 is installed.
- Fixed ore generation gates and drops for several modded ores.
- Fixed unstable drops being usable as normal ore items.
- Fixed hazards triggering from automation, Creative, or Spectator players.
- Fixed Piglin anger cleanup so only anger caused by this mod is cleared.
- Fixed missing Ancient Debris parity and cooking recipes.

TECHNICAL
- Version: 2.1.0
- Author: Hunter1M
- CurseForge Project ID: 1768671
- 7 automated GameTests cover hazards, unstable drops, tags, Ancient Debris, and the AE2 fallback.
- Tested with AE2 absent and with an AE2 marker mod present.
- Requires Java 21.
