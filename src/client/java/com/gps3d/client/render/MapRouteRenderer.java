package com.gps3d.client.render;

import com.gps3d.client.graph.Node;
import com.gps3d.client.navigation.GlobalNavigationService;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class MapRouteRenderer {

    private static final int REGIONAL_COLOR =
        0xFFFFCF55;

    private static final int LOCAL_COLOR =
        0xFF50EF9A;

    public void render(
        DrawContext context,
        double centerX,
        double centerZ,
        double zoom,
        int midX,
        int midY,
        int left,
        int top,
        int right,
        int bottom
    ) {

        var controller =
            GlobalNavigationService.getInstance()
                .getController();

        if (!controller.isActive()) {
            return;
        }

        List<BlockPos> regional =
            controller.getRegionalPath();

        List<Node> local =
            controller.getLocalPath();

        for (int i = 1; i < regional.size(); i++) {

            BlockPos a = regional.get(i - 1);
            BlockPos b = regional.get(i);

            drawLine(
                context,
                midX + (a.getX() + 0.5 - centerX) * zoom,
                midY + (a.getZ() + 0.5 - centerZ) * zoom,
                midX + (b.getX() + 0.5 - centerX) * zoom,
                midY + (b.getZ() + 0.5 - centerZ) * zoom,
                left, top, right, bottom,
                REGIONAL_COLOR, true
            );
        }

        for (int i = 1; i < local.size(); i++) {

            Node a = local.get(i - 1);
            Node b = local.get(i);

            drawLine(
                context,
                midX + (a.x() + 0.5 - centerX) * zoom,
                midY + (a.z() + 0.5 - centerZ) * zoom,
                midX + (b.x() + 0.5 - centerX) * zoom,
                midY + (b.z() + 0.5 - centerZ) * zoom,
                left, top, right, bottom,
                LOCAL_COLOR, false
            );
        }
    }

    private void drawLine(
        DrawContext context,
        double x1,
        double y1,
        double x2,
        double y2,
        int left,
        int top,
        int right,
        int bottom,
        int color,
        boolean dashed
    ) {

        double dx = x2 - x1;
        double dy = y2 - y1;

        double[] range = {0.0, 1.0};

        if (!clip(-dx, x1 - left, range) ||
            !clip(dx, right - 1 - x1, range) ||
            !clip(-dy, y1 - top, range) ||
            !clip(dy, bottom - 1 - y1, range)) {

            return;
        }

        double startX = x1 + dx * range[0];
        double startY = y1 + dy * range[0];

        double endX = x1 + dx * range[1];
        double endY = y1 + dy * range[1];

        double length = Math.hypot(
            endX - startX,
            endY - startY
        );

        int steps = Math.max(
            1, (int) Math.ceil(length)
        );

        for (int i = 0; i <= steps; i++) {

            if (dashed && i % 10 >= 6) {
                continue;
            }

            double t = (double) i / steps;

            int x = (int) Math.round(
                startX + (endX - startX) * t
            );

            int y = (int) Math.round(
                startY + (endY - startY) * t
            );

            context.fill(
                x - 1, y - 1,
                x + 2, y + 2,
                color
            );
        }
    }

    private boolean clip(
        double p,
        double q,
        double[] range
    ) {

        if (p == 0) {
            return q >= 0;
        }

        double r = q / p;

        if (p < 0) {

            if (r > range[1]) return false;

            range[0] = Math.max(range[0], r);

        } else {

            if (r < range[0]) return false;

            range[1] = Math.min(range[1], r);
        }

        return true;
    }
}
