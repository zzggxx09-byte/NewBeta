package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenBeta extends BiomeGenBase {

    public BiomeGenBeta(int id, String name, int color, float temperature, float rainfall,
                        Block topBlock, Block fillerBlock) {
        super(id);
        this.setBiomeName(name);
        this.setColor(color);
        this.setTemperatureRainfall(temperature, rainfall);
        this.topBlock = topBlock;
        this.fillerBlock = fillerBlock;
    }

    public BiomeGenBeta trees(int perChunk) {
        this.theBiomeDecorator.treesPerChunk = perChunk;
        return this;
    }

    public BiomeGenBeta grass(int perChunk) {
        this.theBiomeDecorator.grassPerChunk = perChunk;
        return this;
    }

    public BiomeGenBeta flowers(int perChunk) {
        this.theBiomeDecorator.flowersPerChunk = perChunk;
        return this;
    }

    public BiomeGenBeta desertPlants(int deadBush, int reeds, int cacti) {
        this.theBiomeDecorator.deadBushPerChunk = deadBush;
        this.theBiomeDecorator.reedsPerChunk = reeds;
        this.theBiomeDecorator.cactiPerChunk = cacti;
        return this;
    }

    public BiomeGenBeta snowy() {
        this.setEnableSnow();
        return this;
    }

    public BiomeGenBeta dry() {
        this.setDisableRain();
        return this;
    }

    public BiomeGenBeta noAnimals() {
        this.spawnableCreatureList.clear();
        return this;
    }
}
