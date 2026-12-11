package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class SwordCooldown {

    private static final int COOLDOWN_TICKS = 10; // 0.5 секунди
    private static final String TAG = "NewBetaSwordHit";

    private static boolean holdsSword(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        return held != null && held.getItem() instanceof ItemSword;
    }

    private static boolean onCooldown(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(TAG)) return false;
        int last = data.getInteger(TAG);
        int now = player.ticksExisted;
        return now >= last && now - last < COOLDOWN_TICKS;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!(event.target instanceof EntityLivingBase)) return;
        EntityPlayer player = event.entityPlayer;
        if (!holdsSword(player)) return;

        if (onCooldown(player)) {
            event.setCanceled(true);
            return;
        }
        player.getEntityData().setInteger(TAG, player.ticksExisted);
        if (player.worldObj.isRemote) SwordAnim.start();
    }

    // Під час кулдауну не можна бити блоки
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) return;
        if (holdsSword(event.entityPlayer) && onCooldown(event.entityPlayer)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (holdsSword(event.entityPlayer) && onCooldown(event.entityPlayer)) {
            event.setCanceled(true);
        }
    }
}
