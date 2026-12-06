package com.mahghuuuls.justananvil.repair;

import java.util.Collections;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RepairAllTest {
    @BeforeAll
    static void initializeVanillaItems() {
        Bootstrap.register();
    }

    @Test
    void countsRestoredStacksAndDamagedExclusionsAcrossAllVanillaSlots() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        for (int slot = 0; slot < 41; slot++) {
            inventory.setInventorySlotContents(slot, new ItemStack(Items.IRON_PICKAXE, 1, 12));
        }
        inventory.setInventorySlotContents(0, new ItemStack(Items.BOW, 1, 15));
        inventory.setInventorySlotContents(1, new ItemStack(Items.BOW));
        RepairAll.Result result = RepairAll.apply(inventory, Collections.singleton(Items.BOW.getRegistryName()));
        assertEquals(39, result.repaired);
        assertEquals(1, result.blacklisted);
        assertEquals(15, inventory.getStackInSlot(0).getItemDamage());
        for (int slot = 1; slot < 41; slot++) {
            assertEquals(0, inventory.getStackInSlot(slot).getItemDamage());
        }
        result = RepairAll.apply(inventory, Collections.singleton(Items.BOW.getRegistryName()));
        assertEquals(0, result.repaired);
        assertEquals(1, result.blacklisted);
    }

    @Test
    void respectsAnOptOutAndOnlyCountsActualRestorations() {
        Item optsOut = new Item().setMaxDamage(25).setNoRepair();
        Item refusesReset = new Item() {
            @Override public void setDamage(ItemStack stack, int damage) {
                if (damage > 0) {
                    super.setDamage(stack, damage);
                }
            }
        }.setMaxDamage(25);
        InventoryPlayer inventory = new InventoryPlayer(null);
        inventory.setInventorySlotContents(0, new ItemStack(optsOut, 1, 9));
        inventory.setInventorySlotContents(40, new ItemStack(refusesReset, 1, 7));
        RepairAll.Result result = RepairAll.apply(inventory, Collections.emptySet());
        assertEquals(0, result.repaired);
        assertEquals(0, result.blacklisted);
        assertEquals(9, inventory.getStackInSlot(0).getItemDamage());
        assertEquals(7, inventory.getStackInSlot(40).getItemDamage());
    }
}
