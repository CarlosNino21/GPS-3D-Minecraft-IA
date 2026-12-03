package com.gps3d.client.graph;

public record Node(int x, int y, int z) {

    public double distanceTo(Node other) {

        double dx = (double) x - other.x();
        double dy = (double) y - other.y();
        double dz = (double) z - other.z();

        return Math.sqrt(
            dx * dx + dy * dy + dz * dz
        );
    }
}
