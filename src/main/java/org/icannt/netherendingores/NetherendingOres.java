package org.icannt.netherendingores;

import org.icannt.netherendingores.common.entity.NetherfishEntity;
import org.icannt.netherendingores.config.NeoConfig;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(NetherendingOres.MOD_ID)
public class NetherendingOres {

    public static final String MOD_ID = "explodingnetherores";
    public static final String MOD_NAME = "Exploding Nether Ores Reforged";

    public NetherendingOres(IEventBus modEventBus, ModContainer modContainer) {
        Registration.init(modEventBus);
        modEventBus.addListener(this::registerEntityAttributes);
        modContainer.registerConfig(ModConfig.Type.COMMON, NeoConfig.SPEC);
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(Registration.NETHERFISH.get(), NetherfishEntity.createAttributes().build());
    }

}
