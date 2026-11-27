package org.icannt.netherendingores.datagen;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.block.NeoOreBlocks;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class NeoItemModels extends ItemModelProvider {

    public NeoItemModels(PackOutput output, ExistingFileHelper helper) {
        super(output, NetherendingOres.MOD_ID, helper);
    }

    @Override
    protected void registerModels() {
        for (NeoOreBlocks ore : NeoOreBlocks.values()) {
            withExistingParent(ore.getRegistryBlockPath(), modLoc(ore.getModelLocation()));

            if (Registration.getUnstableOreItem(ore) != null) {
                withExistingParent("unstable_" + ore.getRegistryBlockPath(), modLoc(ore.getModelLocation()));
            }
        }

        withExistingParent("infested_netherrack", modLoc("block/infested_netherrack"));
        withExistingParent("netherfish_spawn_egg", mcLoc("item/template_spawn_egg"));

        String registryPath = Registration.EXPLODING_NETHER_ORES_CREATIVE_TAB_BLOCK.getId().getPath();
        withExistingParent(registryPath, modLoc("block/" + registryPath));

        withExistingParent("nether_quartz_pickaxe", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/nether_quartz_pickaxe"));
    }

}
