package org.icannt.netherendingores.common;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.block.InfestedNetherrackBlock;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.icannt.netherendingores.common.entity.ArmedNetherOreEntity;
import org.icannt.netherendingores.common.entity.NetherfishEntity;
import org.icannt.netherendingores.config.NeoConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Shared logic for the classic Nether ore hazards: angry Zombified Piglins,
 * armed ores, chain reactions and unstable fake drops.
 */
public final class NetherOreMechanics {

    private static final DifficultySettings PEACEFUL_SETTINGS = new DifficultySettings(0, 0.0F, 0.0F, false);
    private static final String ORE_ANGER_TARGET = NetherendingOres.MOD_ID + ":ore_anger_target";
    private static final String LEGACY_ORE_ANGER_EXPIRES = NetherendingOres.MOD_ID + ":ore_anger_expires";

    private NetherOreMechanics() {
    }

    public record DifficultySettings(int angerRange, float explosionChance, float explosionPower, boolean chainReactions) {
    }

    public static DifficultySettings settingsFor(Difficulty difficulty) {
        if (!NeoConfig.HAZARDS_ENABLED.get()) {
            return PEACEFUL_SETTINGS;
        }

        return switch (difficulty) {
            case PEACEFUL -> PEACEFUL_SETTINGS;
            case EASY -> new DifficultySettings(
                    NeoConfig.EASY_ANGER_RANGE.get(),
                    NeoConfig.EASY_EXPLOSION_CHANCE.get().floatValue(),
                    NeoConfig.EASY_EXPLOSION_POWER.get().floatValue(),
                    false);
            case NORMAL -> new DifficultySettings(
                    NeoConfig.NORMAL_ANGER_RANGE.get(),
                    NeoConfig.NORMAL_EXPLOSION_CHANCE.get().floatValue(),
                    NeoConfig.NORMAL_EXPLOSION_POWER.get().floatValue(),
                    NeoConfig.CHAIN_REACTIONS.get());
            case HARD -> new DifficultySettings(
                    NeoConfig.HARD_ANGER_RANGE.get(),
                    NeoConfig.HARD_EXPLOSION_CHANCE.get().floatValue(),
                    NeoConfig.HARD_EXPLOSION_POWER.get().floatValue(),
                    NeoConfig.CHAIN_REACTIONS.get());
        };
    }

    public static boolean isNetherOre(BlockState state) {
        return isNetherOre(state.getBlock());
    }

    public static boolean isNetherOre(Block block) {
        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            if (ore.isNether() && ore.getBlock() == block) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        if (tool.isEmpty()) {
            return false;
        }

        Holder<Enchantment> silkTouch = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        return tool.getEnchantmentLevel(silkTouch) > 0;
    }

    /**
     * Our fallback pickaxe and AE2's original both reduce Nether ore hazards.
     */
    public static boolean isNetherQuartzPickaxe(ItemStack tool) {
        if (tool.isEmpty()) {
            return false;
        }
        if (Registration.NETHER_QUARTZ_PICKAXE != null && tool.is(Registration.NETHER_QUARTZ_PICKAXE.get())) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(tool.getItem());
        return "ae2".equals(id.getNamespace()) && "nether_quartz_pickaxe".equals(id.getPath());
    }

    /**
     * Angers nearby Zombified Piglins even when they could not see the player.
     *
     * @return the number of Piglins that were angered
     */
    public static int angerPiglins(ServerLevel level, BlockPos pos, Player player) {
        return angerPiglins(level, pos, player, 1.0F);
    }

    public static int angerPiglins(ServerLevel level, BlockPos pos, Player player, float rangeMultiplier) {
        DifficultySettings settings = settingsFor(level.getDifficulty());
        int angerRange = Math.max(0, Math.round(settings.angerRange() * Math.max(0.0F, rangeMultiplier)));
        if (!NeoConfig.ANGER_PIGLINS.get() || player == null || angerRange <= 0) {
            return 0;
        }

        AABB area = new AABB(pos).inflate(angerRange);
        List<ZombifiedPiglin> piglins = level.getEntitiesOfClass(ZombifiedPiglin.class, area, ZombifiedPiglin::isAlive);
        for (ZombifiedPiglin piglin : piglins) {
            boolean alreadyVanillaAngry = piglin.isAngry() && !hasOreAnger(piglin);
            piglin.setPersistentAngerTarget(player.getUUID());
            piglin.startPersistentAngerTimer();
            piglin.setTarget(player);
            piglin.setLastHurtByMob(player);
            piglin.setLastHurtByPlayer(player);
            if (!alreadyVanillaAngry) {
                markOreAnger(piglin, player);
            }
        }
        return piglins.size();
    }

    /**
     * Clears anger that is still pointing at a player who has just joined. This
     * prevents anger saved in unloaded chunks from surprising the player on a
     * later login.
     */
    public static void clearAngerAt(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        UUID playerId = player.getUUID();
        for (ServerLevel level : server.getAllLevels()) {
            List<Entity> entities = new ArrayList<>();
            level.getAllEntities().forEach(entities::add);
            for (Entity entity : entities) {
                if (entity instanceof ZombifiedPiglin piglin && isOreAngerAt(piglin, playerId)) {
                    clearPiglinAnger(piglin);
                }
            }
        }
    }

    public static void clearPiglinAnger(ZombifiedPiglin piglin) {
        piglin.stopBeingAngry();
        piglin.setTarget(null);
        piglin.setLastHurtByMob(null);
        piglin.setLastHurtByPlayer(null);
        clearOreAnger(piglin);
    }

    private static void markOreAnger(ZombifiedPiglin piglin, Player player) {
        CompoundTag data = piglin.getPersistentData();
        data.putString(ORE_ANGER_TARGET, player.getUUID().toString());
        data.remove(LEGACY_ORE_ANGER_EXPIRES);
    }

    public static boolean hasOreAnger(ZombifiedPiglin piglin) {
        CompoundTag data = piglin.getPersistentData();
        if (!data.contains(ORE_ANGER_TARGET)) {
            return false;
        }
        if (!piglin.isAngry() && piglin.getTarget() == null && piglin.getPersistentAngerTarget() == null) {
            clearOreAnger(piglin);
            return false;
        }
        UUID persistentTarget = piglin.getPersistentAngerTarget();
        if (persistentTarget != null && !persistentTarget.toString().equals(data.getString(ORE_ANGER_TARGET))) {
            clearOreAnger(piglin);
            return false;
        }
        return true;
    }

    public static boolean isOreAngerAt(ZombifiedPiglin piglin, UUID playerId) {
        return hasOreAnger(piglin) && playerId.toString().equals(piglin.getPersistentData().getString(ORE_ANGER_TARGET));
    }

    public static void clearOreAnger(ZombifiedPiglin piglin) {
        CompoundTag data = piglin.getPersistentData();
        data.remove(ORE_ANGER_TARGET);
        data.remove(LEGACY_ORE_ANGER_EXPIRES);
    }

    /**
     * Rolls the explosion chance for every Nether ore directly adjacent to the
     * block that was just mined.
     */
    public static void armNearbyOres(ServerLevel level, BlockPos origin) {
        armNearbyOres(level, origin, 1.0F);
    }

    public static void armNearbyOres(ServerLevel level, BlockPos origin, float chanceMultiplier) {
        DifficultySettings settings = settingsFor(level.getDifficulty());
        float explosionChance = settings.explosionChance() * Math.max(0.0F, chanceMultiplier);
        if (!NeoConfig.EXPLODE_ORES.get() || explosionChance <= 0.0F) {
            return;
        }

        boolean armedAny = false;
        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
                for (int zOffset = -1; zOffset <= 1; zOffset++) {
                    if (xOffset == 0 && yOffset == 0 && zOffset == 0) {
                        continue;
                    }

                    BlockPos targetPos = origin.offset(xOffset, yOffset, zOffset);
                    BlockState targetState = level.getBlockState(targetPos);
                    if (!isNetherOre(targetState)) {
                        continue;
                    }
                    if (level.random.nextFloat() * 100.0F >= explosionChance) {
                        continue;
                    }

                    if (armOre(level, targetPos, targetState)) {
                        armedAny = true;
                    }
                }
            }
        }

        if (armedAny) {
            level.playSound(null, origin, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    /**
     * Rolls the chance to spawn a Netherfish from a mined Nether ore.
     */
    public static NetherfishEntity trySpawnNetherfish(ServerLevel level, BlockPos pos, float chanceMultiplier) {
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !NeoConfig.HAZARDS_ENABLED.get()
                || !NeoConfig.NETHERFISH_ENABLED.get()) {
            return null;
        }

        double spawnChance = NeoConfig.NETHERFISH_ORE_SPAWN_CHANCE.get() * Math.max(0.0F, chanceMultiplier);
        if (spawnChance <= 0.0D || level.random.nextDouble() * 100.0D >= spawnChance) {
            return null;
        }

        return InfestedNetherrackBlock.spawnInfestation(level, pos);
    }

    /**
     * Arms ores caught in an explosion. This is what turns an armed ore into a
     * chain reaction on Normal and Hard difficulty.
     */
    public static void armFromExplosion(ServerLevel level, List<BlockPos> affectedBlocks) {
        DifficultySettings settings = settingsFor(level.getDifficulty());
        if (!NeoConfig.EXPLODE_ORES.get() || !settings.chainReactions() || settings.explosionChance() <= 0.0F) {
            return;
        }

        BlockPos soundOrigin = null;
        for (BlockPos pos : affectedBlocks) {
            BlockState state = level.getBlockState(pos);
            if (!isNetherOre(state)) {
                continue;
            }
            if (level.random.nextFloat() * 100.0F >= settings.explosionChance()) {
                continue;
            }

            if (armOre(level, pos, state) && soundOrigin == null) {
                soundOrigin = pos;
            }
        }

        if (soundOrigin != null) {
            level.playSound(null, soundOrigin, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private static boolean armOre(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !isNetherOre(state)) {
            return false;
        }
        if (findArmedOre(level, pos) != null) {
            return false;
        }

        EntityType<ArmedNetherOreEntity> entityType = Registration.ARMED_NETHER_ORE.get();
        ArmedNetherOreEntity entity = entityType.create(level);
        if (entity == null) {
            return false;
        }

        entity.setTargetPos(pos);
        entity.moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        return level.addFreshEntity(entity);
    }

    public static ArmedNetherOreEntity findArmedOre(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(1.0D);
        for (ArmedNetherOreEntity entity : level.getEntitiesOfClass(ArmedNetherOreEntity.class, area)) {
            if (!entity.isRemoved() && pos.equals(entity.getTargetPos())) {
                return entity;
            }
        }
        return null;
    }

    /**
     * Replaces all normal drops from an armed ore with a single non-stackable
     * fake ore item that looks exactly like the real thing.
     */
    public static void replaceWithUnstableDrops(BlockDropsEvent event) {
        List<ItemEntity> drops = event.getDrops();
        if (drops.isEmpty()) {
            return;
        }

        ItemStack unstable = createUnstableStack(event.getState());
        if (unstable.isEmpty()) {
            return;
        }

        ItemEntity source = drops.get(0);
        ItemEntity replacement = new ItemEntity(event.getLevel(),
                source.getX(), source.getY(), source.getZ(), unstable);
        replacement.setDeltaMovement(source.getDeltaMovement());

        drops.clear();
        drops.add(replacement);
        event.setDroppedExperience(0);
    }

    public static ItemStack createUnstableStack(BlockState state) {
        Item item = Registration.getUnstableOreItem(state.getBlock());
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }

        return new ItemStack(item);
    }

    public static boolean isUnstable(ItemStack stack) {
        return !stack.isEmpty() && stack.has(Registration.UNSTABLE_ORE.get());
    }

    /**
     * Clears all accumulated piglin anger and defuses armed ores. Called when
     * the world is switched to Peaceful.
     */
    public static void clearHostility(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            List<Entity> entities = new ArrayList<>();
            level.getAllEntities().forEach(entities::add);

            for (Entity entity : entities) {
                if (entity instanceof ArmedNetherOreEntity armed) {
                    armed.discard();
                } else if (entity instanceof ZombifiedPiglin piglin && hasOreAnger(piglin)) {
                    clearPiglinAnger(piglin);
                }
            }
        }
    }
}
