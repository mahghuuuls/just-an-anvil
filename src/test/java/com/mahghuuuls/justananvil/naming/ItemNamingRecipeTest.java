package com.mahghuuuls.justananvil.naming;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemNamingRecipeTest {
    private final ItemNamingRecipe recipe = new ItemNamingRecipe();

    @BeforeAll static void bootstrap() { Bootstrap.register(); }

    private InventoryCrafting grid(int size) {
        return new InventoryCrafting(new Container() {
            @Override public boolean canInteractWith(EntityPlayer player) { return true; }
        }, size, size);
    }

    @Test void previewsIndependentCopiesInBothOrdersAndGridSizes() {
        for (int size : new int[]{2, 3}) {
            for (boolean reverse : new boolean[]{true, false}) {
                InventoryCrafting grid = grid(size);
                ItemStack tag = new ItemStack(Items.NAME_TAG, 4).setStackDisplayName("Bramble");
                ItemStack sword = new ItemStack(Items.IRON_SWORD, 1, 43).setStackDisplayName("Old");
                sword.addEnchantment(Enchantments.SHARPNESS, 2);
                sword.getOrCreateSubCompound("Quality").setString("id", "keen");
                grid.setInventorySlotContents(reverse ? 0 : size, sword);
                grid.setInventorySlotContents(reverse ? size : 0, tag);
                NBTTagCompound original = sword.serializeNBT();
                NBTTagCompound expected = original.copy();
                expected.getCompoundTag("tag").getCompoundTag("display").setString("Name", "Bramble");
                assertTrue(recipe.matches(grid, null));
                ItemStack result = recipe.getCraftingResult(grid);
                assertEquals(expected, result.serializeNBT());
                result.getSubCompound("Quality").setString("id", "changed");
                assertEquals(original, sword.serializeNBT());
                assertEquals(4, tag.getCount());
            }
        }
    }

    @Test void rejectsAmbiguityAndExtraInputsAndNeverReturnsAContainer() {
        InventoryCrafting grid = grid(3);
        ItemStack tag = new ItemStack(Items.NAME_TAG).setStackDisplayName("Bramble");
        grid.setInventorySlotContents(0, tag);
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(1, tag.copy());
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(1, new ItemStack(Items.NAME_TAG));
        assertEquals(Items.NAME_TAG, recipe.getCraftingResult(grid).getItem());
        grid.setInventorySlotContents(1, new ItemStack(Items.BREAD, 8));
        assertEquals(1, recipe.getCraftingResult(grid).getCount());
        grid.setInventorySlotContents(2, new ItemStack(Items.PAPER));
        assertTrue(recipe.getCraftingResult(grid).isEmpty());
        grid.setInventorySlotContents(2, ItemStack.EMPTY);
        grid.setInventorySlotContents(1, new ItemStack(Items.WATER_BUCKET));
        assertTrue(recipe.matches(grid, null));
        NonNullList<ItemStack> remaining = recipe.getRemainingItems(grid);
        assertEquals(grid.getSizeInventory(), remaining.size());
        assertTrue(remaining.stream().allMatch(ItemStack::isEmpty));
        tag.setStackDisplayName("\u00a0");
        assertFalse(recipe.matches(grid, null));
    }
}
