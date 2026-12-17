package com.nightmare.client;

import com.nightmare.ModEntities;
import com.nightmare.ModScreens;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class NightmareClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.WATCHER, WatcherRenderer::new);
        HandledScreens.register(ModScreens.UPGRADER, UpgraderScreen::new);
    }
}
