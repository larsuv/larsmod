package com.larscrafter14.larsmod.sphere;

import com.larscrafter14.larsmod.LarsModClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Sphere {
    // Store this somewhere (field on your renderer / manager)
    private static final List<float[]> uniqueEdges = new ArrayList<>();


    public static void buildUniqueEdges(List<BlockPos> posses) {
        uniqueEdges.clear();
        // Use a set so shared edges are only stored once
        Set<String> seen = new HashSet<>();

        // The 12 edges of a unit cube (relative coordinates)
        int[][] cubeEdges = {
                {0,0,0, 1,0,0}, {1,0,0, 1,0,1}, {1,0,1, 0,0,1}, {0,0,1, 0,0,0}, // bottom
                {0,1,0, 1,1,0}, {1,1,0, 1,1,1}, {1,1,1, 0,1,1}, {0,1,1, 0,1,0}, // top
                {0,0,0, 0,1,0}, {1,0,0, 1,1,0}, {1,0,1, 1,1,1}, {0,0,1, 0,1,1}  // verticals
        };

        for (BlockPos pos : posses) {
            int ox = pos.getX();
            int oy = pos.getY();
            int oz = pos.getZ();
            if (LarsModClientConfig.oneLayer.getAsBoolean() && !LarsModClientConfig.layer.get().equals(oy)) continue;

            for (int[] e : cubeEdges) {
                // Make a unique key for this edge (order-independent)
                int x1 = ox + e[0], y1 = oy + e[1], z1 = oz + e[2];
                int x2 = ox + e[3], y2 = oy + e[4], z2 = oz + e[5];

                // Normalize so A→B and B→A are the same edge
                String key;
                if (x1 < x2 || (x1 == x2 && y1 < y2) || (x1 == x2 && y1 == y2 && z1 < z2)) {
                    key = x1 + "," + y1 + "," + z1 + "-" + x2 + "," + y2 + "," + z2;
                } else {
                    key = x2 + "," + y2 + "," + z2 + "-" + x1 + "," + y1 + "," + z1;
                }

                if (seen.add(key)) {
                    // Store the actual coordinates for later rendering
                    uniqueEdges.add(new float[]{x1, y1, z1, x2, y2, z2});
                }
            }
        }
    }
    public static void render(PoseStack stack, OrderedSubmitNodeCollector collector, Vec3 camPos) {
        if (uniqueEdges.isEmpty() || !LarsModClientConfig.showSphere.get()) return;

        stack.pushPose();
        try {
            stack.translate(-camPos.x, -camPos.y, -camPos.z);

            collector.submitCustomGeometry(stack, RenderTypes.lines(), (pose, consumer) -> {
                int color = ARGB.color(255, 128,255,255);
                float width = 2.0f;
                for (float[] edge : uniqueEdges) {

                    float x1 = edge[0], y1 = edge[1], z1 = edge[2];
                    float x2 = edge[3], y2 = edge[4], z2 = edge[5];

                    float nx = x2 - x1;
                    float ny = y2 - y1;
                    float nz = z2 - z1;

                    // Start vertex
                    consumer.addVertex(pose, x1, y1, z1)
                            .setColor(color)
                            .setNormal(pose, nx, ny, nz)
                            .setLineWidth(width);

                    // End vertex
                    consumer.addVertex(pose, x2, y2, z2)
                            .setColor(color)
                            .setNormal(pose, nx, ny, nz)
                            .setLineWidth(width);
                }
            });
        } finally {
            stack.popPose();
        }
    }
}
