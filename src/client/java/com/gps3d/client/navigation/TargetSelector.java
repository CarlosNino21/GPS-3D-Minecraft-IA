package com.gps3d.client.navigation;

import com.gps3d.client.graph.GraphBuilder;
import com.gps3d.client.graph.Node;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class TargetSelector {

    private static final double MAX_DISTANCE = 64.0;

    public Node selectTarget(GraphBuilder graphBuilder) {

        MinecraftClient client =
            MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return null;
        }

        HitResult hit = client.player.raycast(
            MAX_DISTANCE,
            1.0F,
            false
        );

        if (hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }

        BlockHitResult blockHit = (BlockHitResult) hit;

        BlockPos target = blockHit.getBlockPos().up();

        BlockPos ground = graphBuilder.findGround(
            client.world,
            target
        );

        if (ground == null) {
            return null;
        }

        return new Node(
            ground.getX(),
            ground.getY(),
            ground.getZ()
        );
    }
}
