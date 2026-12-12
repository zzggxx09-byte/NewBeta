
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class MobStats {

    // ===== НАЛАШТУВАННЯ =====
    // Формат: HP, DAMAGE

    private static final double[] ZOMBIE = {20, 2};
    private static final double[] SKELETON = {8, 2};
    private static final double[] WITHER_SKELETON = {20, 4};
    private static final double[] CREEPER = {16, 0};
    private static final double[] SPIDER = {14, 1};
    private static final double[] CAVE_SPIDER = {12, 2};
    private static final double[] ENDERMAN = {40, 7};
    private static final double[] SLIME = {16, 2};
    private static final double[] PIGZOMBIE = {20, 5};
    private static final double[] BLAZE = {20, 0};
    private static final double[] GHAST = {10, 0};
    private static final double[] SILVERFISH = {8, 1};
    private static final double[] WITHER = {300, 8};
    private static final double[] DRAGON = {200, 10};
    private static final double[] GIANT = {100, 25};

    private static final double[] COW = {10, 0};
    private static final double[] SHEEP = {8, 0};
    private static final double[] PIG = {10, 0};
    private static final double[] CHICKEN = {4, 0};
    private static final double[] WOLF = {8, 2};
    private static final double[] VILLAGER = {20, 0};
    private static final double[] BAT = {6, 0};
    private static final double[] SQUID = {10, 0};

    private static final double[] IRON_GOLEM = {100, 10};
    private static final double[] SNOW_GOLEM = {4, 0};

    // ========================

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {

        if (event.world.isRemote) return;

        if (!(event.entity instanceof EntityLivingBase)) return;

        EntityLivingBase mob = (EntityLivingBase) event.entity;

        double[] stats = null;

        if (mob instanceof EntityWither) stats = WITHER;
        else if (mob instanceof EntityDragon) stats = DRAGON;
        else if (mob instanceof EntityGiantZombie) stats = GIANT;

        else if (mob instanceof EntitySkeleton) {
            stats = ((EntitySkeleton) mob).getSkeletonType() == 1
                    ? WITHER_SKELETON : SKELETON;
        }

        else if (mob instanceof EntityPigZombie) stats = PIGZOMBIE;
        else if (mob instanceof EntityZombie) stats = ZOMBIE;

        else if (mob instanceof EntityCaveSpider) stats = CAVE_SPIDER;
        else if (mob instanceof EntitySpider) stats = SPIDER;

        else if (mob instanceof EntityCreeper) stats = CREEPER;
        else if (mob instanceof EntityEnderman) stats = ENDERMAN;
        else if (mob instanceof EntitySlime) stats = SLIME;
        else if (mob instanceof EntityBlaze) stats = BLAZE;
        else if (mob instanceof EntityGhast) stats = GHAST;
        else if (mob instanceof EntitySilverfish) stats = SILVERFISH;

        else if (mob instanceof EntityIronGolem) stats = IRON_GOLEM;
        else if (mob instanceof EntitySnowman) stats = SNOW_GOLEM;

        else if (mob instanceof EntityCow) stats = COW;
        else if (mob instanceof EntitySheep) stats = SHEEP;
        else if (mob instanceof EntityPig) stats = PIG;
        else if (mob instanceof EntityChicken) stats = CHICKEN;
        else if (mob instanceof EntityWolf) stats = WOLF;
        else if (mob instanceof EntityVillager) stats = VILLAGER;
        else if (mob instanceof EntityBat) stats = BAT;
        else if (mob instanceof EntitySquid) stats = SQUID;

        if (stats == null) return;

        mob.getEntityAttribute(
                SharedMonsterAttributes.maxHealth
        ).setBaseValue(stats[0]);

        mob.setHealth((float) stats[0]);

        if (mob.getEntityAttribute(
                SharedMonsterAttributes.attackDamage
        ) != null) {
            mob.getEntityAttribute(
                    SharedMonsterAttributes.attackDamage
            ).setBaseValue(stats[1]);
        }
    }
}
