package org.icannt.netherendingores.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config for worldgen and Nether ore hazards.
 */
public final class NeoConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue WORLDGEN_ENABLED = BUILDER
            .comment("Master switch for all native ore and infested block generation. Existing chunks are unaffected.")
            .define("worldgenEnabled", true);

    public static final ModConfigSpec.BooleanValue NETHER_WORLDGEN_ENABLED = BUILDER
            .comment("Enable native Nether ore generation. Existing chunks are unaffected.")
            .define("netherWorldgenEnabled", true);

    public static final ModConfigSpec.BooleanValue END_WORLDGEN_ENABLED = BUILDER
            .comment("Enable native End ore generation. Existing chunks are unaffected.")
            .define("endWorldgenEnabled", true);

    public static final ModConfigSpec.BooleanValue HAZARDS_ENABLED = BUILDER
            .comment("Master switch for Zombified Piglin anger, armed ores, explosions, and Netherfish mining hazards.")
            .define("hazardsEnabled", true);

    public static final ModConfigSpec.BooleanValue ANGER_PIGLINS = BUILDER
            .comment("Anger nearby Zombified Piglins when a real survival player mines a Nether ore without Silk Touch.")
            .define("angerPiglins", true);

    public static final ModConfigSpec.BooleanValue EXPLODE_ORES = BUILDER
            .comment("Allow mined Nether ores to arm and explode adjacent Nether ores.")
            .define("explodeOres", true);

    public static final ModConfigSpec.BooleanValue CHAIN_REACTIONS = BUILDER
            .comment("Allow explosions to arm further Nether ores on difficulties that support chain reactions.")
            .define("chainReactions", true);

    public static final ModConfigSpec.BooleanValue UNSTABLE_DROPS = BUILDER
            .comment("Replace the drops of an armed ore with one unusable fake ore when mined without Silk Touch.")
            .define("unstableDrops", true);

    public static final ModConfigSpec.BooleanValue NETHERFISH_ENABLED = BUILDER
            .comment("Enable Netherfish spawning from mined Nether ores and Infested Netherrack.")
            .define("netherfishEnabled", true);

    public static final ModConfigSpec.BooleanValue INFESTED_NETHERRACK_WORLDGEN_ENABLED = BUILDER
            .comment("Enable Infested Netherrack generation in Nether biomes. Existing chunks are unaffected.")
            .define("infestedNetherrackWorldgenEnabled", true);

    public static final ModConfigSpec.DoubleValue NETHERFISH_ORE_SPAWN_CHANCE = BUILDER
            .comment("Percent chance to spawn a Netherfish when a real survival player mines a Nether ore without Silk Touch. Halved with a Nether Quartz Pickaxe. Set to 0 to disable.")
            .defineInRange("netherfishOreSpawnChance", 7.5D, 0.0D, 100.0D);

    public static final ModConfigSpec.IntValue NETHERFISH_IGNITE_SECONDS = BUILDER
            .comment("Seconds a Netherfish melee hit sets the target on fire. Set to 0 to disable ignition.")
            .defineInRange("netherfishIgniteSeconds", 3, 0, 15);

    public static final ModConfigSpec.IntValue EASY_ANGER_RANGE = BUILDER
            .comment("Zombified Piglin anger radius on Easy.")
            .defineInRange("easyAngerRange", 12, 0, 128);

    public static final ModConfigSpec.IntValue NORMAL_ANGER_RANGE = BUILDER
            .comment("Zombified Piglin anger radius on Normal.")
            .defineInRange("normalAngerRange", 24, 0, 128);

    public static final ModConfigSpec.IntValue HARD_ANGER_RANGE = BUILDER
            .comment("Zombified Piglin anger radius on Hard.")
            .defineInRange("hardAngerRange", 32, 0, 128);

    public static final ModConfigSpec.DoubleValue EASY_EXPLOSION_CHANCE = BUILDER
            .comment("Percent chance for each adjacent ore to arm on Easy. Set to 0 to disable.")
            .defineInRange("easyExplosionChance", 9.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue NORMAL_EXPLOSION_CHANCE = BUILDER
            .comment("Percent chance for each adjacent ore to arm on Normal. Set to 0 to disable.")
            .defineInRange("normalExplosionChance", 7.5D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue HARD_EXPLOSION_CHANCE = BUILDER
            .comment("Percent chance for each adjacent ore to arm on Hard. Set to 0 to disable.")
            .defineInRange("hardExplosionChance", 15.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue EASY_EXPLOSION_POWER = BUILDER
            .comment("Explosion power of an armed ore on Easy.")
            .defineInRange("easyExplosionPower", 1.0D, 0.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue NORMAL_EXPLOSION_POWER = BUILDER
            .comment("Explosion power of an armed ore on Normal.")
            .defineInRange("normalExplosionPower", 2.0D, 0.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue HARD_EXPLOSION_POWER = BUILDER
            .comment("Explosion power of an armed ore on Hard.")
            .defineInRange("hardExplosionPower", 3.0D, 0.0D, 10.0D);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private NeoConfig() {
    }

}
