package com.gps3d.client.navigation;

import com.gps3d.client.graph.Node;
import com.gps3d.client.graph.TerrainGraph;
import com.gps3d.client.pathfinding.AStar3D;

import java.util.List;

public class GPSNavigator {

    private Node start;
    private Node goal;

    private List<Node> route = List.of();

    private final AStar3D algorithm = new AStar3D();

    private String status = "Esperando origen";

    private int progress = 0;

    public void setStart(Node node) {
        start = node;
        goal = null;
        route = List.of();
        progress = 0;
        status = "Origen establecido";
    }

    public void setGoal(Node node, TerrainGraph graph) {

        if (start == null) {
            status = "Primero marca el punto A";
            return;
        }

        goal = node;
        progress = 0;

        route = algorithm.findPath(
            graph, start, goal
        );

        if (route.isEmpty()) {
            status = "Ruta no encontrada";
        } else {
            status = "Ruta encontrada";
        }
    }

    public void updateProgress(Node current) {

        if (current == null || goal == null || status.equals("Destino alcanzado")) {
            return;
        }

        int index = route.indexOf(current);

        if (index >= progress) {
            progress = index;
        }

        if (current.equals(goal)) {
            progress = getSteps();
            status = "Destino alcanzado";
        } else if (index < 0) {
            status = "Fuera de ruta";
        } else {
            status = "En camino";
        }
    }

    public Node getStart() {
        return start;
    }

    public Node getGoal() {
        return goal;
    }

    public List<Node> getRoute() {
        return List.copyOf(route);
    }

    public int getSteps() {
        return Math.max(0, route.size() - 1);
    }

    public int getCompletedSteps() {
        return progress;
    }

    public int getRemainingSteps() {
        return Math.max(0, getSteps() - progress);
    }

    public double getProgressPercent() {

        if (route.isEmpty()) {
            return 0;
        }

        if (getSteps() == 0) {
            return 100;
        }

        return progress * 100.0 / getSteps();
    }

    public double getDistance() {

        double distance = 0;

        for (int i = 1; i < route.size(); i++) {
            distance += route.get(i - 1)
                .distanceTo(route.get(i));
        }

        return distance;
    }

    public double getRemainingDistance() {

        double distance = 0;

        for (int i = progress + 1;
             i < route.size(); i++) {

            distance += route.get(i - 1)
                .distanceTo(route.get(i));
        }

        return distance;
    }

    public String getStatus() {
        return status;
    }

    public void clear() {
        start = null;
        goal = null;
        route = List.of();
        progress = 0;
        status = "Esperando origen";
    }


public void recalculate(
    Node current,
    TerrainGraph graph
) {

    if (goal == null || current == null) {
        return;
    }

    if (current.equals(goal)) {
        progress = getSteps();
        status = "Destino alcanzado";
        return;
    }

    if (!graph.containsNode(current)
        || !graph.containsNode(goal)) {

        route = List.of();
progress = 0;
status = "Fuera del alcance";
        return;
    }

    List<Node> newRoute = algorithm.findPath(
        graph, current, goal
    );

    if (newRoute.isEmpty()) {
        route = List.of();
progress = 0;
status = "Ruta alternativa no encontrada";
        return;
    }

    if (newRoute.equals(route.subList(
    Math.min(progress, route.size()),
    route.size()
))) {
    return;
}

// Conservar el origen inicial.
route = newRoute;
    progress = 0;
    status = "Ruta recalculada";
}

}
