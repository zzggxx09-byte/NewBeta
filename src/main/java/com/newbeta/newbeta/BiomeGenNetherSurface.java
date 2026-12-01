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
        this.spawnableMonsterList.add(new SpawnListEntry(EntityBlaze.class, 20, 1, 3));
        this.spawnableMonsterList.add(new SpawnListEntry(EntityGhast.class, 3, 1, 1));
    }

    private int findSurfaceY(World world, int x, int z) {
        for (int y = 120; y >= 5; y--) {
            Block b = world.getBlock(x, y, z);
            if (b != Blocks.air && b.getMaterial() != Material.air && b.getMaterial() != Material.leaves && b.getMaterial() != Material.wood) {
                return y;
            }
        }
        return -1;
    }

    @Override
    public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] meta, int x, int z, double noiseVal) {
        int depth = Math.max(3, (int) (noiseVal / 3.0D + 3.0D + rand.nextDouble() * 0.25D));
        int k = -1;

        for (int y = 255; y >= 0; --y) {
            int index = (z * 16 + x) * 256 + y;
            if (y <= rand.nextInt(5)) {
                blocks[index] = Blocks.bedrock;
            } else {
                Block current = blocks[index];
                if (current != null && current.getMaterial() != Material.air) {
                    if (current == Blocks.stone || current == Blocks.sand || current == Blocks.sandstone || current == Blocks.grass || current == Blocks.dirt) {
                        if (k == -1) {
                            k = depth;
                            blocks[index] = Blocks.netherrack;
                        } else if (k > 0) {
                            --k;
                            blocks[index] = Blocks.netherrack;
                        }
                    }
                } else {
                    k = -1;
                }
            }
        }
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;

        // Гарантуємо шар незераку на поверхні біому в цьому чанку
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = baseX + dx;
                int wz = baseZ + dz;
                if (world.getBiomeGenForCoords(wx, wz) == this) {
                    int sy = findSurfaceY(world, wx, wz);
                    if (sy > 5) {
                        world.setBlock(wx, sy, wz, Blocks.netherrack, 0, 2);
                        world.setBlock(wx, sy - 1, wz, Blocks.netherrack, 0, 2);
                    }
                }
            }
        }

        // 1. Вкраплення редстоун-руди зверху
        for (int i = 0; i < 32; i++) {
            int wx = baseX + rand.nextInt(16);
            int wz = baseZ + rand.nextInt(16);
            if (world.getBiomeGenForCoords(wx, wz) == this) {
                int sy = findSurfaceY(world, wx, wz);
                if (sy > 5) {
                    world.setBlock(wx, sy, wz, Blocks.redstone_ore, 0, 2);
                }
            }
        }

        // 2. Лавові калюжі / потоки
        for (int l = 0; l < 6; l++) {
            int wx = baseX + 1 + rand.nextInt(14);
            int wz = baseZ + 1 + rand.nextInt(14);
            if (world.getBiomeGenForCoords(wx, wz) == this) {
                int sy = findSurfaceY(world, wx, wz);
                if (sy > 5) {
                    world.setBlock(wx, sy, wz, Blocks.flowing_lava, 0, 2);
                    if (rand.nextBoolean()) {
                        world.setBlock(wx + 1, sy, wz, Blocks.flowing_lava, 0, 2);
                    }
                }
            }
        }

        // 3. Вогонь поверх незераку
        for (int f = 0; f < 22; f++) {
            int wx = baseX + rand.nextInt(16);
            int wz = baseZ + rand.nextInt(16);
            if (world.getBiomeGenForCoords(wx, wz) == this) {
                int sy = findSurfaceY(world, wx, wz);
                Block top = world.getBlock(wx, sy, wz);
                if (sy > 5 && top == Blocks.netherrack && world.isAirBlock(wx, sy + 1, wz)) {
                    world.setBlock(wx, sy + 1, wz, Blocks.fire, 0, 2);
                }
            }
        }

        // 4. Стоячі стовбури-"дерева" без крони
        int pillars = 3 + rand.nextInt(4);
        for (int p = 0; p < pillars; p++) {
            int wx = baseX + 2 + rand.nextInt(12);
            int wz = baseZ + 2 + rand.nextInt(12);
            if (world.getBiomeGenForCoords(wx, wz) == this) {
                int sy = findSurfaceY(world, wx, wz);
                if (sy > 5) {
                    int height = 4 + rand.nextInt(3);
                    for (int dy = 1; dy <= height; dy++) {
                        world.setBlock(wx, sy + dy, wz, Blocks.log, 0, 2);
                    }
                }
            }
        }

        // 5. Спавн блейзів і рідко гаста при генерації чанку
        if (!world.isRemote) {
            int blazes = 1 + rand.nextInt(2);
            for (int b = 0; b < blazes; b++) {
                int wx = baseX + 3 + rand.nextInt(10);
                int wz = baseZ + 3 + rand.nextInt(10);
                if (world.getBiomeGenForCoords(wx, wz) == this) {
                    int sy = findSurfaceY(world, wx, wz);
                    if (sy > 5 && world.isAirBlock(wx, sy + 1, wz) && world.isAirBlock(wx, sy + 2, wz)) {
                        EntityBlaze blaze = new EntityBlaze(world);
                        blaze.setLocationAndAngles(wx + 0.5D, sy + 1.0D, wz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
                        blaze.onSpawnWithEgg(null);
                        world.spawnEntityInWorld(blaze);
                    }
                }
            }

            if (rand.nextInt(6) == 0) {
                int wx = baseX + 4 + rand.nextInt(8);
                int wz = baseZ + 4 + rand.nextInt(8);
                if (world.getBiomeGenForCoords(wx, wz) == this) {
                    int sy = findSurfaceY(world, wx, wz);
                    if (sy > 5) {
                        EntityGhast ghast = new EntityGhast(world);
                        ghast.setLocationAndAngles(wx + 0.5D, sy + 5.0D, wz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
                        ghast.onSpawnWithEgg(null);
                        world.spawnEntityInWorld(ghast);
                    }
                }
            }
        }
    }
}
