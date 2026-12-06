package com.mahghuuuls.justananvil.naming;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static com.mahghuuuls.justananvil.naming.NameTagEdit.Result.*;
import static org.junit.jupiter.api.Assertions.*;

class NameTagEditTest {
    @BeforeAll static void bootstrap() { Bootstrap.register(); }

    private final InventoryPlayer inventory = new InventoryPlayer(null);

    @Test void splitsOneOffhandTagWithAllOriginalDataAndMergesIntoAnExactMatch() {
        ItemStack tags = new ItemStack(Items.NAME_TAG, 8);
        inventory.setInventorySlotContents(40, tags);
        tags.getOrCreateSubCompound("Quality").setInteger("tier", 2);
        assertEquals(SAVED, NameTagEdit.save(inventory, tags, "Bramble"));
        ItemStack named = inventory.getStackInSlot(0);
        assertEquals("Bramble", named.getDisplayName());
        assertEquals(2, named.getSubCompound("Quality").getInteger("tier"));
        assertEquals(7, tags.getCount());
        assertFalse(tags.hasDisplayName());
        named.getSubCompound("Quality").setInteger("tier", 7);
        assertEquals(2, tags.getSubCompound("Quality").getInteger("tier"));
        inventory.setInventorySlotContents(2, named.copy());
        inventory.getStackInSlot(2).getSubCompound("Quality").setInteger("tier", 2);
        assertEquals(SAVED, NameTagEdit.save(inventory, tags, "Bramble"));
        assertEquals(2, inventory.getStackInSlot(2).getCount());
        assertEquals(1, named.getCount());
        assertTrue(inventory.getStackInSlot(1).isEmpty());
        assertEquals(6, tags.getCount());
    }

    @Test void fullInventoryPreservesStackAndSupportsSingletonAndUnchangedLegacyName() {
        for (int slot = 0; slot < 36; slot++) inventory.setInventorySlotContents(slot, new ItemStack(Items.BREAD, 64));
        ItemStack tags = new ItemStack(Items.NAME_TAG, 8);
        String legacy = "Bramble of the Old Westwatch Stone Keep";
        tags.setStackDisplayName(legacy);
        inventory.setInventorySlotContents(0, tags);
        ItemStack before = tags.copy();
        assertEquals(SAVED, NameTagEdit.save(inventory, tags, legacy));
        assertEquals(NO_ROOM, NameTagEdit.save(inventory, tags, "Bramble"));
        for (String invalid : new String[]{"", "   ", "\u00a0", legacy + "!", "Bra\nm"}) {
            assertEquals(INVALID, NameTagEdit.save(inventory, tags, invalid));
        }
        assertTrue(ItemStack.areItemStacksEqual(before, tags));
        tags.setCount(1);
        assertEquals(SAVED, NameTagEdit.save(inventory, tags, "Bramble"));
        assertEquals("Bramble", tags.getDisplayName());
    }
}
