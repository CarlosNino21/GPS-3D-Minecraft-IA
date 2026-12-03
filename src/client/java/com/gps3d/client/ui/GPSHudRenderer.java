package com.gps3d.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

import java.util.Locale;

public class GPSHudRenderer {

    private final ModernGPSHud hud =
        new ModernGPSHud();

    public void render(
        DrawContext context,
        GPSHudData data
    ) {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.player == null ||
            client.world == null ||
            client.options.hudHidden) {
            return;
        }

        TextRenderer font = client.textRenderer;

        int x = 8;
        int y = 8;
        int width = 200;
        int height = 244;

        int screenWidth =
            client.getWindow().getScaledWidth();

        int screenHeight =
            client.getWindow().getScaledHeight();

        float scale = Math.min(
            1.0f,
            Math.min(
                (screenWidth - 16f) / width,
                (screenHeight - 16f) / height
            )
        );

        if (scale <= 0) return;

        context.getMatrices().push();

        try {

            context.getMatrices().translate(x, y, 0);
            context.getMatrices().scale(scale, scale, 1);

            hud.panel(context, 0, 0, width, height);

            hud.text(
                context, font, "GPS 3D IA",
                10, 10, ModernGPSHud.GREEN
            );

            String state = data.arrived()
                ? "COMPLETADO"
                : data.active()
                    ? "ACTIVO"
                    : "LISTO";

            hud.text(
                context, font, state,
                width - font.getWidth(state) - 10,
                10, ModernGPSHud.GREEN
            );

            hud.divider(context, 10, 25, 180);

            hud.text(
                context, font, "ORIGEN A",
                10, 33, ModernGPSHud.BLUE
            );

            hud.text(
                context, font, font.trimToWidth(data.origin(), 180),
                10, 45, ModernGPSHud.WHITE
            );

            hud.text(
                context, font, "DESTINO B",
                10, 61, ModernGPSHud.RED
            );

            hud.text(
                context, font, font.trimToWidth(data.destination(), 180),
                10, 73, ModernGPSHud.WHITE
            );

            hud.divider(context, 10, 88, 180);

            hud.text(
                context, font, "DISTANCIA DIRECTA",
                10, 96, ModernGPSHud.MUTED
            );

            String distance =
                data.active() || data.arrived()
                    ? String.format(
                        Locale.ROOT,
                        "%.1f bloques",
                        data.remainingDistance()
                    )
                    : "Sin ruta";

            hud.text(
                context, font, distance,
                10, 109, ModernGPSHud.GREEN
            );

            hud.text(
                context, font,
                String.format(
                    Locale.ROOT,
                    "Progreso estimado: %.1f%%",
                    data.progress()
                ),
                10, 125, ModernGPSHud.WHITE
            );

            hud.progressBar(
                context, 10, 139,
                180, data.progress()
            );

            hud.divider(context, 10, 152, 180);

            hud.text(
                context, font, "SEGURIDAD",
                10, 160, ModernGPSHud.MUTED
            );

            hud.text(
                context, font,
                "Hostiles: " + data.hostileCount(),
                10, 173, ModernGPSHud.WHITE
            );

            hud.text(
                context, font,
                "Riesgo: " + data.risk(),
                10, 185,
                hud.getRiskColor(data.risk())
            );

            hud.divider(context, 10, 199, 180);

            String status = font.trimToWidth(
                data.status(), 180
            );

            hud.text(
                context, font, status,
                10, 207, ModernGPSHud.GREEN
            );

            hud.text(
                context, font,
                "[7] Mapa  [K] Cancelar",
                10, 222, ModernGPSHud.MUTED
            );

            hud.text(
                context, font,
                "[F8] Mostrar/Ocultar HUD",
                10, 233, ModernGPSHud.MUTED
            );

        } finally {

            context.getMatrices().pop();
        }
    }
}
