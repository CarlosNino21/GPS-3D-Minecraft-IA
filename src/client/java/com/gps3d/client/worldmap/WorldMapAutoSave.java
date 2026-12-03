package com.gps3d.client.worldmap;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class WorldMapAutoSave {

    private static final long SAVE_INTERVAL = 5000;

    private static long lastSave = 0;

    private static boolean registered = false;

    public static void register() {

        if (registered) return;

        registered = true;

        WorldMapCache cache =
            WorldMapCache.getInstance();

        WorldMapRegionManager manager =
            WorldMapRegionManager.getInstance();

        ClientTickEvents.END_CLIENT_TICK.register(
            client -> {

                if (client.world == null) return;

                long now = System.currentTimeMillis();

                if (now - lastSave >= SAVE_INTERVAL) {

                    cache.updateWorld();

                    manager.flushLimited(1);

                    lastSave = now;
                }
            }
        );

        ClientPlayConnectionEvents.JOIN.register(
            (handler, sender, client) -> {

                cache.updateWorld();

                lastSave = System.currentTimeMillis();
            }
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
            (handler, client) -> {

                cache.clear();

                lastSave = 0;
            }
        );

        ClientLifecycleEvents.CLIENT_STOPPING.register(
            client -> cache.save()
        );
    }
}
