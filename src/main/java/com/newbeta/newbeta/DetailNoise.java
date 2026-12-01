package com.newbeta.newbeta;

public class DetailNoise {

    private static final long SEED = 987654321L;

    // Випадкове значення від -1 до 1 у вузлі сітки
    private static float lattice(int ix, int iz, long salt) {
        long h = (long) ix * 341873128712L + (long) iz * 132897987541L + SEED + salt * 6364136223846793005L;
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h = (h ^ (h >>> 33)) * 0xc4ceb9fe1a85ec53L;
        h = h ^ (h >>> 33);
        return ((h & 0xFFFFL) / 32767.5F) - 1.0F;
    }

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    // Згладжений шум по сітці (value noise)
    private static float noise2D(float x, float z, long salt) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        float tx = smooth(x - x0);
        float tz = smooth(z - z0);

        float a = lattice(x0, z0, salt);
        float b = lattice(x0 + 1, z0, salt);
        float c = lattice(x0, z0 + 1, salt);
        float d = lattice(x0 + 1, z0 + 1, salt);

        float top = a + (b - a) * tx;
        float bottom = c + (d - c) * tx;
        return top + (bottom - top) * tz;
    }

    // Сума двох октав: період ~8 і ~4 блоки (високочастотні нерівності). Результат приблизно від -1 до 1.
    public static float get(int x, int z) {
        return noise2D(x / 8.0F, z / 8.0F, 1L) * 0.65F
             + noise2D(x / 4.0F, z / 4.0F, 2L) * 0.35F;
    }
}
