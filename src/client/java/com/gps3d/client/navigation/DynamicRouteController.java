package com.gps3d.client.navigation;

import com.gps3d.client.graph.Node;
import com.gps3d.client.graph.TerrainGraph;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class DynamicRouteController {

    private final GlobalRoutePlanner global =
        new GlobalRoutePlanner();

    private final IncrementalRegionalAStar regional =
        new IncrementalRegionalAStar();

    private final SegmentNavigator segments =
        new SegmentNavigator();

    private final LocalSegmentPlanner local =
        new LocalSegmentPlanner();

    private Node localTarget;

    private List<Node> localPath = List.of();

    private String status = "Esperando destino";

    private int failedAttempts = 0;

    private long retryAfter = 0;

    private BlockPos lastRegionalOrigin;

    private int repeatedRegionalPlans = 0;

    private static final long RETRY_DELAY =
        3000000000L;

    private boolean destinationConfirmed = true;

    public void setDestinationConfirmed(boolean confirmed) {
        destinationConfirmed = confirmed;
    }

    public void reviseDestination(
        BlockPos current,
        BlockPos destination,
        boolean confirmed
    ) {

        destinationConfirmed = confirmed;

        if (!global.isActive() ||
            current == null ||
            destination == null) {

            return;
        }

        if (!destination.equals(global.getDestination())) {

            global.updateDestination(destination);

            retryAfter = 0;
            lastRegionalOrigin = null;
            repeatedRegionalPlans = 0;

            regional.cancel();
            segments.stop();

            planRegional(current);

            status = "Altura actualizada. Recalculando";
        }
    }

    public void start(
        BlockPos origin,
        BlockPos destination
    ) {

        stop();

        if (origin == null || destination == null) {
            return;
        }

        global.start(origin, destination);

        planRegional(origin);
    }

    private BlockPos toBlockPos(Node node) {

        return new BlockPos(
            node.x(), node.y(), node.z()
        );
    }

    private void planRegional(BlockPos current) {

        if (current.equals(lastRegionalOrigin)) {

            repeatedRegionalPlans++;

        } else {

            repeatedRegionalPlans = 0;
        }

        lastRegionalOrigin = current.toImmutable();

        if (repeatedRegionalPlans >= 3) {

            regional.cancel();
            segments.stop();

            localTarget = null;
            localPath = List.of();

            retryAfter =
                System.nanoTime() + 15000000000L;

            repeatedRegionalPlans = 0;

            status = "Ruta bloqueada. Reintento en 15 s";

            return;
        }

        regional.start(
            current,
            global.getDestination()
        );

        localTarget = null;
        localPath = List.of();

        status = "Calculando ruta regional";
    }

    public void tickPlanning() {

        if (!global.isActive()) return;

        if (regional.isRunning()) {

            regional.tick();

            status = "Calculando ruta: "
                + regional.getExploredNodes()
                + " nodos";
        }

        if (regional.hasResult()) {

            var result = regional.consumeResult();

            segments.loadRoute(result);

            status = result.complete()
                ? "Ruta regional calculada"
                : "Ruta regional parcial";
        }
    }

    public boolean isPlanning() {
        return regional.isRunning();
    }

    public void update(
        Node current,
        TerrainGraph graph,
        boolean recalculate
    ) {

        if (!global.isActive() ||
            current == null ||
            graph == null) {
            return;
        }

        BlockPos position = toBlockPos(current);

        if (destinationConfirmed && position.equals(global.getDestination()) && graph.containsNode(current)) {

            localPath = List.of();
            localTarget = null;

            regional.cancel();
            global.finish();
            segments.stop();

            status = "Destino alcanzado";

            return;
        }

        if (!destinationConfirmed &&
    position.getX() == global.getDestination().getX() &&
    position.getZ() == global.getDestination().getZ()) {

    regional.cancel();
    segments.stop();

    localTarget = null;
    localPath = List.of();

    status = "Esperando altura transitable";

    return;
}

if (regional.isRunning()) {
    return;
}

        if (localTarget != null &&
            current.equals(localTarget)) {

            segments.advance(position);

            localTarget = null;
            localPath = List.of();

            recalculate = true;
        }

        if (segments.advance(position)) {

            localTarget = null;
            localPath = List.of();
            recalculate = true;
        }

        if (System.nanoTime() < retryAfter) {
            return;
        }

        if (!recalculate && localTarget != null) {
            return;
        }

        if (!segments.isActive() ||
            segments.needsNewRoute() ||
            segments.hasFinished()) {

            planRegional(position);

            return;
        }

        BlockPos waypoint =
            segments.getCurrentWaypoint();

        if (waypoint == null ||
            waypoint.equals(position)) {

            waypoint =
                global.getNextWaypoint(position);
        }

        if (waypoint == null) return;

        boolean exact = destinationConfirmed &&
            waypoint.equals(global.getDestination());

        var result = local.findSegment(
            graph,
            current,
            waypoint,
            exact
        );

        if (result.path().isEmpty() ||
            result.target() == null ||
            result.target().equals(current)) {

            failedAttempts++;

            retryAfter =
                System.nanoTime() + RETRY_DELAY;

            localTarget = null;
            localPath = List.of();

            segments.stop();

            status = "Segmento bloqueado. Esperando alternativa";

            return;
        }

        failedAttempts = 0;

        retryAfter = 0;

        localTarget = result.target();
        localPath = result.path();

        status = result.exactTarget()
            ? "Segmento calculado"
            : "Ruta alternativa calculada";
    }

    public boolean isActive() {
        return global.isActive();
    }

    public Node getLocalTarget() {
        return localTarget;
    }

    public List<Node> getLocalPath() {
        return List.copyOf(localPath);
    }

    public List<BlockPos> getRegionalPath() {
        return segments.getWaypoints();
    }

    public BlockPos getDestination() {
        return global.getDestination();
    }

    public BlockPos getOrigin() {
        return global.getOrigin();
    }

    public String getStatus() {
        return status;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public double getRemainingDistance(
        BlockPos current
    ) {
        return global.getRemainingDistance(current);
    }

    public double getProgress(BlockPos current) {

        if (status.equals("Destino alcanzado")) {
            return 100;
        }

        return global.getProgress(current);
    }

    public void stop() {

        retryAfter = 0;

        lastRegionalOrigin = null;
        repeatedRegionalPlans = 0;

        destinationConfirmed = true;

        regional.cancel();
        global.stop();
        segments.stop();

        localTarget = null;
        localPath = List.of();

        failedAttempts = 0;

        status = "Esperando destino";
    }
}
