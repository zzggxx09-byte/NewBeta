package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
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
import net.minecraft.world.gen.feature.WorldGenerator;


public class BiomeGenMyShrubland extends BiomeGenBase {

    // Дуже рідкі поодинокі дерева (як у старому Shrubland / Savanna)
    private final float treeChunkChance = 0.12F;
    private final int maxTreesPerChunk = 1;

    // Майже без високої трави, щоб тримати вайб Beta 1.7.3 Shrubland
    private final int customGrassTriesPerChunk = 1;

    // Рідкі невеликі ділянки родючої землі
    private final float fertilePatchChunkChance = 0.08F;

    public BiomeGenMyShrubland(int id) {
        super(id);

        this.setBiomeName("Shrubland");
        this.setColor(0x9E9B4C);

        // Клімат ближче до помірного сухого переходу (між лісом і саваною)
        this.setTemperatureRainfall(0.75F, 0.25F);

        // Переважно плоский рельєф
        this.rootHeight = 0.125F;
        this.heightVariation = 0.05F;

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        // Руди та підземна генерація залишаються через super.decorate()
        this.theBiomeDecorator.treesPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 0;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.mushroomsPerChunk = 0;

        // Сухопутні тварини
        this.spawnableCreatureList.clear();
        this.spawnableCreatureList.add(new SpawnListEntry(EntityPig.class, 10, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 3, 2, 3));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityCow.class, 8, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityChicken.class, 10, 2, 4));
        this.spawnableCreatureList.add(new SpawnListEntry(EntitySheep.class, 12, 2, 4));

        // Водні моби (кальмари)
        this.spawnableWaterCreatureList.clear();
        this.spawnableWaterCreatureList.add(new SpawnListEntry(EntitySquid.class, 10, 2, 4));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x9E9B4C; // тьмяний жовтувато-оливковий під старий Shrubland
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x8B8A42;
    }

    @Override
    public void decorate(World world, Random random, int chunkX, int z) {
        // 1. Стандартна генерація: руди в печерах, гравій, бруд, глина тощо
        super.decorate(world, random, chunkX, z);

        // 2. Мінімум високої трави
        spawnGrass(world, random, chunkX, z, this.customGrassTriesPerChunk);

        // 3. Дуже рідкі купки квітів
        spawnFlowerPatches(world, random, chunkX, z, Blocks.red_flower, 0, 0.06F, 1, 3);
        spawnFlowerPatches(world, random, chunkX, z, Blocks.yellow_flower, 0, 0.08F, 1, 3);

        // 4. Рідкі невеликі ділянки родючої землі
        spawnFertilePatches(world, random, chunkX, z);

        // 5. Поодинокі дерева з великим відступом
        spawnSparseTrees(world, random, chunkX, z);
    }

    private void spawnFertilePatches(World world, Random random, int chunkX, int z) {
        if (random.nextFloat() >= this.fertilePatchChunkChance) {
            return;
        }

        int centerX = chunkX + random.nextInt(16) + 8;
        int centerZ = z + random.nextInt(16) + 8;
        int radius = 2 + random.nextInt(2); // 2 або 3 блоки радіусу
        int radiusSq = radius * radius;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > radiusSq + random.nextInt(2)) {
                    continue;
                }

                int x = centerX + dx;
                int zz = centerZ + dz;
                int y = world.getHeightValue(x, zz) - 1;

                if (y <= 2 || y >= 254) continue;
                if (world.getBlock(x, y, zz) != Blocks.grass) continue;

                // Верхній шар — Fertile Grass
                world.setBlock(x, y, zz, ModBlocks.fertileGrass, 0, 2);

                // Під ним — 1–2 шари Fertile Dirt
                int depth = 1 + random.nextInt(2);
                for (int d = 1; d <= depth; d++) {
                    Block below = world.getBlock(x, y - d, zz);
                    if (below == Blocks.dirt || below == Blocks.grass) {
                        world.setBlock(x, y - d, zz, ModBlocks.fertileDirt, 0, 2);
                    }
                }
            }
        }
    }

    private void spawnSparseTrees(World world, Random random, int chunkX, int z) {
        if (random.nextFloat() >= this.treeChunkChance) {
            return;
        }

        int attempts = 1 + random.nextInt(this.maxTreesPerChunk);
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16) + 8;
            int zz = z + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, zz);

            if (y <= 1 || y >= 250) continue;
            if (world.getBlock(x, y - 1, zz) != Blocks.grass) continue;
            if (!world.isAirBlock(x, y, zz)) continue;
            if (hasNearbyLog(world, x, y, zz, 7)) continue;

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

    private void spawnFlowerPatches(World world, Random random, int chunkX, int z,
                                    Block flowerBlock, int meta,
                                    float patchChance, int minCount, int maxCount) {
        if (random.nextFloat() >= patchChance) {
            return;
        }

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
}
