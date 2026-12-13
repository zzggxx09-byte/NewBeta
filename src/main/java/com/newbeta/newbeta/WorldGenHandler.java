package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.event.terraingen.WorldTypeEvent;

public class WorldGenHandler {

    @SubscribeEvent
    public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {
        long seed = event.seed;

        GenLayer world = new LayerSingleBiome(1L, ModBiomes.myForest.biomeID);
        GenLayer voronoi = new GenLayerVoronoiZoom(10L, world);
        world.initWorldGenSeed(seed);
        voronoi.initWorldGenSeed(seed);

        event.newBiomeGens = new GenLayer[] { world, voronoi, world };
    }

    private static class LayerSingleBiome extends GenLayer {
        private final int biomeId;

        LayerSingleBiome(long seed, int biomeId) {
            super(seed);
            this.biomeId = biomeId;
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] out = IntCache.getIntCache(w * h);
            for (int i = 0; i < out.length; i++) {
                out[i] = this.biomeId;
            }
            return out;
        }
    }
}
