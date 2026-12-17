package com.nightmare;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ModBlocks {
    public static final Block UPGRADER = new Block(
        FabricBlockSettings.of(Material.STONE).strength(3.0f, 6.0f).sounds(BlockSoundGroup.DEEPSLATE).requiresTool()) {
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient) player.openHandledScreen(new ExtendedScreenHandlerFactory() {
                @Override public void writeScreenOpeningData(ServerPlayerEntity p, PacketByteBuf buf) {}
                @Override public Text getDisplayName() { return Text.literal("Алтарь апгрейда"); }
                @Override public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity p) {
                    return new UpgraderScreenHandler(syncId, inv);
                }
            });
            return ActionResult.SUCCESS;
        }
    };

    public static void register() {
        Identifier id = new Identifier(NightmareMod.ID, "upgrader");
        Registry.register(Registries.BLOCK, id, UPGRADER);
        Registry.register(Registries.ITEM, id, new BlockItem(UPGRADER, new Item.Settings()));
    }
}
