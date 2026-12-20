package com.newbeta.newbeta;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Facing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityBomb extends EntityThrowable {

    // Налаштування
    private static final float THROW_SPEED = 0.78F;       // множник початкової швидкості (сніжок = 1.0)
    private static final float EXTRA_GRAVITY = 0.008F;    // додаткова гравітація ("важкість")
    private static final int FUSE_TICKS = 60;            // затримка після падіння (20 тіків = 1 сек)
    private static final float EXPLOSION_POWER = 1.0F;   // у TNT 4.0
    private static final double DAMAGE_RADIUS = 6.0D;    // радіус додаткового урону
    private static final float MAX_EXTRA_DAMAGE = 80.0F; // додатковий урон в центрі вибуху

    private boolean landed = false;
    private int fuse = 0;

    public EntityBomb(World world) {
        super(world);
    }

    public EntityBomb(World world, EntityLivingBase thrower) {
        super(world, thrower);
        this.motionX *= THROW_SPEED;
        this.motionY *= THROW_SPEED;
        this.motionZ *= THROW_SPEED;
    }

    public EntityBomb(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected void onImpact(MovingObjectPosition pos) {
        if (landed) return;

        // Пряме влучання в істоту: вибух одразу
        if (pos.entityHit != null) {
            if (!worldObj.isRemote) explode();
            return;
        }

        if (pos.sideHit == 1) {
            // Впала на верхню грань блока: лежить і чекає
            this.setPosition(pos.hitVec.xCoord, pos.hitVec.yCoord, pos.hitVec.zCoord);
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.landed = true;
            this.fuse = FUSE_TICKS;
            if (!worldObj.isRemote) {
                worldObj.playSoundAtEntity(this, "game.tnt.primed", 1.0F, 1.0F);
            }
        } else {
            // Вдарилась об стіну або стелю: не відскакує, а падає вниз
            int side = pos.sideHit;
            this.setPosition(
                    pos.hitVec.xCoord + 0.2D * Facing.offsetsXForSide[side],
                    pos.hitVec.yCoord + 0.2D * Facing.offsetsYForSide[side],
                    pos.hitVec.zCoord + 0.2D * Facing.offsetsZForSide[side]);
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
            this.motionY = Math.min(this.motionY, 0.0D);
        }
    }

    @Override
    public void onUpdate() {
        if (landed) {
            this.onEntityUpdate();
            this.fuse--;

            if (worldObj.isRemote) {
                worldObj.spawnParticle("flame", posX, posY + 0.3D, posZ,
                        rand.nextGaussian() * 0.02D, 0.05D, rand.nextGaussian() * 0.02D);
                worldObj.spawnParticle("smoke", posX, posY + 0.35D, posZ, 0.0D, 0.05D, 0.0D);
            } else if (fuse <= 0) {
                explode();
            }
            return;
        }

        // Важча за сніжок
        this.motionY -= EXTRA_GRAVITY;
        super.onUpdate();

        // Слід з вогників
        if (worldObj.isRemote) {
            for (int i = 0; i < 2; i++) {
                worldObj.spawnParticle("flame",
                        posX + (rand.nextDouble() - 0.5D) * 0.15D,
                        posY + 0.1D + (rand.nextDouble() - 0.5D) * 0.15D,
                        posZ + (rand.nextDouble() - 0.5D) * 0.15D,
                        0.0D, 0.0D, 0.0D);
            }
            worldObj.spawnParticle("smoke", posX, posY + 0.15D, posZ, 0.0D, 0.0D, 0.0D);
        }

        // Захист від зависання в повітрі/воді
        if (!worldObj.isRemote && this.ticksExisted > 200) {
            explode();
        }
    }

    private void explode() {
        Explosion explosion = worldObj.createExplosion(this, posX, posY, posZ, EXPLOSION_POWER, true);

        // Додатковий урон: бомба б'є сильніше за ванільний вибух такого розміру
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                posX - DAMAGE_RADIUS, posY - DAMAGE_RADIUS, posZ - DAMAGE_RADIUS,
                posX + DAMAGE_RADIUS, posY + DAMAGE_RADIUS, posZ + DAMAGE_RADIUS);
        List list = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);
        for (Object o : list) {
            EntityLivingBase target = (EntityLivingBase) o;
            double dist = target.getDistanceToEntity(this);
            if (dist >= DAMAGE_RADIUS) continue;
            float extra = (float) ((1.0D - dist / DAMAGE_RADIUS) * MAX_EXTRA_DAMAGE);
            target.attackEntityFrom(DamageSource.setExplosionSource(explosion), extra);
        }

        this.setDead();
    }
                                       }
