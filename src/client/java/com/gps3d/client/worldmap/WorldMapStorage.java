package com.gps3d.client.worldmap;

import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class WorldMapStorage {

    private static final int VERSION = 1;
    private static final int MAGIC = 0x47505333;
    private static final int MAX_CELLS = 65536;

    private final Path directory;

    public record Cell(int color, int height) {}

    public WorldMapStorage(Path directory) {
        this.directory = directory;
    }

    public long getKey(int x, int z) {
        return ((long) x << 32)
            | (z & 0xFFFFFFFFL);
    }

    private Path getRegionFile(int rx, int rz) {
        return directory.resolve(
            "r." + rx + "." + rz + ".gps"
        );
    }

    public Map<Long, Cell> loadRegion(
        int rx, int rz
    ) throws IOException {

        Map<Long, Cell> cells = new HashMap<>();

        Path file = getRegionFile(rx, rz);

        if (!Files.exists(file)) {
            return cells;
        }

        try (DataInputStream input =
            new DataInputStream(
                new BufferedInputStream(
                    new GZIPInputStream(
                        Files.newInputStream(file)
                    )
                )
            )) {

            if (input.readInt() != MAGIC) {
                throw new IOException(
                    "Archivo GPS invalido"
                );
            }

            if (input.readInt() != VERSION) {
                throw new IOException(
                    "Version incompatible"
                );
            }

            int count = input.readInt();

            if (count < 0 || count > MAX_CELLS) {
                throw new IOException(
                    "Region GPS invalida"
                );
            }

            for (int i = 0; i < count; i++) {

                long key = input.readLong();
                int color = input.readInt();
                int height = input.readInt();

                cells.put(
                    key, new Cell(color, height)
                );
            }
        }

        return cells;
    }

    public void saveRegion(
        int rx,
        int rz,
        Map<Long, Cell> cells
    ) throws IOException {

        if (cells.size() > MAX_CELLS) {
            throw new IOException(
                "Region demasiado grande"
            );
        }

        Files.createDirectories(directory);

        Path file = getRegionFile(rx, rz);

        Path temporary = Files.createTempFile(
            directory, "region-", ".tmp"
        );

        try {

            try (DataOutputStream output =
                new DataOutputStream(
                    new BufferedOutputStream(
                        new GZIPOutputStream(
                            Files.newOutputStream(
                                temporary
                            )
                        )
                    )
                )) {

                output.writeInt(MAGIC);
                output.writeInt(VERSION);
                output.writeInt(cells.size());

                for (var entry : cells.entrySet()) {

                    output.writeLong(entry.getKey());

                    output.writeInt(
                        entry.getValue().color()
                    );

                    output.writeInt(
                        entry.getValue().height()
                    );
                }
            }

            try {
                Files.move(
                    temporary,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (
                AtomicMoveNotSupportedException e
            ) {
                Files.move(
                    temporary,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public int getRegionCoordinate(int coordinate) {
        return Math.floorDiv(coordinate, 256);
    }
}
