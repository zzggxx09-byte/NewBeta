package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase snowDesert;
    public static BiomeGenBase snowForestHills;
    public static BiomeGenBase customPlains;

    // Біоми суші: desert, desert hills, forest hills,
    // ice plains, cold taiga, snow desert, snow forest hills, rolling plains
    public static int[] LAND_IDS;

    public static void init() {
        snowDesert = new BiomeGenSnowDesert(60);
        snowForestHills = new BiomeGenSnowForestHills(61);
        customPlains = new BiomeGenCustomPlains(62);

        LAND_IDS = new int[] {
            2, 17, 18,
            12, 30,
            snowDesert.biomeID,
            snowForestHills.biomeID,
            customPlains.biomeID
        };

        BiomeDictionary.registerBiomeType(snowDesert, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.COLD, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(snowForestHills, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.COLD);
        BiomeDictionary.registerBiomeType(customPlains, BiomeDictionary.Type.PLAINS, BiomeDictionary.Type.HILLS);

        BiomeManager.addBiome(BiomeManager.BiomeType.ICY, new BiomeManager.BiomeEntry(snowForestHills, 10));
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(customPlains, 10));
    }

    // Холодні біоми: річки в них замерзлі
    public static boolean isCold(int id) {
        return id == 12 || id == 30 || id == 31 || id == snowDesert.biomeID || id == snowForestHills.biomeID;
    }
}
