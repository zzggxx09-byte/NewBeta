package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class TerrainDetail {

    // Наскільки блоків рельєф може піднятись або опуститись (3.0 = до ±3 блоків)
    private static final float AMPLITUDE = 4.0F;

    private static final int SEA_LEVEL = 63;

    @SubscribeEvent
    public void onReplaceBiomeBlocks(ChunkProviderEvent.ReplaceBiomeBlocks event) {
        Block[] blocks = event.blockArray;
        int baseX = event.chunkX * 16;
        int baseZ = event.chunkZ * 16;
        int height = blocks.length / 256;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                    int col = (lx * 16 + lz) * height;

                // Верхній блок каменю в стовпчику
                int top = -1;
                for (int y = height - 1; y > 0; y--) {
                    if (blocks[col + y] == Blocks.stone) {
                        top = y;
                        break;
                    }
                }
                if (top < 8) continue;

                int offset = Math.round(DetailNoise.get(baseX + lx, baseZ + lz) * AMPLITUDE);

                if (offset > 0) {
                    // Підсипаємо камінь
                    for (int y = top + 1; y <= top + offset && y < height - 2; y++) {
                        blocks[col + y] = Blocks.stone;
                    }
                } else if (offset < 0) {
                    // Зрізаємо верх (нижче рівня моря заливаємо водою)
                    for (int y = top; y > top + offset && y > 5; y--) {
                        blocks[col + y] = (y <= SEA_LEVEL) ? Blocks.water : null;
                    }
                }
            }
        }
    }
}
