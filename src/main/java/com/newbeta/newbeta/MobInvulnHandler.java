package com.newbeta.newbeta;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

// Після удару моба 1,5 с (30 тіків) моби не можуть наносити шкоду, серця блимають.
// Вогонь, падіння, утоплення, кактус тощо працюють як завжди.
public class MobInvulnHandler {

    private static final int IMMUNE_TICKS = 30;
    private static final int WATCHER = 26;
    private static final String UNTIL = "NewBetaMobImmuneUntil";

    // Один виклик у NewBeta.init
    public static void register() {
        MobInvulnHandler handler = new MobInvulnHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance().bus().register(handler);
    }

    @SubscribeEvent
    public void onConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer) {
            event.entity.getDataWatcher().addObject(WATCHER, Byte.valueOf((byte) 0));
        }
    }

    // Шкода від моба (удар, стріла, вибух крипера...)
    private static boolean isMobDamage(DamageSource source) {
        Entity attacker = source.getEntity();
        return attacker instanceof EntityLiving;
    }

    private static boolean immune(EntityPlayer player) {
        return player.worldObj.getTotalWorldTime() < player.getEntityData().getLong(UNTIL);
    }

    // Під час вікна шкоду від мобів скасовуємо
    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote) return;

        if (isMobDamage(event.source) && immune(player)) {
            event.setCanceled(true);
        }
    }

    // Шкода від моба пройшла: починаємо вікно
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote || !isMobDamage(event.source)) return;

        NBTTagCompound data = player.getEntityData();
        data.setLong(UNTIL, player.worldObj.getTotalWorldTime() + IMMUNE_TICKS);
        player.getDataWatcher().updateObject(WATCHER, Byte.valueOf((byte) 1));
    }

    // Коли вікно закінчилось, вимикаємо блимання
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote) return;

        if (player.getDataWatcher().getWatchableObjectByte(WATCHER) == 1 && !immune(player)) {
            player.getDataWatcher().updateObject(WATCHER, Byte.valueOf((byte) 0));
        }
    }

    // Клієнт: серця блимають усі 1,5 с (так само, як після звичайного удару)
    private int clientAge = 0;

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        if (player.getDataWatcher().getWatchableObjectByte(WATCHER) != 1) {
            clientAge = 0;
            return;
        }

        clientAge++;
        // Значення 16 вмикає блимання серця в HUD, 12 вимикає
        player.hurtResistantTime = (clientAge / 3) % 2 == 0 ? 16 : 12;
    }
}
