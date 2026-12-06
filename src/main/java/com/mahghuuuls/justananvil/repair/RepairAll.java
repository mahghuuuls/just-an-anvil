package com.mahghuuuls.justananvil.repair;

import java.util.Set;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public final class RepairAll {
    private RepairAll() {}

    public static final class Result {
        public final int repaired;
        public final int blacklisted;

        private Result(int repaired, int blacklisted) {
            this.repaired = repaired;
            this.blacklisted = blacklisted;
        }
    }

    public static boolean eligible(ItemStack stack, Set<ResourceLocation> blacklist) {
        return !stack.isEmpty() && stack.isItemDamaged() && stack.getItemDamage() > 0
                && !blacklist.contains(stack.getItem().getRegistryName()) && stack.getItem().isRepairable();
    }

    public static boolean restore(ItemStack stack, Set<ResourceLocation> blacklist) {
        if (!eligible(stack, blacklist)) return false;
        stack.setItemDamage(0);
        return stack.getItemDamage() == 0;
    }

    public static Result apply(InventoryPlayer inventory, Set<ResourceLocation> blacklist) {
        int repaired = 0;
        int blacklisted = 0;
        // Vanilla slot order: 36 hotbar/main slots, four armor slots, then the offhand.
        for (int slot = 0; slot < 41; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || !stack.isItemDamaged() || stack.getItemDamage() <= 0) {
                continue;
            }
            if (blacklist.contains(stack.getItem().getRegistryName())) {
                blacklisted++;
                continue;
            }
            if (restore(stack, blacklist)) repaired++;
        }
        if (repaired > 0) {
            inventory.markDirty();
        }
        return new Result(repaired, blacklisted);
    }
}
