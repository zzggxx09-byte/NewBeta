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

    private final int customTreesPerChunk = 7;
    private final int customGrassTriesPerChunk = 8;

    public BiomeGenMyForest(int id) {
        super(id);

        this.setBiomeName("Forest");
        this.setColor(0x22551C);

        // Клімат ближчий до звичайного лісу (щоб трава і листя не були «чужими»)
        this.setTemperatureRainfall(0.7F, 0.8F);

        this.rootHeight = 0.2F;
        this.heightVariation = 0.25F;

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        // Обнуляємо стандартні поверхневі декорації, щоб не дублювалися з нашими,
        // але залишаємо super.decorate() увімкненим для руд, гравію та підземної генерації.
        this.theBiomeDecorator.treesPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 0;
        this.theBiomeDecorator.flowersPerChunk = 0;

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
        return new WorldGenTallGrass(Blocks.tallgrass, 1);
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // 1. Стандартна генерація: руди в печерах, гравій, бруд, глина тощо
        super.decorate(world, random, chunkX, z);

        // 2. Висока трава
        spawnGrass(world, random, chunkX, z, this.customGrassTriesPerChunk);

        // 3. Квіти: рідкі купки + поодинокі екземпляри
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 0, 0.35F, 1, 5);
        spawnFlowerPatches(world, random, chunkX, z, Blocks.yellow_flower, 0, 0.30F, 1, 4);

        // 4. Свій акуратніший прохід дерев: тільки на траві, без сусідніх стовбурів впритул
        spawnForestTrees(world, random, chunkX, z, this.customTreesPerChunk);
    }

    private void spawnFlowerPatches(World world, Random random, int chunkX, int z,
                                    Block flowerBlock, int meta,
                                    float patchChance, int minCount, int maxCount) {
        // Купки (кластери)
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

        // Рідкі поодинокі квіти
        if (random.nextFloat() < 0.15F) {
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

    private void spawnForestTrees(World world, Random random, int chunkX, int z, int attempts) {
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y <= 1 || y >= 250) continue;
            if (world.getBlock(x, y - 1, zz) != Blocks.grass) continue;
            if (!world.isAirBlock(x, y, zz)) continue;

            // Не ставимо дерево впритул до іншого стовбура поруч
            if (hasNearbyLog(world, x, y, zz, 2)) continue;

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

    private void spawnGrass(World world, Random random, int chunkX, int z, int tries) {
        for (int i = 0; i < tries; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y > 0 && y < 255
                    && world.getBlock(x, y - 1, zz) == Blocks.grass
                    && world.isAirBlock(x, y, zz)) {
                world.setBlock(x, y, zz, Blocks.tallgrass, 1, 2);
            }
        }
    }
}
