package com.gps3d.client.ui;

import com.gps3d.client.worldmap.WorldMapCache;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.math.BlockPos;
import com.gps3d.client.map.MapSelection;
import com.gps3d.client.map.HeightMode;
import org.lwjgl.glfw.GLFW;

public class GPSMapScreen extends Screen {

    private final WorldMapCache scanner =
        WorldMapCache.getInstance();

    private final MapSelection selection =
    MapSelection.getInstance();

private CoordinatePanel originPanel;
private CoordinatePanel destinationPanel;

private String feedback = "";

    private final com.gps3d.client.navigation.GlobalNavigationService
        navigation =
            com.gps3d.client.navigation.GlobalNavigationService.getInstance();

    private BlockPos displayedOrigin;
    private BlockPos displayedDestination;

    private BlockPos visualOrigin() {

        if (navigation.isActive() ||
            "Destino alcanzado".equals(navigation.getStatus())) {

            BlockPos pos = navigation.getDisplayOrigin();

            if (pos != null) return pos;
        }

        return selection.getOrigin();
    }

    private BlockPos visualDestination() {

        if (navigation.isActive() ||
            "Destino alcanzado".equals(navigation.getStatus())) {

            BlockPos pos = navigation.getDisplayDestination();

            if (pos != null) return pos;
        }

        return selection.getDestination();
    }

    private void synchronizePanels() {

    if (originPanel == null ||
        destinationPanel == null) {

        return;
    }

        BlockPos a = visualOrigin();
        BlockPos b = visualDestination();

        if (!originPanel.isEditing() &&
            !java.util.Objects.equals(displayedOrigin, a)) {

            originPanel.setPosition(a);
            displayedOrigin = a;
        }

        if (!destinationPanel.isEditing() &&
            !java.util.Objects.equals(displayedDestination, b)) {

            destinationPanel.setPosition(b);
            displayedDestination = b;
        }
    }
private boolean navigationRequested = false;

private static final int MAP_TOP = 126;

private final com.gps3d.client.render.MapRouteRenderer
    mapRouteRenderer =
        new com.gps3d.client.render.MapRouteRenderer();

private final com.gps3d.client.render.MapRenderCache
    mapRenderCache =
        new com.gps3d.client.render.MapRenderCache();

private double centerX;
    private double centerZ;
    private double zoom = 2.0;
    private boolean initialized = false;

    public GPSMapScreen() {
        super(Text.literal("GPS 3D IA"));
    }

    @Override
    protected void init() {

    int panelWidth = (width - 36) / 2;
    int secondX = 24 + panelWidth;

    originPanel = new CoordinatePanel(
        textRenderer, 12, 32,
        panelWidth, "ORIGEN A", 0xFF38A9FF
    );

    destinationPanel = new CoordinatePanel(
        textRenderer, secondX, 32,
        panelWidth, "DESTINO B", 0xFFFF5555
    );

    originPanel.getFields().forEach(
        field -> addDrawableChild(field)
    );

    destinationPanel.getFields().forEach(
        field -> addDrawableChild(field)
    );

    originPanel.setPosition(selection.getOrigin());
    destinationPanel.setPosition(
        selection.getDestination()
    );

    int buttonWidth = (panelWidth - 4) / 2;

    addDrawableChild(
        ButtonWidget.builder(
            Text.literal("Aplicar A"),
            button -> applyCoordinates(true)
        ).dimensions(
            12, 98, buttonWidth, 20
        ).build()
    );

    addDrawableChild(
        ButtonWidget.builder(
            Text.literal("Mi ubicacion"),
            button -> {
                navigation.stop();

displayedOrigin = null;

selection.useCurrentPosition();
                originPanel.setPosition(
                    selection.getOrigin()
                );

                if (client.player != null) {
                    centerX = client.player.getX();
                    centerZ = client.player.getZ();
                }

                feedback = "Origen actualizado";
            }
        ).dimensions(
            16 + buttonWidth, 98,
            buttonWidth, 20
        ).build()
    );

    addDrawableChild(
        ButtonWidget.builder(
            Text.literal("Aplicar B"),
            button -> applyCoordinates(false)
        ).dimensions(
            secondX, 98, buttonWidth, 20
        ).build()
    );

    addDrawableChild(
        ButtonWidget.builder(
            Text.literal("Elegir B"),
            button -> {
                selection.setMode(
                    MapSelection.SelectionMode.DESTINATION
                );
                feedback = "Selecciona el destino en el mapa";
            }
        ).dimensions(
            secondX + buttonWidth + 4,
            98, buttonWidth, 20
        ).build()
    );

    addDrawableChild(
        ButtonWidget.builder(
            Text.literal("Iniciar navegacion"),
            button -> {
                if (selection.isReady()) {
                    navigationRequested =
    com.gps3d.client.navigation.NavigationRequest.submit(
        selection.getOrigin(),
        selection.getDestination(),
        selection.isAutomaticOrigin(), selection.getOriginHeightMode(), selection.getDestinationHeightMode()
    );

if (navigationRequested) {
    feedback = "Ruta solicitada";
    client.setScreen(null);
} else {
    feedback = "No se pudo solicitar la ruta";
}
                } else {
                    feedback = "Selecciona los puntos A y B";
                }
            }
        ).dimensions(
            width - 142, height - 25,
            130, 20
        ).build()
    );

        if (!initialized && client.player != null) {
            centerX = client.player.getX();
            centerZ = client.player.getZ();
            initialized = true;
        }
    }

    @Override
    public void render(
        DrawContext context,
        int mouseX,
        int mouseY,
        float delta
    ) {
        synchronizePanels();

        context.fill(0, 0, width, height, 0xFF101419);

        int left = 12;
        int top = MAP_TOP;
        int right = width - 12;
        int bottom = height - 32;

        int midX = (left + right) / 2;
        int midY = (top + bottom) / 2;

        context.enableScissor(left, top, right, bottom);

        mapRenderCache.render(
    context,
    left, top,
    right, bottom,
    centerX, centerZ,
    zoom
);
mapRouteRenderer.render(
    context,
    centerX, centerZ, zoom,
    midX, midY,
    left, top, right, bottom
);

if (client.player != null) {

    int playerX = midX + (int) (
                (client.player.getX() - centerX) * zoom
            );

            int playerZ = midY + (int) (
                (client.player.getZ() - centerZ) * zoom
            );

            context.fill(
                playerX - 5, playerZ - 5,
                playerX + 5, playerZ + 5,
                0xFFFFFFFF
            );

            context.fill(
                playerX - 3, playerZ - 3,
                playerX + 3, playerZ + 3,
                0xFF38A9FF
            );

            context.drawTextWithShadow(
                textRenderer,
                "Tu posicion",
                playerX + 9, playerZ - 4,
                0xFFFFFFFF
            );
        }

        drawMarker(context, visualOrigin(),
    midX, midY, "A", 0xFF38A9FF);

drawMarker(context, visualDestination(),
    midX, midY,
    navigation.isActive() &&
    !navigation.isDestinationConfirmed()
        ? "B?" : "B",
    0xFFFF5555);

context.disableScissor();

        context.fill(
            0, 0, width, 32,
            0xFF1B232C
        );

        context.drawTextWithShadow(
            textRenderer,
            "GPS 3D IA | WORLD MAP",
            12, 12, 0xFF55E0A0
        );

        int cursorX = (int) Math.floor(
            centerX + (mouseX - midX) / zoom
        );

        int cursorZ = (int) Math.floor(
            centerZ + (mouseY - midY) / zoom
        );

        context.drawTextWithShadow(
            textRenderer,
            "X: " + cursorX + "  Z: " + cursorZ,
            12, height - 22,
            0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer,
            "Zoom: " + String.format("%.2f", zoom),
            width - 90, 12,
            0xFFFFFFFF
        );

        context.drawTextWithShadow(
    textRenderer,
    "Seleccion: " +
    (selection.getMode() == MapSelection.SelectionMode.ORIGIN
        ? "Origen A" : "Destino B"),
    12, 22, 0xFF55E0A0
);

context.drawTextWithShadow(
    textRenderer,
    feedback.isEmpty() ? "A: origen | B: destino | R: posicion" : feedback,
    12, height - 11, 0xFFAAB5C0
);

originPanel.renderBackground(context, textRenderer);
destinationPanel.renderBackground(context, textRenderer);



super.render(context, mouseX, mouseY, delta);
    }

    private void drawMarker(
        DrawContext context,
        BlockPos pos,
        int midX,
        int midY,
        String label,
        int color
    ) {
        if (pos == null) return;

        double sx = midX +
            (pos.getX() + 0.5 - centerX) * zoom;

        double sy = midY +
            (pos.getZ() + 0.5 - centerZ) * zoom;

        if (sx < 12 || sx >= width - 12 ||
            sy < MAP_TOP || sy >= height - 32) {
            return;
        }

        int x = (int) sx;
        int y = (int) sy;

        context.fill(
            x - 7, y - 7,
            x + 7, y + 7,
            0xFFFFFFFF
        );

        context.fill(
            x - 6, y - 6,
            x + 6, y + 6,
            color
        );

        context.drawCenteredTextWithShadow(
            textRenderer, label,
            x, y - 4, 0xFFFFFFFF
        );
    }

    @Override
    public boolean mouseClicked(
        double mouseX,
        double mouseY,
        int button
    ) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT
            && mouseX >= 12
            && mouseX < width - 12
            && mouseY >= MAP_TOP
            && mouseY < height - 32) {

            int midX = width / 2;
            int midY = (MAP_TOP + height - 32) / 2;

            int x = (int) Math.floor(
                centerX + (mouseX - midX) / zoom
            );

            int z = (int) Math.floor(
                centerZ + (mouseY - midY) / zoom
            );

            if (Math.abs((long) x) >= 30000000L ||
                Math.abs((long) z) >= 30000000L) {
                return true;
            }

            navigation.stop();

            int surface = scanner.getSurfaceY(x, z);

if (surface == Integer.MIN_VALUE ||
    surface < client.world.getBottomY() ||
    surface + 1 >= client.world.getTopY()) {

    if (client.player == null) return true;

    selection.select(
        x,
        client.player.getBlockY(),
        z,
        HeightMode.PROVISIONAL
    );

    feedback = "Altura provisional: terreno desconocido";

} else {

    selection.select(
        x,
        surface + 1,
        z,
        HeightMode.SURFACE
    );

    feedback = "Altura de superficie identificada";
}
originPanel.setPosition(selection.getOrigin());
            destinationPanel.setPosition(selection.getDestination());

            return true;
        }

        return super.mouseClicked(
            mouseX, mouseY, button
        );
    }

    @Override
    public boolean mouseScrolled(
        double mouseX,
        double mouseY,
        double horizontalAmount,
        double verticalAmount
    ) {

        zoom = Math.max(
            0.05,
            Math.min(
                16.0,
                zoom * Math.pow(1.25, verticalAmount)
            )
        );

        return true;
    }

    @Override
    public boolean mouseDragged(
        double mouseX,
        double mouseY,
        int button,
        double deltaX,
        double deltaY
    ) {

        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            centerX -= deltaX / zoom;
            centerZ -= deltaY / zoom;
            return true;
        }

        return super.mouseDragged(
            mouseX, mouseY, button, deltaX, deltaY
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(
        int keyCode,
        int scanCode,
        int modifiers
    ) {

        if (originPanel.isEditing() ||
    destinationPanel.isEditing()) {

    return super.keyPressed(
        keyCode, scanCode, modifiers
    );
}

if (keyCode == GLFW.GLFW_KEY_A) {
    selection.setMode(
        MapSelection.SelectionMode.ORIGIN
    );
    return true;
}

if (keyCode == GLFW.GLFW_KEY_B) {
    selection.setMode(
        MapSelection.SelectionMode.DESTINATION
    );
    return true;
}

if (keyCode == GLFW.GLFW_KEY_R) {

    navigation.stop();
    displayedOrigin = null;
    navigation.stop();

displayedOrigin = null;

selection.useCurrentPosition();
    return true;
}

if (keyCode == GLFW.GLFW_KEY_7) {
            close();
            return true;
        }

        return super.keyPressed(
            keyCode, scanCode, modifiers
        );
    }

    private void applyCoordinates(boolean origin) {

        CoordinatePanel panel =
            origin ? originPanel : destinationPanel;

        BlockPos pos = panel.getPosition();

        if (pos == null) {
            feedback = "Coordenadas invalidas";
            return;
        }

        if (client.world != null &&
            (pos.getY() < client.world.getBottomY() ||
             pos.getY() >= client.world.getTopY())) {

            feedback = "Altura fuera de la dimension";
            return;
        }

        if (origin) {
            selection.setOrigin(
                pos.getX(), pos.getY(), pos.getZ()
            );
        } else {
            selection.setDestination(
                pos.getX(), pos.getY(), pos.getZ()
            );
        }

        navigation.stop();

        centerX = pos.getX();
        centerZ = pos.getZ();

        feedback = origin
            ? "Origen actualizado"
            : "Destino actualizado";
    }

    public boolean isNavigationRequested() {
        return navigationRequested;
    }
}
