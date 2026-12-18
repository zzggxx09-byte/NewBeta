package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase myForest;
    public static BiomeGenBase myDesert;
    public static BiomeGenBase myShrubland;

    public static int[] LAND_IDS;
    public static int[] RARE_IDS;

    public static void init() {
        myForest = new BiomeGenMyForest(60);
        myDesert = new BiomeGenMyDesert(61);
        myShrubland = new BiomeGenMyShrubland(62);

        LAND_IDS = new int[] {
            myForest.biomeID,
            myShrubland.biomeID
        };

        RARE_IDS = new int[] {
            myDesert.biomeID
        };

        BiomeDictionary.registerBiomeType(myForest, BiomeDictionary.Type.FOREST);
        BiomeDictionary.registerBiomeType(myDesert, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY, BiomeDictionary.Type.SANDY);
        BiomeDictionary.registerBiomeType(myShrubland, BiomeDictionary.Type.PLAINS, BiomeDictionary.Type.DRY);

        BiomeManager.addSpawnBiome(myForest);
        BiomeManager.addSpawnBiome(myShrubland);

        BiomeManager.addStrongholdBiome(myForest);
        BiomeManager.addStrongholdBiome(myShrubland);
        BiomeManager.addStrongholdBiome(myDesert);
    }

    public static boolean isCold(int id) {
        return false;
    }
}
