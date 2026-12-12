package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class SwordCooldown {

    private static final int COOLDOWN_TICKS = 20;     // 1 секунда
    private static final int HIT_DELAY_TICKS = 6;     // затримка урону
    private static final double SWORD_REACH = 2.0D;   // дальність удару

    private static final float CRIT_DAMAGE = 2.0F;    // множник урону
    private static final double CRIT_KNOCKBACK = 0.8D;
    private static final float CRIT_STUN_CHANCE = 0.5F;

    private static final String TAG = "NewBetaSwordHit";
    private static final String DELAY = "NewBetaHitDelay";
    private static final String TARGET = "NewBetaHitTarget";
    private static final String SLOT = "NewBetaHitSlot";
    private static final String APPLY = "NewBetaHitApply";
    private static final String CRIT = "NewBetaHitCrit";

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

    // Умови як у ванільного критичного удару
    private static boolean isCritical(EntityPlayer player) {
        return player.fallDistance > 0.0F
                && !player.onGround
                && !player.isOnLadder()
                && !player.isInWater()
                && !player.isPotionActive(Potion.blindness)
                && player.ridingEntity == null;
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

        if (data.getBoolean(APPLY)) return;
        if (!holdsSword(player)) return;

        if (onCooldown(player)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.target instanceof EntityLivingBase)) return;

        event.setCanceled(true);
        if (tooFar(player, event.target, SWORD_REACH)) return;

        data.setInteger(TAG, player.ticksExisted);

        if (player.worldObj.isRemote) {
            SwordAnim.start();
        } else {
            data.setInteger(DELAY, HIT_DELAY_TICKS);
            data.setInteger(TARGET, event.target.getEntityId());
            data.setInteger(SLOT, player.inventory.currentItem);
            data.setBoolean(CRIT, isCritical(player)); // запам'ятовуємо в момент кліку
        }
    }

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

        if (!holdsSword(player)
                || player.inventory.currentItem != data.getInteger(SLOT)) return;

        Entity entity = player.worldObj.getEntityByID(data.getInteger(TARGET));
        if (!(entity instanceof EntityLivingBase) || !entity.isEntityAlive()) return;
        EntityLivingBase target = (EntityLivingBase) entity;

        if (tooFar(player, target, SWORD_REACH + 0.5D)) return;

        boolean crit = data.getBoolean(CRIT);
        float healthBefore = target.getHealth();
        float fall = player.fallDistance;

        player.fallDistance = 0.0F; // щоб ванільний крит не додався зверху
        data.setBoolean(APPLY, true);
        player.attackTargetEntityWithCurrentItem(target);
        data.setBoolean(APPLY, false);
        player.fallDistance = fall;

        boolean landed = target.getHealth() < healthBefore;
        if (crit && landed) {
            applyCritEffects(player, target);
        }
        data.removeTag(CRIT);
    }

    private void applyCritEffects(EntityPlayer player, EntityLivingBase target) {
        float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
        target.addVelocity(
                -MathHelper.sin(yaw) * CRIT_KNOCKBACK,
                0.2D,
                MathHelper.cos(yaw) * CRIT_KNOCKBACK);
        target.velocityChanged = true;

        player.onCriticalHit(target); // партікли

        if (target instanceof EntityLiving && target.isEntityAlive()
                && player.getRNG().nextFloat() < CRIT_STUN_CHANCE) {
            StunHandler.stun((EntityLiving) target);
        }
    }

    // Збільшений урон критичного удару
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!"player".equals(event.source.getDamageType())) return;
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        NBTTagCompound data = event.source.getEntity().getEntityData();
        if (data.getBoolean(APPLY) && data.getBoolean(CRIT)) {
            event.ammount *= CRIT_DAMAGE;
        }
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
