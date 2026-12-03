package com.gps3d.client.render;

import com.gps3d.client.graph.Node;
import com.gps3d.client.navigation.GlobalNavigationService;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;

import org.joml.Vector3f;

import java.util.List;

public class GlobalRouteRenderer {

    private static final DustParticleEffect ROUTE =
        new DustParticleEffect(
            new Vector3f(0.15f, 1.0f, 0.45f),
            1.2f
        );

    private static final DustParticleEffect TARGET =
        new DustParticleEffect(
            new Vector3f(1.0f, 0.8f, 0.1f),
            1.5f
        );

    public void render() {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.world == null ||
            client.player == null) {

            return;
        }

        var service =
            GlobalNavigationService.getInstance();

        var controller = service.getController();

        if (!controller.isActive()) {
            return;
        }

        List<Node> path =
            controller.getLocalPath();

        if (path.isEmpty()) {
            return;
        }

        int nearestIndex = 0;

        double nearestDistance =
            Double.POSITIVE_INFINITY;

        for (int i = 0; i < path.size(); i++) {

            Node node = path.get(i);

            double distance =
                client.player.squaredDistanceTo(
                    node.x() + 0.5,
                    node.y(),
                    node.z() + 0.5
                );

            if (distance < nearestDistance) {

                nearestDistance = distance;
                nearestIndex = i;
            }
        }

        int end = Math.min(
            path.size(),
            nearestIndex + 80
        );

        for (int i = nearestIndex;
             i < end - 1; i++) {

            Node from = path.get(i);
            Node to = path.get(i + 1);

            for (int j = 0; j < 3; j++) {

                double t = j / 3.0;

                double x = from.x() + 0.5
                    + (to.x() - from.x()) * t;

                double y = from.y() + 0.15
                    + (to.y() - from.y()) * t;

                double z = from.z() + 0.5
                    + (to.z() - from.z()) * t;

                client.world.addParticle(
                    ROUTE,
                    x, y, z,
                    0, 0, 0
                );
            }
        }

        Node target =
            controller.getLocalTarget();

        if (target != null) {

            for (int i = 0; i < 6; i++) {

                client.world.addParticle(
                    TARGET,
                    target.x() + 0.5,
                    target.y() + i * 0.3,
                    target.z() + 0.5,
                    0, 0, 0
                );
            }
        }
    }
}
