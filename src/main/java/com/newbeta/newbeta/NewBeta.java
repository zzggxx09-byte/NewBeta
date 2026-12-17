package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.ForgeDirection;

// Агресивний вогонь з обмеженою зоною пожежі (щоб палив ділянку лісу, а не весь світ)
public class FireHandler {

    // ===== Налаштування території та балансу =====
    private static final int STEP = 20;                // як часто обробляємо кожен вогонь (тіки)
    private static final int BURN_DIVISOR = 400;      // менше = блоки згоряють швидше
    private static final int JUMPS = 1;               // спроб перестрибнути за крок
    private static final int JUMP_RANGE = 3;          // дальність перестрибування (блоки)
    private static final int GRASS_FUEL = 60;         // наскільки трава горюча
    private static final double GRASS_TO_DIRT = 0.10; // шанс спалити траву під вогнем за крок
    private static final double LIFETIME = 0.5;       // шанс продовжити життя вогню за крок
    private static final int MAX_FIRES = 1200;       // загальний ліміт активних вогнів у вимірі
    private static final int MAX_RADIUS = 50;         // радіус зони пожежі від точки старту (~10 чанків по площі/діаметру)
    private static final int MAX_PER_ORIGIN = 900;    // скільки вогнів може породити один осередок пожежі
    private static final int SCAN_PER_TICK = 4;       // скільки чанків перевіряємо за тік

    // Вогонь -> масив {originX, originZ, originId}
    private final Map<Integer, Map<ChunkPosition, int[]>> active =
            new HashMap<Integer, Map<ChunkPosition, int[]>>();
    private final Map<Integer, Integer> cursor = new HashMap<Integer, Integer>();
    private final Map<Integer, Map<Integer, Integer>> originCounts =
            new HashMap<Integer, Map<Integer, Integer>>();
    private int nextOriginId = 1;

    private static final ForgeDirection[] SIDES = {
            ForgeDirection.DOWN, ForgeDirection.UP, ForgeDirection.NORTH,
            ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
    };

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        if (!(event.world instanceof WorldServer)) return;

        WorldServer world = (WorldServer) event.world;
        if (world.provider.isHellWorld) return;
        if (!world.getGameRules().getGameRuleBooleanValue("doFireTick")) return;

        int dim = world.provider.dimensionId;
        Map<ChunkPosition, int[]> fires = active.get(dim);
        if (fires == null) {
            fires = new HashMap<ChunkPosition, int[]>();
            active.put(dim, fires);
        }

        Map<Integer, Integer> counts = originCounts.get(dim);
        if (counts == null) {
            counts = new HashMap<Integer, Integer>();
            originCounts.put(dim, counts);
        }

        scan(world, dim, fires, counts);

        long time = world.getTotalWorldTime();
        Map<ChunkPosition, int[]> added = new HashMap<ChunkPosition, int[]>();

        Iterator> it = fires.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ChunkPosition, int[]> entry = it.next();
            ChunkPosition p = entry.getKey();
            if (!world.blockExists(p.chunkPosX, p.chunkPosY, p.chunkPosZ)
                    || world.getBlock(p.chunkPosX, p.chunkPosY, p.chunkPosZ) != Blocks.fire) {
                decrementOrigin(counts, entry.getValue()[2]);
                it.remove();
                continue;
            }
            if ((((time + p.hashCode()) % STEP) + STEP) % STEP != 0) continue;
            burn(world, p, entry.getValue(), counts, added);
        }

        for (Map.Entry<ChunkPosition, int[]> e : added.entrySet()) {
            if (fires.size() >= MAX_FIRES) break;
            if (!fires.containsKey(e.getKey())) {
                int[] metaOrigin = e.getValue();
                int currentForOrigin = counts.getOrDefault(metaOrigin[2], 0);
                if (currentForOrigin < MAX_PER_ORIGIN) {
                    fires.put(e.getKey(), metaOrigin);
                    counts.put(metaOrigin[2], currentForOrigin + 1);
                }
            }
        }
    }

    private void decrementOrigin(Map<Integer, Integer> counts, int originId) {
        Integer c = counts.get(originId);
        if (c != null) {
            if (c <= 1) counts.remove(originId);
            else counts.put(originId, c - 1);
        }
    }

    // Чи в межах дозволеної зони пожежі від початкової точки {originX, originZ}
    private static boolean inRange(int[] origin, int x, int z) {
        long dx = x - origin[0];
        long dz = z - origin[1];
        return dx * dx + dz * dz <= (long) MAX_RADIUS * MAX_RADIUS;
    }

    // Шукаємо найближчий відомий осередок пожежі, щоб не створювати зайві "нові" зони на краю
    private int[] findOrCreateOrigin(Map<ChunkPosition, int[]> fires, ChunkPosition p) {
        int bestDistSq = Integer.MAX_VALUE;
        int[] bestOrigin = null;

        for (Map.Entry<ChunkPosition, int[]> entry : fires.entrySet()) {
            ChunkPosition existing = entry.getKey();
            int dx = existing.chunkPosX - p.chunkPosX;
            int dz = existing.chunkPosZ - p.chunkPosZ;
            int dy = existing.chunkPosY - p.chunkPosY;
            if (Math.abs(dx) <= 10 && Math.abs(dz) <= 10 && Math.abs(dy) <= 8) {
                int distSq = dx * dx + dy * dy + dz * dz;
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestOrigin = entry.getValue();
                }
            }
        }

        if (bestOrigin != null) {
            return bestOrigin;
        }
        return new int[] { p.chunkPosX, p.chunkPosZ, nextOriginId++ };
    }

    private void scan(WorldServer world, int dim, Map<ChunkPosition, int[]> fires,
                      Map<Integer, Integer> counts) {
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
                        ChunkPosition pos = new ChunkPosition(
                                (chunk.xPosition << 4) + (i & 15),
                                section.getYLocation() + (i >> 8),
                                (chunk.zPosition << 4) + ((i >> 4) & 15));
                        if (!fires.containsKey(pos)) {
                            int[] origin = findOrCreateOrigin(fires, pos);
                            fires.put(pos, origin);
                            counts.put(origin[2], counts.getOrDefault(origin[2], 0) + 1);
                        }
                    }
                }
            }
        }
        cursor.put(dim, index);
    }

    private void burn(WorldServer world, ChunkPosition p, int[] origin,
                      Map<Integer, Integer> counts, Map<ChunkPosition, int[]> added) {
        int x = p.chunkPosX, y = p.chunkPosY, z = p.chunkPosZ;
        Random rand = world.rand;

        // За межами радіуса пожежі вогонь гасне
        if (!inRange(origin, x, z)) {
            world.setBlockToAir(x, y, z);
            return;
        }

        // Якщо цей осередок вичерпав ліміт поширення — даємо вогню згасати замість нескінченного росту
        boolean exhausted = counts.getOrDefault(origin[2], 0) >= MAX_PER_ORIGIN;

        if (world.isRaining() && world.canLightningStrikeAt(x, y, z)) return;

        int meta = world.getBlockMetadata(x, y, z);
        boolean onGrass = world.getBlock(x, y - 1, z) == Blocks.grass;
        boolean hasFuel = onGrass;

        if (!exhausted) {
            // 1. Горіння сусідніх блоків
            for (ForgeDirection dir : SIDES) {
                int nx = x + dir.offsetX, ny = y + dir.offsetY, nz = z + dir.offsetZ;
                if (!world.blockExists(nx, ny, nz)) continue;

                Block block = world.getBlock(nx, ny, nz);
                int flam = flammability(world, block, nx, ny, nz, dir.getOpposite());
                if (flam <= 0) continue;
                hasFuel = true;

                if (rand.nextInt(BURN_DIVISOR) < flam) {
                    if (block == Blocks.tnt) {
                        Blocks.tnt.onBlockDestroyedByPlayer(world, nx, ny, nz, 1);
                        world.setBlockToAir(nx, ny, nz);
                    } else {
                        ignite(world, nx, ny, nz, Math.min(15, meta + rand.nextInt(5) / 4), origin, added);
                    }
                }
            }
        }

        // 2. Коли ліміт осередку вичерпано — не продовжуємо життя вогню, щоб він швидко догорів
        if (!exhausted && hasFuel && meta > 2 && rand.nextDouble() < LIFETIME) {
            world.setBlockMetadataWithNotify(x, y, z, meta - 1, 2);
        }

        // 3. Трава під вогнем стає землею
        if (onGrass && rand.nextDouble() < GRASS_TO_DIRT) {
            world.setBlock(x, y - 1, z, Blocks.dirt);
        }

        // 4. Перестрибування на відстань (теж лише доки осередок не вичерпався)
        if (!exhausted) {
            for (int i = 0; i < JUMPS; i++) {
                int dx = rand.nextInt(JUMP_RANGE * 2 + 1) - JUMP_RANGE;
                int dz = rand.nextInt(JUMP_RANGE * 2 + 1) - JUMP_RANGE;
                int dy = rand.nextInt(6) - 1;
                int tx = x + dx, ty = y + dy, tz = z + dz;

                if (!inRange(origin, tx, tz)) continue;
                if (!world.blockExists(tx, ty, tz) || !world.isAirBlock(tx, ty, tz)) continue;
                if (world.isRaining() && world.canLightningStrikeAt(tx, ty, tz)) continue;
                if (!Blocks.fire.canPlaceBlockAt(world, tx, ty, tz)) continue;

                int fuel = surroundingFuel(world, tx, ty, tz);
                if (fuel <= 0) continue;

                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (rand.nextInt(10 + 8 * dist) < fuel / 4) {
                    ignite(world, tx, ty, tz, rand.nextInt(4), origin, added);
                }
            }
        }
    }

    private void ignite(WorldServer world, int x, int y, int z, int meta,
                        int[] origin, Map<ChunkPosition, int[]> added) {
        if (!inRange(origin, x, z)) return;
        world.setBlock(x, y, z, Blocks.fire, meta, 3);
        added.put(new ChunkPosition(x, y, z), origin);
    }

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

    private int flammability(WorldServer world, Block block, int x, int y, int z,
                             ForgeDirection face) {
        int flam = block.getFlammability(world, x, y, z, face) * 2;
        if (block == Blocks.log || block == Blocks.log2) flam = Math.max(flam, 20);
        return flam;
    }
}
