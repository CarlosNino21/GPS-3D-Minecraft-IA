package com.gps3d.client.navigation;

import com.gps3d.client.graph.Node;
import com.gps3d.client.graph.TerrainGraph;

import net.minecraft.util.math.BlockPos;

import java.util.*;

public class LocalSegmentPlanner {

    private static final int MAX_EXPANSIONS = 12000;

    private static final double MIN_PROGRESS = 0.5;

    private record Entry(
        Node node,
        double cost,
        double priority,
        long order
    ) {}

    public record SegmentResult(
        Node target,
        List<Node> path,
        double cost,
        boolean exactTarget
    ) {}

    private double distance(
        Node node,
        Node target,
        boolean exact
    ) {

        if (exact) {
            return node.distanceTo(target);
        }

        return Math.hypot(
            (double) node.x() - target.x(),
            (double) node.z() - target.z()
        );
    }

    public SegmentResult findSegment(
        TerrainGraph graph,
        Node current,
        BlockPos waypoint,
        boolean requireExact
    ) {

        if (graph == null ||
            current == null ||
            waypoint == null ||
            !graph.containsNode(current)) {

            return emptyResult();
        }

        Node desired = new Node(
            waypoint.getX(),
            waypoint.getY(),
            waypoint.getZ()
        );

        PriorityQueue<Entry> open =
            new PriorityQueue<>(
                Comparator.comparingDouble(Entry::priority)
                    .thenComparingLong(Entry::order)
            );

        Map<Node, Double> costs = new HashMap<>();

        Map<Node, Node> parents = new HashMap<>();

        long order = 0;

        double initialDistance =
            distance(current, desired, requireExact);

        costs.put(current, 0.0);

        open.add(
            new Entry(
                current,
                0,
                initialDistance,
                order++
            )
        );

        Node best = null;

        double bestScore =
            Double.POSITIVE_INFINITY;

        int explored = 0;

        while (!open.isEmpty() &&
               explored < MAX_EXPANSIONS) {

            Entry entry = open.poll();

            Node node = entry.node();

            double cost = entry.cost();

            if (cost > costs.getOrDefault(
                node, Double.POSITIVE_INFINITY
            )) {
                continue;
            }

            explored++;

            double remaining =
                distance(node, desired, requireExact);

            if (node.equals(desired)) {

                return new SegmentResult(
                    node,
                    reconstruct(parents, node),
                    cost,
                    true
                );
            }

            if (!requireExact &&
                !node.equals(current) &&
                remaining <= 2.0) {

                return new SegmentResult(
                    node,
                    reconstruct(parents, node),
                    cost,
                    false
                );
            }

            if (!node.equals(current) &&
                initialDistance - remaining
                    >= MIN_PROGRESS) {

                double score =
                    cost + remaining * 4.0;

                if (score < bestScore) {

                    bestScore = score;
                    best = node;
                }
            }

            for (var edge : graph.getNeighbors(node)) {

                Node neighbor = edge.to();

                double newCost =
                    cost + edge.cost();

                double previous =
                    costs.getOrDefault(
                        neighbor,
                        Double.POSITIVE_INFINITY
                    );

                if (newCost < previous) {

                    costs.put(neighbor, newCost);

                    parents.put(neighbor, node);

                    double heuristic =
                        distance(
                            neighbor,
                            desired,
                            requireExact
                        );

                    open.add(
                        new Entry(
                            neighbor,
                            newCost,
                            newCost + heuristic,
                            order++
                        )
                    );
                }
            }
        }

        if (best == null) {
            return emptyResult();
        }

        return new SegmentResult(
            best,
            reconstruct(parents, best),
            costs.get(best),
            false
        );
    }

    private List<Node> reconstruct(
        Map<Node, Node> parents,
        Node target
    ) {

        LinkedList<Node> path =
            new LinkedList<>();

        Node current = target;

        while (current != null) {

            path.addFirst(current);

            current = parents.get(current);
        }

        return List.copyOf(path);
    }

    private SegmentResult emptyResult() {

        return new SegmentResult(
            null,
            List.of(),
            Double.POSITIVE_INFINITY,
            false
        );
    }
}
