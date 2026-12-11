package com.newbeta.newbeta;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

public class EntityAIWindupAttack extends EntityAIBase {

    // Налаштування
    private static final int WINDUP_TICKS = 14;    // замах: 14 тіків = 700 мс
    private static final int COOLDOWN_TICKS = 12;  // пауза після удару

    private final EntityCreature attacker;
    private final double speed;
    private int windup = 0;
    private int cooldown = 0;
    private int repath = 0;

    public EntityAIWindupAttack(EntityCreature attacker, double speed) {
        this.attacker = attacker;
        this.speed = speed;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = attacker.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = attacker.getAttackTarget();
        return target != null && target.isEntityAlive()
                && attacker.getDistanceSqToEntity(target) < 1600.0D;
    }

    @Override
    public void startExecuting() {
        windup = 0;
        repath = 0;
    }

    @Override
    public void resetTask() {
        windup = 0;
        attacker.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null) return;

        attacker.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);

        // Радіус удару такий самий, як у ваніли
        double distSq = attacker.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        double reachSq = attacker.width * 2.0F * attacker.width * 2.0F + target.width;
        boolean inReach = distSq <= reachSq && attacker.getEntitySenses().canSee(target);

        if (cooldown > 0) cooldown--;

        if (inReach && cooldown <= 0) {
            // Замах: стоїмо на місці і рахуємо
            if (windup == 0) {
                attacker.getNavigator().clearPathEntity();
                attacker.worldObj.playSoundAtEntity(attacker, "mob.zombie.say", 1.0F, 0.8F);
            }
            windup++;
            if (windup >= WINDUP_TICKS) {
                attacker.swingItem();
                attacker.attackEntityAsMob(target);
                windup = 0;
                cooldown = COOLDOWN_TICKS;
            }
        } else {
            // Вийшов із радіуса: замах скидається, зомбі знову біжить до цілі
            windup = 0;
            if (--repath <= 0) {
                repath = 4 + attacker.getRNG().nextInt(7);
                attacker.getNavigator().tryMoveToEntityLiving(target, speed);
            }
        }
    }
}
