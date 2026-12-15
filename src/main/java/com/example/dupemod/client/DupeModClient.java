package com.example.dupemod.client;

import com.example.dupemod.mixin.client.AbstractContainerScreenAccessor;
import com.example.dupemod.mixin.client.ScreenInvoker;
import com.example.dupemod.network.DupePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DupeModClient implements ClientModInitializer {
    private static final int BTN_W = 44;
    private static final int BTN_H = 20;
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;
    private static final long COOLDOWN_MS = 300;

    private static long cooldownUntil = 0;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof InventoryScreen inventoryScreen)) return;

            Button button = Button.builder(Component.literal("DUPE"), b -> {
                        if (!isUsable(inventoryScreen)) return;
                        ClientPlayNetworking.send(DupePayload.INSTANCE);
                        cooldownUntil = System.currentTimeMillis() + COOLDOWN_MS;
                    })
                    .bounds(0, 0, BTN_W, BTN_H)
                    .tooltip(Tooltip.create(Component.literal("Doubles the stacks in the 2x2 crafting grid")))
                    .build();

            ((ScreenInvoker) screen).dupemod$addWidget(button);

            ScreenEvents.beforeExtract(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> {
                AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) s;
                int left = acc.dupemod$getLeftPos();
                int top = acc.dupemod$getTopPos();

                int x = left + PANEL_W - BTN_W;
                int y = top + PANEL_H + 4;
                if (y + BTN_H > s.height) {
                    x = Math.min(left + PANEL_W + 4, s.width - BTN_W);
                    y = top + 4;
                }
                button.setX(x);
                button.setY(y);
                button.active = isUsable(inventoryScreen);
            });
        });
    }

    private static boolean isUsable(InventoryScreen screen) {
        if (System.currentTimeMillis() < cooldownUntil) return false;
        if (!ClientPlayNetworking.canSend(DupePayload.TYPE)) return false;
        for (int i = 1; i <= 4; i++) {
            ItemStack stack = screen.getMenu().getSlot(i).getItem();
            if (!stack.isEmpty()) return true;
        }
        return false;
    }
}
