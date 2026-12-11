package com.newbeta.newbeta.ai; // Перевір, щоб збігався з твоїм пакетом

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

    public CustomCalmPanicAI(EntityCreature creature, double walkSpeed) {
        this.creature = creature;
        this.walkSpeed = walkSpeed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase attacker = this.creature.getAITarget();

        if (attacker == null && !this.creature.isBurning()) {
            return false;
        }

        Vec3 target = null;

        if (attacker != null) {
            // Створюємо вектор позиції нападника (гравця)
            Vec3 attackerPos = Vec3.createVectorHelper(attacker.posX, attacker.posY, attacker.posZ);
            // Шукаємо точку на 14 блоків у протилежний бік від нападника
            target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this.creature, 14, 4, attackerPos);
        }

        // Якщо тварина горить (нападника немає) або шлях строго назад заблоковано стіною — беремо звичайну точку подалі
        if (target == null) {
            target = RandomPositionGenerator.findRandomTarget(this.creature, 14, 4);
        }

        if (target == null) {
            return false;
        }

        this.randPosX = target.xCoord;
        this.randPosY = target.yCoord;
        this.randPosZ = target.zCoord;
        return true;
    }

    @Override
    public void startExecuting() {
        this.panicTimer = 80; // 4 секунди
        this.creature.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.walkSpeed);
    }

    @Override
    public boolean continueExecuting() {
        if (this.panicTimer <= 0) {
            return false;
        }
        this.panicTimer--;
        return !this.creature.getNavigator().noPath();
    }
}
