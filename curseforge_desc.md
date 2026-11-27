# Exploding Nether Ores Reforged (1.21.1)

**High-risk, high-reward Nether & End ore generation with classic mining hazards, Netherfish, and smart mod integration!**

Exploding Nether Ores Reforged brings rich ore deposits into the Nether and the End while keeping you on your toes with classic hazard mechanics. Built for Minecraft 1.21.1 on NeoForge, this mod generates native Nether and End versions of vanilla and modded ores, complete with explosive chain reactions, Zombified Piglin aggravation, fire-immune Netherfish, Infested Netherrack, and automatic cross-mod tag compatibility — perfect for a Tekkit-flavoured modpack.

---

## Features & Mechanics

### Native Nether & End Ore Generation

- **Nether Generation:** 26 Nether ores (plus Infested Netherrack) target `#c:netherracks` across all `#c:is_nether` biomes, supporting modded Nether biomes and netherrack variants without hard dependencies.
- **End Generation (2.2.0+):** 30 End ores — including very rare buried End Ancient Debris — target `#c:end_stones` across all `#c:is_end` biomes (main island, outer islands, and modded End biomes).
- **Smart Mod Compatibility:** Vanilla-material ores always generate. Modded ores only generate when a matching mod is installed (Mekanism, Create, Extreme Reactors, NuclearCraft, Electrodynamics, IndustrialCraft 2 / Classic / Nostalgia, Immersive Engineering, Thermal Foundation, Tinkers' Construct, Project Red, BluePower, Forestry) or when another mod populates the corresponding `c:ores/*`, `c:raw_materials/*`, `c:gems/*`, `c:dusts/*`, or `c:ingots/*` tags.
- **Vanilla Parity:** Ores drop vanilla-style experience, match vanilla drop counts and Fortune rules, and support smelting/blasting of Silk-Touched vanilla-material ores. Ancient Debris variants match vanilla hardness, blast resistance, diamond-pickaxe tier, sound, and map color.

### Nether Ore Hazards

Mining ores in the Nether isn't safe — that's the entire point! Breaking a Nether ore without Silk Touch in Survival triggers explosive reactions, angers nearby Zombified Piglins, and can spawn Netherfish.

- **Zombified Piglin Aggro:** Breaking Nether ores without Silk Touch angers nearby Zombified Piglins through walls (12 blocks on Easy, 24 on Normal, 32 on Hard). Only real survival players trigger hazards — machines, fake players, Creative, and Spectator players do not.
- **Explosion Priming & Chain Reactions:** Non-Silk-Touch breaks have a chance to prime up to 26 adjacent Nether ores. Primed ores hiss like TNT and explode after 4 seconds (80 ticks). On Normal and Hard difficulties, destructive explosions can chain into further Nether ores.
- **Unstable Fake Drops:** Mining an already-primed ore without Silk Touch yields one unstackable unstable fake ore that cannot be placed or used in ore-processing recipes, while the explosion still happens.
- **Silk Touch Safety:** Using Silk Touch completely neutralizes Piglin anger, explosion priming, and Netherfish spawns, and safely defuses any already-primed ore.
- **Nether Quartz Pickaxe:** Mining with a Nether Quartz Pickaxe halves Zombified Piglin anger radius, explosion chance, and Netherfish spawn chance. Works with Applied Energistics 2's pickaxe, and registers a standalone fallback pickaxe & recipe when AE2 is not installed so there is no duplicate item.

| Difficulty | Piglin Anger Radius | Explosion Chance (per adjacent ore) | Explosion Power | Chain Reactions |
|---|---:|---:|---:|---|
| Peaceful | Disabled | Disabled | — | — |
| Easy | 12 Blocks | 9.0% | Power 1 | NO |
| Normal | 24 Blocks | 7.5% | Power 2 | YES |
| Hard | 32 Blocks | 15.0% | Power 3 | YES |

### Netherfish & Infested Netherrack (2.2.0+)

- **Netherfish:** A fire-immune Nether relative of the Silverfish (10 HP, 2 melee damage) whose melee hits briefly set targets on fire. Includes a Netherfish Spawn Egg in the creative tab.
- **Ore Mining Spawns:** Mining Nether ores without Silk Touch has a configurable chance (default 7.5%, halved by a Nether Quartz Pickaxe) to spawn a Netherfish.
- **Infested Netherrack:** Generates naturally across Nether biomes disguised as ordinary Netherrack, breaks in half the time, drops plain Netherrack with Silk Touch, and releases a Netherfish otherwise. Hurt Netherfish wake nearby Infested Netherrack, and idle Netherfish can burrow back into Netherrack (respecting `mobGriefing`).

### Configuration

All worldgen and hazard behaviors are configurable in `config/explodingnetherores-common.toml`, including independent switches for Nether worldgen, End worldgen, Infested Netherrack generation, Netherfish spawn chance and fire duration, Piglin anger ranges, explosion chances/power, chain reactions, and unstable drops. Worldgen JSON is fully data-driven and can be customized via datapacks.

---

### Important Distinction (Don't Bug Report Please)

This mod only controls Zombified Piglin ore anger and Netherfish. It does not control:
- **Regular Piglins** — these attack on sight if you are not wearing gold armor.
- **Piglin Brutes** — these attack on sight regardless.
- **Vanilla Nether gold ore, gilded blackstone, and bastion chests** — these anger Piglins through vanilla mechanics.

If the mobs attacking you are regular Piglins or Brutes, that is vanilla behavior and not caused by this mod.

---

## Requirements

- **Minecraft Version:** 1.21.1
- **Mod Loader:** NeoForge 21.1.259 or newer (compatible across the 21.1.x series, tested up to 21.1.265)
- **Java:** Java 21

## Credits & Licensing

- **Author:** Hunter1M
- **CurseForge Project ID:** 1768671
- **Code License:** GNU LGPL v3.0 / GNU LGPL v2.1 (code was mostly rewritten and adapted where possible from Nether Foundation and IC2Magma).
- **Art & Assets:** Fallback Nether Quartz Pickaxe uses the 1.21.1 Applied Energistics 2 model, texture, and recipe (Credit: Applied Energistics 2, LGPL-3.0).
- **Translations:** English (US/UK), Korean, Brazilian Portuguese, Russian, and Simplified Chinese.
