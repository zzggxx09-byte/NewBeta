package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

public class FlowerCleaner {

    private boolean logged = false;

    // Спосіб 1: після заповнення чанка
    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Post event) {
        clean(event.world, event.chunkX * 16 + 8, event.chunkZ * 16 + 8);
    }

    // Спосіб 2 (запасний): після декорування біому
    @SubscribeEvent
    public void onDecorate(DecorateBiomeEvent.Post event) {
        clean(event.world, event.chunkX + 8, event.chunkZ + 8);
    }

    private void clean(World world, int x0, int z0) {
        if (world.isRemote) return;
        if (!logged) {
            logged = true;
            NewBeta.LOGGER.info("FlowerCleaner: працює, чищу квіти");
        }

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
