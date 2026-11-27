package org.icannt.netherendingores.datagen;

import java.util.concurrent.CompletableFuture;

import org.icannt.netherendingores.NetherendingOres;
import org.icannt.netherendingores.Registration;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class NeoEntityTags extends EntityTypeTagsProvider {

    public NeoEntityTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                         @Nullable ExistingFileHelper helper) {
        super(output, lookupProvider, NetherendingOres.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EntityTypeTags.ARTHROPOD).add(Registration.NETHERFISH.get());
        tag(EntityTypeTags.IMMUNE_TO_INFESTED).add(Registration.NETHERFISH.get());
    }
}
