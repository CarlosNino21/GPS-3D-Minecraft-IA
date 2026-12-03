package com.gps3d.client.world;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class TerrainScanner {

    private final MinecraftClient client =
        MinecraftClient.getInstance();

    public String scan() {

        if (client.player == null || client.world == null) {
            return "Mundo no disponible";
        }

        BlockPos pos = client.player.getBlockPos();

        BlockPos below = pos.down();

        BlockPos front = pos.offset(
            client.player.getHorizontalFacing()
        );

        String ground = client.world
            .getBlockState(below)
            .getBlock()
            .getTranslationKey();

        String obstacle = client.world
            .getBlockState(front)
            .getBlock()
            .getTranslationKey();

        int height = client.world.getTopY(
            Heightmap.Type.MOTION_BLOCKING,
            pos.getX(),
            pos.getZ()
        );

        String dimension = client.world
            .getRegistryKey()
            .getValue()
            .toString();

        return String.format(
            "X: %d | Y: %d | Z: %d | Suelo: %s | Frente: %s | Altura: %d | Dimension: %s",
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            ground,
            obstacle,
            height,
            dimension
        );
    }
}
