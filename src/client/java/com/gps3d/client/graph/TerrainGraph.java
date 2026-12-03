package com.gps3d.client.graph;

import java.util.*;

public class TerrainGraph {

    private final Map<Node, List<Edge>> graph =
        new HashMap<>();

    public void addNode(Node node) {
        graph.putIfAbsent(node, new ArrayList<>());
    }

    public void addEdge(Node from, Node to, double cost) {

        addNode(from);
        addNode(to);

        graph.get(from).add(
            new Edge(from, to, cost)
        );
    }

    public List<Edge> getNeighbors(Node node) {
        return List.copyOf(
            graph.getOrDefault(node, List.of())
        );
    }

    public int getNodeCount() {
        return graph.size();
    }

    public int getEdgeCount() {
        return graph.values()
            .stream()
            .mapToInt(List::size)
            .sum();
    }

    public void clear() {
        graph.clear();
    }

    public boolean containsNode(Node node) {
    return graph.containsKey(node);
}
}
