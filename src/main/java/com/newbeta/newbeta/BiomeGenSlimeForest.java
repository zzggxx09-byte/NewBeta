package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenSlimeForest extends BiomeGenBase {

    // Неонові кольори (змінюйте за смаком)
    private static final int GRASS_COLOR = 0x44FF22;
    private static final int FOLIAGE_COLOR = 0x66FF00;

    public BiomeGenSlimeForest(int id) {
        super(id);
        this.setBiomeName("Slime Forest");
        this.setColor(0x44FF22);
        this.setTemperatureRainfall(0.7F, 0.8F);
        this.setHeight(height_Default);

        // Багато дерев, трава, без квітів
        this.theBiomeDecorator.treesPerChunk = 8;
        this.theBiomeDecorator.grassPerChunk = 4;
        this.theBiomeDecorator.flowersPerChunk = 0;

        // З ворожих мобів тільки слайми
        this.spawnableMonsterList.clear();
        this.spawnableMonsterList.add(new SpawnListEntry(EntitySlime.class, 100, 2, 4));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeGrassColor(int x, int y, int z) {
        return GRASS_COLOR;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeFoliageColor(int x, int y, int z) {
        return FOLIAGE_COLOR;
    }
}
