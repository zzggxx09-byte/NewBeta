package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.event.terraingen.WorldTypeEvent;

public class WorldGenHandler {

    // Розмір плям: кожна +1 робить їх у 2 рази більшими
    private static final int BIOME_ZOOM = 3;      // розмір плям біомів
    private static final int CONTINENT_ZOOM = 6;  // розмір океанів і суші
    private static final int RIVER_ZOOM = 5;      // відстань між річками
    private static final int OCEAN_RATIO = 4;     // 1 з 4 клітинок це океан (25%)

    @SubscribeEvent
    public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {
        long seed = event.seed;

        // 0 = океан, інше = суша
        GenLayer mask = new LayerRandom(1L, OCEAN_RATIO);
        mask = GenLayerZoom.magnify(2001L, mask, CONTINENT_ZOOM);

        // Випадковий біом для кожної плями + заборона сусідства плоских біомів та повторів
        GenLayer biomes = new LayerRandom(2L, ModBiomes.LAND_IDS.length);
        biomes = new LayerSeparateBiomes(2050L, biomes);
        biomes = GenLayerZoom.magnify(2101L, biomes, BIOME_ZOOM);
        biomes = new GenLayerSmooth(2201L, biomes);

        // Річки по межах випадкових плям
        GenLayer rivers = new LayerRandom(3L, 299999);
        rivers = GenLayerZoom.magnify(2301L, rivers, RIVER_ZOOM);
        rivers = new LayerRiverEdge(3L, rivers);

        GenLayer world = new LayerWorld(4L, mask, biomes, rivers);
        GenLayer voronoi = new GenLayerVoronoiZoom(10L, world);
        world.initWorldGenSeed(seed);
        voronoi.initWorldGenSeed(seed);

        event.newBiomeGens = new GenLayer[] { world, voronoi, world };
    }

    // Чи є біом плоским (Desert = 2, Ice Plains = 12, Snow Desert)
    private static boolean isFlatBiome(int biomeId) {
        return biomeId == 2
                || biomeId == 12
                || (ModBiomes.snowDesert != null && biomeId == ModBiomes.snowDesert.biomeID);
    }

    // Випадкові числа 0..range-1 для кожної клітинки
    private static class LayerRandom extends GenLayer {
        private final int range;

        LayerRandom(long seed, int range) {
            super(seed);
            this.range = range;
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] out = IntCache.getIntCache(w * h);
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    this.initChunkSeed(x + i, z + j);
                    out[i + j * w] = this.nextInt(range);
                }
            }
            return out;
        }
    }

    // 1) Уникає повторів однакового біому з сусідами
    // 2) Не дає торкатися плоским біомам (Desert, Ice Plains, Snow Desert) між собою
    private static class LayerSeparateBiomes extends GenLayer {

        LayerSeparateBiomes(long seed, GenLayer parent) {
            super(seed);
            this.parent = parent;
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] land = ModBiomes.LAND_IDS;
            int range = land.length;
            if (range <= 1) {
                return this.parent.getInts(x, z, w, h);
            }

            int pw = w + 2;
            int[] in = this.parent.getInts(x - 1, z - 1, pw, h + 2);
            int[] out = IntCache.getIntCache(w * h);

            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    int pIdx = (i + 1) + (j + 1) * pw;
                    int val = Math.floorMod(in[pIdx], range);

                    // Беремо вже оновлені значення сусідів усередині out (або з in на краях)
                    int left = (i > 0) ? out[(i - 1) + j * w] : Math.floorMod(in[pIdx - 1], range);
                    int up = (j > 0) ? out[i + (j - 1) * w] : Math.floorMod(in[pIdx - pw], range);

                    int curBiome = land[val];
                    int leftBiome = land[left];
                    int upBiome = land[up];

                    boolean sameAsNeighbor = (val == left || val == up);
                    boolean flatTouchesFlat = isFlatBiome(curBiome) && (isFlatBiome(leftBiome) || isFlatBiome(upBiome));

                    if (sameAsNeighbor || flatTouchesFlat) {
                        this.initChunkSeed(x + i, z + j);
                        List<Integer> candidates = new ArrayList<Integer>();

                        for (int idx = 0; idx < range; idx++) {
                            if (idx == left || idx == up) {
                                continue;
                            }
                            int candidateBiome = land[idx];
                            // Якщо сусід плоский — вибираємо тільки не-плоский біом
                            if ((isFlatBiome(leftBiome) || isFlatBiome(upBiome)) && isFlatBiome(candidateBiome)) {
                                continue;
                            }
                            candidates.add(idx);
                        }

                        if (!candidates.isEmpty()) {
                            val = candidates.get(this.nextInt(candidates.size()));
                        } else {
                            // Резервний варіант, якщо підходящих кандидатів не знайшлося
                            for (int idx = 0; idx < range; idx++) {
                                if (!isFlatBiome(land[idx])) {
                                    val = idx;
                                    break;
                                }
                            }
                        }
                    }

                    out[i + j * w] = val;
                }
            }
            return out;
        }
    }

    // Клітинка = річка, якщо вона відрізняється від лівого чи верхнього сусіда
    private static class LayerRiverEdge extends GenLayer {

        LayerRiverEdge(long seed, GenLayer parent) {
            super(seed);
            this.parent = parent;
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int pw = w + 2;
            int[] in = this.parent.getInts(x - 1, z - 1, pw, h + 2);
            int[] out = IntCache.getIntCache(w * h);
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    int c = in[(i + 1) + (j + 1) * pw];
                    int l = in[i + (j + 1) * pw];
                    int u = in[(i + 1) + j * pw];
                    out[i + j * w] = (c != l || c != u) ? 1 : 0;
                }
            }
            return out;
        }
    }

    // Збирає маску океану, біоми та річки в єдиний шар
    private static class LayerWorld extends GenLayer {
        private final GenLayer mask;
        private final GenLayer biomes;
        private final GenLayer rivers;

        LayerWorld(long seed, GenLayer mask, GenLayer biomes, GenLayer rivers) {
            super(seed);
            this.mask = mask;
            this.biomes = biomes;
            this.rivers = rivers;
        }

        @Override
        public void initWorldGenSeed(long seed) {
            super.initWorldGenSeed(seed);
            mask.initWorldGenSeed(seed);
            biomes.initWorldGenSeed(seed);
            rivers.initWorldGenSeed(seed);
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] m = mask.getInts(x, z, w, h);
            int[] b = biomes.getInts(x, z, w, h);
            int[] r = rivers.getInts(x, z, w, h);
            int[] out = IntCache.getIntCache(w * h);

            for (int i = 0; i < w * h; i++) {
                if (m[i] == 0) {
                    out[i] = 0; // океан
                    continue;
                }
                int biome = ModBiomes.LAND_IDS[Math.floorMod(b[i], ModBiomes.LAND_IDS.length)];
                if (r[i] == 1) {
                    biome = ModBiomes.isCold(biome) ? 11 : 7; // 11 Frozen River, 7 River
                }
                out[i] = biome;
            }
            return out;
        }
    }
}
