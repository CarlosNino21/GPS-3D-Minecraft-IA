package com.gps3d.client.worldmap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class WorldMapScanner {

    private static final int UNKNOWN_COLOR =
        0xFF151A20;

    public int getSurfaceY(int x, int z) {

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (world == null) {
            return Integer.MIN_VALUE;
        }

        if (!world.getChunkManager()
            .isChunkLoaded(x >> 4, z >> 4)) {

            return Integer.MIN_VALUE;
        }

        int height = world.getTopY(
    Heightmap.Type.WORLD_SURFACE,
    x, z
) - 1;

if (height < world.getBottomY() ||
    height >= world.getTopY()) {

    return Integer.MIN_VALUE;
}

return height;
    }

    public int getTerrainColor(int x, int z) {

        int y = getSurfaceY(x, z);

        return getTerrainColor(x, z, y);
    }

    public int getTerrainColor(
        int x, int z, int y
    ) {

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (world == null ||
            y == Integer.MIN_VALUE ||
            y < world.getBottomY() ||
            y >= world.getTopY()) {

            return UNKNOWN_COLOR;
        }

        if (!world.getChunkManager()
            .isChunkLoaded(x >> 4, z >> 4)) {

            return UNKNOWN_COLOR;
        }

        BlockPos pos = new BlockPos(x, y, z);

        int color = world.getBlockState(pos)
            .getMapColor(world, pos).color;

        return 0xFF000000 | color;
    }
}
