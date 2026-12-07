package com.newbeta.newbeta;

import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    // Єдиний рельєф для всіх біомів суші (як у Forest Hills)
    private static final float RELIEF_ROOT = 0.2F;
    private static final float RELIEF_VARIATION = 0.3F;

    // Наші двійники ванільних біомів
    public static BiomeGenBase desert;
    public static BiomeGenBase desertHills;
    public static BiomeGenBase forestHills;
    public static BiomeGenBase icePlains;
    public static BiomeGenBase coldTaiga;

    // Наші власні біоми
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

        desert = new BiomeGenBeta(64, "Desert", 0xFA9418, 2.0F, 0.0F, Blocks.sand, Blocks.sand)
                .trees(-999).desertPlants(2, 50, 10).dry().noAnimals();

        desertHills = new BiomeGenBeta(65, "Desert Hills", 0xD25F12, 2.0F, 0.0F, Blocks.sand, Blocks.sand)
                .trees(-999).desertPlants(2, 50, 8).dry().noAnimals();

        forestHills = new BiomeGenBeta(66, "Forest Hills", 0x22551C, 0.7F, 0.8F, Blocks.grass, Blocks.dirt)
                .trees(10).grass(2);

        icePlains = new BiomeGenBeta(67, "Ice Plains", 0xFFFFFF, 0.0F, 0.5F, Blocks.grass, Blocks.dirt)
                .snowy().grass(1);

        coldTaiga = new BiomeGenBetaColdTaiga(68);

        // Один рельєф для всіх біомів суші
        BiomeGenBase[] land = new BiomeGenBase[] {
                desert, desertHills, forestHills, icePlains, coldTaiga,
                snowDesert, snowForestHills, netherSurface, slimeForest
        };
        for (BiomeGenBase b : land) {
            b.rootHeight = RELIEF_ROOT;
            b.heightVariation = RELIEF_VARIATION;
        }

        LAND_IDS = new int[] {
            desert.biomeID, desertHills.biomeID, forestHills.biomeID,
            icePlains.biomeID, coldTaiga.biomeID,
            snowDesert.biomeID,
            snowForestHills.biomeID
        };

        RARE_IDS = new int[] {
            netherSurface.biomeID,
            slimeForest.biomeID
        };

        BiomeDictionary.registerBiomeType(desert, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(desertHills, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY, BiomeDictionary.Type.HILLS);
        BiomeDictionary.registerBiomeType(forestHills, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS);
        BiomeDictionary.registerBiomeType(icePlains, BiomeDictionary.Type.COLD, BiomeDictionary.Type.SNOWY);
        BiomeDictionary.registerBiomeType(coldTaiga, BiomeDictionary.Type.CONIFEROUS, BiomeDictionary.Type.COLD, BiomeDictionary.Type.SNOWY);
        BiomeDictionary.registerBiomeType(snowDesert, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.COLD, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(snowForestHills, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.COLD);
        BiomeDictionary.registerBiomeType(netherSurface, BiomeDictionary.Type.NETHER, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(slimeForest, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.MAGICAL, BiomeDictionary.Type.LUSH);

        BiomeManager.addBiome(BiomeManager.BiomeType.ICY, new BiomeManager.BiomeEntry(snowForestHills, 10));

        // Місце появи гравця, фортеці та села: ванільні біоми з цих списків більше не існують
        BiomeManager.addSpawnBiome(forestHills);
        BiomeManager.addSpawnBiome(snowForestHills);
        for (BiomeGenBase b : new BiomeGenBase[] { desert, desertHills, forestHills, icePlains, coldTaiga, snowDesert, snowForestHills }) {
            BiomeManager.addStrongholdBiome(b);
        }
        BiomeManager.addVillageBiome(desert, true);
    }

    // Холодні біоми: річки в них замерзлі
    public static boolean isCold(int id) {
        return id == icePlains.biomeID || id == coldTaiga.biomeID
                || id == snowDesert.biomeID || id == snowForestHills.biomeID;
    }
}
