package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.ForgeDirection;

// Агресивний вогонь: горить довше, швидше їсть блоки, перестрибує
// і поширюється по траві (трава під вогнем перетворюється на землю)
public class FireHandler {

    // ===== Налаштування =====
    private static final int STEP = 20;               // як часто обробляємо кожен вогонь (тіки)
    private static final int BURN_DIVISOR = 350;      // менше = блоки згоряють швидше
    private static final int JUMPS = 1;               // спроб перестрибнути за крок
    private static final int JUMP_RANGE = 4;          // дальність перестрибування (блоки)
    private static final int JUMP_DIVISOR = 10;       // менше = стрибки вдаються частіше
    private static final int GRASS_FUEL = 70;         // наскільки трава горюча
    private static final double GRASS_TO_DIRT = 0.18; // шанс спалити траву під вогнем за крок
    private static final double LIFETIME = 0.3;       // шанс продовжити життя вогню за крок
    private static final double CHAR_CHANCE = 0.025; // шанс обвуглити колоду за крок (менше = довше)
    private static final int MAX_FIRES = 800;         // ліміт вогнів (проти лагів)
    private static final int SCAN_PER_TICK = 4;       // скільки чанків перевіряємо за тік

    private final Map<Integer, Set<ChunkPosition>> active =
            new HashMap<Integer, Set<ChunkPosition>>();
    private final Map<Integer, Integer> cursor = new HashMap<Integer, Integer>();

    private static final ForgeDirection[] SIDES = {
            ForgeDirection.DOWN, ForgeDirection.UP, ForgeDirection.NORTH,
            ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
    };

    // Колоди майже не горять самі (їх обвуглює наш код), але лишаються опорою для вогню
    public static void setup() {
        Blocks.fire.setFireInfo(Blocks.log, 5, 1);
        Blocks.fire.setFireInfo(Blocks.log2, 5, 1);
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        if (!(event.world instanceof WorldServer)) return;

        WorldServer world = (WorldServer) event.world;
        if (world.provider.isHellWorld) return;
        if (!world.getGameRules().getGameRuleBooleanValue("doFireTick")) return;

        int dim = world.provider.dimensionId;
        Set<ChunkPosition> fires = active.get(dim);
        if (fires == null) {
            fires = new HashSet<ChunkPosition>();
            active.put(dim, fires);
        }

        scan(world, dim, fires);

        long time = world.getTotalWorldTime();
        List<ChunkPosition> added = new ArrayList<ChunkPosition>();

        Iterator<ChunkPosition> it = fires.iterator();
        while (it.hasNext()) {
            ChunkPosition p = it.next();
            if (!world.blockExists(p.chunkPosX, p.chunkPosY, p.chunkPosZ)
                    || world.getBlock(p.chunkPosX, p.chunkPosY, p.chunkPosZ) != Blocks.fire) {
                it.remove();
                continue;
            }
            if ((((time + p.hashCode()) % STEP) + STEP) % STEP != 0) continue;
            burn(world, p, added);
        }
        if (fires.size() < MAX_FIRES) fires.addAll(added);
    }

    // Шукаємо вогонь, запалений ванільною грою (по кілька чанків за тік)
    private void scan(WorldServer world, int dim, Set<ChunkPosition> fires) {
        List chunks = world.theChunkProviderServer.loadedChunks;
        if (chunks.isEmpty()) return;

        int fireId = Block.getIdFromBlock(Blocks.fire);
        int index = cursor.containsKey(dim) ? cursor.get(dim) : 0;

        for (int n = 0; n < SCAN_PER_TICK; n++) {
            index = (index + 1) % chunks.size();
            Chunk chunk = (Chunk) chunks.get(index);

            for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
                if (section == null || section.isEmpty()) continue;
                byte[] lsb = section.getBlockLSBArray();

                for (int i = 0; i < 4096; i++) {
                    if ((lsb[i] & 0xFF) == fireId) {
                        fires.add(new ChunkPosition(
                                (chunk.xPosition << 4) + (i & 15),
                                section.getYLocation() + (i >> 8),
                                (chunk.zPosition << 4) + ((i >> 4) & 15)));
                    }
                }
            }
        }
        cursor.put(dim, index);
    }

    // Один "крок" вогню
    private void burn(WorldServer world, ChunkPosition p, List<ChunkPosition> added) {
        int x = p.chunkPosX, y = p.chunkPosY, z = p.chunkPosZ;
        Random rand = world.rand;

        // Під дощем лишаємо ванільне гасіння
        if (world.isRaining() && world.canLightningStrikeAt(x, y, z)) return;

        int meta = world.getBlockMetadata(x, y, z);
        boolean onGrass = world.getBlock(x, y - 1, z) == Blocks.grass;
        boolean hasFuel = onGrass;
        boolean nextToLog = false;

        // 1. Горіння сусідніх блоків
        for (ForgeDirection dir : SIDES) {
            int nx = x + dir.offsetX, ny = y + dir.offsetY, nz = z + dir.offsetZ;
            if (!world.blockExists(nx, ny, nz)) continue;

            Block block = world.getBlock(nx, ny, nz);

            // Колоди не згоряють, а поволі обвуглюються
            if (block == Blocks.log || block == Blocks.log2) {
                hasFuel = true;
                nextToLog = true;
                if (rand.nextDouble() < CHAR_CHANCE) {
                    world.setBlock(nx, ny, nz, ModBlocks.charredWood);
                }
                continue;
            }

            int flam = flammability(world, block, nx, ny, nz, dir.getOpposite());
            if (flam <= 0) continue;
            hasFuel = true;

            if (rand.nextInt(BURN_DIVISOR) < flam) {
                if (block == Blocks.tnt) {
                    Blocks.tnt.onBlockDestroyedByPlayer(world, nx, ny, nz, 1);
                    world.setBlockToAir(nx, ny, nz);
                } else {
                    ignite(world, nx, ny, nz, Math.min(15, meta + rand.nextInt(5) / 4), added);
                }
            }
        }

        // 2. Вогонь горить довше, поки є чим; на колодах не згасає
        if (nextToLog) {
            if (meta > 1) world.setBlockMetadataWithNotify(x, y, z, 1, 2);
        } else if (hasFuel && meta > 2 && rand.nextDouble() < LIFETIME) {
            world.setBlockMetadataWithNotify(x, y, z, meta - 1, 2);
        }

        // 3. Трава під вогнем стає землею
        if (onGrass && rand.nextDouble() < GRASS_TO_DIRT) {
            world.setBlock(x, y - 1, z, Blocks.dirt);
        }

        // 4. Перестрибування на відстань
        for (int i = 0; i < JUMPS; i++) {
            int dx = rand.nextInt(JUMP_RANGE * 2 + 1) - JUMP_RANGE;
            int dz = rand.nextInt(JUMP_RANGE * 2 + 1) - JUMP_RANGE;
            int dy = rand.nextInt(6) - 1;
            int tx = x + dx, ty = y + dy, tz = z + dz;

            if (!world.blockExists(tx, ty, tz) || !world.isAirBlock(tx, ty, tz)) continue;
            if (world.isRaining() && world.canLightningStrikeAt(tx, ty, tz)) continue;
            if (!Blocks.fire.canPlaceBlockAt(world, tx, ty, tz)) continue;

            int fuel = surroundingFuel(world, tx, ty, tz);
            if (fuel <= 0) continue;

            int dist = Math.max(Math.abs(dx), Math.abs(dz));
            if (rand.nextInt(10 + 8 * dist) < fuel / JUMP_DIVISOR) {
                ignite(world, tx, ty, tz, rand.nextInt(4), added);
            }
        }
    }

    private void ignite(WorldServer world, int x, int y, int z, int meta,
                        List<ChunkPosition> added) {
        world.setBlock(x, y, z, Blocks.fire, meta, 3);
        added.add(new ChunkPosition(x, y, z));
    }

    // Найбільша горючість поруч із порожнім місцем (трава під ним теж паливо)
    private int surroundingFuel(WorldServer world, int x, int y, int z) {
        int best = 0;
        for (ForgeDirection dir : SIDES) {
            int nx = x + dir.offsetX, ny = y + dir.offsetY, nz = z + dir.offsetZ;
            if (!world.blockExists(nx, ny, nz)) continue;

            Block block = world.getBlock(nx, ny, nz);
            int flam = block == Blocks.grass && dir == ForgeDirection.DOWN
                    ? GRASS_FUEL
                    : flammability(world, block, nx, ny, nz, dir.getOpposite());
            best = Math.max(best, flam);
        }
        return best;
    }

    // Горючість блока (ванільна x2, колоди мінімум 20)
    private int flammability(WorldServer world, Block block, int x, int y, int z,
                             ForgeDirection face) {
        int flam = block.getFlammability(world, x, y, z, face) * 2;
        if (block == Blocks.log || block == Blocks.log2) flam = Math.max(flam, 20);
        return flam;
    }
}
