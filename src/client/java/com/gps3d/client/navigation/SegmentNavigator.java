package com.gps3d.client.navigation;

import net.minecraft.util.math.BlockPos;

import java.util.List;

public class SegmentNavigator {

    private List<BlockPos> waypoints = List.of();

    private int currentIndex = 0;

    private boolean completeRoute = false;
    private boolean active = false;

    public void loadRoute(
        RegionalAStar.RouteResult result
    ) {

        stop();

        if (result == null ||
            result.waypoints().isEmpty()) {

            return;
        }

        waypoints = List.copyOf(
            result.waypoints()
        );

        completeRoute = result.complete();

        currentIndex = waypoints.size() > 1
            ? 1 : 0;

        active = true;
    }

    public BlockPos getCurrentWaypoint() {

        if (!active ||
            currentIndex >= waypoints.size()) {

            return null;
        }

        return waypoints.get(currentIndex);
    }

    public boolean advance(BlockPos current) {

        if (current == null) return false;

        boolean advanced = false;

        while (true) {

            BlockPos target = getCurrentWaypoint();

            if (target == null) break;

            boolean finalWaypoint =
                currentIndex == waypoints.size() - 1
                && completeRoute;

            if (finalWaypoint) {

                if (!current.equals(target)) break;

            } else {

                double horizontal = Math.hypot(
                    (double) current.getX() - target.getX(),
                    (double) current.getZ() - target.getZ()
                );

                if (horizontal > 2.0) break;
            }

            currentIndex++;
            advanced = true;
        }

        return advanced;
    }

    public boolean needsNewRoute() {

        return active &&
            !completeRoute &&
            currentIndex >= waypoints.size();
    }

    public boolean hasFinished() {

        return active &&
            completeRoute &&
            currentIndex >= waypoints.size();
    }

    public int getTotalSegments() {

        return Math.max(
            0, waypoints.size() - 1
        );
    }

    public int getCompletedSegments() {

        return Math.max(
            0,
            Math.min(
                currentIndex - 1,
                getTotalSegments()
            )
        );
    }

    public int getRemainingSegments() {

        return getTotalSegments()
            - getCompletedSegments();
    }

    public double getSegmentProgress() {

        int total = getTotalSegments();

        if (total == 0) {
            return hasFinished() ? 100 : 0;
        }

        return 100.0 *
            getCompletedSegments() / total;
    }

    public List<BlockPos> getWaypoints() {
        return waypoints;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isCompleteRoute() {
        return completeRoute;
    }

    public void stop() {

        waypoints = List.of();

        currentIndex = 0;

        completeRoute = false;
        active = false;
    }
}
