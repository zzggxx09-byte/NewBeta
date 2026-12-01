package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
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
    private static final int RARE_CHANCE = 35;    // 1 з 35 клітинок до масштабування = цілісний рідкісний острівець

    @SubscribeEvent
    public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {
        long seed = event.seed;

        // 0 = океан, інше = суша
        GenLayer baseMask = new LayerRandom(1L, OCEAN_RATIO);
        GenLayer mask = GenLayerZoom.magnify(2001L, baseMask, CONTINENT_ZOOM);

        // Базові біоми з уникненням повторів між сусідами
        GenLayer biomes = new LayerRandom(2L, ModBiomes.LAND_IDS.length);
        biomes = new LayerNoRepeat(2050L, biomes, ModBiomes.LAND_IDS.length);

        // Підмішуємо рідкісні біоми ДО magnify, але подалі від океану/берега
        biomes = new LayerInjectRare(2075L, biomes, baseMask, RARE_CHANCE);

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

    private static int mod(int value, int divisor) {
        int r = value % divisor;
        return r < 0 ? r + divisor : r;
    }

    private static boolean isRareBiome(int biomeId) {
        if (ModBiomes.RARE_IDS == null) {
            return false;
        }
        for (int id : ModBiomes.RARE_IDS) {
            if (id == biomeId) {
                return true;
            }
        }
        return false;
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

    // Зменшує повтори однакових індексів біомів між сусідніми клітинками
    private static class LayerNoRepeat extends GenLayer {
        private final int range;

        LayerNoRepeat(long seed, GenLayer parent, int range) {
            super(seed);
            this.parent = parent;
            this.range = range;
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            if (range <= 1) {
                return this.parent.getInts(x, z, w, h);
            }

            int pw = w + 2;
            int[] in = this.parent.getInts(x - 1, z - 1, pw, h + 2);
            int[] out = IntCache.getIntCache(w * h);

            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    int idx = (i + 1) + (j + 1) * pw;
                    int val = mod(in[idx], range);
                    int left = mod(in[idx - 1], range);
                    int up = mod(in[idx - pw], range);

                    if (val == left || val == up) {
                        this.initChunkSeed(x + i, z + j);
                        val = (val + 1 + this.nextInt(range - 1)) % range;
                    }
                    out[i + j * w] = val;
                }
            }
            return out;
        }
    }

    // Точково підставляє ID рідкісного біому лише вглибині суші (не біля океану)
    private static class LayerInjectRare extends GenLayer {
        private final GenLayer maskLayer;
        private final int chance;

        LayerInjectRare(long seed, GenLayer parent, GenLayer maskLayer, int chance) {
            super(seed);
            this.parent = parent;
            this.maskLayer = maskLayer;
            this.chance = chance;
        }

        @Override
        public void initWorldGenSeed(long seed) {
            super.initWorldGenSeed(seed);
            if (this.maskLayer != null) {
                this.maskLayer.initWorldGenSeed(seed);
            }
        }

        @Override
        public int[] getInts(int x, int z, int w, int h) {
            int[] in = this.parent.getInts(x, z, w, h);
            int pw = w + 2;
            int[] m = (this.maskLayer != null) ? this.maskLayer.getInts(x - 1, z - 1, pw, h + 2) : null;
            int[] out = IntCache.getIntCache(w * h);

            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    int idx = i + j * w;
                    int baseBiomeId = ModBiomes.LAND_IDS[mod(in[idx], ModBiomes.LAND_IDS.length)];

                    boolean safeFromOcean = true;
                    if (m != null) {
                        int mIdx = (i + 1) + (j + 1) * pw;
                        safeFromOcean = (m[mIdx] != 0)
                                && (m[mIdx - 1] != 0)
                                && (m[mIdx + 1] != 0)
                                && (m[mIdx - pw] != 0)
                                && (m[mIdx + pw] != 0);
                    }

                    if (safeFromOcean && ModBiomes.RARE_IDS != null && ModBiomes.RARE_IDS.length > 0 && this.chance > 0) {
                        this.initChunkSeed(x + i, z + j);
                        if (this.nextInt(this.chance) == 0) {
                            baseBiomeId = ModBiomes.RARE_IDS[this.nextInt(ModBiomes.RARE_IDS.length)];
                        }
                    }

                    out[idx] = baseBiomeId;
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
                int biome = b[i];
                // Не перекриваємо рідкісний біом річкою, щоб не різати його водою
                if (r[i] == 1 && !isRareBiome(biome)) {
                    biome = ModBiomes.isCold(biome) ? 11 : 7; // 11 Frozen River, 7 River
                }
                out[i] = biome;
            }
            return out;
        }
    }
                }
