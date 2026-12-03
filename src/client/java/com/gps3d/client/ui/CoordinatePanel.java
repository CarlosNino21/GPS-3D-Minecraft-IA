package com.gps3d.client.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class CoordinatePanel {

    private final TextFieldWidget xField;
    private final TextFieldWidget yField;
    private final TextFieldWidget zField;

    private final int x;
    private final int y;
    private final int width;
    private final int color;
    private final String title;

    public CoordinatePanel(
        TextRenderer renderer,
        int x,
        int y,
        int width,
        String title,
        int color
    ) {

        this.x = x;
        this.y = y;
        this.width = width;
        this.title = title;
        this.color = color;

        int fieldWidth = (width - 32) / 3;

        xField = createField(
            renderer, x + 8, y + 34,
            fieldWidth, "X"
        );

        yField = createField(
            renderer, x + 12 + fieldWidth,
            y + 34, fieldWidth, "Y"
        );

        zField = createField(
            renderer, x + 16 + fieldWidth * 2,
            y + 34, fieldWidth, "Z"
        );
    }

    private TextFieldWidget createField(
        TextRenderer renderer,
        int x,
        int y,
        int width,
        String axis
    ) {

        TextFieldWidget field =
            new TextFieldWidget(
                renderer,
                x, y, width, 20,
                Text.literal(axis)
            );

        field.setMaxLength(10);

        field.setTextPredicate(
            value -> value.matches("-?\\d*")
        );

        field.setText("");

        return field;
    }

    public List<TextFieldWidget> getFields() {
        return List.of(xField, yField, zField);
    }

    public void setPosition(BlockPos pos) {

        if (pos == null) {

            xField.setText("");
            yField.setText("");
            zField.setText("");

            return;
        }

        xField.setText(
            Integer.toString(pos.getX())
        );

        yField.setText(
            Integer.toString(pos.getY())
        );

        zField.setText(
            Integer.toString(pos.getZ())
        );
    }

    public BlockPos getPosition() {

        try {

            int px = Integer.parseInt(
                xField.getText()
            );

            int py = Integer.parseInt(
                yField.getText()
            );

            int pz = Integer.parseInt(
                zField.getText()
            );

            if (Math.abs((long) px) >= 30000000L ||
                Math.abs((long) pz) >= 30000000L) {
                return null;
            }

            return new BlockPos(px, py, pz);

        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean isEditing() {

        return xField.isFocused()
            || yField.isFocused()
            || zField.isFocused();
    }

    public void renderBackground(
        DrawContext context,
        TextRenderer renderer
    ) {

        context.fill(
            x, y,
            x + width, y + 62,
            0xFF1C252E
        );

        context.fill(
            x, y,
            x + 2, y + 62,
            color
        );

        context.drawTextWithShadow(
            renderer,
            title,
            x + 8, y + 7,
            color
        );

        int fieldWidth = (width - 32) / 3;

        context.drawTextWithShadow(
            renderer, "X",
            x + 8, y + 23,
            0xFF9CAAB8
        );

        context.drawTextWithShadow(
            renderer, "Y",
            x + 12 + fieldWidth,
            y + 23,
            0xFF9CAAB8
        );

        context.drawTextWithShadow(
            renderer, "Z",
            x + 16 + fieldWidth * 2,
            y + 23,
            0xFF9CAAB8
        );
    }
}
