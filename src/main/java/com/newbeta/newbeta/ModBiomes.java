package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

public class ModBiomes {

    public static BiomeGenBase snowDesert;
    public static BiomeGenBase snowForestHills; // 1. Поле для нового біома

    // Біоми суші: desert, desert hills, forest hills, plains, swampland,
    // extreme hills, extreme hills+, extreme hills+ M, ice plains,
    // cold taiga hills, taiga hills, snow desert, snow forest hills
    public static int[] LAND_IDS;

    public static void init() {
        snowDesert = new BiomeGenSnowDesert(60);
        snowForestHills = new BiomeGenSnowForestHills(61); // 2. Створюємо з вільним ID (61)

        // 3. Додаємо до списку біомів суші твого генератора
        LAND_IDS = new int[] { 
            2, 17, 18, 1, 6, 3, 34, 162, 12, 31, 19, 
            snowDesert.biomeID, 
            snowForestHills.biomeID 
        };

        // 4. Реєстрація у Forge (для стандартної генерації та сумісності з іншими модами)
        BiomeDictionary.registerBiomeType(snowDesert, BiomeDictionary.Type.SANDY, BiomeDictionary.Type.COLD, BiomeDictionary.Type.DRY);
        BiomeDictionary.registerBiomeType(snowForestHills, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.COLD);

        BiomeManager.addBiome(BiomeManager.BiomeType.ICY, new BiomeManager.BiomeEntry(snowForestHills, 10));
    }

    // Холодні біоми: річки в них замерзлі
    public static boolean isCold(int id) {
        return id == 12 || id == 31 || id == snowDesert.biomeID || id == snowForestHills.biomeID; // 5. Додаємо сюди, щоб річки теж замерзали
    }
}
