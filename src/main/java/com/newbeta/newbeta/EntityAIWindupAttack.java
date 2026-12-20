package com.newbeta.newbeta;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class EntityAIWindupAttack extends EntityAIBase {

    private static final double RANGE = 1.9D;          // дистанція початку замаху
    private static final double HIT_RANGE = 2.25D;     // радіус самого удару (з урахуванням випаду)
    private static final double COS_LIMIT = 0.35D;     // ~70° півкут перед зомбі (менше = ширший сектор)
    private static final int WINDUP_TICKS = 9;         // замах до удару (~0.45 с)
    private static final int RECOVER_TICKS = 16;       // пауза після удару (~0.8 с)
    private static final int STAGGER_TICKS = 8;        // мікро-стан при скиданні/втраті

    private enum Phase {
        CHASE,
        WINDUP,
        RECOVER
    }

    private final EntityZombie zombie;
    private final double speed;

    private Phase phase = Phase.CHASE;
    private int timer;
    private int pathTimer;
    private double lungeX;
    private double lungeZ;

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
    public boolean continueExecuting() {
        if (phase != Phase.CHASE) {
            return zombie.isEntityAlive(); // дограє замах і відкат навіть якщо ціль відбігла
        }
        EntityLivingBase target = zombie.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public void startExecuting() {
        phase = Phase.CHASE;
        timer = 0;
        pathTimer = 0;
        setArms(0);
    }

    @Override
    public void resetTask() {
        phase = Phase.CHASE;
        timer = 0;
        pathTimer = 0;
        lungeX = 0.0D;
        lungeZ = 0.0D;
        setArms(0);
        zombie.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = zombie.getAttackTarget();

        if (phase == Phase.WINDUP) {
            brakeHorizontalMotion();
            if (target != null && target.isEntityAlive()) {
                // Фіксуємо напрямок лише на першій половині замаху — наприкінці стрейф рятує
                if (timer > WINDUP_TICKS / 2) {
                    zombie.getLookHelper().setLookPositionWithEntity(target, 25.0F, 25.0F);
                    prepareLungeVector(target);
                }
            }

            timer--;
            if (timer <= 0) {
                executeSwing(target);
                phase = Phase.RECOVER;
                timer = RECOVER_TICKS;
            }
            return;
        }

        if (phase == Phase.RECOVER) {
            brakeHorizontalMotion();
            timer--;
            if (timer <= 0) {
                phase = Phase.CHASE;
                setArms(0);
            }
            return;
        }

        // Phase.CHASE
        if (target == null || !target.isEntityAlive()) {
            setArms(0);
            return;
        }

        zombie.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);

        if (inRange(target, RANGE)) {
            zombie.getNavigator().clearPathEntity();
            brakeHorizontalMotion();
            prepareLungeVector(target);

            phase = Phase.WINDUP;
            timer = WINDUP_TICKS;
            setArms(1);
            zombie.playSound("mob.zombie.say", 1.0F, 0.8F);
        } else {
            setArms(0);
            if (--pathTimer <= 0) {
                pathTimer = 10;
                zombie.getNavigator().tryMoveToEntityLiving(target, speed);
            }
        }
    }

    private void executeSwing(EntityLivingBase target) {
        // Короткий випад уперед — навіть при промаху виглядає як удар, а не «зависання»
        if (zombie.onGround) {
            zombie.motionX += lungeX * 0.24D;
            zombie.motionZ += lungeZ * 0.24D;
        }

        setArms(2); // різкий опуск рук
        zombie.swingItem();
        zombie.playSound("random.attack", 0.9F, 0.85F);

        if (target != null && target.isEntityAlive() && canHitTarget(target)) {
            zombie.attackEntityAsMob(target);
        }
    }

    private boolean canHitTarget(EntityLivingBase target) {
        if (!inRange(target, HIT_RANGE)) {
            return false;
        }

        double dx = target.posX - zombie.posX;
        double dz = target.posZ - zombie.posZ;
        double lenSq = dx * dx + dz * dz;
        if (lenSq < 1.0E-4D) {
            return true;
        }

        double invLen = 1.0D / Math.sqrt(lenSq);
        dx *= invLen;
        dz *= invLen;

        Vec3 look = zombie.getLookVec();
        double lx = look.xCoord;
        double lz = look.zCoord;
        double lLenSq = lx * lx + lz * lz;
        if (lLenSq < 1.0E-4D) {
            return true;
        }
        double invLLen = 1.0D / Math.sqrt(lLenSq);
        lx *= invLLen;
        lz *= invLLen;

        double dot = dx * lx + dz * lz;
        return dot >= COS_LIMIT;
    }

    private void prepareLungeVector(EntityLivingBase target) {
        double dx = target.posX - zombie.posX;
        double dz = target.posZ - zombie.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist > 0.001D) {
            lungeX = dx / dist;
            lungeZ = dz / dist;
        } else {
            float yawRad = zombie.rotationYaw * (float) Math.PI / 180.0F;
            lungeX = -MathHelper.sin(yawRad);
            lungeZ = MathHelper.cos(yawRad);
        }
    }

    private void brakeHorizontalMotion() {
        if (zombie.onGround) {
            zombie.motionX *= 0.35D;
            zombie.motionZ *= 0.35D;
        }
    }

    private boolean inRange(EntityLivingBase target, double range) {
        double dx = target.posX - zombie.posX;
        double dz = target.posZ - zombie.posZ;
        double dy = target.boundingBox.minY - zombie.boundingBox.minY;
        return dx * dx + dz * dz <= range * range
                && Math.abs(dy) < 2.0D
                && zombie.getEntitySenses().canSee(target);
    }

    private void setArms(int state) {
        zombie.getDataWatcher().updateObject(
                ZombieHandler.ARMS_WATCHER, Byte.valueOf((byte) state));
    }
}
