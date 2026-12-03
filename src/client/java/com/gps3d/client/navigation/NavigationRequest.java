package com.gps3d.client.navigation;

import com.gps3d.client.map.HeightMode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public class NavigationRequest {

    public record Request(
        BlockPos origin,
        BlockPos destination,
        boolean automaticOrigin,
        HeightMode originHeightMode,
        HeightMode destinationHeightMode,
        ClientWorld world
    ) {}

    private static Request pending;

    public static boolean submit(
        BlockPos origin,
        BlockPos destination,
        boolean automaticOrigin
    ) {
        return submit(
            origin,
            destination,
            automaticOrigin,
            automaticOrigin
                ? HeightMode.AUTOMATIC
                : HeightMode.MANUAL,
            HeightMode.MANUAL
        );
    }

    public static boolean submit(
        BlockPos origin,
        BlockPos destination,
        boolean automaticOrigin,
        HeightMode originHeightMode,
        HeightMode destinationHeightMode
    ) {

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (origin == null ||
            destination == null ||
            world == null) {

            return false;
        }

        pending = new Request(
            origin.toImmutable(),
            destination.toImmutable(),
            automaticOrigin,
            originHeightMode,
            destinationHeightMode,
            world
        );

        return true;
    }

    public static Request consume() {

        Request request = pending;

        pending = null;

        if (request == null ||
            request.world() !=
            MinecraftClient.getInstance().world) {

            return null;
        }

        return request;
    }

    public static boolean hasPending() {
        if (pending != null &&
    pending.world() != MinecraftClient.getInstance().world) {

    pending = null;
}

return pending != null;
    }

    public static void clear() {
        pending = null;
    }
}
