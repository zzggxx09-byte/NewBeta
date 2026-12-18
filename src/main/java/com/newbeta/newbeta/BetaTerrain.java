package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class BetaTerrain {

    // ===== Основа =====
    private static final int SEA_LEVEL = 63;
    private static final double BASE_Y = 64.0;
    private static final double HEIGHT_SCALE = 25.0;
    private static final double VARIATION_SCALE = 45.0;
    private static final double BROAD_AMPLITUDE = 6.0;
    private static final int SMOOTH_RADIUS = 8;

    // ===== Вертикальність (гори, долини, пропасті) =====
    private static final double MOUNTAIN_HEIGHT = 95.0; // макс. додаткова висота гір
    private static final double VALLEY_DEPTH = 24.0;    // наскільки глибокі долини
    private static final double CHASM_WIDTH = 0.05;     // ширина пропастей (більше = ширші й частіші)
    private static final int CHASM_FLOOR = 8;           // дно пропасті

    // ===== Літаючі острови =====
    private static final double ISLAND_THRESHOLD = 0.5;   // більше = островів менше
    private static final double ISLAND_BASE_Y = 150.0;    // середня висота островів
    private static final double ISLAND_Y_RANGE = 25.0;    // розкид висоти
    private static final double ISLAND_BOTTOM_DEPTH = 32.0; // як глибоко звисає низ острова
    private static final double ISLAND_TOP_BUMP = 7.0;    // горбистість верху

    private long seedUsed = Long.MIN_VALUE;
    private PerlinNoise hillNoise;
    private PerlinNoise roughNoise;
    private PerlinNoise broadNoise;
    private PerlinNoise overhangNoise;
    private PerlinNoise mountNoise;
    private PerlinNoise ridgeNoise;
    private PerlinNoise chasmNoise;
    private PerlinNoise islandNoise;
    private PerlinNoise islandYNoise;
    private PerlinNoise islandTopNoise;
    private PerlinNoise islandBottomNoise;

    private void initNoise(long seed) {
        if (seed == seedUsed && hillNoise != null) return;
        seedUsed = seed;
        hillNoise = new PerlinNoise(seed ^ 0x1A2B3C4DL);
        roughNoise = new PerlinNoise(seed ^ 0x5E6F7A8BL);
        broadNoise = new PerlinNoise(seed ^ 0x9C0D1E2FL);
        overhangNoise = new PerlinNoise(seed ^ 0x3A4B5C6DL);
        mountNoise = new PerlinNoise(seed ^ 0x11223344L);
        ridgeNoise = new PerlinNoise(seed ^ 0x55667788L);
        chasmNoise = new PerlinNoise(seed ^ 0x99AABBCCL);
        islandNoise = new PerlinNoise(seed ^ 0x0F1E2D3CL);
        islandYNoise = new PerlinNoise(seed ^ 0x4B5A6978L);
        islandTopNoise = new PerlinNoise(seed ^ 0x13572468L);
        islandBottomNoise = new PerlinNoise(seed ^ 0x2468ACE0L);
    }

    private static double fbm2(PerlinNoise n, double x, double z, int octaves) {
        double sum = 0.0;
        double amp = 1.0;
        double freq = 1.0;
        double norm = 0.0;
        for (int i = 0; i < octaves; i++) {
            sum += n.noise2(x * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5;
            freq *= 2.0;
        }
        return clamp(sum / norm * 1.8, -1.0, 1.0);
    }

    private static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    @SubscribeEvent
    public void onReplaceBiomeBlocks(ChunkProviderEvent.ReplaceBiomeBlocks event) {
        World world = event.world;
        if (world == null || world.provider.dimensionId != 0) return;

        initNoise(world.getSeed());

        Block[] blocks = event.blockArray;
        int baseX = event.chunkX * 16;
        int baseZ = event.chunkZ * 16;
        int height = blocks.length / 256;

        int R = SMOOTH_RADIUS;
        int size = 16 + 2 * R;
        BiomeGenBase[] biomes = world.getWorldChunkManager().loadBlockGeneratorData(null, baseX - R, baseZ - R, size, size);

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = baseX + lx;
                int z = baseZ + lz;

                // 1. Згладжена висота біомів
                double sumR = 0.0;
                double sumV = 0.0;
                double sumW = 0.0;
                for (int dx = -R; dx <= R; dx += 2) {
                    for (int dz = -R; dz <= R; dz += 2) {
                        BiomeGenBase b = biomes[(lz + R + dz) * size + (lx + R + dx)];
                        double w = 1.0 / (1.0 + (dx * dx + dz * dz) / 16.0);
                        sumR += b.rootHeight * w;
                        sumV += b.heightVariation * w;
                        sumW += w;
                    }
                }
                double root = sumR / sumW;
                double variation = sumV / sumW;
                BiomeGenBase center = biomes[(lz + R) * size + (lx + R)];

                // 2. Базовий рельєф
                double hills = fbm2(hillNoise, x / 46.0, z / 46.0, 5);
                double rough = 0.6 + 0.8 * (fbm2(roughNoise, x / 220.0, z / 220.0, 3) * 0.5 + 0.5);
                double broad = fbm2(broadNoise, x / 384.0, z / 384.0, 2) * BROAD_AMPLITUDE;
                if (root < 0.0) broad *= 0.4;

                double surface = BASE_Y + root * HEIGHT_SCALE
                        + hills * variation * VARIATION_SCALE * rough
                        + broad;

                // 3. Великі гори і глибокі долини (тільки на суші)
                double land = clamp((root + 0.2) / 0.3, 0.0, 1.0);
                double mask = fbm2(mountNoise, x / 280.0, z / 280.0, 3);
                double vertical = 0.0;
                if (mask > 0.1) {
                    double t = (mask - 0.1) / 0.9;
                    double ridge = 1.0 - Math.abs(fbm2(ridgeNoise, x / 80.0, z / 80.0, 4));
                    ridge = ridge * ridge;
                    vertical = t * t * MOUNTAIN_HEIGHT * (0.35 + 0.65 * ridge);
                } else if (mask < -0.25) {
                    double t = (-mask - 0.25) / 0.75;
                    vertical = -t * VALLEY_DEPTH;
                }
                surface += vertical * land;

                // 4. Річки
                if (center.biomeID == 7 || center.biomeID == 11) {
                    surface = Math.min(surface, SEA_LEVEL - 4 + hills * 1.5);
                }

                // 5. Пропасті (вузькі глибокі розломи)
                boolean chasm = false;
                double c = Math.abs(fbm2(chasmNoise, x / 140.0, z / 140.0, 2));
                if (c < CHASM_WIDTH && land > 0.5 && surface > SEA_LEVEL + 4) {
                    double k = 1.0 - c / CHASM_WIDTH;
                    k = k * k * (3.0 - 2.0 * k);
                    surface = surface * (1.0 - k) + CHASM_FLOOR * k;
                    chasm = k > 0.15;
                }

                // 6. Літаючі острови
                int islandBottom = 0;
                int islandTop = -1;
                double islandVal = fbm2(islandNoise, x / 110.0, z / 110.0, 3);
                if (islandVal > ISLAND_THRESHOLD) {
                    double d = clamp((islandVal - ISLAND_THRESHOLD) / (1.0 - ISLAND_THRESHOLD), 0.0, 1.0);
                    double d2 = Math.sqrt(d);
                    double cy = ISLAND_BASE_Y + fbm2(islandYNoise, x / 260.0, z / 260.0, 2) * ISLAND_Y_RANGE;
                    double topBump = (fbm2(islandTopNoise, x / 24.0, z / 24.0, 3) * 0.5 + 0.5) * ISLAND_TOP_BUMP;
                    double bumpy = fbm2(islandBottomNoise, x / 16.0, z / 16.0, 3) * 0.5 + 0.5;
                    double top = cy + d2 * (2.0 + topBump);
                    double bottom = cy - (0.3 * d2 + 0.7 * d) * ISLAND_BOTTOM_DEPTH * (0.4 + 0.9 * bumpy);
                    islandBottom = (int) Math.ceil(bottom);
                    islandTop = (int) Math.floor(top);
                }

                // 7. Невеликі навіси біля поверхні
                double overhang = 1.5 + variation * 8.0;
                double window = overhang * 1.3 + 1.0;
                int lo = (int) Math.floor(surface - window);
                int hi = (int) Math.ceil(surface + window);

                int col = (lx * 16 + lz) * height;

                for (int y = 0; y < height; y++) {
                    boolean solid;
                    if (y < lo) {
                        solid = true;
                    } else if (y > hi) {
                        solid = false;
                    } else {
                        double n3 = overhangNoise.noise(x / 28.0, y / 20.0, z / 28.0) * 0.7
                                  + overhangNoise.noise(x / 14.0, y / 10.0, z / 14.0) * 0.3;
                        n3 = clamp(n3 * 1.6, -1.0, 1.0);
                        solid = y < surface + n3 * overhang;
                    }

                    if (!solid && y >= islandBottom && y <= islandTop) solid = true;

                    if (solid) {
                        blocks[col + y] = Blocks.stone;
                    } else if (y <= SEA_LEVEL && !chasm) {
                        blocks[col + y] = Blocks.water;
                    } else {
                        blocks[col + y] = null;
                    }
                }
            }
        }
    }
}
