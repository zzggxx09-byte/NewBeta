package com.newbeta.newbeta;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

public class BackpackNetwork {

    public static final SimpleNetworkWrapper CHANNEL =
            NetworkRegistry.INSTANCE.newSimpleChannel("newbeta_bp");

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;
        CHANNEL.registerMessage(Handler.class, OpenMessage.class, 0, Side.SERVER);
    }

    public static class OpenMessage implements IMessage {
        public OpenMessage() {
        }

        @Override
        public void fromBytes(ByteBuf buf) {
        }

        @Override
        public void toBytes(ByteBuf buf) {
        }
    }

    public static class Handler implements IMessageHandler<OpenMessage, IMessage> {
        @Override
        public IMessage onMessage(OpenMessage message, MessageContext ctx) {
            BackpackHandler.queueOpen(ctx.getServerHandler().playerEntity);
            return null;
        }
    }
}
