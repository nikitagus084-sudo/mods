package com.nightmare;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ModItems {
    public static final Item CURSED_DOLL = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
            ItemStack stack = player.getStackInHand(hand);
            if (world instanceof ServerWorld sw) {
                ChatHorror.advanceStory(sw.getServer());
                double a = world.random.nextDouble() * Math.PI * 2;
                BlockPos pos = BlockPos.ofFloored(player.getX() + Math.cos(a) * 14, player.getY(), player.getZ() + Math.sin(a) * 14);
                WatcherEntity w = ModEntities.WATCHER.create(sw);
                if (w != null) {
                    w.refreshPositionAndAngles(pos.getX() + 0.5, sw.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()), pos.getZ() + 0.5, 0, 0);
                    sw.spawnEntity(w);
                }
                player.getItemCooldownManager().set(this, 1200);
            }
            return TypedActionResult.success(stack);
        }
    };

    public static final Item CURSED_MIRROR = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
            if (!world.isClient) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200));
                player.sendMessage(Text.literal("§8В отражении кто-то стоит за твоей спиной."), true);
                player.getItemCooldownManager().set(this, 600);
            }
            return TypedActionResult.success(player.getStackInHand(hand));
        }
    };

    public static final Item CURSED_MASK = new ArmorItem(CursedMaterial.INSTANCE, ArmorItem.Type.HELMET, new Item.Settings().maxCount(1)) {
        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (!world.isClient && entity instanceof LivingEntity le && slot == 39) {
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, true, false));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0, true, false));
            }
        }
    };

    public static final Item WATCHER_SPAWN_EGG = new SpawnEggItem(ModEntities.WATCHER, 0x1a1a1a, 0x8b0000, new Item.Settings());

    public static final ItemGroup GROUP = FabricItemGroup.builder()
        .icon(() -> new ItemStack(CURSED_DOLL))
        .displayName(Text.literal("Nightmare"))
        .entries((ctx, entries) -> {
            entries.add(CURSED_DOLL); entries.add(CURSED_MIRROR);
            entries.add(CURSED_MASK); entries.add(WATCHER_SPAWN_EGG);
            entries.add(ModBlocks.UPGRADER);
        }).build();

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, new Identifier(NightmareMod.ID, id), item);
    }

    public static void register() {
        reg("cursed_doll", CURSED_DOLL);
        reg("cursed_mirror", CURSED_MIRROR);
        reg("cursed_mask", CURSED_MASK);
        reg("watcher_spawn_egg", WATCHER_SPAWN_EGG);
        Registry.register(Registries.ITEM_GROUP, new Identifier(NightmareMod.ID, "main"), GROUP);
    }
}
