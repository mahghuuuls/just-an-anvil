package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.Tags;
import com.mahghuuuls.justananvil.naming.NameTagEdit;
import net.minecraftforge.common.util.FakePlayer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TagEditors {
    private static final Map<EntityPlayerMP, TagEditors> sessions = new HashMap<>();
    public enum State { OPENED, CLOSED, NO_ROOM, INVALID }

    @FunctionalInterface
    public interface Listener {
        void changed(EntityPlayerMP player, long token, State state, int slot);
    }

    private static Listener listener;
    public static void setListener(Listener output) { listener = output; }
    private static long nextToken;
    private final long token;
    private final EnumHand hand;
    private final int slot;
    private final World world;
    private final ItemStack held;
    private final ItemStack original;
    private final int offeredAt;
    private boolean open;

    private TagEditors(EntityPlayerMP player, EnumHand hand) {
        this.token = ++nextToken;
        this.hand = hand;
        this.slot = hand == EnumHand.MAIN_HAND ? player.inventory.currentItem : 40;
        this.world = player.world;
        this.held = player.getHeldItem(hand);
        this.original = held.copy();
        this.offeredAt = player.ticksExisted;
    }

    // Forge sends the ordinary use packet before the client's item-use hook. Only a
    // genuine air gesture follows that use with a request to accept this short-lived offer.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void offer(RightClickItem event) {
        if (!(event.getEntityPlayer() instanceof EntityPlayerMP) || event.getItemStack().getItem() != Items.NAME_TAG) return;
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        if (!player.isSneaking() || player.connection == null || player instanceof FakePlayer
                || player.isSpectator() || player.openContainer != player.inventoryContainer) return;
        TagEditors prior = sessions.get(player);
        if (prior == null || !prior.open) sessions.put(player, new TagEditors(player, event.getHand()));
    }

    private boolean valid(EntityPlayerMP player) {
        return !player.hasDisconnected() && player.isEntityAlive() && !player.isSpectator()
                && player.world == world && player.openContainer == player.inventoryContainer
                && (hand == EnumHand.OFF_HAND || player.inventory.currentItem == slot)
                && player.getHeldItem(hand) == held && ItemStack.areItemStacksEqual(original, held);
    }

    public static void open(EntityPlayerMP player, EnumHand hand) {
        TagEditors session = sessions.get(player);
        if (session == null || session.open || session.hand != hand || !session.valid(player)
                || player.ticksExisted - session.offeredAt > 40) return;
        session.open = true;
        player.inventoryContainer.detectAndSendChanges();
        listener.changed(player, session.token, State.OPENED, session.slot);
    }

    public static void save(EntityPlayerMP player, long token, String name, boolean unchanged) {
        TagEditors session = sessions.get(player);
        if (session == null || !session.open || session.token != token) return;
        if (!session.valid(player)) {
            dismiss(player, session);
            return;
        }
        String requested = unchanged ? NameTagEdit.currentName(session.held) : name;
        NameTagEdit.Result result = NameTagEdit.save(player.inventory, session.held, requested);
        if (result == NameTagEdit.Result.SAVED) {
            player.inventoryContainer.detectAndSendChanges();
            dismiss(player, session);
        } else {
            listener.changed(player, token, result == NameTagEdit.Result.NO_ROOM ? State.NO_ROOM : State.INVALID, 0);
        }
    }

    public static void cancel(EntityPlayerMP player, long token) {
        TagEditors session = sessions.get(player);
        if (session != null && session.token == token) sessions.remove(player);
    }

    private static void dismiss(EntityPlayerMP player, TagEditors session) {
        sessions.remove(player);
        if (session.open && !player.hasDisconnected()) listener.changed(player, session.token, State.CLOSED, 0);
    }

    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        TagEditors session = sessions.get(player);
        if (session != null && (!session.valid(player) || (!session.open && player.ticksExisted - session.offeredAt > 40))) {
            dismiss(player, session);
        }
    }

    @SubscribeEvent public static void logout(PlayerLoggedOutEvent event) { sessions.remove(event.player); }
    @SubscribeEvent public static void death(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent event) {
        sessions.entrySet().removeIf(entry -> entry.getKey().getUniqueID().equals(event.player.getUniqueID()));
    }
    @SubscribeEvent public static void dimension(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            TagEditors session = sessions.get(player);
            if (session != null) dismiss(player, session);
        }
    }
    public static void clear() { sessions.clear(); }
}
