package com.mahghuuuls.justananvil.interaction;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RepairCustodyTest {
    @Test
    void damagedStackableGearNeverOverwritesPristineGearInMainHandOrOffhand() {
        Bootstrap.register();
        Item item = new Item().setMaxDamage(50).setMaxStackSize(16);
        InventoryPlayer inventory = new InventoryPlayer(null);
        ItemStack damaged = new ItemStack(item, 1, 12);
        for (int i = 0; i < 36; i++) {
            inventory.setInventorySlotContents(i, new ItemStack(Items.BREAD, 64));
        }
        for (int match : new int[]{0, 40}) {
            inventory.setInventorySlotContents(match, new ItemStack(item, 3));
            assertEquals(-1, RepairCustody.returnSlot(inventory, damaged, true));
            inventory.setInventorySlotContents(9, ItemStack.EMPTY);
            assertEquals(9, RepairCustody.returnSlot(inventory, damaged, true));
            inventory.setInventorySlotContents(9, new ItemStack(Items.BREAD, 64));
            inventory.setInventorySlotContents(match, new ItemStack(Items.BREAD, 64));
        }
    }

    @Test
    void shiftClickPreservesDurabilityAndOnlyMergesWithIdenticalVisibleGear() {
        Bootstrap.register();
        Item gear = new Item().setMaxDamage(50).setMaxStackSize(16);
        InventoryPlayer inventory = new InventoryPlayer(null);
        for (int slot = 0; slot < 36; slot++) {
            inventory.setInventorySlotContents(slot, new ItemStack(Items.BREAD, 64));
        }
        inventory.setInventorySlotContents(0, new ItemStack(gear, 1, 12));
        inventory.setInventorySlotContents(40, new ItemStack(gear, 2));
        ItemStack staged = new ItemStack(gear);
        org.junit.jupiter.api.Assertions.assertFalse(RepairCustody.shiftToInventory(inventory, staged));
        assertEquals(1, staged.getCount());
        inventory.setInventorySlotContents(9, ItemStack.EMPTY);
        org.junit.jupiter.api.Assertions.assertTrue(RepairCustody.shiftToInventory(inventory, staged));
        assertEquals(0, inventory.getStackInSlot(9).getItemDamage());
        org.junit.jupiter.api.Assertions.assertTrue(RepairCustody.shiftToInventory(inventory, new ItemStack(gear)));
        assertEquals(2, inventory.getStackInSlot(9).getCount());
        assertEquals(2, inventory.getStackInSlot(40).getCount());
        assertEquals(1, inventory.getStackInSlot(0).getCount());
        assertEquals(12, inventory.getStackInSlot(0).getItemDamage());
    }}
