package com.newbeta.newbeta;

import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenSnowDesert extends BiomeGenBase {

    public BiomeGenSnowDesert(int id) {
        super(id);
        this.setBiomeName("Snow Desert");
        this.setColor(0xDCDCC8);
        this.setTemperatureRainfall(0.0F, 0.0F); // холодно: генератор сам кладе сніг
        this.setHeight(height_LowPlains);
        this.setDisableRain();                   // без опадів, як у пустелі
        this.spawnableCreatureList.clear();
        this.topBlock = Blocks.sand;
        this.fillerBlock = Blocks.sand;
        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.deadBushPerChunk = 2;
        this.theBiomeDecorator.reedsPerChunk = 0;
        this.theBiomeDecorator.cactiPerChunk = 3;
    }
}
