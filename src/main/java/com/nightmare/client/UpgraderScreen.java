package com.nightmare.client;

import com.nightmare.UpgraderScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class UpgraderScreen extends HandledScreen<UpgraderScreenHandler> {
    public UpgraderScreen(UpgraderScreenHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        backgroundWidth = 176;
        backgroundHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        addDrawableChild(ButtonWidget.builder(Text.literal("Апгрейд"),
            b -> client.interactionManager.clickButton(handler.syncId, 0))
            .dimensions(x + 122, y + 34, 46, 20).build());
    }

    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF6B0F0F);
        ctx.fill(x + 2, y + 2, x + backgroundWidth - 2, y + backgroundHeight - 2, 0xFF1A1418);
        for (Slot s : handler.slots) {
            ctx.fill(s.x + x - 1, s.y + y - 1, s.x + x + 17, s.y + y + 17, 0xFF4A3036);
            ctx.fill(s.x + x, s.y + y, s.x + x + 16, s.y + y + 16, 0xFF0D0A0C);
        }
    }

    @Override
    protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
        ctx.drawText(textRenderer, title, titleX, titleY, 0xE0B0B0, false);
        ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0x9A8A8A, false);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        super.render(ctx, mouseX, mouseY, delta);
        drawMouseoverTooltip(ctx, mouseX, mouseY);
    }
}
