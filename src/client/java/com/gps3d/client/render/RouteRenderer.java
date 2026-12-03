package com.gps3d.client.render;

import com.gps3d.client.graph.Node;
import com.gps3d.client.navigation.GPSNavigator;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;

import org.joml.Vector3f;

import java.util.List;

public class RouteRenderer {

    private static final DustParticleEffect RED =
        new DustParticleEffect(
            new Vector3f(1.0f, 0.0f, 0.0f),
            1.2f
        );

    public void render(GPSNavigator navigator) {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.world == null ||
            client.player == null) {
            return;
        }

        List<Node> route = navigator.getRoute();

        if (route.size() < 2) {
            return;
        }

        int start = Math.max(
    0,
    navigator.getCompletedSteps()
);

int end = Math.min(
    route.size() - 1,
    start + 80
);

        for (int i = start;
             i < end; i++) {

            Node a = route.get(i);
            Node b = route.get(i + 1);

            for (double t = 0;
                 t < 1.0; t += 0.4) {

                double x = a.x() + 0.5
                    + (b.x() - a.x()) * t;

                double y = a.y() + 0.15
                    + (b.y() - a.y()) * t;

                double z = a.z() + 0.5
                    + (b.z() - a.z()) * t;

                client.world.addParticle(
                    RED,
                    x, y, z,
                    0, 0, 0
                );
            }
        }
    }
}
