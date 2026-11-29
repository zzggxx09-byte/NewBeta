package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;

public class ModBiomes {

    public static BiomeGenBase snowDesert;

    // Біоми суші: desert, desert hills, forest hills, plains, swampland,
    // extreme hills, extreme hills+, extreme hills+ M, ice plains,
    // cold taiga hills, taiga hills, snow desert
    public static int[] LAND_IDS;

    public static void init() {
        snowDesert = new BiomeGenSnowDesert(60);
        LAND_IDS = new int[] { 2, 17, 18, 1, 6, 3, 34, 162, 12, 31, 19, snowDesert.biomeID };
    }

    // Холодні біоми: річки в них замерзлі
    public static boolean isCold(int id) {
        return id == 12 || id == 31 || id == snowDesert.biomeID;
    }
}
