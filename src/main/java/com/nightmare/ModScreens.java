package com.nightmare;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreens {
    public static final ScreenHandlerType<UpgraderScreenHandler> UPGRADER = Registry.register(
        Registries.SCREEN_HANDLER, new Identifier(NightmareMod.ID, "upgrader"),
        new ExtendedScreenHandlerType<>((syncId, inv, buf) -> new UpgraderScreenHandler(syncId, inv)));

    public static void register() {}
}
