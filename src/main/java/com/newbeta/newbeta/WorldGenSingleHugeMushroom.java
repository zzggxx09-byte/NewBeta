package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenSingleHugeMushroom extends WorldGenerator {

    // 0 = червоний великий гриб, 1 = коричневий/сірий великий гриб
    private final int mushroomType;

    public WorldGenSingleHugeMushroom(int mushroomType) {
        super(false);
        this.mushroomType = mushroomType;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        if (y <= 1) {
            y = world.getTopSolidOrLiquidBlock(x, z);
        }

        Block ground = world.getBlock(x, y - 1, z);
        if (ground == Blocks.snow_layer) {
            y = y - 1;
            ground = world.getBlock(x, y - 1, z);
        }

        if (ground != Blocks.grass && ground != Blocks.dirt && ground != Blocks.mycelium) {
            return false;
        }

        int stemHeight = 4 + rand.nextInt(2); // 4 або 5 блоків ніжки
        int capBaseY = y + stemHeight - 1;

        if (this.mushroomType == 0) {
            // Перевіряємо місце під ніжку і купольну шапку червоного гриба
            for (int dy = 0; dy <= stemHeight; dy++) {
                if (!canReplace(world, x, y + dy, z)) {
                    return false;
                }
            }

            // Нижній широкий шар шапки (5x5 без 4 кутів)
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    if (!canReplace(world, x + dx, capBaseY, z + dz)) {
                        return false;
                    }
                }
            }

            // Верхній шар шапки (3x3)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (!canReplace(world, x + dx, capBaseY + 1, z + dz)) {
                        return false;
                    }
                }
            }

            // Ставимо ніжку
            for (int i = 0; i < stemHeight; i++) {
                world.setBlock(x, y + i, z, Blocks.red_mushroom_block, 10, 2);
            }

            // Нижній шар шапки
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    // На місці ніжки залишаємо стовбур
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    world.setBlock(x + dx, capBaseY, z + dz, Blocks.red_mushroom_block, 14, 2);
                }
            }

            // Верхній шар шапки (3x3)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    world.setBlock(x + dx, capBaseY + 1, z + dz, Blocks.red_mushroom_block, 14, 2);
                }
            }
        } else {
            // Коричневий/сірий великий гриб
            int brownCapY = y + stemHeight;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    if (!canReplace(world, x + dx, brownCapY, z + dz)) {
                        return false;
                    }
                }
            }

            for (int i = 0; i < stemHeight; i++) {
                world.setBlock(x, y + i, z, Blocks.brown_mushroom_block, 10, 2);
            }

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    world.setBlock(x + dx, brownCapY, z + dz, Blocks.brown_mushroom_block, 14, 2);
                }
            }
        }

        return true;
    }

    private boolean canReplace(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        return b.isAir(world, x, y, z)
                || b == Blocks.snow_layer
                || b == Blocks.tallgrass
                || b == Blocks.double_plant
                || b == Blocks.red_flower
                || b == Blocks.yellow_flower;
    }
}
