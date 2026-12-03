package com.gps3d.client.worldmap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.nio.file.Path;

public class WorldMapCache {

    private static final int MAX_BLOCKS = 500000;

    private static final int MAX_UNKNOWN = 50000;

    private static final long TTL = 10000;

    private static final long UNKNOWN_TTL = 5000;

    private static final int UNKNOWN_COLOR =
        0xFF151A20;

    private static final WorldMapCache INSTANCE =
        new WorldMapCache();

    private final WorldMapScanner scanner =
        new WorldMapScanner();

    private final WorldMapRegionManager regionManager =
        WorldMapRegionManager.getInstance();

    private ClientWorld activeWorld;

    private Path activeDirectory;

    private record TerrainCell(
        int color,
        int height,
        long updatedAt
    ) {}

    private final Map<Long, TerrainCell> cache =
        new LinkedHashMap<>(1024, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                Map.Entry<Long, TerrainCell> eldest
            ) {
                return size() > MAX_BLOCKS;
            }
        };

    private final Map<Long, Long> unknownCache =
        new LinkedHashMap<>(1024, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                Map.Entry<Long, Long> eldest
            ) {
                return size() > MAX_UNKNOWN;
            }
        };

    public static WorldMapCache getInstance() {
        return INSTANCE;
    }

    private long getKey(int x, int z) {

        return ((long) x << 32)
            | (z & 0xFFFFFFFFL);
    }

    public void updateWorld() {

        ClientWorld world =
            MinecraftClient.getInstance().world;

        Path directory =
            WorldMapIdentity.getStorageDirectory();

        if (world != activeWorld ||
            !Objects.equals(directory, activeDirectory)) {

            cache.clear();
            unknownCache.clear();

            activeWorld = world;
            activeDirectory = directory;
        }

        regionManager.updateWorld();
    }

    private TerrainCell getCell(int x, int z) {

        if (MinecraftClient.getInstance().world
            != activeWorld) {

            updateWorld();
        }

        if (activeWorld == null) return null;

        if (Math.abs((long) x) >= 30000000L ||
            Math.abs((long) z) >= 30000000L) {

            return null;
        }

        long key = getKey(x, z);

        long now = System.currentTimeMillis();

        TerrainCell cached = cache.get(key);

        boolean loaded = activeWorld
            .getChunkManager()
            .isChunkLoaded(x >> 4, z >> 4);

        if (cached != null) {

            if (!loaded ||
                now - cached.updatedAt() < TTL) {

                return cached;
            }
        }

        if (loaded) {

            unknownCache.remove(key);

            int height = scanner.getSurfaceY(x, z);

            if (height != Integer.MIN_VALUE) {

                int color =
                    scanner.getTerrainColor(
                        x, z, height
                    );

                TerrainCell cell = new TerrainCell(
                    color, height, now
                );

                cache.put(key, cell);

                if (activeDirectory != null) {

                    regionManager.put(
                        x, z, color, height
                    );
                }

                return cell;
            }
        }

        if (cached != null) return cached;

        Long unknownSince = unknownCache.get(key);

        if (!loaded && unknownSince != null) {

            if (now - unknownSince < UNKNOWN_TTL) {
                return null;
            }

            unknownCache.remove(key);
        }

        if (activeDirectory != null) {

            WorldMapStorage.Cell stored =
                regionManager.get(x, z);

            if (stored != null) {

                TerrainCell cell = new TerrainCell(
                    stored.color(),
                    stored.height(),
                    0
                );

                cache.put(key, cell);

                unknownCache.remove(key);

                return cell;
            }
        }

        if (!loaded) {
            unknownCache.put(key, now);
        }

        return null;
    }

    public int getTerrainColor(int x, int z) {

        TerrainCell cell = getCell(x, z);

        return cell == null
            ? UNKNOWN_COLOR
            : cell.color();
    }

    public int getSurfaceY(int x, int z) {

        TerrainCell cell = getCell(x, z);

        return cell == null
            ? Integer.MIN_VALUE
            : cell.height();
    }

    public int getCachedBlocks() {
        return cache.size();
    }

    public int getUnknownBlocks() {
        return unknownCache.size();
    }

    public void save() {
        regionManager.flush();
    }

    public void clear() {

        save();

        cache.clear();
        unknownCache.clear();
    }
}
