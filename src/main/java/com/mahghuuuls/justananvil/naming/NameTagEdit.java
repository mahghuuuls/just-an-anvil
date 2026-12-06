package com.mahghuuuls.justananvil.naming;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatAllowedCharacters;

/** Edits the server-validated held stack on the game thread. */
public final class NameTagEdit {
    public static final int MAX_NAME_LENGTH = 35;
    public enum Result { SAVED, INVALID, NO_ROOM }

    private NameTagEdit() {}

    public static String currentName(ItemStack tag) {
        return tag.hasDisplayName() ? tag.getDisplayName() : "";
    }

    static boolean isWrittenTag(ItemStack stack) {
        return stack.getItem() == Items.NAME_TAG && hasText(currentName(stack));
    }

    private static boolean hasText(String name) {
        return name != null && name.codePoints().anyMatch(c -> !Character.isWhitespace(c) && !Character.isSpaceChar(c));
    }

    public static Result save(InventoryPlayer inventory, ItemStack held, String name) {
        if (held.isEmpty() || held.getItem() != Items.NAME_TAG || !hasText(name)) {
            return Result.INVALID;
        }
        if (name.equals(currentName(held))) return Result.SAVED;
        if (name.length() > MAX_NAME_LENGTH || !name.equals(ChatAllowedCharacters.filterAllowedCharacters(name))) {
            return Result.INVALID;
        }
        if (held.getCount() == 1) {
            held.setStackDisplayName(name);
        } else {
            ItemStack written = held.copy();
            written.setCount(1);
            written.setStackDisplayName(name);
            int slot = destination(inventory, written);
            if (slot < 0) return Result.NO_ROOM;

            ItemStack target = inventory.mainInventory.get(slot);
            if (target.isEmpty()) inventory.setInventorySlotContents(slot, written);
            else target.grow(1);
            held.shrink(1);
        }
        inventory.markDirty();
        return Result.SAVED;
    }

    private static int destination(InventoryPlayer inventory, ItemStack written) {
        int empty = -1;
        for (int slot = 0; slot < inventory.mainInventory.size(); slot++) {
            ItemStack stack = inventory.mainInventory.get(slot);
            if (stack.isEmpty()) {
                if (empty == -1) empty = slot;
            } else if (written.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(written, stack)
                    && stack.getCount() < Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit())) {
                return slot;
            }
        }
        return empty;
    }
}
