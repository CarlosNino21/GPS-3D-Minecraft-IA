package com.gps3d.client.graph;

public record Edge(
    Node from,
    Node to,
    double cost
) {

    public Edge {
        if (!Double.isFinite(cost) || cost < 0) {
            throw new IllegalArgumentException(
                "Costo invalido"
            );
        }
    }
}
