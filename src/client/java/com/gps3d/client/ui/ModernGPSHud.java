package com.gps3d.client.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

public class ModernGPSHud {

    public static final int BACKGROUND = 0xE6101820;
    public static final int PANEL = 0xFF202D36;
    public static final int GREEN = 0xFF50EF9A;
    public static final int BLUE = 0xFF60A5FA;
    public static final int RED = 0xFFF87171;
    public static final int YELLOW = 0xFFF8CF64;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9CAAB8;

    public void panel(
        DrawContext context,
        int x, int y,
        int width, int height
    ) {

        context.fill(
            x, y,
            x + width, y + height,
            BACKGROUND
        );

        context.fill(
            x, y,
            x + 2, y + height,
            GREEN
        );
    }

    public void text(
        DrawContext context,
        TextRenderer renderer,
        String value,
        int x, int y,
        int color
    ) {

        context.drawTextWithShadow(
            renderer,
            value,
            x, y,
            color
        );
    }

    public void divider(
        DrawContext context,
        int x, int y,
        int width
    ) {

        context.fill(
            x, y,
            x + width, y + 1,
            0xFF34434D
        );
    }

    public void progressBar(
        DrawContext context,
        int x, int y,
        int width,
        double progress
    ) {

        double safe = Double.isFinite(progress)
            ? Math.max(0, Math.min(100, progress))
            : 0;

        int filled = (int) Math.round(
            width * safe / 100.0
        );

        context.fill(
            x, y,
            x + width, y + 5,
            PANEL
        );

        context.fill(
            x, y,
            x + filled, y + 5,
            GREEN
        );
    }

    public int getRiskColor(String risk) {

        if (risk == null) {
            return MUTED;
        }

        return switch (risk.toUpperCase(
            java.util.Locale.ROOT
        )) {

            case "BAJO" -> GREEN;
            case "MEDIO" -> YELLOW;
            case "ALTO" -> 0xFFFF9933;
            case "CRITICO" -> RED;
            default -> MUTED;
        };
    }
}
