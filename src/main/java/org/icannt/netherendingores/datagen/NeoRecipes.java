package org.icannt.netherendingores.datagen;

import java.util.concurrent.CompletableFuture;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.block.NeoOreBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

/**
 * Cooking recipes for silk-touched vanilla-material ores and a fallback Nether
 * Quartz Pickaxe for packs that do not install Applied Energistics 2.
 */
public class NeoRecipes extends RecipeProvider implements IConditionBuilder {

    public NeoRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            Cooking cooking = cookingFor(ore);
            if (cooking == null) {
                continue;
            }

            SimpleCookingRecipeBuilder.smelting(
                            Ingredient.of(ore.getItem()),
                            RecipeCategory.MISC,
                            cooking.result(),
                            cooking.experience(),
                            200)
                    .unlockedBy("has_" + ore.getName(), has(ore.getItem()))
                    .group(ore.getSmeltingGroup())
                    .save(output, recipeId(ore, "smelting"));

            SimpleCookingRecipeBuilder.blasting(
                            Ingredient.of(ore.getItem()),
                            RecipeCategory.MISC,
                            cooking.result(),
                            cooking.experience(),
                            100)
                    .unlockedBy("has_" + ore.getName(), has(ore.getItem()))
                    .group(ore.getSmeltingGroup())
                    .save(output, recipeId(ore, "blasting"));
        }

        addNetherQuartzPickaxe(output);
    }

    private void addNetherQuartzPickaxe(RecipeOutput output) {
        if (Registration.NETHER_QUARTZ_PICKAXE == null) {
            return;
        }

        // AE2 already has this item and recipe. Only emit ours when AE2 is absent.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Registration.NETHER_QUARTZ_PICKAXE.get())
                .define('a', Tags.Items.GEMS_QUARTZ)
                .define('b', Tags.Items.RODS_WOODEN)
                .pattern("aaa")
                .pattern(" b ")
                .pattern(" b ")
                .unlockedBy("has_quartz", has(Tags.Items.GEMS_QUARTZ))
                .save(output.withConditions(not(modLoaded("ae2"))),
                        ResourceLocation.fromNamespaceAndPath(NetherendingOres.MOD_ID, "nether_quartz_pickaxe"));
    }

    private static ResourceLocation recipeId(NeoOreBlocks ore, String type) {
        return ResourceLocation.fromNamespaceAndPath(NetherendingOres.MOD_ID, ore.getName() + "_" + type);
    }

    private static Cooking cookingFor(NeoOreBlocks ore) {
        return switch (ore.getOreType()) {
            case "iron" -> new Cooking(Items.IRON_INGOT, 0.7F);
            case "gold" -> new Cooking(Items.GOLD_INGOT, 1.0F);
            case "copper" -> new Cooking(Items.COPPER_INGOT, 0.7F);
            case "quartz" -> new Cooking(Items.QUARTZ, 0.2F);
            case "ancient_debris" -> new Cooking(Items.NETHERITE_SCRAP, 2.0F);
            default -> null;
        };
    }

    private record Cooking(Item result, float experience) {
    }

}
