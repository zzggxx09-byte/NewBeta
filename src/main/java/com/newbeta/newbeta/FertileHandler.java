package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.world.BlockEvent;

public class FertileHandler {

    // Грядки не витоптуються: поки істота падає над грядкою,
    // дальність падіння тримаємо нижче порогу витоптування (0.5)
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        World world = entity.worldObj;
        if (world.isRemote || entity.fallDistance <= 0.45F) return;

        int x = MathHelper.floor_double(entity.posX);
        int z = MathHelper.floor_double(entity.posZ);
        int top = MathHelper.floor_double(entity.boundingBox.minY);

        for (int y = top; y >= top - 3; y--) {
            if (!world.blockExists(x, y, z)) return;

            Block block = world.getBlock(x, y, z);
            if (block == Blocks.farmland) {
                entity.fallDistance = 0.45F;
                return;
            }
            if (block.getMaterial() != Material.air) return;
        }
    }

    // Після збору пшениці чи гарбузового стебла грядка знову стає Fertile Dirt
    @SubscribeEvent
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote) return;
        if (event.block != Blocks.wheat && event.block != Blocks.pumpkin_stem) return;

        if (event.world.getBlock(event.x, event.y - 1, event.z) == Blocks.farmland) {
            event.world.setBlock(event.x, event.y - 1, event.z, ModBlocks.fertileDirt, 0, 2);
        }
    }
}
