package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class NetherTerrainChaos {

    // Сила хаосу: наскільки блоків може підняти або зрізати поверхню незераку
    private static final float AMPLITUDE = 8.0F;

    // Рівень лави в Аду (у ванільному Nether це 32)
    private static final int LAVA_LEVEL = 32;

    @SubscribeEvent
    public void onReplaceBiomeBlocks(ChunkProviderEvent.ReplaceBiomeBlocks event) {
        if (event.world == null || event.world.provider.dimensionId != -1) {
            return;
        }

        Block[] blocks = event.blockArray;
        int baseX = event.chunkX * 16;
        int baseZ = event.chunkZ * 16;
        int height = blocks.length / 256;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int col = (lz * 16 + lx) * height;

                // Шукаємо верхній блок незераку в стовпчику (нижче стелі бедроку Аду на ~120-127)
                int top = -1;
                for (int y = Math.min(height - 2, 118); y > 5; y--) {
                    if (blocks[col + y] == Blocks.netherrack) {
                        top = y;
                        break;
                    }
                }
                if (top < 8) {
                    continue;
                }

                int offset = Math.round(NetherChaosNoise.get(baseX + lx, baseZ + lz) * AMPLITUDE);

                if (offset > 0) {
                    int maxY = Math.min(height - 10, top + offset);
                    for (int y = top + 1; y <= maxY; y++) {
                        blocks[col + y] = Blocks.netherrack;
                    }
                } else if (offset < 0) {
                    int minY = Math.max(6, top + offset);
                    for (int y = top; y > minY; y--) {
                        blocks[col + y] = (y <= LAVA_LEVEL) ? Blocks.lava : null;
                    }
                }
            }
        }
    }
}
