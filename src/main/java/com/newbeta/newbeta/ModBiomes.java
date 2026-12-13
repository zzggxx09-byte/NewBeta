package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase myForest;
    public static int[] LAND_IDS;
    public static int[] RARE_IDS;

    public static void init() {
        myForest = new BiomeGenMyForest(60);

        LAND_IDS = new int[] {
            myForest.biomeID
        };

        RARE_IDS = new int[0];

        BiomeDictionary.registerBiomeType(myForest, BiomeDictionary.Type.FOREST);
        BiomeManager.addSpawnBiome(myForest);
        BiomeManager.addStrongholdBiome(myForest);
    }

    public static boolean isCold(int id) {
        return false;
    }
}
