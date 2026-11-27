package org.icannt.netherendingores.datagen;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class NeoItemTags extends ItemTagsProvider {

    public NeoItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                       CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper helper) {
        super(output, lookupProvider, blockTags, NetherendingOres.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        Set<TagKey<Item>> generatedFallbacks = new HashSet<>();
        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            tag(Tags.Items.ORES).add(ore.getItem());
            tag(ore.getOreItemTag()).add(ore.getItem());
            for (String alias : ore.getOreAliases()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/" + alias)))
                        .add(ore.getItem());
            }
            tag(ore.getItemTagKey()).add(ore.getItem());
            tag(ore.isDenseOre() ? Tags.Items.ORE_RATES_DENSE : Tags.Items.ORE_RATES_SINGULAR)
                    .add(ore.getItem());
            String ground = ore.getOreGroundType();
            if (!ground.isEmpty()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/" + ground)))
                        .add(ore.getItem());
            }

            if (!ore.getFallbackLootItems().isEmpty()
                    && generatedFallbacks.add(ore.getFallbackLootItemTag())) {
                TagsProvider.TagAppender<Item> fallbacks = tag(ore.getFallbackLootItemTag());
                for (ResourceLocation itemId : ore.getFallbackLootItems()) {
                    fallbacks.addOptional(itemId);
                }
            }
        }

        ResourceLocation pickaxeId = ResourceLocation.fromNamespaceAndPath(
                NetherendingOres.MOD_ID, "nether_quartz_pickaxe");
        tag(ItemTags.PICKAXES).addOptional(pickaxeId);
        tag(Tags.Items.MINING_TOOL_TOOLS).addOptional(pickaxeId);
    }

}
