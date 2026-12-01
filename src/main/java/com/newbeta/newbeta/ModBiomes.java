package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase snowDesert;
    public static BiomeGenBase snowForestHills;
    public static BiomeGenBase netherSurface;
    public static BiomeGenBase slimeForest;

    // Базові біоми суші (формують основний ландшафт)
    public static int[] LAND_IDS;

    // Рідкісні поодинокі біоми ("лутові" / знахідки)
    public static int[] RARE_IDS;

    public static void init() {
        snowDesert = new BiomeGenSnowDesert(60);
        snowForestHills = new BiomeGenSnowForestHills(61);
        netherSurface = new BiomeGenNetherSurface(62);
        slimeForest = new BiomeGenSlimeForest(63);

        LAND_IDS = new int[] {
            2, 17, 18,
            12, 30,
            snowDesert.biomeID,
            snowForestHills.biomeID
        };

        RARE_IDS = new int[] {
            netherSurface.biomeID,
            slimeForest.biomeID
        };

        BiomeDictionary.registerBiomeType(snowDesert, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.COLD, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(snowForestHills, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.COLD);
        BiomeDictionary.registerBiomeType(netherSurface, BiomeDictionary.Type.NETHER, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(slimeForest, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.MAGICAL, BiomeDictionary.Type.LUSH);

        BiomeManager.addBiome(BiomeManager.BiomeType.ICY, new BiomeManager.BiomeEntry(snowForestHills, 10));
    }

    // Холодні біоми: річки в них замерзлі
    public static boolean isCold(int id) {
        return id == 12 || id == 30 || id == 31 || id == snowDesert.biomeID || id == snowForestHills.biomeID;
    }
}
