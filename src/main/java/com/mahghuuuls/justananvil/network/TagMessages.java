package com.mahghuuuls.justananvil.network;

import com.mahghuuuls.justananvil.JustAnAnvilMod;
import com.mahghuuuls.justananvil.interaction.TagEditors;
import com.mahghuuuls.justananvil.naming.NameTagEdit;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

public final class TagMessages {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("justananvil_tag");
    private static final int OPEN_MAIN = 0, OPEN_OFF = 1, CANCEL = 2, SAVE = 3, UNCHANGED = 4;

    private TagMessages() {}

    public static void register() {
        TagEditors.setListener(TagMessages::reply);
        CHANNEL.registerMessage(RequestHandler.class, Request.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ReplyHandler.class, Reply.class, 1, Side.CLIENT);
    }

    public static void open(EnumHand hand) { send(hand == EnumHand.MAIN_HAND ? OPEN_MAIN : OPEN_OFF, 0, ""); }
    public static void cancel(long token) { send(CANCEL, token, ""); }
    public static void save(long token, String text, boolean unchanged) { send(unchanged ? UNCHANGED : SAVE, token, text); }
    private static void send(int action, long token, String text) {
        Request request = new Request();
        request.action = action;
        request.token = token;
        request.text = text;
        CHANNEL.sendToServer(request);
    }

    public static final class Request implements IMessage {
        private int action;
        private long token;
        private String text;
        public void fromBytes(ByteBuf buf) {
            action = buf.readUnsignedByte();
            token = buf.readLong();
            if (action == SAVE) text = new PacketBuffer(buf).readString(NameTagEdit.MAX_NAME_LENGTH);
        }
        public void toBytes(ByteBuf buf) {
            buf.writeByte(action).writeLong(token);
            if (action == SAVE) new PacketBuffer(buf).writeString(text);
        }
    }

    public static final class RequestHandler implements IMessageHandler<Request, IMessage> {
        public IMessage onMessage(Request request, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                switch (request.action) {
                    case OPEN_MAIN: TagEditors.open(player, EnumHand.MAIN_HAND); break;
                    case OPEN_OFF: TagEditors.open(player, EnumHand.OFF_HAND); break;
                    case SAVE: case UNCHANGED: TagEditors.save(player, request.token, request.text, request.action == UNCHANGED); break;
                    case CANCEL: TagEditors.cancel(player, request.token); break;
                    default: break;
                }
            });
            return null;
        }
    }

    private static void reply(EntityPlayerMP player, long token, TagEditors.State state, int slot) {
        Reply reply = new Reply();
        reply.token = token;
        reply.action = state.ordinal();
        reply.slot = slot;
        CHANNEL.sendTo(reply, player);
    }

    public static final class Reply implements IMessage {
        private long token;
        private int action, slot;
        public void fromBytes(ByteBuf buf) { token = buf.readLong(); action = buf.readUnsignedByte(); slot = buf.readUnsignedByte(); }
        public void toBytes(ByteBuf buf) { buf.writeLong(token).writeByte(action).writeByte(slot); }
    }

    public static final class ReplyHandler implements IMessageHandler<Reply, IMessage> {
        public IMessage onMessage(Reply reply, MessageContext context) {
            TagEditors.State[] states = TagEditors.State.values();
            if (reply.action < states.length) JustAnAnvilMod.windows.tagReply(reply.token, states[reply.action], reply.slot);
            return null;
        }
    }
}
