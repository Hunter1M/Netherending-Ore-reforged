package org.icannt.netherendingores.common.block;

import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.entity.NetherfishEntity;
import org.icannt.netherendingores.config.NeoConfig;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Netherrack infested by a Netherfish. Intentionally extends {@link Block}
 * rather than vanilla {@code InfestedBlock} so Overworld Silverfish do not
 * burrow into Netherrack or wake up Netherfish blocks.
 */
public class InfestedNetherrackBlock extends Block {

    public InfestedNetherrackBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.NETHER)
                .strength(0.2F, 0.75F)
                .sound(SoundType.NETHERRACK));
    }

    @Nullable
    public static NetherfishEntity spawnInfestation(ServerLevel level, BlockPos pos) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !NeoConfig.NETHERFISH_ENABLED.get()) {
            return null;
        }

        NetherfishEntity netherfish = Registration.NETHERFISH.get().create(level);
        if (netherfish == null) {
            return null;
        }

        netherfish.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        if (!level.addFreshEntity(netherfish)) {
            return null;
        }
        netherfish.spawnAnim();
        return netherfish;
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
                && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            spawnInfestation(level, pos);
        }
    }
}
