package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;

public class BetaTerrain {

    // ===== Налаштування =====
    private static final int SEA_LEVEL = 63;
    private static final double BASE_Y = 64.0;          // висота при rootHeight = 0
    private static final double HEIGHT_SCALE = 25.0;    // блоків на одиницю rootHeight біому
    private static final double VARIATION_SCALE = 45.0; // блоків пагорбів на одиницю heightVariation біому
    private static final double BROAD_AMPLITUDE = 6.0;  // великі повільні хвилі (блоків)
    private static final int SMOOTH_RADIUS = 8;         // радіус згладжування висот між біомами (блоків)

    private long seedUsed = Long.MIN_VALUE;
    private PerlinNoise hillNoise;
    private PerlinNoise roughNoise;
    private PerlinNoise broadNoise;
    private PerlinNoise overhangNoise;

    private void initNoise(long seed) {
        if (seed == seedUsed && hillNoise != null) return;
        seedUsed = seed;
        hillNoise = new PerlinNoise(seed ^ 0x1A2B3C4DL);
        roughNoise = new PerlinNoise(seed ^ 0x5E6F7A8BL);
        broadNoise = new PerlinNoise(seed ^ 0x9C0D1E2FL);
        overhangNoise = new PerlinNoise(seed ^ 0x3A4B5C6DL);
    }

    // Сума октав 2D шуму, результат приблизно від -1 до 1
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
        // Тільки звичайний світ
        if (world == null || world.provider.dimensionId != 0) return;

        initNoise(world.getSeed());

        Block[] blocks = event.blockArray;
        int baseX = event.chunkX * 16;
        int baseZ = event.chunkZ * 16;
        int height = blocks.length / 256;

        // Біоми навколо чанка (з запасом для згладжування)
        int R = SMOOTH_RADIUS;
        int size = 16 + 2 * R;
        BiomeGenBase[] biomes = world.getWorldChunkManager().loadBlockGeneratorData(null, baseX - R, baseZ - R, size, size);

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = baseX + lx;
                int z = baseZ + lz;

                // 1. Згладжена висота і нерівність біомів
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

                // 2. Власний шум: пагорби, шорсткість, широкі хвилі
                double hills = fbm2(hillNoise, x / 46.0, z / 46.0, 5);
                double rough = 0.6 + 0.8 * (fbm2(roughNoise, x / 220.0, z / 220.0, 3) * 0.5 + 0.5);
                double broad = fbm2(broadNoise, x / 384.0, z / 384.0, 2) * BROAD_AMPLITUDE;
                if (root < 0.0) broad *= 0.4; // океан рівніший

                double surface = BASE_Y + root * HEIGHT_SCALE
                        + hills * variation * VARIATION_SCALE * rough
                        + broad;

                // 3. Річки вирізаються в землі
                if (center.biomeID == 7 || center.biomeID == 11) {
                    surface = Math.min(surface, SEA_LEVEL - 4 + hills * 1.5);
                }

                // 4. Невеликі навіси й виступи біля поверхні (3D шум)
                double overhang = 1.5 + variation * 8.0;
                double window = overhang * 1.3 + 1.0;
                int lo = (int) Math.floor(surface - window);
                int hi = (int) Math.ceil(surface + window);

                int col = (lx * 16 + lz) * height; // порядок індексу: (x * 16 + z) * висота + y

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

                    if (solid) {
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
