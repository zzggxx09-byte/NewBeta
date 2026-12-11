package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

public class SwordCooldown {

    // Кулдаун після удару мечем: 10 тіків = 0.5 секунди
    private static final int COOLDOWN_TICKS = 25;

    private static final String TAG = "NewBetaSwordHit";

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        // Тільки удари по істотах (по блоках меч працює як звичайно)
        if (!(event.target instanceof EntityLivingBase)) return;

        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) return;

        NBTTagCompound data = player.getEntityData();
        int now = player.ticksExisted;

        if (data.hasKey(TAG)) {
            int last = data.getInteger(TAG);
            // now < last означає, що гравець відродився: кулдаун не рахуємо
            if (now >= last && now - last < COOLDOWN_TICKS) {
                event.setCanceled(true); // удар не проходить
                return;
            }
        }
        data.setInteger(TAG, now);
    }
}
