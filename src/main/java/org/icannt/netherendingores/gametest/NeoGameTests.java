package org.icannt.netherendingores.gametest;

import java.util.ArrayList;
import java.util.List;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.NetherOreMechanics;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.icannt.netherendingores.common.entity.ArmedNetherOreEntity;
import org.icannt.netherendingores.config.NeoConfig;
import org.icannt.netherendingores.worldgen.NetherOreWorldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.gametest.GameTestHolder;

@GameTestHolder(NetherendingOres.MOD_ID)
public final class NeoGameTests {

    private static final String TEMPLATE = "empty";
    private static final Object HAZARD_LOCK = new Object();

    private NeoGameTests() {
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void unstableDropIsNotOreTagged(GameTestHelper helper) {
        NeoOreBlocks ore = NeoOreBlocks.NETHER_COAL_ORE;
        ItemStack unstable = NetherOreMechanics.createUnstableStack(ore.getBlock().defaultBlockState());

        helper.assertFalse(unstable.isEmpty(), "Unstable drop should not be empty");
        helper.assertTrue(unstable.getItem() == Registration.getUnstableOreItem(ore).get(),
                "Unstable drop should use the dedicated unstable item");
        helper.assertTrue(unstable.getMaxStackSize() == 1, "Unstable drop should be unstackable");

        TagKey<Item> coalOres = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/coal"));
        helper.assertFalse(unstable.is(coalOres), "Unstable drop must not match c:ores/coal");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void hardExplosionsArmOres(GameTestHelper helper) {
        withDifficultyAndChance(helper, Difficulty.HARD, NeoConfig.HARD_EXPLOSION_CHANCE, () -> {
            List<BlockPos> positions = placeOreCluster(helper);
            NetherOreMechanics.armFromExplosion(helper.getLevel(), positions);
            helper.assertEntityPresent(Registration.ARMED_NETHER_ORE.get());
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void easyExplosionsDoNotArmOres(GameTestHelper helper) {
        withDifficultyAndChance(helper, Difficulty.EASY, NeoConfig.EASY_EXPLOSION_CHANCE, () -> {
            List<BlockPos> positions = placeOreCluster(helper);
            NetherOreMechanics.armFromExplosion(helper.getLevel(), positions);
            helper.assertEntityNotPresent(Registration.ARMED_NETHER_ORE.get());
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void peacefulExplosionsDoNotArmOres(GameTestHelper helper) {
        withDifficultyAndChance(helper, Difficulty.PEACEFUL, NeoConfig.EASY_EXPLOSION_CHANCE, () -> {
            List<BlockPos> positions = placeOreCluster(helper);
            NetherOreMechanics.armFromExplosion(helper.getLevel(), positions);
            helper.assertEntityNotPresent(Registration.ARMED_NETHER_ORE.get());
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void ancientDebrisUsesVanillaLikeProperties(GameTestHelper helper) {
        NeoOreBlocks ore = NeoOreBlocks.OVERWORLD_ANCIENT_DEBRIS_ORE;
        var state = ore.getBlock().defaultBlockState();
        BlockPos pos = new BlockPos(0, 1, 0);

        helper.assertTrue(ore.getHarvestLevel() == 3, "Ancient Debris should require a diamond pickaxe");
        helper.assertTrue(state.getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) == 30.0F,
                "Ancient Debris hardness should be 30");
        helper.assertTrue(state.getSoundType(helper.getLevel(), helper.absolutePos(pos), null) == SoundType.ANCIENT_DEBRIS,
                "Ancient Debris should use the ancient debris sound");
        helper.assertTrue(state.getMapColor(helper.getLevel(), helper.absolutePos(pos)) == MapColor.COLOR_BLACK,
                "Ancient Debris should use the black map color");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void netherQuartzPickaxeIsRecognized(GameTestHelper helper) {
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(NetherendingOres.MOD_ID, "nether_quartz_pickaxe");
        boolean ae2Loaded = net.neoforged.fml.ModList.get().isLoaded("ae2");

        if (ae2Loaded) {
            helper.assertTrue(Registration.NETHER_QUARTZ_PICKAXE == null,
                    "The fallback pickaxe should not be registered when AE2 is present");
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(recipeId).isEmpty(),
                    "The fallback pickaxe recipe should be disabled when AE2 is present");
        } else {
            helper.assertTrue(Registration.NETHER_QUARTZ_PICKAXE != null,
                    "The fallback pickaxe should be registered when AE2 is absent");
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(recipeId).isPresent(),
                    "The fallback pickaxe recipe should be enabled when AE2 is absent");
            helper.assertTrue(NetherOreMechanics.isNetherQuartzPickaxe(
                            new ItemStack(Registration.NETHER_QUARTZ_PICKAXE.get())),
                    "The fallback Nether Quartz Pickaxe should reduce hazards");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void compatibilityTagsArePresent(GameTestHelper helper) {
        List<String> niterTags = NetherOreWorldgen.condition(NeoOreBlocks.NETHER_NITER_ORE).tags().stream()
                .map(ResourceLocation::toString)
                .toList();
        helper.assertTrue(niterTags.contains("c:dusts/saltpeter"), "Niter should accept saltpeter");
        helper.assertTrue(niterTags.contains("c:ores/saltpeter"), "Niter should gate on saltpeter ores");

        List<String> teslatiteMods = NetherOreWorldgen.condition(NeoOreBlocks.NETHER_TESLATITE_ORE).mods();
        helper.assertTrue(teslatiteMods.contains("bluepower"), "Teslatite should be gated by BluePower");

        helper.assertTrue(NeoOreBlocks.NETHER_COAL_ORE.getOreGroundType().equals("netherrack"),
                "Nether ores should be tagged as netherrack ores");
        helper.assertTrue(NeoOreBlocks.DEEPSLATE_COBALT_ORE.getOreGroundType().equals("deepslate"),
                "Deepslate ores should be tagged as deepslate ores");
        helper.assertTrue(NeoOreBlocks.NETHER_COPPER_ORE.isDenseOre(),
                "Copper should be a dense ore");
        helper.assertFalse(NeoOreBlocks.NETHER_COAL_ORE.isDenseOre(),
                "Coal should be a singular ore");
        helper.succeed();
    }

    private static List<BlockPos> placeOreCluster(GameTestHelper helper) {
        List<BlockPos> positions = new ArrayList<>();
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                BlockPos relative = new BlockPos(x, 1, z);
                helper.setBlock(relative, NeoOreBlocks.NETHER_COAL_ORE.getBlock());
                positions.add(helper.absolutePos(relative));
            }
        }
        return positions;
    }

    private static void withDifficultyAndChance(GameTestHelper helper, Difficulty difficulty,
                                                net.neoforged.neoforge.common.ModConfigSpec.DoubleValue chance,
                                                Runnable assertion) {
        synchronized (HAZARD_LOCK) {
            MinecraftServer server = helper.getLevel().getServer();
            Difficulty previousDifficulty = server.getWorldData().getDifficulty();
            double previousChance = chance.get();

            try {
                server.setDifficulty(difficulty, true);
                chance.set(100.0D);
                assertion.run();
            } finally {
                helper.killAllEntitiesOfClass(ArmedNetherOreEntity.class);
                chance.set(previousChance);
                server.setDifficulty(previousDifficulty, true);
            }
        }
    }

}
