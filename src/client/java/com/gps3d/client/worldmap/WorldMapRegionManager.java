package com.gps3d.client.worldmap;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorldMapRegionManager {

    private static final Logger LOGGER =
        LoggerFactory.getLogger("GPS3D-Map");

    private static final int MAX_REGIONS = 16;

    private static final int MAX_FAILED_REGIONS = 256;

    private static final long RETRY_INTERVAL = 30000;

    private static final WorldMapRegionManager INSTANCE =
        new WorldMapRegionManager();

    private record Region(int x, int z) {}

    private final Map<Region,
        Map<Long, WorldMapStorage.Cell>> regions =
            new LinkedHashMap<>(16, 0.75f, true);

    private final Set<Region> dirty =
        new LinkedHashSet<>();

    private final Map<Region, Long> failedRegions =
        new LinkedHashMap<>(16, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                Map.Entry<Region, Long> eldest
            ) {
                return size() > MAX_FAILED_REGIONS;
            }
        };

    private Path activeDirectory;

    private WorldMapStorage storage;

    public static WorldMapRegionManager getInstance() {
        return INSTANCE;
    }

    public void updateWorld() {

        Path directory =
            WorldMapIdentity.getStorageDirectory();

        if (Objects.equals(
            directory, activeDirectory
        )) {
            return;
        }

        flush();

        if (!dirty.isEmpty()) {
            return;
        }

        regions.clear();
        failedRegions.clear();

        activeDirectory = directory;

        storage = directory == null
            ? null
            : new WorldMapStorage(directory);
    }

    private boolean isStorageReady() {

        return storage != null &&
            Objects.equals(
                activeDirectory,
                WorldMapIdentity.getStorageDirectory()
            );
    }

    private Region getRegion(int x, int z) {

        return new Region(
            Math.floorDiv(x, 256),
            Math.floorDiv(z, 256)
        );
    }

    private Map<Long, WorldMapStorage.Cell>
        loadRegion(Region region) {

        if (!isStorageReady()) return null;

        var cells = regions.get(region);

        if (cells != null) return cells;

        long now = System.currentTimeMillis();

        Long failedAt = failedRegions.get(region);

        if (failedAt != null &&
            now - failedAt < RETRY_INTERVAL) {

            return null;
        }

        if (!makeSpace()) {
            return null;
        }

        try {

            cells = storage.loadRegion(
                region.x(), region.z()
            );

            regions.put(region, cells);

            failedRegions.remove(region);

            return cells;

        } catch (IOException e) {

            failedRegions.put(region, now);

            LOGGER.warn(
                "No se pudo cargar la region {}",
                region, e
            );

            return null;
        }
    }

    public WorldMapStorage.Cell get(
        int x, int z
    ) {

        var cells = loadRegion(getRegion(x, z));

        if (cells == null) return null;

        return cells.get(storage.getKey(x, z));
    }

    public void put(
        int x, int z,
        int color, int height
    ) {

        Region region = getRegion(x, z);

        var cells = loadRegion(region);

        if (cells == null) return;

        long key = storage.getKey(x, z);

        var previous = cells.get(key);

        if (previous != null &&
            previous.color() == color &&
            previous.height() == height) {

            return;
        }

        cells.put(
            key,
            new WorldMapStorage.Cell(color, height)
        );

        dirty.add(region);
    }

    private boolean save(Region region) {

        if (storage == null) return false;

        if (!dirty.contains(region)) return true;

        var cells = regions.get(region);

        if (cells == null) return false;

        try {

            storage.saveRegion(
                region.x(),
                region.z(),
                cells
            );

            dirty.remove(region);

            return true;

        } catch (IOException e) {

            LOGGER.error(
                "Error guardando region {}",
                region, e
            );

            return false;
        }
    }

    public void flush() {

        for (Region region :
            new ArrayList<>(dirty)) {

            save(region);
        }
    }

    public void flushLimited(int maxRegions) {

        if (maxRegions <= 0) return;

        int attempts = 0;

        for (Region region :
            new ArrayList<>(dirty)) {

            if (attempts >= maxRegions) break;

            attempts++;

            if (!save(region)) {

                dirty.remove(region);
                dirty.add(region);
            }
        }
    }

    private boolean makeSpace() {

        if (regions.size() < MAX_REGIONS) {
            return true;
        }

        Region removable = null;

        for (Region region : regions.keySet()) {

            if (!dirty.contains(region)) {

                removable = region;

                break;
            }
        }

        if (removable != null) {

            regions.remove(removable);

            return true;
        }

        Region oldest =
            regions.keySet().iterator().next();

        if (!save(oldest)) {
            return false;
        }

        regions.remove(oldest);

        return true;
    }

    public int getLoadedRegions() {
        return regions.size();
    }

    public int getPendingRegions() {
        return dirty.size();
    }

    public int getFailedRegions() {
        return failedRegions.size();
    }
}
