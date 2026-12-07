package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenTaiga;

public class BiomeGenBetaColdTaiga extends BiomeGenTaiga {

    public BiomeGenBetaColdTaiga(int id) {
        super(id, 0);
        this.setBiomeName("Cold Taiga");
        this.setEnableSnow();
        this.setTemperatureRainfall(-0.5F, 0.4F);
    }
}
