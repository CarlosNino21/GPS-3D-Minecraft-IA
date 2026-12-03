package com.gps3d.client.safety;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.Box;

import java.util.List;

public class ThreatDetector {

    private static final double RADIUS = 32.0;

    public List<HostileEntity> scan() {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.player == null ||
            client.world == null) {
            return List.of();
        }

        Box area = client.player
            .getBoundingBox()
            .expand(RADIUS);

        return client.world.getEntitiesByClass(
            HostileEntity.class,
            area,
            entity -> entity.isAlive()
                && entity.squaredDistanceTo(
                    client.player
                ) <= RADIUS * RADIUS
        );
    }

    public int getThreatCount() {
        return scan().size();
    }

    public String getRiskLevel() {

        int threats = getThreatCount();

        if (threats == 0) {
            return "BAJO";
        }

        if (threats <= 2) {
            return "MEDIO";
        }

        if (threats <= 5) {
            return "ALTO";
        }

        return "CRITICO";
    }
}
