package com.jade;

import com.renderer.quads.Label;
import com.renderer.quads.Rectangle;
import com.util.Constants;
import org.joml.Vector2f;

/** The line of help at the bottom of the level editor. */
class HintBar {
    private static final String HELP = "Pick a block, then click or drag to place.   Right-drag: erase.   " +
            "Cmd+Z: undo.   Two-finger scroll or A/D: move along.   Esc: put block down.   M: menu";

    private Label label;
    private String message = HELP;
    private double messageTime = 0;

    void start() {
        Rectangle back = new Rectangle(Constants.BG_COLOR);
        back.setZIndex(2);
        back.setPosX(0);
        back.setPosY(0);
        back.setWidth(1280);
        back.setHeight(26);
        Window.getScene().addRenderComponent(back);
        label = new Label(Constants.DEFAULT_FONT_TEXTURE, HELP, new Vector2f(10, 6));
        label.setZIndex(3);
        for (Rectangle rect : label.getRenderComponents()) {
            Window.getScene().addRenderComponent(rect);
        }
    }

    void beginStep(double dt) {
        messageTime -= dt;
        if (messageTime <= 0) {
            message = HELP;
        }
    }

    void say(String text, double seconds) {
        // A timed message is not replaced by a hover name.
        if (seconds > 0 || messageTime <= 0) {
            message = text;
            messageTime = seconds;
        }
    }

    void show() {
        if (!label.getText().equals(message)) {
            label.setText(message);
        }
    }
}
