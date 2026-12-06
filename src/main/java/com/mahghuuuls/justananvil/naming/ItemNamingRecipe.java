package com.mahghuuuls.justananvil.naming;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public final class ItemNamingRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return !result(grid, false).isEmpty();
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        return result(grid, true);
    }

    private static ItemStack result(InventoryCrafting grid, boolean createOutput) {
        ItemStack tag = ItemStack.EMPTY;
        ItemStack target = ItemStack.EMPTY;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            if (NameTagEdit.isWrittenTag(stack)) {
                if (!tag.isEmpty()) return ItemStack.EMPTY;
                tag = stack;
            } else {
                if (!target.isEmpty()) return ItemStack.EMPTY;
                target = stack;
            }
        }
        if (tag.isEmpty() || target.isEmpty()) return ItemStack.EMPTY;
        if (!createOutput) return target;
        ItemStack output = target.copy();
        output.setCount(1);
        return output.setStackDisplayName(tag.getDisplayName());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting grid) {
        // The target itself is returned in the result, including when it is a filled container.
        return NonNullList.withSize(grid.getSizeInventory(), ItemStack.EMPTY);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isDynamic() {
        return true;
    }
}
