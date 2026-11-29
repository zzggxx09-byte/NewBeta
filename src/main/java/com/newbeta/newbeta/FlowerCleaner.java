package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

public class FlowerCleaner {

    private boolean logged = false;

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Post event) {
        cleanChunk(event.world, event.chunkX, event.chunkZ);
    }

    @SubscribeEvent
    public void onDecorate(DecorateBiomeEvent.Post event) {
        cleanChunk(event.world, event.chunkX, event.chunkZ);
    }

    private void cleanChunk(World world, int chunkX, int chunkZ) {
        if (world.isRemote) return;

        if (!logged) {
            logged = true;
            NewBeta.LOGGER.info("FlowerCleaner: працює, чищу квіти");
        }

        int startX = chunkX * 16;
        int startZ = chunkZ * 16;

        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                for (int y = 1; y < 255; y++) {
                    Block block = world.getBlock(x, y, z);
                    // Прибираємо всі двоблокові рослини та червоні квіти, крім маку (meta 0).
                    // Жовту кульбабу (yellow_flower) і мак (red_flower meta 0) не чіпаємо.
                    if (block == Blocks.double_plant
                            || (block == Blocks.red_flower && world.getBlockMetadata(x, y, z) != 0)) {
                        world.setBlock(x, y, z, Blocks.air, 0, 3);
                    }
                }
            }
        }
    }
}
