package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenMyForest extends BiomeGenBase {

    // Щільний ліс
    private final int treeAttemptsPerChunk = 16;
    private final int customGrassTriesPerChunk = 22;
    private final int fernTriesPerChunk = 3;

    public BiomeGenMyForest(int id) {
        super(id);

        this.setBiomeName("Forest");
        this.setColor(0x22551C);

        // Вологіший і прохолодніший лісовий клімат
        this.setTemperatureRainfall(0.65F, 0.9F);

        // Більш виражений рельєф лісу
        this.rootHeight = 0.1F;
        this.heightVariation = 0.0F;

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        // Руди та підземна генерація лишаються через super.decorate()
        this.theBiomeDecorator.treesPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 0;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.mushroomsPerChunk = 0;

        // Сухопутні тварини
        this.spawnableCreatureList.clear();
        this.spawnableCreatureList.add(new SpawnListEntry(EntityPig.class, 10, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 5, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityCow.class, 8, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityChicken.class, 10, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntitySheep.class, 12, 2, 4));

        // Водні моби (кальмари)
        this.spawnableWaterCreatureList.clear();
        this.spawnableWaterCreatureList.add(new SpawnListEntry(EntitySquid.class, 10, 2, 4));
    }

    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random random) {
        // 60% папороть, 40% висока трава
        return new WorldGenTallGrass(Blocks.tallgrass, random.nextFloat() < 0.6F ? 2 : 1);
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // 1. Стандартна генерація: руди в печерах, гравій, бруд, глина тощо
        super.decorate(world, random, chunkX, z);

        // 2. Щільний підлісок: трава і папороть (meta 2 = fern)
        spawnGrassAndFerns(world, random, chunkX, z, this.customGrassTriesPerChunk, this.fernTriesPerChunk);

        // 3. Гриби: частіші купки + поодинокі під кронами й у тіні
        spawnMushroomPatches(world, random, chunkX, z, Blocks.brown_mushroom, 0.70F, 0.45F, 2, 6);
        spawnMushroomPatches(world, random, chunkX, z, Blocks.red_mushroom, 0.45F, 0.25F, 1, 4);

        // 4. Рідкі купки квітів, щоб не перебивали лісовий тон
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 0, 0.12F, 0.05F, 1, 3);
        spawnFlowerPatches(world, random, chunkX, z, Blocks.yellow_flower, 0, 0.10F, 0.05F, 1, 3);
        // Синя орхідея (Blue Orchid): meta 1 у Blocks.red_flower
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 1, 0.08F, 0.03F, 1, 2);

        // 5. Щільний прохід дерев (мінімальна дистанція 1 блок, щоб крони змикались)
        spawnDenseTrees(world, random, chunkX, z, this.treeAttemptsPerChunk);
    }

    private void spawnDenseTrees(World world, Random random, int chunkX, int z, int attempts) {
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y <= 1 || y >= 250) continue;
            if (world.getBlock(x, y - 1, zz) != Blocks.grass) continue;
            if (!world.isAirBlock(x, y, zz)) continue;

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

        // Папороть кластерами навколо випадкових точок
        for (int i = 0; i < fernTries; i++) {
            int cx = chunkX + random.nextInt(16) + 8;
            int cz = z + random.nextInt(16) + 8;
            int cluster = 1 + random.nextInt(3);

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
