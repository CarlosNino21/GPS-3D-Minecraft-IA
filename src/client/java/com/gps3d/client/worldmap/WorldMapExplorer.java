package com.gps3d.client.worldmap;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.world.ClientWorld;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WorldMapExplorer {

    private static final int RADIUS = 64;

    private static final int BLOCKS_PER_TICK = 128;

    private static final int RECENTER_DISTANCE = 16;

    private static final long TIME_BUDGET =
        2000000L;

    private static final long SWEEP_INTERVAL =
        10000000000L;

    private static boolean registered = false;

    private static ClientWorld activeWorld;

    private static int centerX;
    private static int centerZ;

    private static int cursor = 0;

    private static long nextSweep = 0;

    private record Offset(int x, int z) {}

    private static final List<Offset> OFFSETS =
        createOffsets();

    private static List<Offset> createOffsets() {

        List<Offset> offsets = new ArrayList<>();

        for (int x = -RADIUS; x <= RADIUS; x++) {

            for (int z = -RADIUS; z <= RADIUS; z++) {

                if (x * x + z * z <= RADIUS * RADIUS) {

                    offsets.add(new Offset(x, z));
                }
            }
        }

        offsets.sort(
            Comparator.comparingInt(
                offset ->
                    offset.x() * offset.x() +
                    offset.z() * offset.z()
            )
        );

        return List.copyOf(offsets);
    }

    private static void restart(
        int playerX,
        int playerZ
    ) {

        centerX = playerX;
        centerZ = playerZ;

        cursor = 0;
        nextSweep = 0;
    }

    public static void register() {

        if (registered) return;

        registered = true;

        WorldMapCache cache =
            WorldMapCache.getInstance();

        ClientTickEvents.END_CLIENT_TICK.register(
            client -> {

                if (client.world == null ||
                    client.player == null) {

                    activeWorld = null;
                    cursor = 0;
                    nextSweep = 0;

                    return;
                }

                int playerX =
                    client.player.getBlockX();

                int playerZ =
                    client.player.getBlockZ();

                if (activeWorld != client.world) {

                    activeWorld = client.world;

                    cache.updateWorld();

                    restart(playerX, playerZ);
                }

                if (Math.abs(playerX - centerX)
                        >= RECENTER_DISTANCE ||
                    Math.abs(playerZ - centerZ)
                        >= RECENTER_DISTANCE) {

                    restart(playerX, playerZ);
                }

                long now = System.nanoTime();

                if (cursor >= OFFSETS.size()) {

                    if (now < nextSweep) {
                        return;
                    }

                    restart(playerX, playerZ);
                }

                long deadline = now + TIME_BUDGET;

                int processed = 0;

                while (
                    cursor < OFFSETS.size() &&
                    processed < BLOCKS_PER_TICK &&
                    System.nanoTime() < deadline
                ) {

                    Offset offset =
                        OFFSETS.get(cursor++);

                    processed++;

                    int x = centerX + offset.x();
                    int z = centerZ + offset.z();

                    if (Math.abs((long) x)
                            >= 30000000L ||
                        Math.abs((long) z)
                            >= 30000000L) {

                        continue;
                    }

                    if (!client.world
                        .getChunkManager()
                        .isChunkLoaded(
                            x >> 4, z >> 4
                        )) {

                        continue;
                    }

                    cache.getTerrainColor(x, z);
                }

                if (cursor >= OFFSETS.size()) {

                    nextSweep =
                        System.nanoTime() +
                        SWEEP_INTERVAL;
                }
            }
        );
    }
}
