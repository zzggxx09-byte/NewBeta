package com.newbeta.newbeta;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSword;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

// Блок мечем вмикається не одразу, а після утримання ПКМ
public class SwordBlock {

    // Скільки треба тримати праву кнопку (мілісекунди). Кадри прицілу підлаштуються самі.
    public static final long REQUIRED_MS = 100L;

    // Кулдаун блоку після успішно відбитого удару (мілісекунди)
    public static final long BLOCK_COOLDOWN_MS = 500L;

    // Прапорці клієнта (клієнтський клас лише керує ними)
    public static boolean clientAllow = false;
    public static boolean clientPending = false;
    // Кулдаун меча: поки ПКМ не відпустять, блок не вмикаємо
    public static boolean clientLocked = false;
    // Клієнт: до якого моменту (мс) триває кулдаун блоку після відбиття
    public static long clientBlockCooldownUntil = 0L;

    // Сервер: коли гравець почав тримати ПКМ (номер тіку сервера)
    private static final Map<String, Integer> holdStart = new ConcurrentHashMap<String, Integer>();
    // Сервер: до якого тіку триває кулдаун блоку після відбиття
    private static final Map<String, Integer> blockCooldownEnd = new ConcurrentHashMap<String, Integer>();

    public static final SimpleNetworkWrapper CHANNEL =
            NetworkRegistry.INSTANCE.newSimpleChannel("newbeta_sb");

    // Один виклик у NewBeta.init
    public static void register() {
        CHANNEL.registerMessage(HoldHandler.class, HoldMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ResetHandler.class, ResetMessage.class, 1, Side.CLIENT);
        MinecraftForge.EVENT_BUS.register(new SwordBlock());

        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            new SwordBlockClient().init();
        }
    }

    // Викликається після успішно відбитого удару (на сервері)
    public static void startBlockCooldown(EntityPlayer player) {
        int ticks = (int) (BLOCK_COOLDOWN_MS / 50L);
        blockCooldownEnd.put(player.getCommandSenderName(),
                MinecraftServer.getServer().getTickCounter() + ticks);
    }

    // Початок використання меча (= початок блоку) дозволяємо тільки після затримки
    @SubscribeEvent
    public void onUseStart(PlayerUseItemEvent.Start event) {
        if (event.item == null || !(event.item.getItem() instanceof ItemSword)) return;
        EntityPlayer player = event.entityPlayer;

        if (player.worldObj.isRemote) {
            if (clientLocked) {
                event.setCanceled(true);
                return;
            }
            if (!clientAllow) {
                event.setCanceled(true);
                clientPending = true; // клієнт запам'ятав, що гравець хоче блок
            }
            return;
        }

        // Сервер: допускаємо тільки якщо ПКМ тримали достатньо довго
        String name = player.getCommandSenderName();
        int now = MinecraftServer.getServer().getTickCounter();

        // Кулдаун після відбитого удару
        Integer cooldownEnd = blockCooldownEnd.get(name);
        if (cooldownEnd != null && now < cooldownEnd) {
            event.setCanceled(true);
            return;
        }

        Integer start = holdStart.get(name);
        int needTicks = (int) (REQUIRED_MS / 50L * 8L / 10L); // з невеликим запасом на лаг
        if (start == null || now - start < needTicks) {
            event.setCanceled(true);
        }
    }

    // ----- Пакет "ПКМ натиснуто / відпущено" -----

    public static class HoldMessage implements IMessage {
        public boolean down;

        public HoldMessage() {
        }

        public HoldMessage(boolean down) {
            this.down = down;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            down = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBoolean(down);
        }
    }

    public static class HoldHandler implements IMessageHandler<HoldMessage, IMessage> {
        @Override
        public IMessage onMessage(HoldMessage message, MessageContext ctx) {
            String name = ctx.getServerHandler().playerEntity.getCommandSenderName();
            if (message.down) {
                holdStart.put(name, MinecraftServer.getServer().getTickCounter());
            } else {
                holdStart.remove(name);
            }
            return null;
        }
    }

    // ----- Пакет "Скинути активний блок після удару" -----

    public static class ResetMessage implements IMessage {
        @Override
        public void fromBytes(ByteBuf buf) {
        }

        @Override
        public void toBytes(ByteBuf buf) {
        }
    }

    public static class ResetHandler implements IMessageHandler<ResetMessage, IMessage> {
        @Override
        public IMessage onMessage(ResetMessage message, MessageContext ctx) {
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc.thePlayer;
            if (player != null) {
                player.clearItemInUse();
            }
            SwordBlockClient.onBlockBroken();
            return null;
        }
    }
}
