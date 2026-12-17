package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;

public class BackpackHandler {

    // Наскільки сповільнює рюкзак в інвентарі (-0.7 = ходить на 30% швидкості)
    public static final double SLOW = -0.7D;
    // true = сповільнює й тоді, коли рюкзак одягнений
    private static final boolean SLOW_WHEN_WORN = false;

    public static final UUID SLOW_ID =
            UUID.fromString("5c2d8f6a-3b1e-4c7a-9d40-7e8a1b2c3d4e");

    private static final List<EntityPlayerMP> pending = new ArrayList<EntityPlayerMP>();

    // Із мережевого потоку: відкриємо в основному потоці сервера
    public static void queueOpen(EntityPlayerMP player) {
        synchronized (pending) {
            pending.add(player);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        List<EntityPlayerMP> copy;
        synchronized (pending) {
            if (pending.isEmpty()) return;
            copy = new ArrayList<EntityPlayerMP>(pending);
            pending.clear();
        }

        for (EntityPlayerMP player : copy) {
            if (player.openContainer != player.inventoryContainer) continue;

            ItemStack worn = player.inventory.armorInventory[2];
            if (worn != null && worn.getItem() instanceof ItemBackpack) {
                InventoryBackpack.open(player, worn);
            }
        }
    }

    // Сповільнення, поки рюкзак лежить в інвентарі
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote || player.ticksExisted % 10 != 0) return;

        boolean carries = false;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() instanceof ItemBackpack) {
                carries = true;
                break;
            }
        }
        if (SLOW_WHEN_WORN) {
            ItemStack worn = player.inventory.armorInventory[2];
            if (worn != null && worn.getItem() instanceof ItemBackpack) carries = true;
        }

        IAttributeInstance speed =
                player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        AttributeModifier current = speed.getModifier(SLOW_ID);

        if (carries && current == null) {
            speed.applyModifier(
                    new AttributeModifier(SLOW_ID, "Backpack weight", SLOW, 2).setSaved(false));
        } else if (!carries && current != null) {
            speed.removeModifier(current);
        }
    }
}
