package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class RegenHandler {

    // false = тільки Peaceful, true = усі режими
    private static final boolean ALL_MODES = true;

    private static final int REGEN_TICKS = 600;     // 30 секунд
    private static final float REGEN_AMOUNT = 1.0F; // пів серця
    private static final String TIMER = "NewBetaRegenTimer";

    private boolean ownHeal = false;

    private static boolean isSlowRegen(World world) {
        return ALL_MODES || world.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote || !isSlowRegen(player.worldObj)) return;

        NBTTagCompound data = player.getEntityData();
        if (player.getHealth() <= 0.0F || player.getHealth() >= player.getMaxHealth()) {
            data.setInteger(TIMER, 0);
            return;
        }

        int timer = data.getInteger(TIMER) + 1;
        if (timer >= REGEN_TICKS) {
            timer = 0;
            ownHeal = true;
            player.heal(REGEN_AMOUNT);
            ownHeal = false;
        }
        data.setInteger(TIMER, timer);
    }

    // Вимикаємо швидку ванільну регенерацію (вона лікує по 1 HP)
    @SubscribeEvent
    public void onHeal(LivingHealEvent event) {
        if (ownHeal || !(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (isSlowRegen(player.worldObj)
                && event.amount == 1.0F
                && !player.isPotionActive(Potion.regeneration)) {
            event.setCanceled(true);
        }
    }

    // Послаблений урон від утоплення й вогню (тільки гравцям)
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (event.source == DamageSource.drown) {
            // по колу: 1, 0
            event.ammount = nextHit(player, "NewBetaDrown", 2) == 0 ? 1.0F : 0.0F;
        } else if (event.source == DamageSource.onFire
                || event.source == DamageSource.inFire) {
            // по колу: 0, 0, 0, 1
            event.ammount = nextHit(player, "NewBetaFire", 4) == 3 ? 1.0F : 0.0F;
        }
    }

    // Номер удару в колі; після паузи 3 с коло починається спочатку
    private static int nextHit(EntityPlayer player, String key, int cycle) {
        NBTTagCompound data = player.getEntityData();
        long now = player.worldObj.getTotalWorldTime();
        int count = now - data.getLong(key + "Time") > 60 ? 0 : data.getInteger(key);

        data.setLong(key + "Time", now);
        data.setInteger(key, (count + 1) % cycle);
        return count;
    }
}
