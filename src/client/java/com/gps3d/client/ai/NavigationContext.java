package com.gps3d.client.ai;

import com.gps3d.client.navigation.GlobalNavigationService;
import com.gps3d.client.navigation.GPSNavigator;
import com.gps3d.client.safety.ThreatDetector;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public record NavigationContext(
    BlockPos position,
    BlockPos destination,
    int threats,
    String status
) {

    public static NavigationContext capture(
        MinecraftClient client,
        GPSNavigator legacy
    ) {

        if (client.player == null ||
            client.world == null) {
            return null;
        }

        var navigation =
            GlobalNavigationService.getInstance();

        var detector = new ThreatDetector();

        int threats = detector.scan().size();

        BlockPos destination =
            navigation.getDisplayDestination();

        String status = navigation.getStatus();

        if (!navigation.isActive() &&
            legacy.getGoal() != null) {

            var goal = legacy.getGoal();

            destination = new BlockPos(
                goal.x(),
                goal.y(),
                goal.z()
            );

            status = legacy.getStatus();
        }

        return new NavigationContext(
            client.player.getBlockPos(),
            destination,
            threats,
            status
        );
    }

    public String toPrompt() {

        return """
            Eres un asistente GPS de Minecraft.
            Responde en espanol.
            Maximo 15 palabras.
            Una instruccion concreta.
            Sin saludos ni frases motivacionales.
            No inventes rutas ni enemigos.

            Posicion: %s
            Destino: %s
            Enemigos hostiles cercanos: %d
            Estado GPS: %s

            Recomienda una accion prudente.
            """.formatted(
                position.toShortString(),
                destination == null
                    ? "Sin destino"
                    : destination.toShortString(),
                threats,
                status
            );
    }

    public String fallback() {

        if (threats > 0) {
            return "Hay enemigos cerca. Avanza con precaucion.";
        }

        if (destination == null) {
            return "Selecciona un destino en el mapa GPS.";
        }

        return "Sigue la ruta calculada y observa el terreno.";
    }
}
