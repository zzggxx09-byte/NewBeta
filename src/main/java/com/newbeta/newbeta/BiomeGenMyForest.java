package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenMyForest extends BiomeGenBase {

    public BiomeGenMyForest(int id) {
        super(id);

        this.setBiomeName("My Forest");
        this.setColor(0x2E6F24);
        this.setTemperatureRainfall(0.75F, 0.85F);

        this.rootHeight = 0.25F;
        this.heightVariation = 0.35F;

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        // Дерева залишаємо ванільні (через стандартний декоратор біому)
        this.theBiomeDecorator.treesPerChunk = 8;

        // Рідша трава (можеш змінити на 1 або 2 під свій смак)
        this.theBiomeDecorator.grassPerChunk = 1;

        // Вимикаємо стандартний набір квітів, щоб не лізли зайві види
        this.theBiomeDecorator.flowersPerChunk = 0;

        // Мирні моби
        this.spawnableCreatureList.clear();
        this.spawnableCreatureList.add(new SpawnListEntry(net.minecraft.entity.passive.EntityWolf.class, 5, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(net.minecraft.entity.passive.EntityPig.class, 4, 2, 4));
    }

    // Звичайна висока трава (метадата 1)
    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random random) {
        return new WorldGenTallGrass(Blocks.tallgrass, 1);
    }

    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x4C9A2A;
    }

    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x3B8220;
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // Спочатку генеруються ванільні дерева, трава тощо
        super.decorate(world, random, chunkX, z);

        // Поодинокі Red Flower (Blocks.red_flower) та Dandelion (Blocks.yellow_flower)
        spawnSingleFlower(world, random, chunkX, z, Blocks.red_flower, 0, 2);
        spawnSingleFlower(world, random, chunkX, z, Blocks.yellow_flower, 0, 2);
    }

    // Ставить поодинокі квіти (по 1 штуці за спробу, без куп)
    private void spawnSingleFlower(World world, Random random, int chunkX, int z,
                                   net.minecraft.block.Block flowerBlock, int meta, int triesPerChunk) {
        for (int i = 0; i < triesPerChunk; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y > 0 && y < 255
                    && world.getBlock(x, y - 1, zz) == Blocks.grass
                    && world.isAirBlock(x, y, zz)
                    && flowerBlock.canBlockStay(world, x, y, zz)) {
                world.setBlock(x, y, zz, flowerBlock, meta, 2);
            }
        }
    }
}
