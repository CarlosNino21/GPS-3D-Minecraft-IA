package com.gps3d.client.worldmap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.WorldSavePath;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

public class WorldMapIdentity {

    private static ClientWorld cachedWorld;

    private static String cachedWorldId;

    private static Path cachedDirectory;

    private static void updateIdentity() {

        MinecraftClient client =
            MinecraftClient.getInstance();

        ClientWorld world = client.world;

        if (world == null) {

            cachedWorld = null;
            cachedWorldId = null;
            cachedDirectory = null;

            return;
        }

        if (world == cachedWorld &&
            cachedWorldId != null) {

            return;
        }

        cachedWorld = world;
        cachedWorldId = null;
        cachedDirectory = null;

        String source;

        if (client.getServer() != null) {

            source = "singleplayer:" +
                client.getServer()
                    .getSavePath(WorldSavePath.ROOT)
                    .toAbsolutePath()
                    .normalize();

        } else if (
            client.getCurrentServerEntry() != null
        ) {

            source = "multiplayer:" +
                client.getCurrentServerEntry().address;

        } else {
            return;
        }

        String dimension = world
            .getRegistryKey()
            .getValue()
            .toString();

        cachedWorldId =
            hash(source + "|" + dimension);

        cachedDirectory = client.runDirectory
            .toPath()
            .resolve("gps3d")
            .resolve("worldmaps")
            .resolve(cachedWorldId);
    }

    public static String getWorldId() {

        updateIdentity();

        return cachedWorldId;
    }

    public static Path getStorageDirectory() {

        updateIdentity();

        return cachedDirectory;
    }

    private static String hash(String value) {

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                value.getBytes(
                    StandardCharsets.UTF_8
                )
            );

            return HexFormat.of().formatHex(bytes);

        } catch (Exception e) {

            throw new IllegalStateException(
                "Error identificando el mundo", e
            );
        }
    }
}
