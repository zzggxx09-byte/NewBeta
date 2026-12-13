package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;

public class RegenHandler {

    // false = тільки Peaceful, true = усі режими
    private static final boolean ALL_MODES = false;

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
          }
              
