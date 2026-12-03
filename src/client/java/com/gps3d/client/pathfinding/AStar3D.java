package com.gps3d.client.pathfinding;

import com.gps3d.client.graph.Node;
import com.gps3d.client.graph.Edge;
import com.gps3d.client.graph.TerrainGraph;

import java.util.*;

public class AStar3D {

    private record SearchNode(
        Node node,
        double g,
        double f,
        long order
    ) {}

    public List<Node> findPath(
        TerrainGraph graph,
        Node start,
        Node goal
    ) {

        Map<Node, Double> gScore = new HashMap<>();
        Map<Node, Node> cameFrom = new HashMap<>();

        PriorityQueue<SearchNode> open =
            new PriorityQueue<>(
                Comparator
                    .comparingDouble(SearchNode::f)
                    .thenComparingLong(SearchNode::order)
            );

        long order = 0;

        gScore.put(start, 0.0);

        open.add(new SearchNode(
            start,
            0.0,
            start.distanceTo(goal),
            order++
        ));

        while (!open.isEmpty()) {

            SearchNode entry = open.poll();
            Node current = entry.node();

            if (entry.g() > gScore.getOrDefault(
                    current, Double.POSITIVE_INFINITY)) {
                continue;
            }

            if (current.equals(goal)) {
                return reconstructPath(
                    cameFrom,
                    current
                );
            }

            for (Edge edge : graph.getNeighbors(current)) {

                Node neighbor = edge.to();

                double tentativeG =
                    gScore.get(current) + edge.cost();

                double previousG =
                    gScore.getOrDefault(
                        neighbor,
                        Double.POSITIVE_INFINITY
                    );

                if (tentativeG < previousG) {

                    cameFrom.put(neighbor, current);

                    gScore.put(neighbor, tentativeG);

                    double h =
                        neighbor.distanceTo(goal);

                    double f = tentativeG + h;

                    open.add(new SearchNode(
                        neighbor,
                        tentativeG,
                        f,
                        order++
                    ));
                }
            }
        }

        return List.of();
    }

    private List<Node> reconstructPath(
        Map<Node, Node> cameFrom,
        Node current
    ) {

        List<Node> path = new ArrayList<>();

        path.add(current);

        while (cameFrom.containsKey(current)) {

            current = cameFrom.get(current);

            path.add(current);
        }

        Collections.reverse(path);

        return path;
    }
}
