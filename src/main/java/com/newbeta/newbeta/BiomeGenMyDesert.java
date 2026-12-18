package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenMyDesert extends BiomeGenBase {

    private final int deadBushTriesPerChunk = 6;
    private final float cactusChunkChance = 0.45F;
    private final int maxCactusAttemptsPerChunk = 4;

    public BiomeGenMyDesert(int id) {
        super(id);

        this.setBiomeName("Desert");
        this.setColor(0xFA9418);

        // Гарячий сухий клімат без дощу
        this.setDisableRain();
        this.setTemperatureRainfall(2.0F, 0.0F);

        // Профіль рельєфу (за потреби міняй під свій ChunkProvider)
        this.rootHeight = 0.125F;
        this.heightVariation = 0.05F;

        // Піщана поверхня і підшар
        this.topBlock = Blocks.sand;
        this.fillerBlock = Blocks.sand;

        // Вимикаємо ванільні поверхневі декорації, але залишаємо руди через super.decorate()
        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.grassPerChunk = 0;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.mushroomsPerChunk = 0;
        this.theBiomeDecorator.deadBushPerChunk = 0;
        this.theBiomeDecorator.cactiPerChunk = 0;
        this.theBiomeDecorator.reedsPerChunk = 0;

        // У пустелі немає сухопутних тварин
        this.spawnableCreatureList.clear();

        // У воді (оазисах/річках) лишаються кальмари
        this.spawnableWaterCreatureList.clear();
        this.spawnableWaterCreatureList.add(new SpawnListEntry(EntitySquid.class, 10, 2, 4));
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // 1. Стандартна генерація руд, гравію, печерного декору
        super.decorate(world, random, chunkX, z);

        // 2. Сухі кущі (Dead Bush)
        spawnDeadBushes(world, random, chunkX, z, this.deadBushTriesPerChunk);

        // 3. Кактуси висотою 1–3 блоки
        spawnCacti(world, random, chunkX, z);
    }

    private void spawnDeadBushes(World world, Random random, int chunkX, int z, int tries) {
        for (int i = 0; i < tries; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y > 0 && y < 255
                    && world.getBlock(x, y - 1, zz) == Blocks.sand
                    && world.isAirBlock(x, y, zz)) {
                world.setBlock(x, y, zz, Blocks.deadbush, 0, 2);
            }
        }
    }

    private void spawnCacti(World world, Random random, int chunkX, int z) {
        if (random.nextFloat() >= this.cactusChunkChance) {
            return;
        }

        int attempts = 1 + random.nextInt(this.maxCactusAttemptsPerChunk);
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y <= 1 || y >= 250) continue;
            if (world.getBlock(x, y - 1, zz) != Blocks.sand) continue;
            if (!world.isAirBlock(x, y, zz)) continue;

            // Перевіряємо, щоб навколо основи кактуса не було блоків (правило Minecraft 1.7.10)
            if (!canPlaceCactusAt(world, x, y, zz)) continue;

            int height = 1 + random.nextInt(3); // 1–3 блоки
            for (int h = 0; h < height; h++) {
                if (world.isAirBlock(x, y + h, zz) && canPlaceCactusAt(world, x, y + h, zz)) {
                    world.setBlock(x, y + h, zz, Blocks.cactus, 0, 2);
                } else {
                    break;
                }
            }
        }
    }

    private boolean canPlaceCactusAt(World world, int x, int y, int z) {
        return !world.getBlock(x + 1, y, z).getMaterial().isSolid()
                && !world.getBlock(x - 1, y, z).getMaterial().isSolid()
                && !world.getBlock(x, y, z + 1).getMaterial().isSolid()
                && !world.getBlock(x, y, z - 1).getMaterial().isSolid();
    }
}
