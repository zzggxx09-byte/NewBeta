package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Iterator;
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

    private static final int FIBER_CHANCE = 16;
    private static final int KNIFE_FIBER_CHANCE = 3;

    private static final float WHEAT_SEEDS = 0.08F;
    private static final float PUMPKIN_SEEDS = 0.04F;
    private static final float MELON_SEEDS = 0.04F;
    private static final float COCOA_BEANS = 0.015F;
    private static final float POTATO = 0.01F;
    private static final float CARROT = 0.01F;
    private static final float BONES = 0.04F;

    private static final float HOSTILE_HEART = 1.0F;   // ворожі
    private static final float PASSIVE_HEART = 0.25F;  // мирні

    private static final String[] NO_HEART = { "Slime", "LavaSlime", "Bat" };

    @SubscribeEvent
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote || event.isSilkTouching) return;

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

    // LOWEST: виконується після інших обробників дропу
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase mob = event.entityLiving;
        if (mob.worldObj.isRemote) return;
        if (!(mob instanceof EntityLiving)) return;

        NBTTagCompound data = mob.getEntityData();
        if (data.getBoolean("NewBetaHeartRolled")) return;
        data.setBoolean("NewBetaHeartRolled", true);

        // Прибираємо серця, які додав хтось інший
        int removed = 0;
        Iterator<EntityItem> it = event.drops.iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next().getEntityItem();
            if (stack != null && stack.getItem() == ModItems.heart) {
                it.remove();
                removed++;
            }
        }

        if (!(event.source.getEntity() instanceof EntityPlayer)) return;

        String name = EntityList.getEntityString(mob);
        if (name != null) {
            for (String excluded : NO_HEART) {
                if (excluded.equals(name)) return;
            }
        }

        float chance = mob instanceof IMob ? HOSTILE_HEART : PASSIVE_HEART;
        float roll = mob.worldObj.rand.nextFloat();

        NewBeta.LOGGER.info("Heart: " + name + " removed=" + removed
                + " drop=" + (roll < chance));

        if (roll >= chance) return;

        event.drops.add(new EntityItem(mob.worldObj, mob.posX, mob.posY, mob.posZ,
                new ItemStack(ModItems.heart)));
    }
}
