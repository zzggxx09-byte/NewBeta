package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.world.BlockEvent;

public class DropHandler {

    // Plant Fiber з tall grass: 1 з N
    private static final int FIBER_CHANCE = 16;        // звичайно (насіння пшениці 1 з 8)
    private static final int KNIFE_FIBER_CHANCE = 3;   // з Flint Knife

    // Шанс за кожен зламаний блок (0.08 = 8%)
    private static final float WHEAT_SEEDS = 0.08F;
    private static final float PUMPKIN_SEEDS = 0.04F;
    private static final float MELON_SEEDS = 0.04F;
    private static final float COCOA_BEANS = 0.015F;
    private static final float POTATO = 0.01F;
    private static final float CARROT = 0.01F;
    private static final float BONES = 0.04F; // тільки Dirt

    // Шанс Heart
    private static final float HOSTILE_HEART = 1.0F;   // ворожі
    private static final float PASSIVE_HEART = 0.25F;  // мирні

    // Моби, з яких НЕ випадає Heart (імена з EntityList)
    private static final String[] NO_HEART = { "Slime", "LavaSlime", "Bat" };

    @SubscribeEvent
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote) return;
        if (event.isSilkTouching) return;

        // Plant Fiber з tall grass (meta 1)
        if (event.block == Blocks.tallgrass && event.blockMetadata == 1) {
            int chance = FIBER_CHANCE;
            EntityPlayer harvester = event.harvester;
            if (harvester != null) {
                ItemStack held = harvester.getCurrentEquippedItem();
                if (held != null && held.getItem() == ModItems.flintKnife) {
                    chance = KNIFE_FIBER_CHANCE;
                }
            }
            if (event.world.rand.nextInt(chance) == 0) {
                event.drops.add(new ItemStack(ModItems.plantFiber));
            }
            return;
        }

        // Лут з Grass і Dirt
        if (event.block == Blocks.grass || event.block == Blocks.dirt) {
            if (!ModConfig.foodEnabled) return;

            Random r = event.world.rand;
            if (r.nextFloat() < WHEAT_SEEDS) event.drops.add(new ItemStack(Items.wheat_seeds));
            if (r.nextFloat() < PUMPKIN_SEEDS) event.drops.add(new ItemStack(Items.pumpkin_seeds));
            if (r.nextFloat() < MELON_SEEDS) event.drops.add(new ItemStack(Items.melon_seeds));
            if (r.nextFloat() < COCOA_BEANS) event.drops.add(new ItemStack(Items.dye, 1, 3));
            if (r.nextFloat() < POTATO) event.drops.add(new ItemStack(Items.potato));
            if (r.nextFloat() < CARROT) event.drops.add(new ItemStack(Items.carrot));
            if (event.block == Blocks.dirt && r.nextFloat() < BONES) {
                event.drops.add(new ItemStack(Items.bone));
            }
        }
    }

    // Heart з мобів, убитих гравцем
    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase mob = event.entityLiving;
        if (mob.worldObj.isRemote) return;
        if (!(mob instanceof EntityLiving)) return; // гравці не дають серця
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        // Кубик кидаємо тільки один раз на моба (захист від подвійної реєстрації обробника)
        NBTTagCompound data = mob.getEntityData();
        if (data.getBoolean("NewBetaHeartRolled")) return;
        data.setBoolean("NewBetaHeartRolled", true);

        String name = EntityList.getEntityString(mob);
        if (name != null) {
            for (String excluded : NO_HEART) {
                if (excluded.equals(name)) return;
            }
        }

        boolean hostile = mob instanceof IMob;
        float chance = hostile ? HOSTILE_HEART : PASSIVE_HEART;
        float roll = mob.worldObj.rand.nextFloat();

        // Рядок для перевірки в latest.log (потім можна видалити)
        NewBeta.LOGGER.info("Heart roll: " + name + " hostile=" + hostile
                + " chance=" + chance + " roll=" + roll);

        if (roll >= chance) return;

        event.drops.add(new EntityItem(mob.worldObj, mob.posX, mob.posY, mob.posZ,
                new ItemStack(ModItems.heart)));
    }
}
