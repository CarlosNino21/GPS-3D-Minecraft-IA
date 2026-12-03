package com.gps3d.client.map;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

public class MapSelection {

    public enum SelectionMode {
        ORIGIN,
        DESTINATION
    }

    private static final MapSelection INSTANCE =
        new MapSelection();

    private ClientWorld activeWorld;

    private BlockPos origin;
    private BlockPos destination;

    private HeightMode originHeightMode =
        HeightMode.AUTOMATIC;

    private HeightMode destinationHeightMode =
        HeightMode.MANUAL;

    private boolean automaticOrigin = true;

    private SelectionMode mode =
        SelectionMode.DESTINATION;

    public static MapSelection getInstance() {
        return INSTANCE;
    }

    private void checkWorld() {

        ClientWorld world =
            MinecraftClient.getInstance().world;

        if (activeWorld != world) {

            activeWorld = world;

            origin = null;
            destination = null;

            automaticOrigin = true;

            originHeightMode =
                HeightMode.AUTOMATIC;

            destinationHeightMode =
                HeightMode.MANUAL;

            mode = SelectionMode.DESTINATION;
        }
    }

    public void updatePlayerOrigin() {

        checkWorld();

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (automaticOrigin &&
            client.player != null) {

            origin = client.player.getBlockPos();

            originHeightMode =
                HeightMode.AUTOMATIC;
        }
    }

    public void setOrigin(int x, int y, int z) {

        setOrigin(x, y, z, HeightMode.MANUAL);
    }

    public void setOrigin(
        int x, int y, int z,
        HeightMode heightMode
    ) {

        checkWorld();

        origin = new BlockPos(x, y, z);

        originHeightMode = heightMode;

        automaticOrigin = false;
    }

    public void setDestination(
        int x, int y, int z
    ) {

        setDestination(
            x, y, z, HeightMode.MANUAL
        );
    }

    public void setDestination(
        int x, int y, int z,
        HeightMode heightMode
    ) {

        checkWorld();

        destination = new BlockPos(x, y, z);

        destinationHeightMode = heightMode;
    }

    public void select(int x, int y, int z) {

        select(x, y, z, HeightMode.MANUAL);
    }

    public void select(
        int x, int y, int z,
        HeightMode heightMode
    ) {

        checkWorld();

        if (mode == SelectionMode.ORIGIN) {

            setOrigin(x, y, z, heightMode);

            mode = SelectionMode.DESTINATION;

        } else {

            setDestination(x, y, z, heightMode);
        }
    }

    public BlockPos getOrigin() {

        updatePlayerOrigin();

        return origin;
    }

    public BlockPos getDestination() {

        checkWorld();

        return destination;
    }

    public HeightMode getOriginHeightMode() {

        checkWorld();

        return originHeightMode;
    }

    public HeightMode getDestinationHeightMode() {

        checkWorld();

        return destinationHeightMode;
    }

    public void setMode(SelectionMode mode) {

        checkWorld();

        this.mode = mode;
    }

    public SelectionMode getMode() {

        checkWorld();

        return mode;
    }

    public void useCurrentPosition() {

        checkWorld();

        automaticOrigin = true;

        originHeightMode =
            HeightMode.AUTOMATIC;

        updatePlayerOrigin();
    }

    public boolean isAutomaticOrigin() {

        checkWorld();

        return automaticOrigin;
    }

    public boolean isReady() {

        return getOrigin() != null
            && getDestination() != null;
    }

    public double getDirectDistance() {

        if (!isReady()) return 0;

        double dx = (double) destination.getX()
            - origin.getX();

        double dy = (double) destination.getY()
            - origin.getY();

        double dz = (double) destination.getZ()
            - origin.getZ();

        return Math.sqrt(
            dx * dx + dy * dy + dz * dz
        );
    }

    public void clearDestination() {

        checkWorld();

        destination = null;

        destinationHeightMode =
            HeightMode.MANUAL;
    }
}
