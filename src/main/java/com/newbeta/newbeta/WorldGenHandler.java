package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.event.terraingen.WorldTypeEvent;

public class WorldGenHandler {

    @SubscribeEvent
    public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {
        long seed = event.seed;

        GenLayer base = new LayerBiomeMix(1L, ModBiomes.LAND_IDS, ModBiomes.RARE_IDS);

        // Масштабуємо біоми в плями/регіони, щоб не було каші по 1 блоку
        GenLayer zoomed = base;
        for (int i = 0; i < 4; i++) {
            zoomed = new GenLayerZoom(1000L + i, zoomed);
        }

        GenLayer voronoi = new GenLayerVoronoiZoom(10L, zoomed);

        base.initWorldGenSeed(seed);
        voronoi.initWorldGenSeed(seed);

        event.newBiomeGens = new GenLayer[] { zoomed, voronoi, zoomed };
    }

    private static class LayerBiomeMix extends GenLayer {
        private final int[] landIds;
        private final int[] rareIds;

        LayerBiomeMix(long seed, int[] landIds, int[] rareIds) {
            super(seed);
            this.landIds = (landIds != null && landIds.length > 0)
                    ? landIds
                    : new int[] { ModBiomes.myForest.biomeID };
            this.rareIds = (rareIds != null) ? rareIds : new int[0];
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] out = IntCache.getIntCache(w * h);

            for (int dz = 0; dz < h; dz++) {
                for (int dx = 0; dx < w; dx++) {
                    initChunkSeed((long) (x + dx), (long) (z + dz));

                    int id;
                    if (this.rareIds.length > 0 && nextInt(12) == 0) {
                        id = this.rareIds[nextInt(this.rareIds.length)];
                    } else {
                        id = this.landIds[nextInt(this.landIds.length)];
                    }

                    out[dx + dz * w] = id;
                }
            }

            return out;
        }
    }
}
