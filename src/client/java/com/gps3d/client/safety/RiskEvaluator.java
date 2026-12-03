package com.gps3d.client.safety;

import com.gps3d.client.graph.Node;
import net.minecraft.entity.mob.*;
import java.util.List;

public class RiskEvaluator {

    public double getThreatWeight(HostileEntity entity) {

        if (entity instanceof WardenEntity) {
            return 10.0;
        }

        if (entity instanceof CreeperEntity) {
            return 9.0;
        }

        if (entity instanceof SkeletonEntity) {
            return 6.0;
        }

        if (entity instanceof SpiderEntity) {
            return 4.0;
        }

        if (entity instanceof ZombieEntity) {
            return 3.0;
        }

        return 5.0;
    }

    public double calculateRisk(
        Node node,
        List<HostileEntity> threats
    ) {

        double risk = 0.0;

        for (HostileEntity entity : threats) {

            double distance = Math.sqrt(
                entity.squaredDistanceTo(
                    node.x() + 0.5,
                    node.y(),
                    node.z() + 0.5
                )
            );

            double radius = 8.0;

            if (distance < radius) {

                double proximity =
                    1.0 - distance / radius;

                risk += getThreatWeight(entity)
                    * proximity;
            }
        }

        return risk;
    }
}
