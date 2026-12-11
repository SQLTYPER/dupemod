package com.example.dupemod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side duplication. Doubles every non-empty stack in the 2x2 crafting grid:
 * first by growing the stack up to its max stack size, then by inserting the overflow into the
 * player's inventory. The operation is all-or-nothing: if the overflow does not fit, everything
 * is rolled back and nothing changes.
 */
public final class DupeLogic {
    /** In InventoryMenu: slot 0 = result, slots 1..4 = 2x2 crafting grid. */
    private static final int GRID_FIRST = 1;
    private static final int GRID_COUNT = 4;

    public enum Result {
        OK(null),
        EMPTY_GRID("The crafting grid is empty."),
        INVENTORY_FULL("Not enough inventory space."),
        NOT_ALLOWED("You can't do that right now."),
        WRONG_SCREEN("Open your inventory first.");

        public final String message;
        Result(String message) { this.message = message; }
    }

    private DupeLogic() {}

    public static Result tryDupe(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) return Result.NOT_ALLOWED;

        // Only operate on the player's own inventory menu (never on chests, furnaces, ...).
        if (player.containerMenu != player.inventoryMenu) return Result.WRONG_SCREEN;
        InventoryMenu menu = player.inventoryMenu;
        Inventory inv = player.getInventory();

        // Snapshot everything we may touch, for rollback.
        ItemStack[] gridBefore = new ItemStack[GRID_COUNT];
        boolean anything = false;
        for (int i = 0; i < GRID_COUNT; i++) {
            gridBefore[i] = menu.getSlot(GRID_FIRST + i).getItem().copy();
            anything |= !gridBefore[i].isEmpty();
        }
        if (!anything) return Result.EMPTY_GRID;

        ItemStack[] invBefore = new ItemStack[inv.getContainerSize()];
        for (int i = 0; i < invBefore.length; i++) invBefore[i] = inv.getItem(i).copy();

        // 1) Grow grid stacks in place, 2) collect what did not fit.
        List<ItemStack> overflow = new ArrayList<>();
        for (int i = 0; i < GRID_COUNT; i++) {
            ItemStack original = gridBefore[i];
            if (original.isEmpty()) continue;

            int count = original.getCount();
            int max = original.getMaxStackSize();
            int addHere = Math.max(0, Math.min(count, max - count));
            if (addHere > 0) {
                menu.getSlot(GRID_FIRST + i).set(original.copyWithCount(count + addHere));
            }
            int rest = count - addHere;
            if (rest > 0) overflow.add(original.copyWithCount(rest));
        }

        // 3) Put the overflow into the inventory; roll back if any of it does not fit.
        for (ItemStack extra : overflow) {
            inv.add(extra); // mutates 'extra' down to whatever could not be inserted
            if (!extra.isEmpty()) {
                rollback(menu, inv, gridBefore, invBefore);
                return Result.INVENTORY_FULL;
            }
        }

        menu.broadcastChanges(); // sync grid + inventory slots to the client
        return Result.OK;
    }

    private static void rollback(InventoryMenu menu, Inventory inv, ItemStack[] grid, ItemStack[] invBefore) {
        for (int i = 0; i < GRID_COUNT; i++) {
            menu.getSlot(GRID_FIRST + i).set(grid[i].copy());
        }
        for (int i = 0; i < invBefore.length; i++) {
            inv.setItem(i, invBefore[i].copy());
        }
        menu.broadcastChanges();
    }
}
