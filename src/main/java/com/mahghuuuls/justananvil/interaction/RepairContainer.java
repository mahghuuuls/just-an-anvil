package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.repair.RepairAll;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class RepairContainer extends Container {
    private static final AtomicLong NEXT = new AtomicLong();
    private final EntityPlayer owner;
    private final World world;
    private final BlockPos pos;
    private final InventoryBasic input = new InventoryBasic("repair", false, 1);
    private final ItemStack[] refs = new ItemStack[42];
    private final ItemStack[] snapshots = new ItemStack[42];
    private long token;
    private int revision, flags;
    private boolean invalid;
    private boolean closed;

    public RepairContainer(EntityPlayer owner, BlockPos pos) {
        this.owner = owner;
        this.world = owner.world;
        this.pos = pos;
        addSlotToContainer(new Slot(input, 0, 77, 27) {
            @Override public int getSlotStackLimit() { return 1; }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(owner.inventory, 9+row*9+col, 18+col*18, 83+row*18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(owner.inventory, col, 18+col*18, 141));
        }
        if (!world.isRemote) {
            token = NEXT.incrementAndGet();
            AnvilChanges.opened(world, pos, this);
            input.setInventorySlotContents(0, RepairCustody.takePending(owner));
        }
    }

    public long token() { return token; }
    public int revision() { return revision; }
    public boolean available(boolean all) { return (flags & (all ? 2 : 1)) != 0; }
    public ItemStack staged() { return input.getStackInSlot(0); }
    ItemStack drain() { return input.removeStackFromSlot(0); }
    void invalidate() { invalid = true; }

    @Override public boolean canInteractWith(EntityPlayer player) {
        return player == owner && player.world == world && player.isEntityAlive() && !invalid && !closed
                && (world.isRemote || RepairWindows.enabled()) && world.isBlockLoaded(pos)
                && world.getBlockState(pos).getBlock() == Blocks.ANVIL
                && player.getDistanceSq(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) <= 64;
    }

    @Override public ItemStack slotClick(int slot, int button, ClickType type, EntityPlayer player) {
        if (!world.isRemote && !canInteractWith(player)) return ItemStack.EMPTY;
        return super.slotClick(slot, button, type, player);
    }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot source = inventorySlots.get(index);
        ItemStack stack = source.getStack();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack before = stack.copy();
        if (index == 0) {
            if (!RepairCustody.shiftToInventory(player.inventory, stack)) return ItemStack.EMPTY;
        } else {
            Slot target = inventorySlots.get(0);
            if (target.getHasStack()) return ItemStack.EMPTY;
            target.putStack(stack.splitStack(1));
        }
        if (stack.isEmpty()) source.putStack(ItemStack.EMPTY);
        else source.onSlotChanged();
        source.onTake(player, stack);
        return before;
    }

    @Override public void onContainerClosed(EntityPlayer player) {
        if (closed) return;
        closed = true;
        super.onContainerClosed(player);
        if (!world.isRemote) {
            AnvilChanges.closed(world, pos, this);
            RepairCustody.close(player, this);
        }
    }

    private void refresh() {
        int nextFlags = 0;
        boolean changed = false;
        for (int i = 0; i < refs.length; i++) {
            ItemStack stack = i == 0 ? staged() : owner.inventory.getStackInSlot(i-1);
            boolean eligible = RepairAll.eligible(stack, RepairWindows.policy.blacklist());
            // An excluded item may tick every frame without changing what this action can repair.
            ItemStack target = eligible ? stack : ItemStack.EMPTY;
            if (refs[i] != stack || !ItemStack.areItemStacksEqual(snapshots[i], target)) {
                refs[i] = stack;
                snapshots[i] = target.copy();
                changed = true;
            }
            if (eligible) nextFlags |= i == 0 ? 3 : 2;
        }
        if (changed || flags != nextFlags) revision++;
        flags = nextFlags;
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (world.isRemote || !RepairWindows.enabled()) return;
        int before = revision;
        refresh();
        if (revision != before) publish();
    }

    @Override public void addListener(IContainerListener listener) {
        super.addListener(listener);
        if (!world.isRemote && RepairWindows.enabled()) {
            refresh();
            publish();
        }
    }

    private void publish() {
        for (IContainerListener listener : listeners) {
            for (int i = 0; i < 4; i++) listener.sendWindowProperty(this,i,(int)(token >>> (16*i)) & 65535);
            listener.sendWindowProperty(this,4,revision & 65535);
            listener.sendWindowProperty(this,5,revision >>> 16);
            listener.sendWindowProperty(this,6,flags);
        }
    }

    @Override public void updateProgressBar(int id, int data) {
        int bits = data & 65535;
        if (id >= 0 && id < 4) {
            int shift = 16*id;
            token = (token & ~(0xffffL << shift)) | ((long)bits << shift);
        } else if (id == 4) revision = (revision & 0xffff0000) | bits;
        else if (id == 5) revision = (revision & 65535) | (bits << 16);
        else if (id == 6) flags = bits;
    }

    public void press(EntityPlayer sender, long requestedToken, int requestedRevision, boolean all) {
        if (requestedToken != token || !canInteractWith(sender)) return;
        refresh();
        if (requestedRevision == revision && available(all)) {
            revision++;
            RepairAll.restore(staged(), RepairWindows.policy.blacklist());
            if (all) RepairAll.apply(owner.inventory, RepairWindows.policy.blacklist());
            input.markDirty();
            refresh();
            super.detectAndSendChanges();
        }
        publish();
    }
}
