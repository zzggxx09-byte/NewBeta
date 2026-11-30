package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenSingleHugeMushroom extends WorldGenerator {

    // 0 = червоний гриб, 1 = коричневий/сірий гриб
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

        // Якщо y вказує на шар снігу або траву/квітку — піднімаємось або беремо блок під ним
        Block ground = world.getBlock(x, y - 1, z);
        if (ground == Blocks.snow_layer) {
            y = y - 1;
            ground = world.getBlock(x, y - 1, z);
        }

        boolean validGround = (ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.mycelium);
        if (!validGround) {
            return false;
        }

        // Прибираємо сніговий шар на місці постановки, щоб не заважав
        if (world.getBlock(x, y, z) == Blocks.snow_layer) {
            world.setBlockToAir(x, y, z);
        }

        // Тимчасово підкладаємо міцелій для стандартного генератора
        world.setBlock(x, y - 1, z, Blocks.mycelium, 0, 2);
        WorldGenBigMushroom bigMushroom = new WorldGenBigMushroom(this.mushroomType);
        boolean placed = bigMushroom.generate(world, rand, x, y, z);
        world.setBlock(x, y - 1, z, ground, 0, 2);

        // Якщо стандартний генератор не зміг поставити червоний гриб через тісне місце — ставимо компактний варіант
        if (!placed && this.mushroomType == 0) {
            placeFallbackRedMushroom(world, x, y, z);
            return true;
        }

        return placed;
    }

    private void placeFallbackRedMushroom(World world, int x, int y, int z) {
        int stemHeight = 3;
        for (int i = 0; i < stemHeight; i++) {
            world.setBlock(x, y + i, z, Blocks.mushroom_stem, 10, 2);
        }

        int capY = y + stemHeight;
        // Середній шар шапки 3x3 без кутів
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    continue;
                }
                world.setBlock(x + dx, capY, z + dz, Blocks.red_mushroom_block, 14, 2);
            }
        }
        // Верхній шар шапки
        world.setBlock(x, capY + 1, z, Blocks.red_mushroom_block, 14, 2);
    }
}
