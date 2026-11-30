package com.newbeta.newbeta;

import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenForest;

public class BiomeGenSnowForestHills extends BiomeGenForest {

    public BiomeGenSnowForestHills(int id) {
        // 0 — тип звичайного лісу (дуби та берези, як у Forest Hills)
        super(id, 0);

        this.setBiomeName("Snow Forest Hills");
        this.setColor(0x60A17B);

        // 1. Робимо пагорби (як у ванільного ForestHills)
        this.setHeight(height_LowHills); // або new Height(0.45F, 0.3F) — точні параметри ванільного ForestHills

        // 2. Холодна температура (< 0.15F) + вологість 0.5F = сніг на землі та снігопад під час негоди
        this.setTemperatureRainfall(0.0F, 0.5F);
        this.setEnableSnow();

        // 3. Як у звичайному лісі, тут можуть спавнитися вовки
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 5, 4, 4));
    }
}
