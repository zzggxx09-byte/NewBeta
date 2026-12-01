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

        // Основа — незерак
        this.topBlock = Blocks.netherrack;
        this.fillerBlock = Blocks.netherrack;

        // Без стандартних дерев, квітів і трави
        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.flowersPerChunk = -999;
        this.theBiomeDecorator.grassPerChunk = -999;

        // Очищаємо мобів і додаємо блейзів та рідкісних гастів
        this.spawnableMonsterList.clear();
        this.spawnableCreatureList.clear();
        this.spawnableWaterCreatureList.clear();
        this.spawnableCaveCreatureList.clear();

        // weight, minGroupCount, maxGroupCount
        this.spawnableMonsterList.add(new SpawnListEntry(EntityBlaze.class, 12, 1, 2));
        this.spawnableMonsterList.add(new SpawnListEntry(EntityGhast.class, 2, 1, 1));
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;

        // 1. Вкраплення редстоун-руди на поверхні
        for (int i = 0; i < 18; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 1 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                world.setBlock(x, y - 1, z, Blocks.redstone_ore, 0, 2);
            }
        }

        // 2. Стоячі стовбури-"дерева" без листя
        int pillars = 2 + rand.nextInt(3);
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

        // 3. Потоки / вкраплення лави
        for (int l = 0; l < 5; l++) {
            int x = baseX + 1 + rand.nextInt(14);
            int z = baseZ + 1 + rand.nextInt(14);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 2 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                world.setBlock(x, y - 1, z, Blocks.flowing_lava, 0, 2);
                world.scheduledUpdatesAreImmediate = false;
                world.scheduleBlockUpdate(x, y - 1, z, Blocks.flowing_lava, Blocks.flowing_lava.tickRate(world));
            }
        }

        // 4. Вогонь поверх незераку
        for (int f = 0; f < 14; f++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y > 1 && world.getBlock(x, y - 1, z) == Blocks.netherrack && world.isAirBlock(x, y, z)) {
                Block below = world.getBlock(x, y - 1, z);
                if (below.getMaterial() != Material.lava) {
                    world.setBlock(x, y, z, Blocks.fire, 0, 2);
                }
            }
        }
    }
  }
