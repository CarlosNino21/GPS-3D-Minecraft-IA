package com.gps3d.client.render;

import com.gps3d.client.worldmap.WorldMapCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.gui.DrawContext;

import java.util.Arrays;

public class MapRenderCache {

    private static final int UNKNOWN_COLOR =
        0xFF151A20;

    private static final int MAX_SAMPLES = 2048;

    private static final long UPDATE_INTERVAL =
        500000000L;

    private static final long TIME_BUDGET =
        2000000L;

    private final WorldMapCache scanner =
        WorldMapCache.getInstance();

    private ClientWorld activeWorld;

    private int[] colors = new int[0];

    private int columns;
    private int rows;
    private int step;

    private int lastLeft;
    private int lastTop;
    private int lastRight;
    private int lastBottom;

    private double lastCenterX;
    private double lastCenterZ;
    private double lastZoom;

    private int cursor;

    private long lastUpdate;

    private boolean refreshing;

    private void reset(
        int left, int top,
        int right, int bottom,
        double centerX,
        double centerZ,
        double zoom
    ) {

        lastLeft = left;
        lastTop = top;
        lastRight = right;
        lastBottom = bottom;

        lastCenterX = centerX;
        lastCenterZ = centerZ;
        lastZoom = zoom;

        step = Math.max(
            3,
            (int) Math.ceil(zoom)
        );

        if (zoom < 0.5) {
            step = Math.max(step, 5);
        }

        columns = (right - left + step - 1)
            / step;

        rows = (bottom - top + step - 1)
            / step;

        colors = new int[columns * rows];

        Arrays.fill(colors, UNKNOWN_COLOR);

        cursor = 0;

        refreshing = true;
    }

    public void render(
        DrawContext context,
        int left, int top,
        int right, int bottom,
        double centerX,
        double centerZ,
        double zoom
    ) {

        if (right <= left ||
            bottom <= top ||
            zoom <= 0) {

            return;
        }

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (world == null) return;

        boolean changed =
            world != activeWorld ||
            colors.length == 0 ||
            left != lastLeft ||
            top != lastTop ||
            right != lastRight ||
            bottom != lastBottom ||
            centerX != lastCenterX ||
            centerZ != lastCenterZ ||
            zoom != lastZoom;

        if (changed) {

            activeWorld = world;

            reset(
                left, top,
                right, bottom,
                centerX, centerZ, zoom
            );
        }

        long now = System.nanoTime();

        if (!refreshing &&
            now - lastUpdate >= UPDATE_INTERVAL) {

            cursor = 0;
            refreshing = true;
        }

        int midX = (left + right) / 2;
        int midY = (top + bottom) / 2;

        if (refreshing) {

            long deadline =
                System.nanoTime() + TIME_BUDGET;

            int processed = 0;

            while (cursor < colors.length &&
                   processed < MAX_SAMPLES &&
                   System.nanoTime() < deadline) {

                int col = cursor % columns;
                int row = cursor / columns;

                int px = left + col * step;
                int py = top + row * step;

                int x = (int) Math.floor(
                    centerX + (px - midX) / zoom
                );

                int z = (int) Math.floor(
                    centerZ + (py - midY) / zoom
                );

                colors[cursor] =
                    scanner.getTerrainColor(x, z);

                cursor++;
                processed++;
            }

            if (cursor >= colors.length) {

                refreshing = false;

                lastUpdate = System.nanoTime();
            }
        }

        for (int row = 0; row < rows; row++) {

            int col = 0;

            while (col < columns) {

                int color =
                    colors[row * columns + col];

                int end = col + 1;

                while (end < columns &&
                    colors[row * columns + end]
                        == color) {

                    end++;
                }

                int px = left + col * step;
                int py = top + row * step;

                context.fill(
                    px,
                    py,
                    Math.min(
                        right,
                        left + end * step
                    ),
                    Math.min(bottom, py + step),
                    color
                );

                col = end;
            }
        }
    }

    public boolean isRefreshing() {
        return refreshing;
    }

    public int getSampleCount() {
        return colors.length;
    }
}
