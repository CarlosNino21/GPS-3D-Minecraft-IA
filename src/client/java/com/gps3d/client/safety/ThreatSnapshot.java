package com.gps3d.client.safety;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public class ThreatSnapshot {

    private final ThreatDetector detector =
        new ThreatDetector();

    private ClientWorld activeWorld;

    private long lastUpdate = 0;

    private int hostileCount = 0;

    private String risk = "BAJO";

    private static final long UPDATE_INTERVAL =
        1000000000L;

    public void update() {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.world != activeWorld) {

            activeWorld = client.world;

            lastUpdate = 0;
            hostileCount = 0;
            risk = "BAJO";
        }

        if (client.world == null ||
            client.player == null) {
            return;
        }

        long now = System.nanoTime();

        if (lastUpdate != 0 &&
            now - lastUpdate < UPDATE_INTERVAL) {
            return;
        }

        hostileCount = detector.getThreatCount();

        risk = hostileCount == 0
            ? "BAJO"
            : hostileCount <= 2
                ? "MEDIO"
                : hostileCount <= 5
                    ? "ALTO"
                    : "CRITICO";

        lastUpdate = now;
    }

    public int getThreatCount() {
        return hostileCount;
    }

    public String getRiskLevel() {
        return risk;
    }
}
