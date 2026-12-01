package com.newbeta.newbeta;

public class NetherChaosNoise {

    private static final long SEED = 135792468L;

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

    // Три частоти: період 12, 6 і 3 блоки. Результат приблизно від -1 до 1.
    private static float raw(int x, int z, long salt) {
        return noise2D(x / 12.0F, z / 12.0F, salt) * 0.45F
             + noise2D(x / 6.0F,  z / 6.0F,  salt + 100L) * 0.35F
             + noise2D(x / 3.0F,  z / 3.0F,  salt + 200L) * 0.20F;
    }

    // Від 0 до 1: приблизно половина стовпчиків пласкі (0), решта дають горби й піки різної висоти
    private static float peaks(float raw) {
        float t = (raw - 0.05F) / 0.7F;
        if (t <= 0.0F) return 0.0F;
        if (t > 1.0F) t = 1.0F;
        return (float) Math.pow(t, 0.8D);
    }

    // Наскільки підлога росте вгору (0..1)
    public static float floor(int x, int z) {
        return peaks(raw(x, z, 1L));
    }

    // Наскільки стеля звисає вниз (0..1), окремий шум
    public static float ceiling(int x, int z) {
        return peaks(raw(x, z, 5000L));
    }
}
