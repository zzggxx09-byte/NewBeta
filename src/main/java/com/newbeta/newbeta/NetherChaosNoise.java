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

    // Сильний хаотичний шум: кілька частот + різкіші перепади приблизно в межах [-1..1]
    public static float get(int x, int z) {
        float n1 = noise2D(x / 10.0F, z / 10.0F, 1L) * 0.45F;
        float n2 = noise2D(x / 5.0F,  z / 5.0F,  2L) * 0.35F;
        float n3 = noise2D(x / 2.5F,  z / 2.5F,  3L) * 0.20F;

        float raw = n1 + n2 + n3;
        // Трохи "загострюємо" значення, щоб перепади були рванішими
        float sign = raw >= 0.0F ? 1.0F : -1.0F;
        float mag = (float) Math.pow(Math.min(1.0F, Math.abs(raw) * 1.25F), 0.75D);
        return sign * mag;
    }
}
