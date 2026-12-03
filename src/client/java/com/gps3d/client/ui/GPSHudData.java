package com.gps3d.client.ui;

import com.gps3d.client.navigation.GlobalNavigationService;
import com.gps3d.client.navigation.GPSNavigator;
import com.gps3d.client.graph.Node;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public record GPSHudData(
    String origin,
    String destination,
    double remainingDistance,
    double progress,
    int hostileCount,
    String risk,
    String status,
    boolean active,
    boolean arrived
) {

    public static GPSHudData capture(
        int hostileCount,
        String risk
    ) {
        return capture(hostileCount, risk, null);
    }

    public static GPSHudData capture(
        int hostileCount,
        String risk,
        GPSNavigator legacy
    ) {

        var client = MinecraftClient.getInstance();

        var service =
            GlobalNavigationService.getInstance();

        var controller = service.getController();

        BlockPos origin = service.getDisplayOrigin();

        BlockPos destination =
            service.getDisplayDestination();

        boolean active = service.isActive();

        boolean arrived =
            "Destino alcanzado".equals(
                service.getStatus()
            );

        double distance = 0;
        double progress = 0;

        String status = service.getStatus();

        String destinationText = format(destination);

        if (destination != null &&
            !service.isDestinationConfirmed()) {

            destinationText += " (?)";
        }

        if (client.player != null &&
            destination != null) {

            BlockPos current =
                client.player.getBlockPos();

            distance = Math.sqrt(
                current.getSquaredDistance(destination)
            );

            if (controller.isActive()) {

                progress =
                    controller.getProgress(current);
            }
        }

        if (!active && !arrived &&
            legacy != null &&
            legacy.getStart() != null) {

            origin = toBlockPos(legacy.getStart());

            destination = toBlockPos(legacy.getGoal());

            destinationText = format(destination);

            status = legacy.getStatus();

            arrived =
                "Destino alcanzado".equals(status);

            active = destination != null && !arrived;

            if (client.player != null &&
                destination != null) {

                distance = Math.sqrt(
                    client.player.getBlockPos()
                        .getSquaredDistance(destination)
                );
            }

            progress = legacy.getProgressPercent();
        }

        if (arrived) {

            distance = 0;
            progress = 100;

        } else {

            progress = Math.max(
                0,
                Math.min(99.9, progress)
            );
        }

        return new GPSHudData(
            format(origin),
            destinationText,
            distance,
            progress,
            hostileCount,
            risk,
            status,
            active,
            arrived
        );
    }

    private static BlockPos toBlockPos(Node node) {

        if (node == null) return null;

        return new BlockPos(
            node.x(), node.y(), node.z()
        );
    }

    private static String format(BlockPos pos) {

        if (pos == null) {
            return "Sin establecer";
        }

        return pos.getX() + ", "
            + pos.getY() + ", "
            + pos.getZ();
    }
}
