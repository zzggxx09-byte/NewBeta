package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class StunHandler {

    public static final int STUN_WATCHER = 27;

    private static final int STUN_TICKS = 80;          // 3 с
    private static final int COMBO_TICKS = 45;         // скидання лічильника
    private static final float THROWABLE_STUN_CHANCE = 0.40F;
    private static final double THROWABLE_KNOCKBACK = 1.25D;
    private static final float[] CHANCE = {0.0F, 0.10F, 0.25F, 0.50F, 0.80F, 1.0F};

    private static final String END = "NewBetaStunEnd";
    private static final String HITS = "NewBetaFistHits";
    private static final String LAST = "NewBetaFistLast";
    private static final String KNOCK_UNTIL = "NewBetaKnockUntil";

    @SubscribeEvent
    public void onConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityLiving) {
            try {
                event.entity.getDataWatcher().addObject(STUN_WATCHER, Byte.valueOf((byte) 0));
            } catch (IllegalArgumentException ignored) {
                // Якщо індекс уже зайнятий у конкретної сутності — не крашимо клієнт/сервер
            }
        }
    }

    private static boolean isStunned(Entity e) {
        if (!(e instanceof EntityLiving)) return false;
        try {
            return e.getDataWatcher().getWatchableObjectByte(STUN_WATCHER) == 1;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static void setStunned(EntityLiving mob, boolean stunned) {
        try {
            mob.getDataWatcher().updateObject(STUN_WATCHER, Byte.valueOf((byte) (stunned ? 1 : 0)));
        } catch (Exception ignored) {
        }
    }

    public static void stun(EntityLiving mob) {
        if (mob == null || mob.worldObj.isRemote || mob instanceof IBossDisplayData || isStunned(mob)) return;

        mob.getEntityData().setInteger(HITS, 0);
        mob.getEntityData().setLong(END, mob.worldObj.getTotalWorldTime() + STUN_TICKS);
        setStunned(mob, true);
        mob.getNavigator().clearPathEntity();
        if (mob instanceof EntityCreeper) {
            ((EntityCreeper) mob).setCreeperState(-1);
        }
    }

    private static boolean isWeapon(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item instanceof ItemSword || item instanceof ItemTool || item instanceof ItemHoe;
    }

    private static void applyKnockback(EntityLiving mob, Entity sourceEntity, double strength) {
        double dx = mob.posX - sourceEntity.posX;
        double dz = mob.posZ - sourceEntity.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist < 1.0E-4D) {
            float yawRad = sourceEntity.rotationYaw * (float) Math.PI / 180.0F;
            dx = -MathHelper.sin(yawRad);
            dz = MathHelper.cos(yawRad);
            dist = Math.sqrt(dx * dx + dz * dz);
        }

        dx /= dist;
        dz /= dist;

        mob.isAirBorne = true;
        mob.motionX = mob.motionX * 0.45D + dx * strength;
        mob.motionZ = mob.motionZ * 0.45D + dz * strength;
        if (mob.onGround) {
            mob.motionY = Math.max(mob.motionY, 0.38D);
        }
        mob.velocityChanged = true;
        mob.getEntityData().setLong(KNOCK_UNTIL, mob.worldObj.getTotalWorldTime() + 10L);
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote) return;
        if (!(event.entityLiving instanceof EntityLiving)) return;

        EntityLiving mob = (EntityLiving) event.entityLiving;
        Entity source = event.source.getEntity();

        // 1. Сніжки та яйця: сильніше відкидання + 50% шанс оглушення
        if (source instanceof EntitySnowball || source instanceof EntityEgg) {
            applyKnockback(mob, source, THROWABLE_KNOCKBACK);
            if (!isStunned(mob) && mob.getRNG().nextFloat() < THROWABLE_STUN_CHANCE) {
                stun(mob);
            }
            return;
        }

        // 2. Удари гравця голими руками: накопичення комбо на оглушення
        if (!"player".equals(event.source.getDamageType())) return;
        if (!(source instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) source;
        if (isWeapon(player.getCurrentEquippedItem())) return;

        event.ammount = 0.0F;
        if (isStunned(mob)) return;

        NBTTagCompound data = mob.getEntityData();
        long now = mob.worldObj.getTotalWorldTime();
        int hits = (now - data.getLong(LAST) > COMBO_TICKS) ? 0 : data.getInteger(HITS);
        hits++;
        data.setLong(LAST, now);
        data.setInteger(HITS, hits);

        float chance = CHANCE[Math.min(hits, CHANCE.length) - 1];
        if (mob.getRNG().nextFloat() < chance) {
            stun(mob);
        }
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.entityLiving.worldObj.isRemote || !isStunned(event.entityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;

        long now = mob.worldObj.getTotalWorldTime();
        long left = mob.getEntityData().getLong(END) - now;
        if (left <= 0 || mob.isDead || mob.getHealth() <= 0.0F) {
            setStunned(mob, false);
            return;
        }

        // Вимикаємо AI-оновлення, але не гасимо свіжий політ від сніжок/яєць
        event.setCanceled(true);
        mob.onEntityUpdate();

        long knockUntil = mob.getEntityData().getLong(KNOCK_UNTIL);
        if (now > knockUntil) {
            mob.motionX *= 0.5D;
            mob.motionZ *= 0.5D;
        }
        mob.moveEntityWithHeading(0.0F, 0.0F);
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (event.entityLiving.worldObj.isRemote) return;
        if (isStunned(event.source.getSourceOfDamage())) {
            event.setCanceled(true);
        }
    }
}
