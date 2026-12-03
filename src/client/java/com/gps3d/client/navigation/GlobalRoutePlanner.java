package com.gps3d.client.navigation;

import net.minecraft.util.math.BlockPos;

public class GlobalRoutePlanner {

    private static final int SEGMENT_LENGTH = 24;

    private BlockPos origin;
    private BlockPos destination;

    private boolean active = false;

    public void start(
        BlockPos origin,
        BlockPos destination
    ) {

        if (origin == null || destination == null) {
            return;
        }

        this.origin = origin.toImmutable();
        this.destination = destination.toImmutable();

        this.active = true;
    }

    public BlockPos getNextWaypoint(
        BlockPos current
    ) {

        if (!active ||
            current == null ||
            destination == null) {

            return null;
        }

        double dx =
            (double) destination.getX() - current.getX();

        double dz =
            (double) destination.getZ() - current.getZ();

        double distance = Math.hypot(dx, dz);

        if (distance <= SEGMENT_LENGTH) {
            return destination;
        }

        double scale =
            SEGMENT_LENGTH / distance;

        int x = current.getX() +
            (int) Math.round(dx * scale);

        int z = current.getZ() +
            (int) Math.round(dz * scale);

        return new BlockPos(
            x, current.getY(), z
        );
    }

    public double getRemainingDistance(
        BlockPos current
    ) {

        if (current == null ||
            destination == null) {

            return 0;
        }

        return Math.sqrt(
            current.getSquaredDistance(destination)
        );
    }

    public double getTotalDistance() {

        if (origin == null ||
            destination == null) {

            return 0;
        }

        return Math.sqrt(
            origin.getSquaredDistance(destination)
        );
    }

    public double getProgress(
        BlockPos current
    ) {

        double total = getTotalDistance();

        if (total == 0) return 0;

        double remaining =
            getRemainingDistance(current);

        return Math.max(
            0,
            Math.min(
                100,
                (1 - remaining / total) * 100
            )
        );
    }

    public boolean hasArrived(
        BlockPos current
    ) {

        return active &&
            current != null &&
            destination != null &&
            current.getSquaredDistance(destination) <= 1;
    }

    public BlockPos getOrigin() {
        return origin;
    }

    public void updateDestination(BlockPos destination) {

        if (active && destination != null) {
            this.destination = destination.toImmutable();
        }
    }

    public BlockPos getDestination() {
        return destination;
    }

    public boolean isActive() {
        return active;
    }

    public void finish() {
        active = false;
    }

    public void stop() {

        active = false;
        origin = null;
        destination = null;
    }
}
