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

    private static final int PEACEFUL_REGEN_TICKS = 200; // 10 секунд
    private static final int OTHER_REGEN_TICKS = 700;    // 35 секунд
    private static final float REGEN_AMOUNT = 1.0F;      // пів серця
    private static final String TIMER = "NewBetaRegenTimer";

    private boolean ownHeal = false;

    private static boolean isHardcore(World world) {
        return world.getWorldInfo().isHardcoreModeEnabled();
    }

    private static int getRegenTicks(World world) {
        if (isHardcore(world)) {
            return -1; // без регенерації у хардкорі
        }
        return world.difficultySetting == EnumDifficulty.PEACEFUL
                ? PEACEFUL_REGEN_TICKS
                : OTHER_REGEN_TICKS;
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote) return;

        NBTTagCompound data = player.getEntityData();
        int regenTicks = getRegenTicks(player.worldObj);

        if (regenTicks < 0 || player.getHealth() <= 0.0F || player.getHealth() >= player.getMaxHealth()) {
            data.setInteger(TIMER, 0);
            return;
        }

        int timer = data.getInteger(TIMER) + 1;
        if (timer >= regenTicks) {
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

        if (event.amount == 1.0F && !player.isPotionActive(Potion.regeneration)) {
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
            event.ammount = nextHit(player, "NewBetaFire", 3) == 2 ? 1.0F : 0.0F;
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
