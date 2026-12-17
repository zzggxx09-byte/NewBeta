package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;

public class LifeVestHandler {

    // Сила виштовхування у воді (підбирайте під відчуття: 0.05..0.12)
    public static final double WATER_PUSH = 0.07D;

    // Множники урону (0.5F = удвічі менше урону, 0.6F = -40% урону)
    public static final float FALL_DAMAGE_MULT = 0.4F;
    public static final float EXPLOSION_DAMAGE_MULT = 0.5F;
    public static final float FIRE_DAMAGE_MULT = 0.5F;

    // Множник відкидання (0.3F = 30% від звичайного відкидання)
    public static final float KNOCKBACK_MULT = 0.3F;

    public static boolean hasLifeVestWorn(EntityPlayer player) {
        if (player == null) return false;
        ItemStack worn = player.inventory.armorInventory[2]; // 2 = слот нагрудника
        return worn != null && worn.getItem() == ItemLifeVest.lifeVest;
    }

    // Виштовхування з води (адаптація вашого блоку motionY)
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (!hasLifeVestWorn(player)) return;

        if (player.isInWater() && !player.isSneaking()) {
            if (player.motionY < 0.0D) {
                player.motionY += WATER_PUSH;
                if (player.motionY > 0.08D) {
                    player.motionY = 0.08D; // щоб не вистрілювало як ракета
                }
            } else {
                player.motionY += WATER_PUSH * 0.5D;
            }
            player.fallDistance = 0.0F;
        }
    }

    // Менше відкидання при вдягненому жилеті
    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (hasLifeVestWorn(player)) {
            event.strength *= KNOCKBACK_MULT;
        }
    }

    // Зменшення урону ТІЛЬКИ від падіння, вибухів і вогню (прямі удари не чіпаємо)
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (!hasLifeVestWorn(player)) return;

        DamageSource src = event.source;
        if (src == DamageSource.fall) {
            event.ammount *= FALL_DAMAGE_MULT;
        } else if (src.isExplosion()) {
            event.ammount *= EXPLOSION_DAMAGE_MULT;
        } else if (src.isFireDamage()) {
            event.ammount *= FIRE_DAMAGE_MULT;
        }
    }
}
