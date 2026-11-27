package org.icannt.netherendingores.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.NetherOreMechanics;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.icannt.netherendingores.common.entity.ArmedNetherOreEntity;
import org.icannt.netherendingores.common.entity.NetherfishEntity;
import org.icannt.netherendingores.config.NeoConfig;
import org.icannt.netherendingores.worldgen.EndOreWorldgen;
import org.icannt.netherendingores.worldgen.NetherOreWorldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ExplosionEvent;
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

        ItemStack directUnstable = new ItemStack(Registration.getUnstableOreItem(ore).get());
        helper.assertTrue(NetherOreMechanics.isUnstable(directUnstable),
                "Unstable item should carry the unstable_ore component by default");
        helper.assertTrue(directUnstable.has(DataComponents.LORE),
                "Unstable item should carry lore by default");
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

        TagKey<Block> yelloriumBlocks = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/yellorium"));
        TagKey<Item> yelloriumItems = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/yellorium"));
        TagKey<Block> saltpeterBlocks = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/saltpeter"));
        TagKey<Block> peridotBlocks = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/peridot"));
        helper.assertTrue(NeoOreBlocks.NETHER_YELLORITE_ORE.getBlock().defaultBlockState().is(yelloriumBlocks),
                "Nether Yellorite Ore should be tagged in c:ores/yellorium");
        helper.assertTrue(new ItemStack(NeoOreBlocks.NETHER_YELLORITE_ORE.getItem()).is(yelloriumItems),
                "Nether Yellorite Ore item should be tagged in c:ores/yellorium");
        helper.assertTrue(NeoOreBlocks.NETHER_NITER_ORE.getBlock().defaultBlockState().is(saltpeterBlocks),
                "Nether Niter Ore should be tagged in c:ores/saltpeter");
        helper.assertTrue(NeoOreBlocks.NETHER_GREEN_SAPPHIRE_ORE.getBlock().defaultBlockState().is(peridotBlocks),
                "Nether Green Sapphire Ore should be tagged in c:ores/peridot");

        helper.assertFalse(NetherOreWorldgen.condition(NeoOreBlocks.NETHER_ZINC_ORE).mods().contains("thermal"),
                "Thermal Foundation does not provide zinc");
        helper.assertFalse(NetherOreWorldgen.condition(NeoOreBlocks.NETHER_OSMIUM_ORE).mods().contains("nuclearcraft"),
                "NuclearCraft does not provide osmium");
        helper.assertFalse(NetherOreWorldgen.condition(NeoOreBlocks.NETHER_TUNGSTEN_ORE).mods().contains("nuclearcraft"),
                "NuclearCraft does not provide tungsten");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void nonDestructiveExplosionsDoNotArmOres(GameTestHelper helper) {
        withDifficultyAndChance(helper, Difficulty.HARD, NeoConfig.HARD_EXPLOSION_CHANCE, () -> {
            List<BlockPos> positions = placeOreCluster(helper);
            BlockPos center = positions.get(0);

            Explosion windCharge = new Explosion(
                    helper.getLevel(), null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                    2.0F, false, Explosion.BlockInteraction.TRIGGER_BLOCK, positions);
            NeoForge.EVENT_BUS.post(new ExplosionEvent.Detonate(helper.getLevel(), windCharge, List.of()));
            helper.assertEntityNotPresent(Registration.ARMED_NETHER_ORE.get());

            Explosion keepBlocks = new Explosion(
                    helper.getLevel(), null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                    2.0F, false, Explosion.BlockInteraction.KEEP, positions);
            NeoForge.EVENT_BUS.post(new ExplosionEvent.Detonate(helper.getLevel(), keepBlocks, List.of()));
            helper.assertEntityNotPresent(Registration.ARMED_NETHER_ORE.get());
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void redstoneOreRequiresIronTool(GameTestHelper helper) {
        var netherRedstone = NeoOreBlocks.NETHER_REDSTONE_ORE.getBlock().defaultBlockState();
        var endRedstone = NeoOreBlocks.END_REDSTONE_ORE.getBlock().defaultBlockState();

        helper.assertTrue(NeoOreBlocks.NETHER_REDSTONE_ORE.getHarvestLevel() == 2,
                "Nether Redstone Ore should require harvest level 2");
        helper.assertTrue(netherRedstone.is(BlockTags.NEEDS_IRON_TOOL),
                "Nether Redstone Ore should require an iron tool");
        helper.assertFalse(netherRedstone.is(BlockTags.NEEDS_STONE_TOOL),
                "Nether Redstone Ore should not be in needs_stone_tool");
        helper.assertTrue(endRedstone.is(BlockTags.NEEDS_IRON_TOOL),
                "End Redstone Ore should require an iron tool");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void armedOreIgnoresPistonsAndOresDropXp(GameTestHelper helper) {
        ArmedNetherOreEntity armed = Registration.ARMED_NETHER_ORE.get().create(helper.getLevel());
        helper.assertTrue(armed != null && armed.getPistonPushReaction() == PushReaction.IGNORE,
                "ArmedNetherOreEntity must ignore pistons");

        helper.assertTrue(NeoOreBlocks.NETHER_DIAMOND_ORE.getBlock() instanceof DropExperienceBlock,
                "Ores should extend DropExperienceBlock");
        BlockPos pos = helper.absolutePos(new BlockPos(0, 1, 0));
        int diamondXp = NeoOreBlocks.NETHER_DIAMOND_ORE.getBlock().getExpDrop(
                NeoOreBlocks.NETHER_DIAMOND_ORE.getBlock().defaultBlockState(),
                helper.getLevel(), pos, null, null, new ItemStack(Items.IRON_PICKAXE));
        int ironXp = NeoOreBlocks.NETHER_IRON_ORE.getBlock().getExpDrop(
                NeoOreBlocks.NETHER_IRON_ORE.getBlock().defaultBlockState(),
                helper.getLevel(), pos, null, null, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(diamondXp >= 3 && diamondXp <= 7, "Nether Diamond Ore should drop 3-7 XP");
        helper.assertTrue(ironXp == 0, "Nether Iron Ore should drop 0 XP");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void piglinOreAngerTracksTargetAndSurvivesTimeElapsed(GameTestHelper helper) {
        ZombifiedPiglin piglin = EntityType.ZOMBIFIED_PIGLIN.create(helper.getLevel());
        helper.assertTrue(piglin != null, "Failed to create ZombifiedPiglin");
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();

        piglin.setPersistentAngerTarget(playerA);
        piglin.startPersistentAngerTimer();
        piglin.getPersistentData().putString(NetherendingOres.MOD_ID + ":ore_anger_target", playerA.toString());

        helper.assertTrue(NetherOreMechanics.hasOreAnger(piglin), "Piglin should be marked with ore anger");
        helper.assertTrue(NetherOreMechanics.isOreAngerAt(piglin, playerA), "Ore anger should match player A");
        helper.assertFalse(NetherOreMechanics.isOreAngerAt(piglin, playerB), "Ore anger should not match player B");

        NetherOreMechanics.clearOreAnger(piglin);
        helper.assertFalse(NetherOreMechanics.hasOreAnger(piglin), "Clearing ore anger should remove the marker");
        helper.assertTrue(piglin.isAngry(), "Clearing ore anger marker should preserve vanilla anger");

        NetherOreMechanics.clearPiglinAnger(piglin);
        helper.assertFalse(piglin.isAngry(), "clearPiglinAnger should stop anger");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void endWorldgenCoversAllEndOres(GameTestHelper helper) {
        long endOreCount = java.util.Arrays.stream(NeoOreBlocks.values()).filter(NeoOreBlocks::isEnd).count();
        helper.assertTrue(EndOreWorldgen.settings().size() == endOreCount,
                "End worldgen should cover every End ore");

        EndOreWorldgen.Settings debris = EndOreWorldgen.get(NeoOreBlocks.END_ANCIENT_DEBRIS_ORE);
        helper.assertTrue(debris.discardChanceOnAirExposure() == 1.0F,
                "End Ancient Debris should discard air-exposed blocks");
        helper.assertTrue(EndOreWorldgen.condition(NeoOreBlocks.END_ANCIENT_DEBRIS_ORE).always(),
                "End Ancient Debris should generate as a vanilla-material ore");

        NetherOreWorldgen.WorldgenCondition cobalt = EndOreWorldgen.condition(NeoOreBlocks.END_COBALT_ORE);
        helper.assertFalse(cobalt.always(), "End Cobalt Ore should be gated");
        helper.assertTrue(cobalt.mods().contains("tconstruct"), "End Cobalt Ore should recognize Tinkers' Construct");
        helper.assertTrue(cobalt.tags().stream().map(ResourceLocation::toString).toList().contains("c:ores/cobalt"),
                "End Cobalt Ore should gate on c:ores/cobalt");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void netherfishAttributesFireImmunityAndIgnite(GameTestHelper helper) {
        NetherfishEntity netherfish = Registration.NETHERFISH.get().create(helper.getLevel());
        helper.assertTrue(netherfish != null, "Netherfish should instantiate");
        helper.assertTrue(netherfish.fireImmune(), "Netherfish should be fire immune");
        helper.assertTrue(netherfish.getType().is(EntityTypeTags.ARTHROPOD),
                "Netherfish should be tagged as arthropod");
        helper.assertTrue(netherfish.getMaxHealth() == 10.0F, "Netherfish max health should be 10");

        Pig target = EntityType.PIG.create(helper.getLevel());
        helper.assertTrue(target != null, "Target entity should instantiate");
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 2));
        target.moveTo(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D, 0.0F, 0.0F);
        netherfish.moveTo(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D, 0.0F, 0.0F);

        boolean hurt = netherfish.doHurtTarget(target);
        helper.assertTrue(hurt, "Netherfish melee attack should damage target");
        helper.assertTrue(target.getRemainingFireTicks() > 0, "Netherfish melee attack should ignite target");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void infestedNetherrackSpawnsNetherfishWithoutSilkTouch(GameTestHelper helper) {
        withDifficultyAndChance(helper, Difficulty.NORMAL, NeoConfig.NETHERFISH_ORE_SPAWN_CHANCE, () -> {
            BlockPos rel = new BlockPos(2, 1, 2);
            BlockPos abs = helper.absolutePos(rel);
            var infestedState = Registration.INFESTED_NETHERRACK.get().defaultBlockState();

            ItemStack silkPick = new ItemStack(Items.IRON_PICKAXE);
            Holder<Enchantment> silkTouch = helper.getLevel().registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SILK_TOUCH);
            silkPick.enchant(silkTouch, 1);

            infestedState.spawnAfterBreak(helper.getLevel(), abs, silkPick, false);
            helper.assertEntityNotPresent(Registration.NETHERFISH.get());

            infestedState.spawnAfterBreak(helper.getLevel(), abs, new ItemStack(Items.IRON_PICKAXE), false);
            helper.assertEntityPresent(Registration.NETHERFISH.get());
            helper.killAllEntitiesOfClass(NetherfishEntity.class);
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, templateNamespace = NetherendingOres.MOD_ID)
    public static void netherOreNetherfishHazardRespectsDifficulty(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 2));
        withDifficultyAndChance(helper, Difficulty.PEACEFUL, NeoConfig.NETHERFISH_ORE_SPAWN_CHANCE, () -> {
            helper.assertTrue(NetherOreMechanics.trySpawnNetherfish(helper.getLevel(), abs, 1.0F) == null,
                    "Netherfish should not spawn on Peaceful");
        });
        withDifficultyAndChance(helper, Difficulty.NORMAL, NeoConfig.NETHERFISH_ORE_SPAWN_CHANCE, () -> {
            NetherfishEntity spawned = NetherOreMechanics.trySpawnNetherfish(helper.getLevel(), abs, 1.0F);
            helper.assertTrue(spawned != null, "Netherfish should spawn at 100% chance on Normal");
            helper.killAllEntitiesOfClass(NetherfishEntity.class);
        });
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
