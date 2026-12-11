package com.newbeta.newbeta.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

public class CustomCalmPanicAI extends EntityAIBase {
    private final EntityCreature creature;
    private final double walkSpeed;
    private double randPosX;
    private double randPosY;
    private double randPosZ;
    private int panicTimer;
    private int searchCooldown;

    public CustomCalmPanicAI(EntityCreature creature, double walkSpeed) {
        this.creature = creature;
        this.walkSpeed = walkSpeed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.searchCooldown > 0) {
            this.searchCooldown--;
            return false;
        }

        EntityLivingBase attacker = this.creature.getAITarget();

        if (attacker == null && !this.creature.isBurning()) {
            return false;
        }

        Vec3 target = null;

        if (attacker != null) {
            Vec3 attackerPos = Vec3.createVectorHelper(attacker.posX, attacker.posY, attacker.posZ);
            target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this.creature, 14, 4, attackerPos);
        }

        if (target == null) {
            target = RandomPositionGenerator.findRandomTarget(this.creature, 14, 4);
        }

        if (target == null) {
            this.searchCooldown = 20;
            return false;
        }

        this.randPosX = target.xCoord;
        this.randPosY = target.yCoord;
        this.randPosZ = target.zCoord;
        this.searchCooldown = 20;
        return true;
    }

    @Override
    public void startExecuting() {
        this.panicTimer = 160;
        this.creature.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.walkSpeed);
    }

    @Override
    public boolean continueExecuting() {
        if (this.panicTimer <= 0) {
            return false;
        }
        this.panicTimer--;

        // Даємо навігатору перші 10 тіків на старт шляху, щоб задача не обривалася завчасно
        if (this.panicTimer < 70 && this.creature.getNavigator().noPath()) {
            return false;
        }

        return true;
    }

    @Override
    public void resetTask() {
        this.panicTimer = 0;
        this.creature.getNavigator().clearPathEntity();
    }
}
