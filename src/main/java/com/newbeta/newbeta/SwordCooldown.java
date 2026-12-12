package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class SwordCooldown {

    private static final int COOLDOWN_TICKS = 13;    // 1 секунда
    private static final int HIT_DELAY_TICKS = 6;    // затримка урону (0,3 с)
    private static final double SWORD_REACH = 2.0D;  // дальність удару

    private static final String TAG = "NewBetaSwordHit";
    private static final String DELAY = "NewBetaHitDelay";
    private static final String TARGET = "NewBetaHitTarget";
    private static final String SLOT = "NewBetaHitSlot";
    private static final String APPLY = "NewBetaHitApply";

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

    private static boolean swordBlocked(EntityPlayer player) {
        return holdsSword(player) && onCooldown(player);
    }

    private static boolean tooFar(EntityPlayer player, Entity target, double reach) {
        double eyeY = player.boundingBox.minY + 1.62D;
        AxisAlignedBB box = target.boundingBox;

        double dx = player.posX - Math.max(box.minX, Math.min(player.posX, box.maxX));
        double dy = eyeY - Math.max(box.minY, Math.min(eyeY, box.maxY));
        double dz = player.posZ - Math.max(box.minZ, Math.min(player.posZ, box.maxZ));

        return dx * dx + dy * dy + dz * dz > reach * reach;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        EntityPlayer player = event.entityPlayer;
        NBTTagCompound data = player.getEntityData();

        // Це наш відкладений удар, пропускаємо його
        if (data.getBoolean(APPLY)) return;

        if (!holdsSword(player)) return;

        if (onCooldown(player)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.target instanceof EntityLivingBase)) return;

        // Зараз урон не наносимо в будь-якому випадку
        event.setCanceled(true);
        if (tooFar(player, event.target, SWORD_REACH)) return;

        data.setInteger(TAG, player.ticksExisted);

        if (player.worldObj.isRemote) {
            SwordAnim.start();
        } else {
            data.setInteger(DELAY, HIT_DELAY_TICKS);
            data.setInteger(TARGET, event.target.getEntityId());
            data.setInteger(SLOT, player.inventory.currentItem);
        }
    }

    // Відлік до моменту влучання (на сервері)
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote) return;

        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(DELAY)) return;

        int left = data.getInteger(DELAY) - 1;
        if (left > 0) {
            data.setInteger(DELAY, left);
            return;
        }
        data.removeTag(DELAY);

        // Меч прибрали з рук: удару немає
        if (!holdsSword(player)
                || player.inventory.currentItem != data.getInteger(SLOT)) return;

        Entity target = player.worldObj.getEntityByID(data.getInteger(TARGET));
        if (target == null || !target.isEntityAlive()) return;

        // Невеликий запас, бо моб міг трохи відійти
        if (tooFar(player, target, SWORD_REACH + 0.5D)) return;

        data.setBoolean(APPLY, true);
        player.attackTargetEntityWithCurrentItem(target);
        data.setBoolean(APPLY, false);
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onEntityInteract(EntityInteractEvent event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (swordBlocked(event.entityPlayer)) event.setCanceled(true);
    }
}
