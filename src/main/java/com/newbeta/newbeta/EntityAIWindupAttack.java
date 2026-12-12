package com.newbeta.newbeta;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityZombie;

public class EntityAIWindupAttack extends EntityAIBase {

    private static final double RANGE = 1.8D;   // радіус удару
    private static final int WINDUP_TICKS = 10; // 0,5 с до удару
    private static final int HOLD_TICKS = 10;   // 0,5 с тримає руки

    private final EntityZombie zombie;
    private final double speed;

    private boolean raised;
    private boolean wasInRange;
    private int windup;
    private int hold;
    private int hitCooldown;
    private int pathTimer;

    public EntityAIWindupAttack(EntityZombie zombie, double speed) {
        this.zombie = zombie;
        this.speed = speed;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = zombie.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public void startExecuting() {
        pathTimer = 0;
    }

    @Override
    public void resetTask() {
        lower();
        hitCooldown = 0;
        zombie.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = zombie.getAttackTarget();
        if (target == null) return;

        zombie.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        if (--pathTimer <= 0) {
            pathTimer = 10;
            zombie.getNavigator().tryMoveToEntityLiving(target, speed);
        }
        if (hitCooldown > 0) hitCooldown--;

        if (inRange(target)) {
            if (!raised) {
                // Перший вхід: замах
                raise();
                windup = WINDUP_TICKS;
            } else if (!wasInRange && hitCooldown == 0) {
                // Повернувся, поки руки ще підняті: удар одразу
                windup = 0;
            }
            wasInRange = true;
            hold = HOLD_TICKS;

            if (windup > 0) windup--;
            if (windup == 0 && hitCooldown == 0) {
                zombie.attackEntityAsMob(target);
                hitCooldown = WINDUP_TICKS;
                windup = WINDUP_TICKS;
            }
        } else {
            wasInRange = false;
            if (raised && --hold <= 0) lower();
        }
    }

    private boolean inRange(EntityLivingBase target) {
        double dx = target.posX - zombie.posX;
        double dz = target.posZ - zombie.posZ;
        double dy = target.boundingBox.minY - zombie.boundingBox.minY;
        return dx * dx + dz * dz <= RANGE * RANGE
                && Math.abs(dy) < 2.0D
                && zombie.getEntitySenses().canSee(target);
    }

    private void raise() {
        raised = true;
        zombie.getDataWatcher().updateObject(ZombieHandler.ARMS_WATCHER, Byte.valueOf((byte) 1));
    }

    private void lower() {
        raised = false;
        wasInRange = false;
        zombie.getDataWatcher().updateObject(ZombieHandler.ARMS_WATCHER, Byte.valueOf((byte) 0));
    }
}
