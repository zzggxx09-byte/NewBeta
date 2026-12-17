package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.UUID;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class LifeVestHandler {

    // Сила виштовхування у воді (підбирайте під відчуття: 0.05..0.12)
    public static final double WATER_PUSH = 0.07D;

    // Множники урону (0.4F = 40% урону, 0.5F = 50% урону)
    public static final float FALL_DAMAGE_MULT = 0.4F;
    public static final float EXPLOSION_DAMAGE_MULT = 0.5F;
    public static final float FIRE_DAMAGE_MULT = 0.5F;

    // Опір відкиданню (0.7D = на 70% менше відкидання)
    public static final double KNOCKBACK_RESIST = 0.7D;
    public static final UUID KB_ID =
            UUID.fromString("8a1b2c3d-4e5f-6a7b-8c9d-0e1f2a3b4c5d");

    public static boolean hasLifeVestWorn(EntityPlayer player) {
        if (player == null) return false;
        ItemStack worn = player.inventory.armorInventory[2]; // 2 = слот нагрудника
        return worn != null && worn.getItem() == ItemLifeVest.lifeVest;
    }

    // Виштовхування з води та опір відкиданню
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        boolean worn = hasLifeVestWorn(player);

        // 1. Опір відкиданню (лише на сервері через атрибут)
        if (!player.worldObj.isRemote && player.ticksExisted % 10 == 0) {
            IAttributeInstance kb =
                    player.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
            AttributeModifier current = kb.getModifier(KB_ID);

            if (worn && current == null) {
                kb.applyModifier(
                        new AttributeModifier(KB_ID, "Life vest knockback", KNOCKBACK_RESIST, 0)
                                .setSaved(false));
            } else if (!worn && current != null) {
                kb.removeModifier(current);
            }
        }

        // 2. Виштовхування з води (працює і на клієнті, і на сервері для плавності)
        if (worn && player.isInWater() && !player.isSneaking()) {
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
