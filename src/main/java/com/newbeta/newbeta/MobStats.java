
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;

import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import java.io.File;

public class MobStats {

    private static Configuration config;

    // ==============================
    // НАЛАШТУВАННЯ МОБІВ
    // Формат: HP, Damage
    // ==============================

    public static double ZOMBIE_HP = 20;
    public static double ZOMBIE_DAMAGE = 3;

    public static double SKELETON_HP = 20;
    public static double SKELETON_DAMAGE = 3;

    public static double CREEPER_HP = 20;
    public static double CREEPER_DAMAGE = 0;

    public static double SPIDER_HP = 16;
    public static double SPIDER_DAMAGE = 2;

    public static double CAVE_SPIDER_HP = 12;
    public static double CAVE_SPIDER_DAMAGE = 2;

    public static double ENDERMAN_HP = 40;
    public static double ENDERMAN_DAMAGE = 7;

    public static double WITCH_HP = 26;
    public static double WITCH_DAMAGE = 0;

    public static double SLIME_HP = 16;
    public static double SLIME_DAMAGE = 2;

    public static double MAGMA_CUBE_HP = 16;
    public static double MAGMA_CUBE_DAMAGE = 2;

    public static double PIGZOMBIE_HP = 20;
    public static double PIGZOMBIE_DAMAGE = 5;

    public static double BLAZE_HP = 20;
    public static double BLAZE_DAMAGE = 0;

    public static double GHAST_HP = 10;
    public static double GHAST_DAMAGE = 0;

    public static double SILVERFISH_HP = 8;
    public static double SILVERFISH_DAMAGE = 1;

    public static double WITHER_HP = 300;
    public static double WITHER_DAMAGE = 8;

    public static double WITHER_SKELETON_HP = 20;
    public static double WITHER_SKELETON_DAMAGE = 4;

    public static double ZOMBIE_PIGMAN_HP = 20;
    public static double ZOMBIE_PIGMAN_DAMAGE = 5;

    public static double GIANT_HP = 100;
    public static double GIANT_DAMAGE = 25;

    public static double IRON_GOLEM_HP = 100;
    public static double IRON_GOLEM_DAMAGE = 10;

    public static double SNOW_GOLEM_HP = 4;
    public static double SNOW_GOLEM_DAMAGE = 0;

    // Пасивні моби

    public static double COW_HP = 10;
    public static double SHEEP_HP = 8;
    public static double PIG_HP = 10;
    public static double CHICKEN_HP = 4;
    public static double WOLF_HP = 8;
    public static double OCELOT_HP = 10;
    public static double HORSE_HP = 30;
    public static double VILLAGER_HP = 20;
    public static double BAT_HP = 6;
    public static double SQUID_HP = 10;
    public static double MOOSHROOM_HP = 10;

    // ==============================
    // CONFIG
    // ==============================

    public static void init(File file) {

        config = new Configuration(
                new File(file.getParentFile(), "NewBeta_MobStats.cfg")
        );

        config.load();

        // HOSTILE

        ZOMBIE_HP = get("Zombie", "HP", 20);
        ZOMBIE_DAMAGE = get("Zombie", "Damage", 3);

        SKELETON_HP = get("Skeleton", "HP", 20);
        SKELETON_DAMAGE = get("Skeleton", "Damage", 3);

        CREEPER_HP = get("Creeper", "HP", 20);
        CREEPER_DAMAGE = get("Creeper", "Damage", 0);

        SPIDER_HP = get("Spider", "HP", 16);
        SPIDER_DAMAGE = get("Spider", "Damage", 2);

        CAVE_SPIDER_HP = get("Cave Spider", "HP", 12);
        CAVE_SPIDER_DAMAGE = get("Cave Spider", "Damage", 2);

        ENDERMAN_HP = get("Enderman", "HP", 40);
        ENDERMAN_DAMAGE = get("Enderman", "Damage", 7);

        WITCH_HP = get("Witch", "HP", 26);
        WITCH_DAMAGE = get("Witch", "Damage", 0);

        SLIME_HP = get("Slime", "HP", 16);
        SLIME_DAMAGE = get("Slime", "Damage", 2);

        MAGMA_CUBE_HP = get("Magma Cube", "HP", 16);
        MAGMA_CUBE_DAMAGE = get("Magma Cube", "Damage", 2);

        PIGZOMBIE_HP = get("Zombie Pigman", "HP", 20);
        PIGZOMBIE_DAMAGE = get("Zombie Pigman", "Damage", 5);

        BLAZE_HP = get("Blaze", "HP", 20);
        BLAZE_DAMAGE = get("Blaze", "Damage", 0);

        GHAST_HP = get("Ghast", "HP", 10);
        GHAST_DAMAGE = get("Ghast", "Damage", 0);

        SILVERFISH_HP = get("Silverfish", "HP", 8);
        SILVERFISH_DAMAGE = get("Silverfish", "Damage", 1);

        WITHER_HP = get("Wither", "HP", 300);
        WITHER_DAMAGE = get("Wither", "Damage", 8);

        WITHER_SKELETON_HP = get("Wither Skeleton", "HP", 20);
        WITHER_SKELETON_DAMAGE = get("Wither Skeleton", "Damage", 4);

        GIANT_HP = get("Giant", "HP", 100);
        GIANT_DAMAGE = get("Giant", "Damage", 25);

        IRON_GOLEM_HP = get("Iron Golem", "HP", 100);
        IRON_GOLEM_DAMAGE = get("Iron Golem", "Damage", 10);

        SNOW_GOLEM_HP = get("Snow Golem", "HP", 4);
        SNOW_GOLEM_DAMAGE = get("Snow Golem", "Damage", 0);

        // PASSIVE

        COW_HP = get("Cow", "HP", 10);
        SHEEP_HP = get("Sheep", "HP", 8);
        PIG_HP = get("Pig", "HP", 10);
        CHICKEN_HP = get("Chicken", "HP", 4);
        WOLF_HP = get("Wolf", "HP", 8);
        OCELOT_HP = get("Ocelot", "HP", 10);
        HORSE_HP = get("Horse", "HP", 30);
        VILLAGER_HP = get("Villager", "HP", 20);
        BAT_HP = get("Bat", "HP", 6);
        SQUID_HP = get("Squid", "HP", 10);
        MOOSHROOM_HP = get("Mooshroom", "HP", 10);

        config.save();
    }

    private static double get(String category, String name, double def) {
        return config.get(category, name, def).getDouble(def);
    }

    // ==============================
    // ЗАСТОСУВАННЯ ХАРАКТЕРИСТИК
    // ==============================

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {

        if (event.world.isRemote) return;

        Entity entity = event.entity;

        if (!(entity instanceof EntityLivingBase)) return;

        EntityLivingBase mob = (EntityLivingBase) entity;

        double hp = -1;
        double damage = -1;

        // Важливо: Wither Skeleton перевіряється перед Skeleton

        if (mob instanceof EntityWitherSkeleton) {
            hp = WITHER_SKELETON_HP;
            damage = WITHER_SKELETON_DAMAGE;
        }
        else if (mob instanceof EntitySkeleton) {
            hp = SKELETON_HP;
            damage = SKELETON_DAMAGE;
        }
        else if (mob instanceof EntityZombie) {
            hp = ZOMBIE_HP;
            damage = ZOMBIE_DAMAGE;
        }
        else if (mob instanceof EntityCreeper) {
            hp = CREEPER_HP;
            damage = CREEPER_DAMAGE;
        }
        else if (mob instanceof EntityCaveSpider) {
            hp = CAVE_SPIDER_HP;
            damage = CAVE_SPIDER_DAMAGE;
        }
        else if (mob instanceof EntitySpider) {
            hp = SPIDER_HP;
            damage = SPIDER_DAMAGE;
        }
        else if (mob instanceof EntityEnderman) {
            hp = ENDERMAN_HP;
            damage = ENDERMAN_DAMAGE;
        }
        else if (mob instanceof EntityWitch) {
            hp = WITCH_HP;
            damage = WITCH_DAMAGE;
        }
        else if (mob instanceof EntityMagmaCube) {
            hp = MAGMA_CUBE_HP;
            damage = MAGMA_CUBE_DAMAGE;
        }
        else if (mob instanceof EntitySlime) {
            hp = SLIME_HP;
            damage = SLIME_DAMAGE;
        }
        else if (mob instanceof EntityPigZombie) {
            hp = PIGZOMBIE_HP;
            damage = PIGZOMBIE_DAMAGE;
        }
        else if (mob instanceof EntityBlaze) {
            hp = BLAZE_HP;
            damage = BLAZE_DAMAGE;
        }
        else if (mob instanceof EntityGhast) {
            hp = GHAST_HP;
            damage = GHAST_DAMAGE;
        }
        else if (mob instanceof EntitySilverfish) {
            hp = SILVERFISH_HP;
            damage = SILVERFISH_DAMAGE;
        }
        else if (mob instanceof EntityWither) {
            hp = WITHER_HP;
            damage = WITHER_DAMAGE;
        }
        else if (mob instanceof EntityGiantZombie) {
            hp = GIANT_HP;
            damage = GIANT_DAMAGE;
        }
        else if (mob instanceof EntityIronGolem) {
            hp = IRON_GOLEM_HP;
            damage = IRON_GOLEM_DAMAGE;
        }
        else if (mob instanceof EntitySnowman) {
            hp = SNOW_GOLEM_HP;
            damage = SNOW_GOLEM_DAMAGE;
        }

        // Пасивні моби

        else if (mob instanceof EntityMooshroom) hp = MOOSHROOM_HP;
        else if (mob instanceof EntityCow) hp = COW_HP;
        else if (mob instanceof EntitySheep) hp = SHEEP_HP;
        else if (mob instanceof EntityPig) hp = PIG_HP;
        else if (mob instanceof EntityChicken) hp = CHICKEN_HP;
        else if (mob instanceof EntityWolf) hp = WOLF_HP;
        else if (mob instanceof EntityOcelot) hp = OCELOT_HP;
        else if (mob instanceof EntityHorse) hp = HORSE_HP;
        else if (mob instanceof EntityVillager) hp = VILLAGER_HP;
        else if (mob instanceof EntityBat) hp = BAT_HP;
        else if (mob instanceof EntitySquid) hp = SQUID_HP;

        if (hp > 0) {
            mob.getEntityAttribute(
                    SharedMonsterAttributes.maxHealth
            ).setBaseValue(hp);

            if (mob.ticksExisted == 0) {
                mob.setHealth((float) hp);
            }

            if (mob.getHealth() > hp) {
                mob.setHealth((float) hp);
            }
        }

        if (damage >= 0) {
            if (mob.getEntityAttribute(
                    SharedMonsterAttributes.attackDamage
            ) != null) {

                mob.getEntityAttribute(
                        SharedMonsterAttributes.attackDamage
                ).setBaseValue(damage);
            }
        }
    }
                          }
