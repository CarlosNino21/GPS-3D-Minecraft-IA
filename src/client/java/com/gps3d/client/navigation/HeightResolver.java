package com.gps3d.client.navigation;

import com.gps3d.client.map.HeightMode;
import com.gps3d.client.worldmap.WorldMapCache;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class HeightResolver {

    private final WorldMapCache cache =
        WorldMapCache.getInstance();

    public record Resolution(
        BlockPos position,
        HeightMode mode,
        boolean confirmed
    ) {}

    public Resolution resolve(
        BlockPos position,
        HeightMode mode
    ) {

        if (position == null) {
            return new Resolution(null, mode, false);
        }

        if (mode == HeightMode.MANUAL ||
            mode == HeightMode.AUTOMATIC) {

            return new Resolution(
                position, mode, true
            );
        }

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (world == null) {
            return new Resolution(
                position, mode, false
            );
        }

        int x = position.getX();
        int z = position.getZ();

        boolean loaded = world.getChunkManager()
            .isChunkLoaded(x >> 4, z >> 4);

        int height = loaded
            ? world.getTopY(
                Heightmap.Type.WORLD_SURFACE,
                x, z
            ) - 1
            : cache.getSurfaceY(x, z);

        if (height == Integer.MIN_VALUE ||
            height < world.getBottomY() ||
            height + 2 >= world.getTopY()) {

            return new Resolution(
                position,
                HeightMode.PROVISIONAL,
                false
            );
        }

        BlockPos resolved =
            new BlockPos(x, height + 1, z);

        if (!loaded) {

            return new Resolution(
                resolved,
                HeightMode.SURFACE,
                false
            );
        }

        BlockPos below = resolved.down();
        BlockPos above = resolved.up();

        boolean valid =
            !world.getBlockState(below)
                .getCollisionShape(world, below)
                .isEmpty() &&

            world.getBlockState(resolved)
                .getCollisionShape(world, resolved)
                .isEmpty() &&

            world.getBlockState(above)
                .getCollisionShape(world, above)
                .isEmpty() &&

            world.getFluidState(below).isEmpty() &&
            world.getFluidState(resolved).isEmpty() &&
            world.getFluidState(above).isEmpty();

        return new Resolution(
            resolved,
            HeightMode.SURFACE,
            valid
        );
    }
}
