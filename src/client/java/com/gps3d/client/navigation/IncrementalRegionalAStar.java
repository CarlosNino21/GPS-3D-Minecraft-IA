package com.gps3d.client.navigation;

import net.minecraft.util.math.BlockPos;

import java.util.*;

public class IncrementalRegionalAStar {

    private static final int MAX_EXPANSIONS = 10000;
    private static final int EXPANSIONS_PER_TICK = 32;
    private static final long TIME_BUDGET = 2000000L;

    private final RegionalGraph graph =
        new RegionalGraph();

    private record Entry(
        RegionalGraph.RegionNode node,
        double g,
        double f,
        long order
    ) {}

    private final PriorityQueue<Entry> open =
        new PriorityQueue<>(
            Comparator.comparingDouble(Entry::f)
                .thenComparingLong(Entry::order)
        );

    private final Map<RegionalGraph.RegionNode, Double>
        costs = new HashMap<>();

    private final Map<
        RegionalGraph.RegionNode,
        RegionalGraph.RegionNode
    > parents = new HashMap<>();

    private BlockPos origin;
    private BlockPos destination;

    private RegionalGraph.RegionNode goal;
    private RegionalGraph.RegionNode best;

    private double bestDistance;

    private long sequence;
    private int explored;

    private boolean running;

    private RegionalAStar.RouteResult result;

    public void start(
        BlockPos origin,
        BlockPos destination
    ) {

        cancel();

        if (origin == null || destination == null) {
            return;
        }

        this.origin = origin.toImmutable();
        this.destination = destination.toImmutable();

        var start = graph.fromBlock(origin);

        goal = graph.fromBlock(destination);

        best = start;

        bestDistance =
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

        running = true;
    }

    public void tick() {

        if (!running) return;

        long started = System.nanoTime();

        int processed = 0;

        while (!open.isEmpty()
            && explored < MAX_EXPANSIONS
            && processed < EXPANSIONS_PER_TICK
            && System.nanoTime() - started < TIME_BUDGET) {

            Entry entry = open.poll();

            processed++;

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

                finish(current, true);

                return;
            }

            for (var edge : graph.getNeighbors(
                current, origin.getY()
            )) {

                var neighbor = edge.target();

                double newCost =
                    currentCost + edge.cost();

                double previous =
                    costs.getOrDefault(
                        neighbor,
                        Double.POSITIVE_INFINITY
                    );

                if (newCost < previous) {

                    costs.put(neighbor, newCost);

                    parents.put(neighbor, current);

                    double priority =
                        newCost +
                        graph.heuristic(neighbor, goal);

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

        if (open.isEmpty() ||
            explored >= MAX_EXPANSIONS) {

            finish(best, false);
        }
    }

    private void finish(
        RegionalGraph.RegionNode end,
        boolean complete
    ) {

        LinkedList<RegionalGraph.RegionNode> nodes =
            new LinkedList<>();

        var current = end;

        while (current != null) {

            nodes.addFirst(current);

            current = parents.get(current);
        }

        List<BlockPos> route = new ArrayList<>();

        route.add(origin);

        for (int i = 1; i < nodes.size(); i++) {

            route.add(
                graph.getCenter(
                    nodes.get(i),
                    origin.getY()
                )
            );
        }

        if (complete &&
            !route.get(route.size() - 1)
                .equals(destination)) {

            route.add(destination);
        }

        result = new RegionalAStar.RouteResult(
            List.copyOf(route),
            complete,
            explored,
            costs.getOrDefault(end, 0.0)
        );

        running = false;

        open.clear();
        costs.clear();
        parents.clear();
    }

    public boolean isRunning() {
        return running;
    }

    public boolean hasResult() {
        return result != null;
    }

    public RegionalAStar.RouteResult consumeResult() {

        var completed = result;

        result = null;

        return completed;
    }

    public int getExploredNodes() {
        return explored;
    }

    public void cancel() {

        running = false;

        open.clear();
        costs.clear();
        parents.clear();

        origin = null;
        destination = null;
        goal = null;
        best = null;

        sequence = 0;
        explored = 0;
        bestDistance = 0;

        result = null;
    }
}
