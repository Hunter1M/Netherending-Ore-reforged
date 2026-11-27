package org.icannt.netherendingores.datagen;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.block.NeoOreBlocks;
import org.icannt.netherendingores.lib.NeoString;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class NeoLanguages extends LanguageProvider {

    public NeoLanguages(PackOutput output, String locale) {
        super(output, NetherendingOres.MOD_ID, locale);
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + NetherendingOres.MOD_ID, NetherendingOres.MOD_NAME);

        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            String name = ore.getName();
            if ("ancient_debris".equals(ore.getOreType())) {
                // Ancient Debris doesn't have "Ore" in the name; it is retained in code for convenience.
                name = name.replace("_ore", "");
            }
            add(ore.getBlock(), NeoString.toTitleSpaced(name));

            if (Registration.getUnstableOreItem(ore) != null) {
                add(Registration.getUnstableOreItem(ore).get(),
                        "Unstable " + NeoString.toTitleSpaced(ore.getName()));
            }
        }

        add(Registration.INFESTED_NETHERRACK.get(), "Infested Netherrack");
        add(Registration.NETHERFISH.get(), "Netherfish");
        add(Registration.NETHERFISH_SPAWN_EGG.get(), "Netherfish Spawn Egg");

        add(Registration.EXPLODING_NETHER_ORES_CREATIVE_TAB_BLOCK.get(),
                NeoString.toTitleSpaced(Registration.EXPLODING_NETHER_ORES_CREATIVE_TAB_BLOCK.getId().getPath()));

        add("item." + NetherendingOres.MOD_ID + ".nether_quartz_pickaxe", "Nether Quartz Pickaxe");
        add("item." + NetherendingOres.MOD_ID + ".unstable_ore.desc", "Unstable - cannot be placed or used");
    }

}
