package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenMySnowyMushroomForest extends BiomeGenBase {

    // Щільний ліс із переважанням простої трави
    private final int treeAttemptsPerChunk = 14;
    private final int customGrassTriesPerChunk = 28;
    private final int fernTriesPerChunk = 1;

    public BiomeGenMySnowyMushroomForest(int id) {
        super(id);

        this.setBiomeName("Snowy Mushroom Forest");
        this.setColor(0x5E8C7A);

        // Сніжний клімат (температура менше 0.15F -> сніг замість дощу)
        this.setTemperatureRainfall(0.05F, 0.8F);
        this.setEnableSnow();

        this.rootHeight = 0.1F;
        this.heightVariation = 0.0F;

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        // Руди та підземна генерація лишаються через super.decorate()
        this.theBiomeDecorator.treesPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 0;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.mushroomsPerChunk = 0;

        // Сухопутні моби: переважно Mooshroom (і трохи вовків)
        this.spawnableCreatureList.clear();
        this.spawnableCreatureList.add(new SpawnListEntry(EntityMooshroom.class, 16, 3, 6));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 2, 1, 2));

        // Водні моби
        this.spawnableWaterCreatureList.clear();
        this.spawnableWaterCreatureList.add(new SpawnListEntry(EntitySquid.class, 10, 2, 4));
    }

    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random random) {
        // Переважно проста трава (meta 1), зрідка папороть (meta 2)
        return new WorldGenTallGrass(Blocks.tallgrass, random.nextFloat() < 0.85F ? 1 : 2);
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // 1. Стандартна генерація: руди, гравій, глина тощо
        super.decorate(world, random, chunkX, z);

        // 2. Звичайна трава (і трохи папороті)
        spawnGrassAndFerns(world, random, chunkX, z, this.customGrassTriesPerChunk, this.fernTriesPerChunk);

        // 3. Гриби
        spawnMushroomPatches(world, random, chunkX, z, Blocks.brown_mushroom, 0.65F, 0.35F, 2, 5);
        spawnMushroomPatches(world, random, chunkX, z, Blocks.red_mushroom, 0.55F, 0.30F, 2, 5);

        // 4. Багато Blue Orchid (meta 1) + рідкі інші квіти
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 1, 0.85F, 0.55F, 4, 10);
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 0, 0.06F, 0.02F, 1, 2);
        spawnFlowerPatches(world, random, chunkX, z, Blocks.yellow_flower, 0, 0.06F, 0.02F, 1, 2);

        // 5. Дерева
        spawnDenseTrees(world, random, chunkX, z, this.treeAttemptsPerChunk);

        // 6. Сніговий покрив на відкритих ділянках
        spawnSnowLayer(world, random, chunkX, z);
    }

    private void spawnSnowLayer(World world, Random random, int chunkX, int z) {
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = chunkX + dx + 8;
                int zz = z + dz + 8;
                int y = world.getHeightValue(x, zz);

                if (y <= 1 || y >= 254) continue;
                if (world.getBlock(x, y - 1, zz) == Blocks.grass && world.isAirBlock(x, y, zz)) {
                    if (world.canBlockSeeTheSky(x, y, zz) && random.nextFloat() < 0.75F) {
                        world.setBlock(x, y, zz, Blocks.snow_layer, 0, 2);
                    }
                }
            }
        }
    }

    private void spawnDenseTrees(World world, Random random, int chunkX, int z, int attempts) {
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y <= 1 || y >= 250) continue;
            Block ground = world.getBlock(x, y - 1, zz);
            if (ground != Blocks.grass && ground != Blocks.snow_layer) continue;
            if (ground == Blocks.snow_layer) {
                y--;
                if (world.getBlock(x, y - 1, zz) != Blocks.grass) continue;
            }
            if (!world.isAirBlock(x, y, zz) && world.getBlock(x, y, zz) != Blocks.snow_layer) continue;
            if (hasNearbyLog(world, x, y, zz, 1)) continue;

            WorldGenerator treeGen = this.func_150567_a(random);
            treeGen.setScale(1.0D, 1.0D, 1.0D);
            treeGen.generate(world, random, x, y, zz);
        }
    }

    private boolean hasNearbyLog(World world, int x, int y, int z, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) continue;
                int topY = world.getHeightValue(x + dx, z + dz);
                for (int dy = -1; dy <= 2; dy++) {
                    Block b = world.getBlock(x + dx, topY + dy, z + dz);
                    if (b == Blocks.log || b == Blocks.log2) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void spawnGrassAndFerns(World world, Random random, int chunkX, int z,
                                     int grassTries, int fernTries) {
        for (int i = 0; i < grassTries; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y > 0 && y < 255
                    && world.getBlock(x, y - 1, zz) == Blocks.grass
                    && world.isAirBlock(x, y, zz)) {
                world.setBlock(x, y, zz, Blocks.tallgrass, 1, 2);
            }
        }

        for (int i = 0; i < fernTries; i++) {
            int cx = chunkX + random.nextInt(16) + 8;
            int cz = z + random.nextInt(16) + 8;
            int cluster = 1 + random.nextInt(2);

            for (int c = 0; c < cluster; c++) {
                int x = cx + random.nextInt(3) - 1;
                int zz = cz + random.nextInt(3) - 1;
                int y = world.getHeightValue(x, zz);

                if (y > 0 && y < 255
                        && world.getBlock(x, y - 1, zz) == Blocks.grass
                        && world.isAirBlock(x, y, zz)) {
                    world.setBlock(x, y, zz, Blocks.tallgrass, 2, 2);
                }
            }
        }
    }

    private void spawnMushroomPatches(World world, Random random, int chunkX, int z,
                                      Block mushroomBlock, float patchChance, float singleChance,
                                      int minCount, int maxCount) {
        if (random.nextFloat() < patchChance) {
            int centerX = chunkX + random.nextInt(16) + 8;
            int centerZ = z + random.nextInt(16) + 8;
            int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));

            for (int i = 0; i < count; i++) {
                int x = centerX + random.nextInt(5) - 2;
                int zz = centerZ + random.nextInt(5) - 2;
                int y = world.getHeightValue(x, zz);

                if (y > 0 && y < 255
                        && world.isAirBlock(x, y, zz)
                        && mushroomBlock.canBlockStay(world, x, y, zz)) {
                    world.setBlock(x, y, zz, mushroomBlock, 0, 2);
                }
            }
        }

        if (random.nextFloat() < singleChance) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y > 0 && y < 255
                    && world.isAirBlock(x, y, zz)
                    && mushroomBlock.canBlockStay(world, x, y, zz)) {
                world.setBlock(x, y, zz, mushroomBlock, 0, 2);
            }
        }
    }

    private void spawnFlowerPatches(World world, Random random, int chunkX, int z,
                                    Block flowerBlock, int meta,
                                    float patchChance, float singleChance,
                                    int minCount, int maxCount) {
        if (random.nextFloat() < patchChance) {
            int centerX = chunkX + random.nextInt(16) + 8;
            int centerZ = z + random.nextInt(16) + 8;
            int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));

            for (int i = 0; i < count; i++) {
                int x = centerX + random.nextInt(5) - 2;
                int zz = centerZ + random.nextInt(5) - 2;
                int y = world.getHeightValue(x, zz);

                if (y > 0 && y < 255
                        && world.getBlock(x, y - 1, zz) == Blocks.grass
                        && world.isAirBlock(x, y, zz)
                        && flowerBlock.canBlockStay(world, x, y, zz)) {
                    world.setBlock(x, y, zz, flowerBlock, meta, 2);
                }
            }
        }

        if (random.nextFloat() < singleChance) {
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
