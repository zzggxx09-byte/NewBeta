package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class FlintHandler {

    private static boolean isMiningTool(Item item) {
        return item == ModItems.flintPickaxe
                || item == ModItems.flintAxe
                || item == ModItems.flintShovel;
    }

    // Швидкість копання
    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null || !isMiningTool(held.getItem())) return;

        float base = held.getItem().func_150893_a(held, event.block);
        if (base <= 1.0F) return; // інструмент не підходить до цього блоку

        event.newSpeed = event.originalSpeed * (FlintStats.speed(held) / base);
    }

    // Шовковий дотик на початку життя інструмента
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.worldObj.isRemote) return;

        ItemStack held = event.player.getCurrentEquippedItem();
        if (held != null && isMiningTool(held.getItem())) {
            FlintStats.updateSilk(held);
        }
    }

    // Шкода меча
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!"player".equals(event.source.damageType)) return;
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        ItemStack held = ((EntityPlayer) event.source.getEntity()).getCurrentEquippedItem();
        if (held == null || held.getItem() != ModItems.flintSword) return;

        event.ammount = Math.max(0.0F, event.ammount + FlintStats.swordBonus(held));
    }
}
