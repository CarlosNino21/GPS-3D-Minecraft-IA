package com.gps3d.client.navigation;

import com.gps3d.client.graph.Node;
import com.gps3d.client.graph.TerrainGraph;
import com.gps3d.client.map.HeightMode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;

public class GlobalNavigationService {

    private static final GlobalNavigationService INSTANCE =
        new GlobalNavigationService();

    private final DynamicRouteController controller =
        new DynamicRouteController();

    private final HeightResolver resolver =
        new HeightResolver();

    private ClientWorld activeWorld;

    private BlockPos pendingOrigin;
    private BlockPos pendingDestination;

    private HeightMode originMode =
        HeightMode.MANUAL;

    private HeightMode destinationMode =
        HeightMode.MANUAL;

    private boolean destinationConfirmed = false;

    private int ticks = 0;
    private int heightTicks = 0;

    private static final int UPDATE_INTERVAL = 60;
    private static final int HEIGHT_INTERVAL = 20;

    private String status = "Esperando destino";

    public static GlobalNavigationService getInstance() {
        return INSTANCE;
    }

    public void tick(
        MinecraftClient client,
        Node current,
        TerrainGraph graph
    ) {

        if (client.world != activeWorld) {

            stop();

            activeWorld = client.world;
        }

        if (client.player == null ||
            client.world == null ||
            current == null) {

            return;
        }

        BlockPos position = new BlockPos(
            current.x(),
            current.y(),
            current.z()
        );

        var request = NavigationRequest.consume();

        if (request != null) {

            stop();

            pendingOrigin = request.automaticOrigin()
                ? position
                : request.origin();

            pendingDestination =
                request.destination();

            originMode =
                request.originHeightMode();

            destinationMode =
                request.destinationHeightMode();

            ticks = UPDATE_INTERVAL;
            heightTicks = HEIGHT_INTERVAL;

            status = "Solicitud recibida";

            client.player.sendMessage(
                Text.literal(
                    "[GPS3D] Navegacion solicitada"
                ),
                false
            );
        }

        if (++heightTicks >= HEIGHT_INTERVAL) {

            heightTicks = 0;

            if (pendingDestination != null) {

                var result = resolver.resolve(
                    pendingDestination,
                    destinationMode
                );

                pendingDestination = result.position();
                destinationMode = result.mode();
                destinationConfirmed = result.confirmed();
            }

            if (controller.isActive()) {

                var result = resolver.resolve(
                    controller.getDestination(),
                    destinationMode
                );

                destinationMode = result.mode();
                destinationConfirmed = result.confirmed();

                controller.reviseDestination(
                    position,
                    result.position(),
                    destinationConfirmed
                );
            }
        }

        boolean wasPlanning =
            controller.isPlanning();

        controller.tickPlanning();

        if (wasPlanning) {

            status = controller.getStatus();

            if (!controller.isPlanning()) {
                ticks = UPDATE_INTERVAL;
            }
        }

        if (controller.isPlanning()) return;

        if (!client.player.isOnGround()) return;

        if (pendingOrigin != null &&
            pendingDestination != null) {

            var resolvedOrigin = resolver.resolve(
                pendingOrigin,
                originMode
            );

            pendingOrigin = resolvedOrigin.position();
            originMode = resolvedOrigin.mode();

            if (!resolvedOrigin.confirmed()) {

                status = "Origen pendiente de confirmar";

                return;
            }

            if (!position.equals(pendingOrigin)) {

                status = "Dirigete al punto A";

                return;
            }

            controller.start(
                pendingOrigin,
                pendingDestination
            );

            controller.setDestinationConfirmed(
                destinationConfirmed
            );

            pendingOrigin = null;
            pendingDestination = null;

            ticks = UPDATE_INTERVAL;

            status = controller.getStatus();
        }

        if (!controller.isActive() ||
            controller.isPlanning()) {

            return;
        }

        ticks++;

        boolean reachedTarget =
            current.equals(controller.getLocalTarget());

        boolean reachedDestination =
            destinationConfirmed &&
            position.equals(controller.getDestination());

        if (ticks >= UPDATE_INTERVAL ||
            reachedTarget ||
            reachedDestination) {

            ticks = 0;

            controller.update(
                current,
                graph,
                true
            );

            status = controller.getStatus();

            if (!destinationConfirmed &&
                controller.isActive() &&
                !controller.isPlanning()) {

                status = "Destino provisional: " + status;
            }
        }
    }

    public BlockPos getDisplayOrigin() {
        return pendingOrigin != null
            ? pendingOrigin
            : controller.getOrigin();
    }

    public BlockPos getDisplayDestination() {
        return pendingDestination != null
            ? pendingDestination
            : controller.getDestination();
    }

    public HeightMode getOriginMode() {
        return originMode;
    }

    public DynamicRouteController getController() {
        return controller;
    }

    public String getStatus() {
        return status;
    }

    public HeightMode getDestinationMode() {
        return destinationMode;
    }

    public boolean isDestinationConfirmed() {
        return destinationConfirmed;
    }

    public boolean isActive() {

        return controller.isActive()
            || pendingDestination != null;
    }

    public void stop() {

        controller.stop();

        pendingOrigin = null;
        pendingDestination = null;

        originMode = HeightMode.MANUAL;
        destinationMode = HeightMode.MANUAL;

        destinationConfirmed = false;

        ticks = 0;
        heightTicks = 0;

        status = "Esperando destino";
    }
}
