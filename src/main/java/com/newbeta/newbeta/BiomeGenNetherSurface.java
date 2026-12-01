package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenNetherSurface extends BiomeGenBase {

    public BiomeGenNetherSurface(int id) {
        super(id);
        this.setBiomeName("Nether Patch");
        this.setDisableRain();
        this.temperature = 2.0F;
        this.rainfall = 0.0F;

        this.topBlock = Blocks.netherrack;
        this.fillerBlock = Blocks.netherrack;

        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.flowersPerChunk = -999;
        this.theBiomeDecorator.grassPerChunk = -999;

        this.spawnableMonsterList.clear();
        this.spawnableCreatureList.clear();
        this.spawnableWaterCreatureList.clear();
        this.spawnableCaveCreatureList.clear();

        // Блейзи частіше, гасти рідко
        this.spawnableMonsterList.add(new SpawnListEntry(EntityBlaze.class, 14, 1, 2));
        this.spawnableMonsterList.add(new SpawnListEntry(EntityGhast.class, 2, 1, 1));
    }

    @Override
    public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] meta, int x, int z, double noiseVal) {
        // x і z приходять як координати у світі, тому беремо координати всередині чанка
        int localX = x & 15;
        int localZ = z & 15;
        int height = blocks.length / 256;

        int k = -1;
        int depth = Math.max(2, (int) (noiseVal / 3.0D + 3.0D + rand.nextDouble() * 0.25D));

        for (int y = 255; y >= 0; --y) {
            int index = (localZ * 16 + localX) * height + y;

            if (y <= rand.nextInt(5)) {
                blocks[index] = Blocks.bedrock;
                continue;
            }

            Block current = blocks[index];
            if (current == null || current.getMaterial() == Material.air) {
                k = -1;
            } else if (current == Blocks.stone) {
                if (k == -1) {
                    k = depth;
                    blocks[index] = Blocks.netherrack;
                } else if (k > 0) {
                    --k;
                    blocks[index] = Blocks.netherrack;
                }
            }
        }
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        // chunkX і chunkZ вже в координатах блоків; декоруємо область +8..+23,
        // як і ванільний генератор, щоб не зачіпати непрогенеровані чанки
        int baseX = chunkX + 8;
        int baseZ = chunkZ + 8;

        // 1. Вкраплення редстоун-руди зверху
        for (int i = 0; i < 24; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 1 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                world.setBlock(x, y - 1, z, Blocks.redstone_ore, 0, 2);
            }
        }

        // 2. Стоячі стовбури-"дерева" без крони
        int pillars = 3 + rand.nextInt(4);
        for (int p = 0; p < pillars; p++) {
            int x = baseX + 2 + rand.nextInt(12);
            int z = baseZ + 2 + rand.nextInt(12);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 2 && world.getBlock(x, y - 1, z) == Blocks.netherrack) {
                int height = 4 + rand.nextInt(3);
                for (int dy = 0; dy < height; dy++) {
                    if (world.isAirBlock(x, y + dy, z)) {
                        world.setBlock(x, y + dy, z, Blocks.log, 0, 2);
                    }
                }
            }
        }

        // 3. Лава
        for (int l = 0; l < 6; l++) {
            int x = baseX + 1 + rand.nextInt(14);
            int z = baseZ + 1 + rand.nextInt(14);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 2 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                world.setBlock(x, y - 1, z, Blocks.flowing_lava, 0, 2);
                world.scheduleBlockUpdate(x, y - 1, z, Blocks.flowing_lava, Blocks.flowing_lava.tickRate(world));
            }
        }

        // 4. Вогонь на незераку
        for (int f = 0; f < 16; f++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 1 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                world.setBlock(x, y, z, Blocks.fire, 0, 2);
            }
        }
    }
}
