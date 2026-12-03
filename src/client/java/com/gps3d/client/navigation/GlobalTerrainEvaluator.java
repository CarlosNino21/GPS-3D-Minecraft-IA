package com.gps3d.client.navigation;

import com.gps3d.client.worldmap.WorldMapCache;
import net.minecraft.util.math.BlockPos;

public class GlobalTerrainEvaluator {

    private static final double UNKNOWN_COST = 25.0;
    private static final double UPHILL_COST = 1.5;
    private static final double DOWNHILL_COST = 0.5;
    private static final double STEEP_COST = 10.0;

    private final WorldMapCache cache =
        WorldMapCache.getInstance();

    public boolean isKnown(int x, int z) {

        return cache.getSurfaceY(x, z)
            != Integer.MIN_VALUE;
    }

    public BlockPos resolveHeight(BlockPos position) {

        if (position == null) return null;

        int height = cache.getSurfaceY(
            position.getX(),
            position.getZ()
        );

        if (height == Integer.MIN_VALUE) {
            return null;
        }

        return new BlockPos(
            position.getX(),
            height + 1,
            position.getZ()
        );
    }

    public double calculateCost(
        BlockPos from,
        BlockPos to
    ) {

        if (from == null || to == null) {
            return Double.POSITIVE_INFINITY;
        }

        double dx =
            (double) to.getX() - from.getX();

        double dz =
            (double) to.getZ() - from.getZ();

        double horizontal = Math.hypot(dx, dz);

        BlockPos realFrom = resolveHeight(from);
        BlockPos realTo = resolveHeight(to);

        if (realFrom == null || realTo == null) {
            return horizontal + UNKNOWN_COST;
        }

        double dy =
            (double) realTo.getY() - realFrom.getY();

        double cost = Math.hypot(horizontal, dy);

        if (dy > 0) {
            cost += dy * UPHILL_COST;
        } else {
            cost += Math.abs(dy) * DOWNHILL_COST;
        }

        double slope =
            Math.abs(dy) / Math.max(1, horizontal);

        if (slope > 1.0) {
            cost += slope * STEEP_COST;
        }

        return cost;
    }
}
