package com.newbeta.newbeta;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityZombie;

public class EntityAIWindupAttack extends EntityAIBase {

    private static final double RANGE = 1.8D;    // радіус удару
    private static final int WINDUP_TICKS = 10;  // замах 0,5 с
    private static final int HOLD_TICKS = 10;    // тримає руки 0,5 с
    private static final int RECOVER_TICKS = 15; // відпочинок після удару

    private final EntityZombie zombie;
    private final double speed;

    private boolean raised;
    private boolean wasInRange;
    private int windup;
    private int hold;
    private int recover;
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
        lower(0);
        zombie.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = zombie.getAttackTarget();
        if (target == null) return;

        zombie.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);

        // Відпочинок після удару: стоїть на місці
        if (recover > 0) {
            recover--;
            stop();
            return;
        }

        // Невеликий запас, щоб руки не смикались на межі радіуса
        double range = wasInRange ? RANGE + 0.2D : RANGE;

        if (inRange(target, range)) {
            stop();

            if (!raised) {
                raise();
                windup = WINDUP_TICKS;
            } else if (!wasInRange) {
                windup = 0; // повернувся, поки руки підняті
            }
            wasInRange = true;
            hold = HOLD_TICKS;

            if (windup > 0) windup--;
            if (windup == 0) {
                zombie.attackEntityAsMob(target);
                lower(2); // різкий удар вниз
                recover = RECOVER_TICKS;
            }
        } else {
            wasInRange = false;
            if (raised && --hold <= 0) lower(0);

            if (--pathTimer <= 0) {
                pathTimer = 10;
                zombie.getNavigator().tryMoveToEntityLiving(target, speed);
            }
        }
    }

    private void stop() {
        zombie.getNavigator().clearPathEntity();
        pathTimer = 0;
    }

    private boolean inRange(EntityLivingBase target, double range) {
        double dx = target.posX - zombie.posX;
        double dz = target.posZ - zombie.posZ;
        double dy = target.boundingBox.minY - zombie.boundingBox.minY;
        return dx * dx + dz * dz <= range * range
                && Math.abs(dy) < 2.0D
                && zombie.getEntitySenses().canSee(target);
    }

    private void raise() {
        raised = true;
        setArms(1);
        zombie.playSound("mob.zombie.say", 1.0F, 0.8F); // сигнал замаху
    }

    private void lower(int armsState) {
        raised = false;
        wasInRange = false;
        setArms(armsState);
    }

    private void setArms(int state) {
        zombie.getDataWatcher().updateObject(
                ZombieHandler.ARMS_WATCHER, Byte.valueOf((byte) state));
    }
}
