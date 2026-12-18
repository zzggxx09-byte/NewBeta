package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class BetaTerrain {

    // ===== Основа =====
    private static final int SEA_LEVEL = 40;
    private static final double BASE_Y = 64.0;
    private static final double HEIGHT_SCALE = 25.0;
    private static final int SMOOTH_RADIUS = 8;

    // ===== Ручки хаосу =====
    private static final double NOISE_STRENGTH = 1.5;   // сила 3D шуму (більше = божевільніше)
    private static final double CALM_GRADIENT = 35.0;   // "спокійні" місця: менше = рівніше
    private static final double WILD_GRADIENT = 99.0;   // додаток у "диких" місцях: більше = більше літаючого й ям
    private static final double OFFSET_AMP = 32.0;      // загальні підйоми/спади

    // Сітка: щільність 3D шуму рахується в точках, між ними згладжується
    private static final int CELL_XZ = 2;
    private static final int CELL_Y = 4;

    private long seedUsed = Long.MIN_VALUE;
    private PerlinNoise noiseA;
    private PerlinNoise noiseB;
    private PerlinNoise offsetNoise;
    private PerlinNoise chaosNoise;

    private void initNoise(long seed) {
        if (seed == seedUsed && noiseA != null) return;
        seedUsed = seed;
        noiseA = new PerlinNoise(seed ^ 0x1A2B3C4DL);
        noiseB = new PerlinNoise(seed ^ 0x5E6F7A8BL);
        offsetNoise = new PerlinNoise(seed ^ 0x9C0D1E2FL);
        chaosNoise = new PerlinNoise(seed ^ 0x3A4B5C6DL);
    }

    private static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static double fbm2(PerlinNoise n, double x, double z, int octaves) {
        double sum = 0.0, amp = 1.0, freq = 1.0, norm = 0.0;
        for (int i = 0; i < octaves; i++) {
            sum += n.noise2(x * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5;
            freq *= 2.0;
        }
        return clamp(sum / norm * 1.8, -1.0, 1.0);
    }

    // Щільний 3D шум: три розміри деталей, всі невеликі
    private double shape(double x, double y, double z) {
        double big = noiseA.noise(x / 40.0, y / 24.0, z / 40.0);
        double mid = noiseA.noise(x / 19.0 + 31.7, y / 11.0 + 17.3, z / 19.0 + 5.1);
        double small = noiseB.noise(x / 9.0 + 7.3, y / 5.5 + 2.9, z / 9.0 + 13.1);
        return clamp((big * 0.55 + mid * 0.30 + small * 0.15) * 1.6, -1.0, 1.0);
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

        int nx = 16 / CELL_XZ + 1;   // 9
        int ny = height / CELL_Y + 1; // 65

        int R = SMOOTH_RADIUS;
        int size = 17 + 2 * R;
        BiomeGenBase[] biomes = world.getWorldChunkManager().loadBlockGeneratorData(null, baseX - R, baseZ - R, size, size);

        double[] baseArr = new double[nx * nx];
        double[] gradArr = new double[nx * nx];

        // 1. Для кожної точки сітки: базова висота і "дикість"
        for (int gx = 0; gx < nx; gx++) {
            for (int gz = 0; gz < nx; gz++) {
                int lx = gx * CELL_XZ;
                int lz = gz * CELL_XZ;
                int x = baseX + lx;
                int z = baseZ + lz;

                double sumR = 0.0, sumV = 0.0, sumW = 0.0;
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

                double offset = fbm2(offsetNoise, x / 110.0, z / 110.0, 3) * OFFSET_AMP;
                double base = BASE_Y + root * HEIGHT_SCALE + offset;
                if (root < 0.0) base = BASE_Y + root * HEIGHT_SCALE + offset * 0.3;

                double chaos = fbm2(chaosNoise, x / 180.0, z / 180.0, 2) * 0.5 + 0.5;
                double grad = CALM_GRADIENT + chaos * chaos * WILD_GRADIENT + variation * 40.0;
                if (root < 0.0) grad *= 0.65;

                if (center.biomeID == 7 || center.biomeID == 11) {
                    base = Math.min(base, SEA_LEVEL - 4);
                    grad = Math.min(grad, 22.0);
                }

                baseArr[gx * nx + gz] = base;
                gradArr[gx * nx + gz] = clamp(grad, 18.0, 140.0);
            }
        }

        // 2. Щільність у точках сітки: > 0 це камінь
        double[] dens = new double[nx * nx * ny];
        for (int gx = 0; gx < nx; gx++) {
            for (int gz = 0; gz < nx; gz++) {
                int x = baseX + gx * CELL_XZ;
                int z = baseZ + gz * CELL_XZ;
                double base = baseArr[gx * nx + gz];
                double grad = gradArr[gx * nx + gz];
                for (int gy = 0; gy < ny; gy++) {
                    int y = gy * CELL_Y;
                    double d = shape(x, y, z) * NOISE_STRENGTH
                            + (base - y) / grad
                            + Math.max(0, 10 - y) * 0.25; // дно світу не провалюється наскрізь
                    dens[(gx * nx + gz) * ny + gy] = d;
                }
            }
        }

        // 3. Заповнення блоків із плавною інтерполяцією між точками
        for (int lx = 0; lx < 16; lx++) {
            int gx = lx / CELL_XZ;
            double fx = (lx % CELL_XZ) / (double) CELL_XZ;
            for (int lz = 0; lz < 16; lz++) {
                int gz = lz / CELL_XZ;
                double fz = (lz % CELL_XZ) / (double) CELL_XZ;

                int i00 = (gx * nx + gz) * ny;
                int i01 = (gx * nx + gz + 1) * ny;
                int i10 = ((gx + 1) * nx + gz) * ny;
                int i11 = ((gx + 1) * nx + gz + 1) * ny;

                int col = (lx * 16 + lz) * height;

                for (int y = 0; y < height; y++) {
                    int gy = y / CELL_Y;
                    double fy = (y % CELL_Y) / (double) CELL_Y;

                    double a = dens[i00 + gy] + (dens[i00 + gy + 1] - dens[i00 + gy]) * fy;
                    double b = dens[i01 + gy] + (dens[i01 + gy + 1] - dens[i01 + gy]) * fy;
                    double c = dens[i10 + gy] + (dens[i10 + gy + 1] - dens[i10 + gy]) * fy;
                    double e = dens[i11 + gy] + (dens[i11 + gy + 1] - dens[i11 + gy]) * fy;

                    double ab = a + (b - a) * fz;
                    double ce = c + (e - c) * fz;
                    double d = ab + (ce - ab) * fx;

                    if (d > 0.0) {
                        blocks[col + y] = Blocks.stone;
                    } else if (y <= SEA_LEVEL) {
                        blocks[col + y] = Blocks.water;
                    } else {
                        blocks[col + y] = null;
                    }
                }
            }
        }
    }
}
