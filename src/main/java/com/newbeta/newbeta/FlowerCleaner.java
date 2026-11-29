package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

public class FlowerCleaner {

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Post event) {
        World world = event.world;
        if (world.isRemote) return;

        // Область, яку декорує цей чанк (зсунута на 8 блоків)
        int x0 = event.chunkX * 16 + 8;
        int z0 = event.chunkZ * 16 + 8;

        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                int top = Math.min(world.getHeightValue(x, z) + 6, 255);
                for (int y = 30; y <= top; y++) {
                    Block block = world.getBlock(x, y, z);
                    // double_plant: усі великі рослини; red_flower: усе, крім маку (meta 0)
                    if (block == Blocks.double_plant
                            || (block == Blocks.red_flower && world.getBlockMetadata(x, y, z) != 0)) {
                        world.setBlock(x, y, z, Blocks.air, 0, 2);
                    }
                }
            }
        }
    }
}
