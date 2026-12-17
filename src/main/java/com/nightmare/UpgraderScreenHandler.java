package com.nightmare;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.random.Random;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;

public class UpgraderScreenHandler extends ScreenHandler {
    // ===== НАСТРОЙКИ БАЛАНСА =====
    /** Сколько "очков" нужно для 100% шанса. Чем больше число, тем сложнее. */
    private static final double POINTS_FOR_100 = 400.0;
    /** Максимальный шанс успеха (0.75 = 75%). */
    private static final double MAX_CHANCE = 0.75;

    private final Inventory input = new SimpleInventory(9);

    public UpgraderScreenHandler(int syncId, PlayerInventory playerInv) {
        super(ModScreens.UPGRADER, syncId);
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                addSlot(new Slot(input, c + r * 3, 62 + c * 18, 17 + r * 18));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(playerInv, c, 8 + c * 18, 142));
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (id == 0 && !player.getWorld().isClient) {
            upgrade(player);
            return true;
        }
        return false;
    }

    private void upgrade(PlayerEntity player) {
        double points = 0;
        boolean any = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getStack(i);
            if (s.isEmpty()) continue;
            any = true;
            Rarity rarity = s.getRarity();
            int w = switch (rarity) {
                case COMMON -> 1;
                case UNCOMMON -> 3;
                case RARE -> 8;
                case EPIC -> 20;
            };
            if (s.hasEnchantments()) w += 5;
            points += (double) w * s.getCount();
        }
        if (!any) {
            player.sendMessage(Text.literal("§8Алтарь пуст."), true);
            return;
        }
        input.clear();
        double chance = Math.min(MAX_CHANCE, points / POINTS_FOR_100);
        int percent = (int) Math.round(chance * 100);
        Random rnd = player.getRandom();
        if (rnd.nextDouble() < chance) {
            ItemStack prize = roll(rnd);
            player.getInventory().offerOrDrop(prize);
            player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 0.4f, 1.6f);
            player.sendMessage(Text.literal("§aАлтарь принял жертву (" + percent + "%): §f" + prize.getCount() + "× ").append(prize.getName()), true);
        } else {
            player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GHAST_SCREAM, SoundCategory.PLAYERS, 0.5f, 0.6f);
            player.sendMessage(Text.literal("§4Тьма забрала всё и ничего не дала. (шанс был " + percent + "%)"), true);
        }
    }

    /** Таблица наград: предмет и его вес (чем больше вес, тем чаще выпадает). */
    private static ItemStack roll(Random rnd) {
        ItemStack[] prizes = {
            new ItemStack(ModItems.CURSED_MIRROR),
            new ItemStack(ModItems.CURSED_DOLL),
            new ItemStack(ModItems.CURSED_MASK),
            new ItemStack(ModItems.WATCHER_SPAWN_EGG),
            new ItemStack(Items.DIAMOND, 3),
            new ItemStack(Items.NETHERITE_SCRAP, 1),
            new ItemStack(Items.GOLDEN_APPLE, 2),
        };
        int[] weights = {30, 25, 15, 3, 15, 5, 7};
        int total = 0;
        for (int w : weights) total += w;
        int pick = rnd.nextInt(total);
        for (int i = 0; i < prizes.length; i++) {
            pick -= weights[i];
            if (pick < 0) return prizes[i].copy();
        }
        return prizes[0].copy();
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasStack()) {
            ItemStack orig = slot.getStack();
            result = orig.copy();
            if (index < 9) {
                if (!insertItem(orig, 9, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!insertItem(orig, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (orig.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty();
        }
        return result;
    }

    @Override public boolean canUse(PlayerEntity player) { return true; }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        dropInventory(player, input); // неиспользованные вещи возвращаются
    }
}
