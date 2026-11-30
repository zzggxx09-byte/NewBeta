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

        boolean validGround = (ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.mycelium);
        if (!validGround) {
            return false;
        }

        if (world.getBlock(x, y, z) == Blocks.snow_layer) {
            world.setBlockToAir(x, y, z);
        }

        // Перевіряємо, чи вистачить висоти над грибом
        int stemHeight = 3 + rand.nextInt(2); // 3 або 4 блоки ніжки
        for (int dy = 1; dy <= stemHeight + 2; dy++) {
            Block above = world.getBlock(x, y + dy, z);
            if (!above.isAir(world, x, y + dy, z) && !above.isLeaves(world, x, y + dy, z) && above != Blocks.snow_layer) {
                return false;
            }
        }

        // У 1.7.10 ніжка — це той самий блок гриба з метадатою 10
        Block stemBlock = (this.mushroomType == 0) ? Blocks.red_mushroom_block : Blocks.brown_mushroom_block;
        for (int i = 0; i < stemHeight; i++) {
            world.setBlock(x, y + i, z, stemBlock, 10, 2);
        }

        int capY = y + stemHeight;

        if (this.mushroomType == 0) {
            // Червоний гриб з об'ємною шапкою
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        continue;
                    }
                    world.setBlock(x + dx, capY, z + dz, Blocks.red_mushroom_block, 14, 2);
                }
            }
            world.setBlock(x, capY + 1, z, Blocks.red_mushroom_block, 14, 2);
        } else {
            // Коричневий/сірий гриб з ширшою пласкою шапкою
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    world.setBlock(x + dx, capY, z + dz, Blocks.brown_mushroom_block, 14, 2);
                }
            }
        }

        return true;
    }
    }
