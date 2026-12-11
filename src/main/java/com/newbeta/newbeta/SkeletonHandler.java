package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class SkeletonHandler {

    // Налаштування
    private static final float SPEED_MULTIPLIER = 0.65F;   // швидкість стріли (1.0 = як у ваніли)
    private static final float EXTRA_INACCURACY = 14.0F;   // додаткова неточність (у ваніли 6 на Normal, 2 на Hard)
    private static final boolean KEEP_DAMAGE = true;       // true = урон скелета лишається як у ваніли

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return;
        if (!(event.entity instanceof EntityArrow)) return;

        EntityArrow arrow = (EntityArrow) event.entity;
        if (!(arrow.shootingEntity instanceof EntitySkeleton)) return;

        // Позначка, щоб не обробляти стрілу двічі
        NBTTagCompound data = arrow.getEntityData();
        if (data.getBoolean("NewBetaSkeletonArrow")) return;
        data.setBoolean("NewBetaSkeletonArrow", true);

        double speed = Math.sqrt(arrow.motionX * arrow.motionX
                + arrow.motionY * arrow.motionY
                + arrow.motionZ * arrow.motionZ);
        if (speed < 0.01D) return;

        // Нова швидкість і додатковий розкид
        arrow.setThrowableHeading(arrow.motionX, arrow.motionY, arrow.motionZ,
                (float) (speed * SPEED_MULTIPLIER), EXTRA_INACCURACY);

        // Урон стріли залежить від швидкості, тому компенсуємо, щоб скелет бив так само сильно
        if (KEEP_DAMAGE) {
            arrow.setDamage(arrow.getDamage() / SPEED_MULTIPLIER);
        }
    }
}
