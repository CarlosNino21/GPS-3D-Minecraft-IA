package com.gps3d.client.graph;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;

import java.util.HashSet;
import java.util.Set;

public class GraphBuilder {

    private static final int RADIUS = 32;
    private static final int VERTICAL_RADIUS = 16;

    public TerrainGraph build() {

        TerrainGraph graph = new TerrainGraph();

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return graph;
        }

        ClientWorld world = client.world;
        BlockPos center = findGround(
    world,
    client.player.getBlockPos()
);

if (center == null) {
    return graph;
}

        var threatDetector =
    new com.gps3d.client.safety.ThreatDetector();

var riskEvaluator =
    new com.gps3d.client.safety.RiskEvaluator();

var threats = threatDetector.scan();

Set<Node> nodes = new HashSet<>();

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = -VERTICAL_RADIUS;
                     y <= VERTICAL_RADIUS; y++) {

                    BlockPos pos = center.add(x, y, z);

                    if (isWalkable(world, pos)) {

                        Node node = new Node(
                            pos.getX(),
                            pos.getY(),
                            pos.getZ()
                        );

                        nodes.add(node);
                        graph.addNode(node);
                    }
                }
            }
        }

        int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
        };

        var riskMap = new java.util.HashMap<Node, Double>();

for (Node node : nodes) {
    riskMap.put(
        node,
        riskEvaluator.calculateRisk(node, threats)
    );
}

for (Node node : nodes) {

            for (int[] dir : directions) {

                for (int dy = -1; dy <= 1; dy++) {

                    Node neighbor = new Node(
                        node.x() + dir[0],
                        node.y() + dy,
                        node.z() + dir[1]
                    );

                    if (nodes.contains(neighbor)) {

                        BlockPos clearance = dy > 0
                            ? new BlockPos(
                                node.x(), node.y() + 2, node.z())
                            : new BlockPos(
                                neighbor.x(), neighbor.y() + 2,
                                neighbor.z());

                        if (dy != 0 &&
                            !world.getBlockState(clearance)
                                .isAir()) {
                            continue;
                        }

                        double cost =
                            node.distanceTo(neighbor);

                        if (dy > 0) {
                            cost += 0.5;
                        }

                        cost += riskMap.getOrDefault(neighbor, 0.0);

                        graph.addEdge(
                            node,
                            neighbor,
                            cost
                        );
                    }
                }
            }
        }

        return graph;
    }

    
private boolean isWalkable(
    ClientWorld world,
    BlockPos pos
) {

    if (!world.getChunkManager().isChunkLoaded(
            pos.getX() >> 4,
            pos.getZ() >> 4)) {
        return false;
    }

    if (pos.getY() <= world.getBottomY() ||
    pos.getY() + 1 >= world.getTopY()) {

    return false;
}

BlockPos head = pos.up();
    BlockPos ground = pos.down();

    boolean feetFree = world.getBlockState(pos)
        .getCollisionShape(world, pos)
        .isEmpty();

    boolean headFree = world.getBlockState(head)
        .getCollisionShape(world, head)
        .isEmpty();

    boolean solidGround = world.getBlockState(ground)
        .isSolidBlock(world, ground);

    boolean dry = world.getFluidState(pos).isEmpty()
        && world.getFluidState(head).isEmpty();

    boolean dangerous =
        isDangerous(world, pos)
        || isDangerous(world, head)
        || isDangerous(world, ground);

    return feetFree
        && headFree
        && solidGround
        && dry
        && !dangerous;
}

private boolean isDangerous(
    ClientWorld world,
    BlockPos pos
) {

    var state = world.getBlockState(pos);

    return state.isOf(Blocks.LAVA)
        || state.isOf(Blocks.MAGMA_BLOCK)
        || state.isOf(Blocks.CACTUS)
        || state.isOf(Blocks.FIRE)
        || state.isOf(Blocks.SOUL_FIRE)
        || state.isOf(Blocks.SWEET_BERRY_BUSH)
        || state.isOf(Blocks.POWDER_SNOW)
        || state.isOf(Blocks.WITHER_ROSE);
}

public BlockPos findGround(
    ClientWorld world,
    BlockPos position
) {
    for (int i = 0; i <= 64; i++) {

        BlockPos candidate = position.down(i);

        if (isWalkable(world, candidate)) {
            return candidate;
        }
    }

    return null;
}



}
