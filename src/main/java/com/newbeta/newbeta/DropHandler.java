package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;

public class DropHandler {

    // Насіння з tall grass: 1/8. Plant Fiber в 2 рази рідше: 1/16.
    private static final int FIBER_CHANCE = 16;

    @SubscribeEvent
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote) return;
        if (event.block != Blocks.tallgrass) return;
        if (event.blockMetadata != 1) return; // 1 = tall grass
        if (event.isSilkTouching) return;

        if (event.world.rand.nextInt(FIBER_CHANCE) == 0) {
            event.drops.add(new ItemStack(ModItems.plantFiber));
        }
    }
}
