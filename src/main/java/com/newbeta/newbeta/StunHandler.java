
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class StunHandler {

    public static final int STUN_WATCHER = 27;

    private static final int STUN_TICKS = 80;
    private static final int COMBO_TICKS = 45;

    private static final float[] CHANCE = {
        0.0F, 0.10F, 0.25F, 0.50F, 0.80F, 1.0F
    };

    private static final float PROJECTILE_STUN_CHANCE = 0.50F;

    private static final double PROJECTILE_KNOCKBACK = 1.3D;
    private static final double PROJECTILE_UPWARD = 0.35D;

    private static final String END = "NewBetaStunEnd";
    private static final String HITS = "NewBetaFistHits";
    private static final String LAST = "NewBetaFistLast";

    @SubscribeEvent
    public void onConstructing(EntityEvent.EntityConstructing event) {

        if (event.entity instanceof EntityLiving) {

            event.entity.getDataWatcher().addObject(
                STUN_WATCHER, Byte.valueOf((byte) 0)
            );
        }
    }

    private static boolean isStunned(Entity e) {

        return e instanceof EntityLiving
            && e.getDataWatcher().getWatchableObjectByte(
                STUN_WATCHER
            ) == 1;
    }

    // Звичайне оглушення: 4 секунди
    public static void stun(EntityLiving mob) {
        stun(mob, STUN_TICKS);
    }

    // Оглушення із заданою тривалістю
    public static void stun(EntityLiving mob, int durationTicks) {

        if (mob instanceof IBossDisplayData || isStunned(mob)) return;

        mob.getEntityData().setInteger(HITS, 0);

        mob.getEntityData().setLong(
            END,
            mob.worldObj.getTotalWorldTime() + durationTicks
        );

        mob.getDataWatcher().updateObject(
            STUN_WATCHER, Byte.valueOf((byte) 1)
        );

        mob.getNavigator().clearPathEntity();

        if (mob instanceof EntityCreeper) {
            ((EntityCreeper) mob).setCreeperState(-1);
        }
    }

    private static boolean isWeapon(ItemStack stack) {

        if (stack == null) return false;

        Item item = stack.getItem();

        return item instanceof ItemSword
            || item instanceof ItemTool
            || item instanceof ItemHoe;
    }

    // Удари голими руками
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {

        if (!"player".equals(event.source.getDamageType())) return;

        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        EntityPlayer player =
                (EntityPlayer) event.source.getEntity();

        if (isWeapon(player.getCurrentEquippedItem())) return;

        event.ammount = 0.0F;

        if (!(event.entityLiving instanceof EntityLiving)) return;

        EntityLiving mob = (EntityLiving) event.entityLiving;

        if (isStunned(mob)) return;

        NBTTagCompound data = mob.getEntityData();

        long now = mob.worldObj.getTotalWorldTime();

        int hits = now - data.getLong(LAST) > COMBO_TICKS
            ? 0
            : data.getInteger(HITS);

        hits++;

        data.setLong(LAST, now);
        data.setInteger(HITS, hits);

        float chance = CHANCE[
            Math.min(hits, CHANCE.length) - 1
        ];

        if (mob.getRNG().nextFloat() < chance) {
            stun(mob);
        }
    }

    // Оглушення та відкидання від сніжок і яєць
    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {

        Entity source = event.source.getSourceOfDamage();

        if (source instanceof EntitySnowball
                || source instanceof EntityEgg) {

            if (event.entityLiving.worldObj.isRemote) return;

            if (!(event.entityLiving instanceof EntityLiving)) return;

            EntityLiving mob = (EntityLiving) event.entityLiving;

            double dx = source.motionX;
            double dz = source.motionZ;

            double length = Math.sqrt(dx * dx + dz * dz);

            if (length > 0.001D) {

                dx /= length;
                dz /= length;

                mob.motionX += dx * PROJECTILE_KNOCKBACK;
                mob.motionZ += dz * PROJECTILE_KNOCKBACK;
                mob.motionY += PROJECTILE_UPWARD;

                mob.velocityChanged = true;
            }

            if (!isStunned(mob)
                    && mob.getRNG().nextFloat()
                    < PROJECTILE_STUN_CHANCE) {

                stun(mob);
            }

            return;
        }

        // Скасування атак оглушених мобів
        if (isStunned(source)) {
            event.setCanceled(true);
        }
    }

    // Оновлення стану оглушення
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {

        if (event.entityLiving.worldObj.isRemote
                || !isStunned(event.entityLiving)) return;

        EntityLiving mob = (EntityLiving) event.entityLiving;

        long left = mob.getEntityData().getLong(END)
            - mob.worldObj.getTotalWorldTime();

        if (left <= 0 || mob.getHealth() <= 0.0F) {

            mob.getDataWatcher().updateObject(
                STUN_WATCHER, Byte.valueOf((byte) 0)
            );

            return;
        }

        event.setCanceled(true);

        mob.onEntityUpdate();
        mob.moveEntityWithHeading(0.0F, 0.0F);
    }
}
