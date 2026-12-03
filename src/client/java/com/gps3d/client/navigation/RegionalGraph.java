package com.gps3d.client.navigation;

import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class RegionalGraph {

    public static final int REGION_SIZE = 16;

    private static final int WORLD_LIMIT = 29999984;

    private final GlobalTerrainEvaluator evaluator =
        new GlobalTerrainEvaluator();

    public record RegionNode(int x, int z) {}

    public record RegionEdge(
        RegionNode target,
        double cost,
        boolean verified
    ) {}

    public RegionNode fromBlock(BlockPos position) {

        return new RegionNode(
            Math.floorDiv(
                position.getX(), REGION_SIZE
            ),
            Math.floorDiv(
                position.getZ(), REGION_SIZE
            )
        );
    }

    public BlockPos getCenter(
        RegionNode node,
        int fallbackY
    ) {

        int x = node.x() * REGION_SIZE
            + REGION_SIZE / 2;

        int z = node.z() * REGION_SIZE
            + REGION_SIZE / 2;

        BlockPos position =
            new BlockPos(x, fallbackY, z);

        BlockPos resolved =
            evaluator.resolveHeight(position);

        return resolved != null
            ? resolved
            : position;
    }

    public List<RegionEdge> getNeighbors(
        RegionNode node,
        int fallbackY
    ) {

        List<RegionEdge> edges =
            new ArrayList<>(8);

        BlockPos from =
            getCenter(node, fallbackY);

        for (int dx = -1; dx <= 1; dx++) {

            for (int dz = -1; dz <= 1; dz++) {

                if (dx == 0 && dz == 0) {
                    continue;
                }

                RegionNode neighbor =
                    new RegionNode(
                        node.x() + dx,
                        node.z() + dz
                    );

                long centerX =
                    (long) neighbor.x()
                    * REGION_SIZE + REGION_SIZE / 2;

                long centerZ =
                    (long) neighbor.z()
                    * REGION_SIZE + REGION_SIZE / 2;

                if (Math.abs(centerX) >= WORLD_LIMIT ||
                    Math.abs(centerZ) >= WORLD_LIMIT) {

                    continue;
                }

                BlockPos to =
                    getCenter(neighbor, fallbackY);

                double cost = 0;

                boolean known =
                    evaluator.isKnown(
                        from.getX(), from.getZ()
                    );

                BlockPos previous = from;

                // Muestreo intermedio del relieve.
                for (int i = 1; i <= 4; i++) {

                    double t = i / 4.0;

                    int x = (int) Math.round(
                        from.getX() +
                        (to.getX() - from.getX()) * t
                    );

                    int z = (int) Math.round(
                        from.getZ() +
                        (to.getZ() - from.getZ()) * t
                    );

                    BlockPos sample =
                        new BlockPos(x, fallbackY, z);

                    if (!evaluator.isKnown(x, z)) {
                        known = false;
                    }

                    cost += evaluator.calculateCost(
                        previous, sample
                    );

                    previous = sample;
                }

                if (Double.isFinite(cost)) {

                    edges.add(
                        new RegionEdge(
                            neighbor,
                            cost,
                            false
                        )
                    );
                }
            }
        }

        return edges;
    }

    public double heuristic(
        RegionNode from,
        RegionNode to
    ) {

        double dx =
            (double) to.x() - from.x();

        double dz =
            (double) to.z() - from.z();

        return Math.hypot(dx, dz)
            * REGION_SIZE;
    }
}
