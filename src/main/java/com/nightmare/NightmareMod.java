package com.nightmare;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class NightmareMod implements ModInitializer {
    public static final String ID = "nightmare";

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();
        ModBlocks.register();
        ModScreens.register();
        FabricDefaultAttributeRegistry.register(ModEntities.WATCHER, WatcherEntity.createWatcherAttributes());
        ChatHorror.register();
    }
}
