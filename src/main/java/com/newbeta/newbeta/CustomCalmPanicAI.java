package com.yourmod.ai;

import net.minecraft.entity.EntityCreature;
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
        this.walkSpeed = walkSpeed; // 0.8D - 1.0D для звичайної ходьби
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Спрацьовує, якщо моб щойно отримав шкоду або горить
        if (this.creature.getAITarget() == null && !this.creature.isBurning()) {
            return false;
        }
        
        // Шукаємо точку подалі (14 блоків у ширину, 4 у висоту), 
        // щоб тварина йшла в одному напрямку, а не крутилася на місці
        Vec3 target = RandomPositionGenerator.findRandomTarget(this.creature, 14, 4);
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
        this.panicTimer = 80; // Тривалість відходу (80 тіків = 4 секунди)
        this.creature.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.walkSpeed);
    }

    @Override
    public boolean continueExecuting() {
        // Не перериваємо шлях і не шукаємо нову точку, доки не дійде до цілі або не вийде час
        if (this.panicTimer <= 0) {
            return false;
        }
        this.panicTimer--;
        return !this.creature.getNavigator().noPath();
    }
}
