package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class NetherTerrainChaos {

    // Висота, що ділить Незер: нижче ростуть підлоги вгору, вище звисають стелі вниз
    private static final int SPLIT_Y = 64;

    // Максимум блоків, на які може вирости горб підлоги / звиснути стеля
    private static final int FLOOR_MAX = 12;
    private static final int CEILING_MAX = 14;

    // На скільки блоків углиб шукаємо вільне місце
    private static final int MAX_SCAN = 40;

    @SubscribeEvent
    public void onReplaceBiomeBlocks(ChunkProviderEvent.ReplaceBiomeBlocks event) {
        if (event.world == null || event.world.provider.dimensionId != -1) {
            return;
        }

        Block[] blocks = event.blockArray;
        int baseX = event.chunkX * 16;
        int baseZ = event.chunkZ * 16;
        int height = blocks.length / 256;
        int topLimit = height - 8; // не зачіпаємо шар бедроку під стелею

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = baseX + lx;
                int z = baseZ + lz;
                // Порядок індексу в масиві блоків: (x * 16 + z) * висота + y
                int col = (lx * 16 + lz) * height;

                // Нижня половина: підлоги ростуть угору
                for (int y = 6; y < SPLIT_Y; y++) {
                    if (blocks[col + y] != Blocks.netherrack || blocks[col + y + 1] != null) continue;

                    int wanted = Math.round(NetherChaosNoise.floor(x + (y >> 3) * 37, z + (y >> 3) * 91) * FLOOR_MAX);
                    if (wanted <= 0) continue;

                    int free = 0;
                    for (int k = 1; k <= MAX_SCAN && y + k < topLimit; k++) {
                        if (blocks[col + y + k] != null) break;
                        free++;
                    }

                    // Лишаємо щонайменше третину вільного місця, щоб прохід не закрився
                    int grow = Math.min(wanted, free * 2 / 3);
                    if (grow <= 0) continue;

                    for (int k = 1; k <= grow; k++) {
                        blocks[col + y + k] = Blocks.netherrack;
                    }
                    y += grow; // новий верх не обробляємо вдруге
                }

                // Верхня половина: стелі звисають униз
                for (int y = SPLIT_Y; y < topLimit; y++) {
                    if (blocks[col + y] != Blocks.netherrack || blocks[col + y - 1] != null) continue;

                    int wanted = Math.round(NetherChaosNoise.ceiling(x + (y >> 3) * 53, z + (y >> 3) * 17) * CEILING_MAX);
                    if (wanted <= 0) continue;

                    int free = 0;
                    for (int k = 1; k <= MAX_SCAN && y - k > 6; k++) {
                        if (blocks[col + y - k] != null) break;
                        free++;
                    }

                    int grow = Math.min(wanted, free * 2 / 3);
                    if (grow <= 0) continue;

                    for (int k = 1; k <= grow; k++) {
                        blocks[col + y - k] = Blocks.netherrack;
                    }
                }
            }
        }
    }
}
