package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenSingleHugeMushroom extends WorldGenerator {

    // 0 = червоний гриб (як на картинці), 1 = коричневий
    private final int mushroomType;

    public WorldGenSingleHugeMushroom(int mushroomType) {
        super(false);
        this.mushroomType = mushroomType;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        // Піднімаємося до поверхні, якщо y прийшов низьким
        if (y <= 1) {
            y = world.getTopSolidOrLiquidBlock(x, z);
        }

        Block ground = world.getBlock(x, y - 1, z);
        Block current = world.getBlock(x, y, z);

        // Дозволяємо ставити на траву, землю або підзол; якщо зверху шар снігу — знімаємо його під ніжку
        boolean validGround = (ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.mycelium);
        boolean validSpace = (current.isAir(world, x, y, z) || current == Blocks.snow_layer || current.isReplaceable(world, x, y, z));

        if (!validGround || !validSpace) {
            return false;
        }

        if (current == Blocks.snow_layer) {
            world.setBlockToAir(x, y, z);
        }

        // Тимчасово підставляємо міцелій під ніжку, щоб стандартний WorldGenBigMushroom пройшов свою перевірку ґрунту,
        // а потім повертаємо оригінальний блок землі/трави
        world.setBlock(x, y - 1, z, Blocks.mycelium, 0, 2);
        WorldGenBigMushroom bigMushroom = new WorldGenBigMushroom(this.mushroomType);
        boolean placed = bigMushroom.generate(world, rand, x, y, z);
        world.setBlock(x, y - 1, z, ground, 0, 2);

        return placed;
    }
}
