package com.gps3d.client.ai;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class AIAdvisor {

    private final OllamaClient ollama =
        new OllamaClient();

    private boolean busy = false;

    private long lastRequest = 0;

    private static final long COOLDOWN =
        30000000000L;

    public void request(
        MinecraftClient client,
        NavigationContext context
    ) {

        if (client.player == null ||
            client.world == null ||
            context == null) {
            return;
        }

        if (busy) {

            notify(client,
                "Analisis IA en proceso.");

            return;
        }

        long now = System.nanoTime();

        if (lastRequest != 0 &&
            now - lastRequest < COOLDOWN) {

            notify(client,
                "Espera antes de otra consulta.");

            return;
        }

        busy = true;
        lastRequest = now;

        var requestWorld = client.world;
        var requestPlayer = client.player;

        notify(client,
            "Analizando navegacion...");

        ollama.ask(context.toPrompt())
            .whenComplete((response, error) -> {

                client.execute(() -> {

                    busy = false;

                    if (client.world != requestWorld ||
                        client.player != requestPlayer) {

                        return;
                    }

                    if (error != null) {

                        notify(client,
                            "IA no disponible. " +
                            context.fallback());

                        return;
                    }

                    String advice =
                        RecommendationFilter.clean(
                            response,
                            context.fallback()
                        );

                    notify(client,
                        "Recomendacion: " + advice);
                });
            });
    }

    private void notify(
        MinecraftClient client,
        String message
    ) {

        if (client.player != null) {

            client.player.sendMessage(
                Text.literal(
                    "[GPS3D IA] " + message
                ),
                false
            );
        }
    }
}
