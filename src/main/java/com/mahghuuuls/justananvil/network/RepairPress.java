package com.mahghuuuls.justananvil.network;

import com.mahghuuuls.justananvil.Tags;
import com.mahghuuuls.justananvil.interaction.RepairContainer;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

public final class RepairPress implements IMessage {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
    private int window, revision, action;
    private long token;

    public RepairPress() {}

    public static void register() {
        CHANNEL.registerMessage(Handler.class, RepairPress.class, 0, Side.SERVER);
    }

    public static void send(RepairContainer container, boolean all) {
        RepairPress press = new RepairPress();
        press.window = container.windowId;
        press.token = container.token();
        press.revision = container.revision();
        press.action = all ? 1 : 0;
        CHANNEL.sendToServer(press);
    }

    public void fromBytes(ByteBuf data) {
        window = data.readUnsignedByte();
        token = data.readLong();
        revision = data.readInt();
        action = data.readUnsignedByte();
    }

    public void toBytes(ByteBuf data) {
        data.writeByte(window).writeLong(token).writeInt(revision).writeByte(action);
    }

    public static final class Handler implements IMessageHandler<RepairPress, IMessage> {
        public IMessage onMessage(RepairPress press, MessageContext context) {
            EntityPlayerMP sender = context.getServerHandler().player;
            sender.getServerWorld().addScheduledTask(() -> {
                if (sender.openContainer instanceof RepairContainer && sender.openContainer.windowId == press.window
                        && press.action <= 1) {
                    ((RepairContainer)sender.openContainer).press(sender, press.token, press.revision, press.action == 1);
                }
            });
            return null;
        }
    }
}
