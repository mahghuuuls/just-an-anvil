package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.Tags;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class RepairCustody {
    private static final String KEY = Tags.MOD_ID + "_retained_item";
    private RepairCustody() {}

    private static NBTTagCompound persisted(EntityPlayer player) {
        return player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    static ItemStack takePending(EntityPlayer player) {
        NBTTagCompound data = persisted(player);
        if (!data.hasKey(KEY, 10)) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(data.getCompoundTag(KEY));
        data.removeTag(KEY);
        return stack;
    }

    private static void keep(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        NBTTagCompound data = persisted(player);
        data.setTag(KEY, stack.serializeNBT());
        player.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, data);
    }

    private static boolean retainsInventory(EntityPlayer player) {
        return player.isSpectator() || player.world.getGameRules().getBoolean("keepInventory");
    }

    static int returnSlot(InventoryPlayer inventory, ItemStack stack, boolean allowOffhandMerge) {
        // Vanilla add(slot, damaged) writes directly to the main inventory slot.
        if (!stack.isItemDamaged() && stack.isStackable()) {
            if (canMerge(inventory, inventory.currentItem, stack)) return inventory.currentItem;
            if (allowOffhandMerge && canMerge(inventory, 40, stack)) return 40;
            for (int slot = 0; slot < inventory.mainInventory.size(); slot++) {
                if (canMerge(inventory, slot, stack)) return slot;
            }
        }
        return inventory.getFirstEmptyStack();
    }

    private static boolean canMerge(InventoryPlayer inventory, int slot, ItemStack incoming) {
        ItemStack existing = inventory.getStackInSlot(slot);
        return incoming.isItemEqual(existing) && existing.isStackable()
                && ItemStack.areItemStackTagsEqual(incoming, existing)
                && existing.getCount() < Math.min(existing.getMaxStackSize(), inventory.getInventoryStackLimit());
    }

    static boolean shiftToInventory(InventoryPlayer inventory, ItemStack staged) {
        int slot = returnSlot(inventory, staged, false);
        if (slot < 0) return false;
        boolean moved = inventory.add(slot, staged);
        if (moved) inventory.markDirty();
        return moved;
    }
    // Explicit destination selection preserves a full creative player's remainder as well.
    private static boolean insert(EntityPlayer player, ItemStack stack) {
        while (!stack.isEmpty()) {
            int slot = returnSlot(player.inventory, stack, true);
            if (slot < 0) return false;
            int before = stack.getCount();
            player.inventory.add(slot, stack);
            if (before == stack.getCount()) return false;
            player.inventory.markDirty();
        }
        return true;
    }

    static void close(EntityPlayer player, RepairContainer window) {
        ItemStack stack = window.drain();
        if (stack.isEmpty()) return;
        if (insert(player, stack)) return;
        if (player.getHealth() <= 0 && retainsInventory(player)) keep(player, stack);
        else player.dropItem(stack, false);
    }

    @SubscribeEvent public static void logout(PlayerLoggedOutEvent event) {
        EntityPlayer player = event.player;
        if (player instanceof EntityPlayerMP && player.openContainer instanceof RepairContainer) {
            ((EntityPlayerMP)player).closeContainer();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(PlayerDropsEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!(player instanceof EntityPlayerMP)) return;
        // Reaching PlayerDropsEvent means death was accepted; canceled deaths never drain.
        if (player.openContainer instanceof RepairContainer) {
            addDeathDrop(player, ((RepairContainer)player.openContainer).drain(), event);
        }
        addDeathDrop(player, takePending(player), event);
    }

    private static void addDeathDrop(EntityPlayer player, ItemStack stack, PlayerDropsEvent event) {
        if (!stack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(stack)) {
            EntityItem entity = new EntityItem(player.world, player.posX, player.posY, player.posZ, stack);
            entity.setDefaultPickupDelay();
            event.getDrops().add(entity);
        }
    }

    @SubscribeEvent public static void clone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        EntityPlayer original = event.getOriginal();
        if (event.isWasDeath() && retainsInventory(original) && original.openContainer instanceof RepairContainer) {
            ItemStack stack = ((RepairContainer)original.openContainer).drain();
            if (!insert(event.getEntityPlayer(), stack)) keep(event.getEntityPlayer(), stack);
        }
    }

    @SubscribeEvent public static void returnWhenSpaceOpens(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || !(player instanceof EntityPlayerMP) || !player.isEntityAlive()
                || !player.getEntityData().hasKey(EntityPlayer.PERSISTED_NBT_TAG,10)) return;
        NBTTagCompound data = persisted(player);
        if (!data.hasKey(KEY,10)) return;
        ItemStack stack = new ItemStack(data.getCompoundTag(KEY));
        if (returnSlot(player.inventory, stack, true) < 0) return;
        data.removeTag(KEY);
        if (!insert(player, stack)) keep(player, stack);
    }
}
