package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

public class DropHandler {

    // Plant Fiber з tall grass: 1 з N
    private static final int FIBER_CHANCE = 16;        // звичайно (насіння пшениці 1 з 8)
    private static final int KNIFE_FIBER_CHANCE = 3;   // з Flint Knife

    // Digging Stick: шанс за кожен зламаний блок (0.08 = 8%)
    private static final float WHEAT_SEEDS = 0.08F;
    private static final float PUMPKIN_SEEDS = 0.04F;
    private static final float MELON_SEEDS = 0.04F;
    private static final float COCOA_BEANS = 0.015F;
    private static final float POTATO = 0.01F;
    private static final float CARROT = 0.01F;
    private static final float BONES = 0.04F; // тільки Dirt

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

        // Лут з Grass і Dirt, тільки якщо копати Digging Stick
        if (event.block == Blocks.grass || event.block == Blocks.dirt) {
            EntityPlayer player = event.harvester;
            if (player == null) return;
            ItemStack held = player.getCurrentEquippedItem();
            if (held == null || held.getItem() != ModItems.diggingStick) return;

            Random r = event.world.rand;
            if (r.nextFloat() < WHEAT_SEEDS) event.drops.add(new ItemStack(Items.wheat_seeds));
            if (r.nextFloat() < PUMPKIN_SEEDS) event.drops.add(new ItemStack(Items.pumpkin_seeds));
            if (r.nextFloat() < MELON_SEEDS) event.drops.add(new ItemStack(Items.melon_seeds));
            if (r.nextFloat() < COCOA_BEANS) event.drops.add(new ItemStack(Items.dye, 1, 3));
            if (r.nextFloat() < POTATO) event.drops.add(new ItemStack(Items.potato));
            if (r.nextFloat() < CARROT) event.drops.add(new ItemStack(Items.carrot));
            if (event.block == Blocks.dirt && r.nextFloat() < BONES) {
                event.drops.add(new ItemStack(Items.bone));

                // Моби, з яких НЕ випадає Heart (імена з EntityList). Дописуйте сюди винятки.
    private static final String[] NO_HEART = { "Slime", "LavaSlime", "Bat" };

        // Heart з мобів, убитих гравцем (100%, крім мобів зі списку винятків)
    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase mob = event.entityLiving;
        if (mob.worldObj.isRemote) return;
        if (!(mob instanceof EntityLiving)) return; // гравці не дають серця

        // Тільки якщо вбив гравець (мечем, рукою, стрілою, що він випустив)
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        String name = EntityList.getEntityString(mob);
        if (name != null) {
            for (String excluded : NO_HEART) {
                if (excluded.equals(name)) return;
            }
        }

        event.drops.add(new EntityItem(mob.worldObj, mob.posX, mob.posY, mob.posZ,
                new ItemStack(ModItems.heart)));
            }
        }
    }
}
