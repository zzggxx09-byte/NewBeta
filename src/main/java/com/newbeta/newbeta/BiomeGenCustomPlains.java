package com.newbeta.newbeta;

import net.minecraft.world.biome.BiomeGenPlains;

public class BiomeGenCustomPlains extends BiomeGenPlains {

    public BiomeGenCustomPlains(int id) {
        super(id);
        this.setBiomeName("Rolling Plains");
        this.setColor(0x8DB360);

        // Помірний клімат, як у звичайних рівнин
        this.setTemperatureRainfall(0.8F, 0.4F);

        // Трохи більше пагорбів:
        // Ванільні рівнини мають Height(0.1F, 0.2F).
        // Height(0.25F, 0.35F) дасть м'які, помітні пагорби без скелястих обривів.
        this.setHeight(new Height(0.25F, 0.35F));

        // Повністю прибираємо дерева (навіть рідкісні поодинокі дуби)
        this.theBiomeDecorator.treesPerChunk = -999;

        // Менше високої трави (у ванільних рівнинах стоїть 10)
        this.theBiomeDecorator.grassPerChunk = 2;
        this.theBiomeDecorator.flowersPerChunk = 1;
    }
}
