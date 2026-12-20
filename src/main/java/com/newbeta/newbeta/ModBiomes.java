package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase myForest;
    public static BiomeGenBase myDesert;
    public static BiomeGenBase myShrubland;
    public static BiomeGenBase mySnowyMushroomForest;

    public static int[] LAND_IDS;
    public static int[] RARE_IDS;

    public static void init() {
        myForest = new BiomeGenMyForest(60);
        myDesert = new BiomeGenMyDesert(61);
        myShrubland = new BiomeGenMyShrubland(62);
        mySnowyMushroomForest = new BiomeGenMySnowyMushroomForest(63);

        LAND_IDS = new int[] {
                myForest.biomeID,
                myShrubland.biomeID,
                myDesert.biomeID,
                mySnowyMushroomForest.biomeID
        };

        RARE_IDS = new int[0];

        BiomeDictionary.registerBiomeType(myForest, BiomeDictionary.Type.FOREST);
        BiomeDictionary.registerBiomeType(myDesert, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY, BiomeDictionary.Type.SANDY);
        BiomeDictionary.registerBiomeType(myShrubland, BiomeDictionary.Type.PLAINS, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(
                mySnowyMushroomForest,
                BiomeDictionary.Type.FOREST,
                BiomeDictionary.Type.SNOWY,
                BiomeDictionary.Type.MUSHROOM
        );

        BiomeManager.addSpawnBiome(myForest);
        BiomeManager.addSpawnBiome(myShrubland);

        BiomeManager.addStrongholdBiome(myForest);
        BiomeManager.addStrongholdBiome(myShrubland);
        BiomeManager.addStrongholdBiome(myDesert);
        BiomeManager.addStrongholdBiome(mySnowyMushroomForest);
    }

    public static boolean isCold(int id) {
        return mySnowyMushroomForest != null && id == mySnowyMushroomForest.biomeID;
    }
}
