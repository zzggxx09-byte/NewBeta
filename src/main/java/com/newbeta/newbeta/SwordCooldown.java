package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class SwordCooldown {

    private static final int COOLDOWN_TICKS = 20;    // 1 секунда
    private static final double SWORD_REACH = 2.0D;  // дальність удару в блоках
    private static final String TAG = "NewBetaSwordHit";

    private static boolean holdsSword(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        return held != null && held.getItem() instanceof ItemSword;
    }

    public static boolean onCooldown(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(TAG)) return false;
        int last = data.getInteger(TAG);
        int now = player.ticksExisted;
        return now >= last && now - last < COOLDOWN_TICKS;
    }

    // Меч у руках і ще на кулдауні
    private static boolean swordBlocked(EntityPlayer player) {
        return holdsSword(player) && onCooldown(player);
    }

    // Відстань від очей гравця до найближчої точки хітбокса цілі
    private static boolean tooFar(EntityPlayer player, Entity target) {
        double eyeX = player.posX;
        double eyeY = player.boundingBox.minY + 1.62D;
        double eyeZ = player.posZ;
        AxisAlignedBB box = target.boundingBox;

        double dx = eyeX - Math.max(box.minX, Math.min(eyeX, box.maxX));
        double dy = eyeY - Math.max(box.minY, Math.min(eyeY, box.maxY));
        double dz = eyeZ - Math.max(box.minZ, Math.min(eyeZ, box.maxZ));

        return dx * dx + dy * dy + dz * dz > SWORD_REACH * SWORD_REACH;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (!holdsSword(player)) return;

        if (onCooldown(player)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.target instanceof EntityLivingBase)) return;

        // Задалеко: удар не зараховується, кулдауну немає
        if (tooFar(player, event.target)) {
            event.setCanceled(true);
            return;
        }

        player.getEntityData().setInteger(TAG, player.ticksExisted);
        if (player.worldObj.isRemote) SwordAnim.start();
    }

    // Блоки, двері, використання предметів
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }

    // ПКМ по мобах
    @SubscribeEvent
    public void onEntityInteract(EntityInteractEvent event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }

    // Ламання блоків
    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }
}
