package org.icannt.netherendingores.worldgen;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

/**
 * Wraps a normal ore configuration with a worldgen category plus the mod IDs
 * and tag IDs that make the ore available. The wrapped ore only generates when
 * its category is enabled and at least one availability condition is met.
 */
public record ConditionalOreConfiguration(OreConfiguration ore, boolean always, List<String> mods,
                                          List<ResourceLocation> tags, String category)
        implements FeatureConfiguration {

    public static final String CATEGORY_NETHER = "nether";
    public static final String CATEGORY_END = "end";
    public static final String CATEGORY_INFESTED_NETHERRACK = "infested_netherrack";

    public static final Codec<ConditionalOreConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OreConfiguration.CODEC.fieldOf("ore").forGetter(ConditionalOreConfiguration::ore),
            Codec.BOOL.optionalFieldOf("always", false).forGetter(ConditionalOreConfiguration::always),
            Codec.STRING.listOf().optionalFieldOf("mods", List.of()).forGetter(ConditionalOreConfiguration::mods),
            ResourceLocation.CODEC.listOf().optionalFieldOf("tags", List.of()).forGetter(ConditionalOreConfiguration::tags),
            Codec.STRING.optionalFieldOf("category", CATEGORY_NETHER).forGetter(ConditionalOreConfiguration::category)
    ).apply(instance, ConditionalOreConfiguration::new));

    public ConditionalOreConfiguration {
        mods = List.copyOf(mods);
        tags = List.copyOf(tags);
        category = (category == null || category.isEmpty()) ? CATEGORY_NETHER : category;
    }

    public ConditionalOreConfiguration(OreConfiguration ore, boolean always, List<String> mods, List<ResourceLocation> tags) {
        this(ore, always, mods, tags, CATEGORY_NETHER);
    }
}
