package com.gps3d.client.navigation;

import net.minecraft.util.math.BlockPos;

import java.util.*;

public class RegionalAStar {

    private static final int MAX_EXPANSIONS = 10000;

    private final RegionalGraph graph =
        new RegionalGraph();

    private record Entry(
        RegionalGraph.RegionNode node,
        double g,
        double f,
        long order
    ) {}

    public record RouteResult(
        List<BlockPos> waypoints,
        boolean complete,
        int exploredNodes,
        double cost
    ) {}

    public RouteResult findRoute(
        BlockPos origin,
        BlockPos destination
    ) {

        if (origin == null || destination == null) {

            return new RouteResult(
                List.of(), false, 0, 0
            );
        }

        var start = graph.fromBlock(origin);
        var goal = graph.fromBlock(destination);

        PriorityQueue<Entry> open =
            new PriorityQueue<>(
                Comparator.comparingDouble(Entry::f)
                    .thenComparingLong(Entry::order)
            );

        Map<RegionalGraph.RegionNode, Double> costs =
            new HashMap<>();

        Map<RegionalGraph.RegionNode,
            RegionalGraph.RegionNode> parents =
                new HashMap<>();

        long sequence = 0;

        int explored = 0;

        var best = start;

        double bestDistance =
            graph.heuristic(start, goal);

        costs.put(start, 0.0);

        open.add(
            new Entry(
                start,
                0,
                bestDistance,
                sequence++
            )
        );

        while (!open.isEmpty() &&
               explored < MAX_EXPANSIONS) {

            Entry entry = open.poll();

            var current = entry.node();

            double currentCost =
                costs.getOrDefault(
                    current,
                    Double.POSITIVE_INFINITY
                );

            if (entry.g() > currentCost) {
                continue;
            }

            explored++;

            double distance =
                graph.heuristic(current, goal);

            if (distance < bestDistance) {

                best = current;
                bestDistance = distance;
            }

            if (current.equals(goal)) {

                return new RouteResult(
                    reconstruct(
                        parents,
                        current,
                        origin,
                        destination,
                        true
                    ),
                    true,
                    explored,
                    currentCost
                );
            }

            for (var edge : graph.getNeighbors(
                current, origin.getY()
            )) {

                var neighbor = edge.target();

                double newCost =
                    currentCost + edge.cost();

                double previousCost =
                    costs.getOrDefault(
                        neighbor,
                        Double.POSITIVE_INFINITY
                    );

                if (newCost < previousCost) {

                    costs.put(neighbor, newCost);

                    parents.put(neighbor, current);

                    double priority =
                        newCost +
                        graph.heuristic(
                            neighbor, goal
                        );

                    open.add(
                        new Entry(
                            neighbor,
                            newCost,
                            priority,
                            sequence++
                        )
                    );
                }
            }
        }

        return new RouteResult(
            reconstruct(
                parents,
                best,
                origin,
                destination,
                false
            ),
            false,
            explored,
            costs.getOrDefault(best, 0.0)
        );
    }

    private List<BlockPos> reconstruct(
        Map<RegionalGraph.RegionNode,
            RegionalGraph.RegionNode> parents,
        RegionalGraph.RegionNode end,
        BlockPos origin,
        BlockPos destination,
        boolean complete
    ) {

        LinkedList<RegionalGraph.RegionNode> nodes =
            new LinkedList<>();

        var current = end;

        while (current != null) {

            nodes.addFirst(current);

            current = parents.get(current);
        }

        List<BlockPos> route =
            new ArrayList<>();

        route.add(origin.toImmutable());

        for (int i = 1; i < nodes.size(); i++) {

            BlockPos waypoint =
                graph.getCenter(
                    nodes.get(i),
                    origin.getY()
                );

            route.add(waypoint);
        }

        if (complete &&
            !route.get(route.size() - 1)
                .equals(destination)) {

            route.add(destination.toImmutable());
        }

        return List.copyOf(route);
    }
}
