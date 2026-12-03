package com.gps3d.client;


import com.gps3d.client.graph.GraphBuilder;
import com.gps3d.client.graph.TerrainGraph;
import com.gps3d.client.graph.Node;
import com.gps3d.client.navigation.GPSNavigator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;



public class GPS3DIAClient implements ClientModInitializer {

    private KeyBinding mapKey;

    private KeyBinding aiKey;

    private final com.gps3d.client.ai.AIAdvisor aiAdvisor =
        new com.gps3d.client.ai.AIAdvisor();
private KeyBinding scanKey;
    private KeyBinding startKey;
    private KeyBinding goalKey;
    private KeyBinding clearKey;

    private boolean hudVisible = true;
    
    
    private int graphTicks = 0;

    private static final int GRAPH_INTERVAL = 60;

    private static final int GRAPH_MIN_INTERVAL = 20;

    private final GraphBuilder graphBuilder = new GraphBuilder();
    private TerrainGraph graph = new TerrainGraph();

    private final GPSNavigator navigator = new GPSNavigator();
    private final com.gps3d.client.navigation.GlobalNavigationService
        globalNavigation =
            com.gps3d.client.navigation.GlobalNavigationService.getInstance();

    private ClientWorld lastWorld;
    private String warning = "";

    private KeyBinding registerKey(String name, int key) {

        return KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                name,
                InputUtil.Type.KEYSYM,
                key,
                "GPS 3D IA"
            )
        );
    }

    @Override
    public void onInitializeClient() {
        com.gps3d.client.worldmap.WorldMapAutoSave.register();
        com.gps3d.client.worldmap.WorldMapExplorer.register();

    


    var globalRenderer =
    new com.gps3d.client.render.GlobalRouteRenderer();

var routeRenderer =
        new com.gps3d.client.render.RouteRenderer();

    ClientTickEvents.END_CLIENT_TICK.register(client -> {

        if (client.player != null
            && client.world != null
            
            && client.player.age % 5 == 0) {

            if (globalNavigation.isActive()) {

    globalRenderer.render();

} else {

    routeRenderer.render(navigator);
}
        }
    });


        aiKey = registerKey(
            "Consultar IA",
            GLFW.GLFW_KEY_F7
        );

        mapKey = registerKey(
    "Abrir mapa GPS",
    GLFW.GLFW_KEY_7
);



        scanKey = registerKey(
            "Mostrar GPS", GLFW.GLFW_KEY_F8
        );

        startKey = registerKey(
            "Marcar origen", GLFW.GLFW_KEY_F9
        );

        goalKey = registerKey(
            "Marcar destino", GLFW.GLFW_KEY_F10
        );

        clearKey = registerKey(
            "Eliminar ruta", GLFW.GLFW_KEY_K
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null || client.world == null) {

                navigator.clear();
                globalNavigation.stop();
                graph = new TerrainGraph();
                
                warning = "";
                lastWorld = null;

                com.gps3d.client.navigation.NavigationRequest.clear();
                
                graphTicks = 0;
                return;
            }

            if (lastWorld != client.world) {

                navigator.clear();
                globalNavigation.stop();
                warning = "";
                graph = new TerrainGraph();

                graphTicks = GRAPH_INTERVAL;

                lastWorld = client.world;
            }

            com.gps3d.client.ui.GPSKeyControls.resolveConflict(client);

            while (aiKey.wasPressed()) {

                if (client.currentScreen == null) {

                    aiAdvisor.request(
                        client,
                        com.gps3d.client.ai.NavigationContext
                            .capture(client, navigator)
                    );
                }
            }

            while (mapKey.wasPressed()) {

    if (client.currentScreen == null) {
        client.setScreen(
            new com.gps3d.client.ui.GPSMapScreen()
        );
    }
}

while (scanKey.wasPressed()) {
                hudVisible = !hudVisible;
            }

            while (clearKey.wasPressed()) {

                com.gps3d.client.navigation.NavigationRequest.clear();

                navigator.clear();
                globalNavigation.stop();
                warning = "";
                notifyPlayer(client, "Ruta eliminada");
            }

            BlockPos pos = graphBuilder.findGround(
    client.world,
    client.player.getBlockPos()
);

if (pos == null ||
    !client.player.isOnGround() ||
    !pos.equals(client.player.getBlockPos())) {
    warning = "Suelo transitable no encontrado";
    return;
}

            Node current = new Node(
                pos.getX(),
                pos.getY(),
                pos.getZ()
            );

            while (startKey.wasPressed()) {

                graph = graphBuilder.build();

                if (graph.containsNode(current)) {

                    globalNavigation.stop();
                    com.gps3d.client.navigation.NavigationRequest.clear();
                    navigator.setStart(current);
                    warning = "";

                    notifyPlayer(client, "Punto A establecido");

                } else {

                    warning = "Origen no transitable";
                    notifyPlayer(client, warning);
                }
            }

            while (goalKey.wasPressed()) {

    graph = graphBuilder.build();

    Node start = navigator.getStart();

if (start != null) {
    start = current;
}

    Node target =
        new com.gps3d.client.navigation.TargetSelector()
            .selectTarget(graphBuilder);

    if (start == null) {

        warning = "Primero marca el punto A";

    } else if (target == null) {

        warning = "Apunta hacia un bloque valido";

    } else if (start.equals(target)) {

        warning = "Origen y destino son iguales";

    } else if (!graph.containsNode(start)) {

        warning = "Origen fuera del grafo";

    } else if (!graph.containsNode(target)) {

        warning = "Destino fuera del grafo o no transitable";

    } else {

        warning = "";
        globalNavigation.stop();
                    com.gps3d.client.navigation.NavigationRequest.clear();
                    navigator.setStart(current);
navigator.setGoal(target, graph);
    }

    notifyPlayer(
        client,
        warning.isEmpty()
            ? navigator.getStatus()
            : warning
    );
}

            if (client.player.isOnGround()) {
    navigator.updateProgress(current);
}

boolean navigationPending =
    com.gps3d.client.navigation.NavigationRequest.hasPending();

boolean navigationActive =
    globalNavigation.isActive()
    || (navigator.getGoal() != null
        && !navigator.getStatus().equals("Destino alcanzado"));

if (
    (navigationPending ||
        (navigationActive &&
            (++graphTicks >= GRAPH_INTERVAL ||
             (graphTicks >= GRAPH_MIN_INTERVAL &&
              !graph.containsNode(current)))))) {

    graphTicks = 0;
    graph = graphBuilder.build();

    if (client.player.isOnGround()
        && navigator.getGoal() != null
        && !navigator.getStatus().equals("Destino alcanzado")) {

        navigator.recalculate(current, graph);
    }
}

            {
    if (com.gps3d.client.navigation.NavigationRequest.hasPending()) {
        navigator.clear();
    }

    globalNavigation.tick(client, current, graph);
}

        });

        registerModernHud();

        System.out.println("[GPS3D] Navegacion inicializada");
    }

    private String formatNode(Node node) {

        if (node == null) {
            return "Sin establecer";
        }

        return node.x() + ", "
            + node.y() + ", "
            + node.z();
    }

    private void notifyPlayer(
        MinecraftClient client,
        String message
    ) {

        if (client.player != null) {

            client.player.sendMessage(
                Text.literal("[GPS3D] " + message),
                false
            );
        }
    }

    private void registerModernHud() {

        var modernHud =
            new com.gps3d.client.ui.GPSHudRenderer();

        var detector =
            new com.gps3d.client.safety.ThreatSnapshot();

        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
            .EVENT.register((context, tickCounter) -> {

                if (!hudVisible) return;

                var client =
                    net.minecraft.client.MinecraftClient.getInstance();

                if (client.player == null ||
                    client.world == null ||
                    client.options.hudHidden ||
                    client.currentScreen != null) {
                    return;
                }

                detector.update();
                var data =
                    com.gps3d.client.ui.GPSHudData.capture(
                        detector.getThreatCount(),
                        detector.getRiskLevel(), navigator
                    );

                modernHud.render(context, data);
            });
    }
}
