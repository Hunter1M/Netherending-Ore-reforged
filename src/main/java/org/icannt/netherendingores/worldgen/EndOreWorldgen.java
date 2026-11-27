package org.icannt.netherendingores.worldgen;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.icannt.netherendingores.worldgen.NetherOreWorldgen.HeightDistribution;
import org.icannt.netherendingores.worldgen.NetherOreWorldgen.WorldgenCondition;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Explicit default End worldgen values for all 30 End ores.
 *
 * <p>Standard End ores target {@code c:end_stones} across {@code c:is_end}
 * biomes between Y 10 and Y 65. End Ancient Debris generates very rarely with
 * air-exposed blocks discarded, matching vanilla Ancient Debris rarity.</p>
 */
public final class EndOreWorldgen {

    private static final int DEFAULT_MIN_Y = 10;
    private static final int DEFAULT_MAX_Y = 65;

    private EndOreWorldgen() {
    }

    public record Settings(NeoOreBlocks ore, int veinSize, int countPerChunk, int minY, int maxY,
                           HeightDistribution distribution, float discardChanceOnAirExposure) {

        public Settings {
            if (ore == null || !ore.isEnd()) {
                throw new IllegalArgumentException("Worldgen settings require an End ore");
            }
            if (veinSize < 1 || veinSize > 64) {
                throw new IllegalArgumentException("Vein size must be between 1 and 64");
            }
            if (countPerChunk < 1) {
                throw new IllegalArgumentException("Count per chunk must be positive");
            }
            if (minY > maxY) {
                throw new IllegalArgumentException("Minimum Y must not exceed maximum Y");
            }
            if (discardChanceOnAirExposure < 0.0F || discardChanceOnAirExposure > 1.0F) {
                throw new IllegalArgumentException("Air exposure discard chance must be between 0 and 1");
            }
        }

        private Settings(NeoOreBlocks ore, int veinSize, int countPerChunk) {
            this(ore, veinSize, countPerChunk, DEFAULT_MIN_Y, DEFAULT_MAX_Y, HeightDistribution.UNIFORM, 0.0F);
        }
    }

    private static final List<Settings> SETTINGS = List.of(
            // Vanilla-material End ores
            new Settings(NeoOreBlocks.END_ANCIENT_DEBRIS_ORE, 2, 1, 10, 55, HeightDistribution.TRIANGLE, 1.0F),
            new Settings(NeoOreBlocks.END_COAL_ORE, 12, 6),
            new Settings(NeoOreBlocks.END_COPPER_ORE, 8, 6),
            new Settings(NeoOreBlocks.END_DIAMOND_ORE, 3, 4),
            new Settings(NeoOreBlocks.END_EMERALD_ORE, 2, 3),
            new Settings(NeoOreBlocks.END_GOLD_ORE, 6, 5),
            new Settings(NeoOreBlocks.END_IRON_ORE, 8, 6),
            new Settings(NeoOreBlocks.END_LAPIS_ORE, 6, 5),
            new Settings(NeoOreBlocks.END_QUARTZ_ORE, 8, 6),
            new Settings(NeoOreBlocks.END_REDSTONE_ORE, 8, 5),

            // Modded-material End ores
            new Settings(NeoOreBlocks.END_AMETHYST_ORE, 3, 3),
            new Settings(NeoOreBlocks.END_APATITE_ORE, 6, 4),
            new Settings(NeoOreBlocks.END_CINNABAR_ORE, 4, 3),
            new Settings(NeoOreBlocks.END_COBALT_ORE, 3, 3),
            new Settings(NeoOreBlocks.END_FLUORITE_ORE, 4, 3),
            new Settings(NeoOreBlocks.END_GREEN_SAPPHIRE_ORE, 3, 4),
            new Settings(NeoOreBlocks.END_LEAD_ORE, 6, 4),
            new Settings(NeoOreBlocks.END_NICKEL_ORE, 6, 3),
            new Settings(NeoOreBlocks.END_NITER_ORE, 4, 4),
            new Settings(NeoOreBlocks.END_OSMIUM_ORE, 7, 6),
            new Settings(NeoOreBlocks.END_RUBY_ORE, 3, 4),
            new Settings(NeoOreBlocks.END_SAPPHIRE_ORE, 3, 4),
            new Settings(NeoOreBlocks.END_SILVER_ORE, 4, 4),
            new Settings(NeoOreBlocks.END_SULFUR_ORE, 4, 4),
            new Settings(NeoOreBlocks.END_TESLATITE_ORE, 4, 6),
            new Settings(NeoOreBlocks.END_TIN_ORE, 8, 6),
            new Settings(NeoOreBlocks.END_TUNGSTEN_ORE, 4, 3),
            new Settings(NeoOreBlocks.END_URANIUM_ORE, 2, 2),
            new Settings(NeoOreBlocks.END_YELLORITE_ORE, 2, 2),
            new Settings(NeoOreBlocks.END_ZINC_ORE, 5, 2)
    );

    private static final Map<NeoOreBlocks, Settings> BY_ORE = SETTINGS.stream()
            .collect(Collectors.toUnmodifiableMap(Settings::ore, Function.identity()));

    private static final Map<NeoOreBlocks, WorldgenCondition> CONDITIONS = SETTINGS.stream()
            .map(Settings::ore)
            .filter(ore -> !ore.isVanilla())
            .collect(Collectors.toUnmodifiableMap(Function.identity(), NetherOreWorldgen::conditionForModdedOre));

    static {
        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            boolean hasSettings = BY_ORE.containsKey(ore);
            if (ore.isEnd() != hasSettings) {
                throw new IllegalStateException("Missing or unexpected End worldgen settings for " + ore.getName());
            }
            if (ore.isEnd() && !ore.isVanilla() && !CONDITIONS.containsKey(ore)) {
                throw new IllegalStateException("Missing End worldgen condition for " + ore.getName());
            }
        }
    }

    public static List<Settings> settings() {
        return SETTINGS;
    }

    public static Settings get(NeoOreBlocks ore) {
        Settings settings = BY_ORE.get(ore);
        if (settings == null) {
            throw new IllegalArgumentException("No End worldgen settings for " + ore.getName());
        }
        return settings;
    }

    public static WorldgenCondition condition(NeoOreBlocks ore) {
        if (!ore.isEnd()) {
            throw new IllegalArgumentException("No End worldgen condition for " + ore.getName());
        }
        if (ore.isVanilla()) {
            return WorldgenCondition.VANILLA;
        }
        WorldgenCondition condition = CONDITIONS.get(ore);
        return condition != null ? condition : WorldgenCondition.NEVER;
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> configuredFeature(NeoOreBlocks ore) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, id(ore));
    }

    public static ResourceKey<PlacedFeature> placedFeature(NeoOreBlocks ore) {
        return ResourceKey.create(Registries.PLACED_FEATURE, id(ore));
    }

    private static ResourceLocation id(NeoOreBlocks ore) {
        return ResourceLocation.fromNamespaceAndPath(NetherendingOres.MOD_ID, ore.getName());
    }
}
