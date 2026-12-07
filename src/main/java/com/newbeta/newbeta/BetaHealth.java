package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.FoodStats;
import net.minecraftforge.event.world.WorldEvent;

public class BetaHealth {

    // Максимальне здоров'я гравця: 8.0 = 4 серця (ванільне 20.0 = 10 сердець)
    private static final double MAX_HEALTH = 8.0D;

    // Постійний "рівень їжі": менше 18 (немає регенерації), менше 7 (немає бігу), більше 0 (немає голоду)
    private static final int BASE_FOOD = 6;

    // Скільки ХП повертає кожна одиниця їжі (1.0 = стейк лікує 8 ХП)
    private static final float HEAL_PER_FOOD = 1.0F;

    private static final String SLEPT_TAG = "NewBetaSlept";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;

        // Без бігу (і на клієнті, і на сервері)
        if (player.isSprinting()) player.setSprinting(false);

        if (player.worldObj.isRemote) return;

        // Максимум здоров'я
        IAttributeInstance maxHealth = player.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth.getBaseValue() != MAX_HEALTH) {
            maxHealth.setBaseValue(MAX_HEALTH);
        }
        if (player.getHealth() > MAX_HEALTH) {
            player.setHealth((float) MAX_HEALTH);
        }

        // Сон: якщо повністю заснули і прокинулись уже вранці, здоров'я відновлюється повністю
        NBTTagCompound data = player.getEntityData();
        if (player.isPlayerSleeping()) {
            if (player.isPlayerFullyAsleep()) {
                data.setBoolean(SLEPT_TAG, true);
            }
        } else if (data.getBoolean(SLEPT_TAG)) {
            data.setBoolean(SLEPT_TAG, false);
            if (player.worldObj.getWorldTime() % 24000L < 12000L) {
                player.setHealth(player.getMaxHealth());
            }
        }

        FoodStats stats = player.getFoodStats();
        int level = stats.getFoodLevel();

        // З'їли їжу: рівень піднявся вище бази, тож лікуємо на цю різницю
        // (20 означає новий гравець або відродження, там не лікуємо)
        if (level > BASE_FOOD && level < 20) {
            player.heal((level - BASE_FOOD) * HEAL_PER_FOOD);
        }
        if (level != BASE_FOOD) stats.setFoodLevel(BASE_FOOD);
        stats.setFoodSaturationLevel(0.0F);
    }

    // Додатково вимикає регенерацію на мирному рівні складності
    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (!event.world.isRemote) {
            event.world.getGameRules().setOrCreateGameRule("naturalRegeneration", "false");
        }
    }
}
