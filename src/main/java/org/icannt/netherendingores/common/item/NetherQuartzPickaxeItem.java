package org.icannt.netherendingores.common.item;

import org.icannt.netherendingores.NetherendingOres;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

/**
 * Nether Quartz Pickaxe adapted from Applied Energistics 2's quartz tools.
 */
public class NetherQuartzPickaxeItem extends PickaxeItem {

    private static final Tier NETHER_QUARTZ_TIER = new Tier() {
        @Override
        public int getUses() {
            return Tiers.IRON.getUses();
        }

        @Override
        public float getSpeed() {
            return Tiers.IRON.getSpeed();
        }

        @Override
        public float getAttackDamageBonus() {
            return Tiers.IRON.getAttackDamageBonus();
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return Tiers.IRON.getIncorrectBlocksForDrops();
        }

        @Override
        public int getEnchantmentValue() {
            return Tiers.IRON.getEnchantmentValue();
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Tags.Items.GEMS_QUARTZ);
        }

        @Override
        public String toString() {
            return NetherendingOres.MOD_ID + ":nether_quartz";
        }
    };

    public NetherQuartzPickaxeItem(Item.Properties properties) {
        super(NETHER_QUARTZ_TIER, properties.attributes(createAttributes(NETHER_QUARTZ_TIER, 1.0F, -2.8F)));
    }

}
