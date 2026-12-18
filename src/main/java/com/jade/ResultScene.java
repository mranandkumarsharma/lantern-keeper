package com.jade;

import com.ui.buttons.MenuButton;
import com.util.Constants;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

/** Shown after a level: what happened, and where to go next. */
public class ResultScene extends Scene {
    private final boolean won;
    private final List<MenuButton> buttons = new ArrayList<>();
    private Runnable primary;

    public ResultScene(boolean won) {
        super.Scene("Result");
        this.won = won;
    }

    @Override
    public void init() {
        com.dataStructure.AssetPool.getSound("assets/sounds/theme.wav").stop();
        com.dataStructure.AssetPool.getSound("assets/sounds/invincible.wav").stop();
        Window window = Window.getWindow();
        window.setColor(Constants.SKY_COLOR);

        int stage = LevelTemplate.stageOf(Constants.CURRENT_LEVEL);
        boolean hasNext = won && stage > 0 && stage < LevelTemplate.STAGES;
        String heading = won ? "LEVEL COMPLETE" : "YOUR LIGHT WENT OUT";
        String detail = hasNext ? "Level " + (stage + 1) + " is now unlocked."
                : won && stage == LevelTemplate.STAGES ? "You lit the way through all five levels."
                : won ? "Well done." : "Try again. Beacons and embers keep the lantern alive.";

        Backdrop.scenery(this);
        Backdrop.panel(this, 370, 180, 540, 340);
        Backdrop.title(this, heading, 440, 3.2f);
        Backdrop.text(this, detail, 640, 375, 1.5f, MenuButton.MUTED);

        if (hasNext) {
            primary = () -> {
                Constants.CURRENT_LEVEL = "Level " + (stage + 1);
                window.changeScene(1);
            };
            add(new MenuButton("Next level", 490, 300, 300, 54, 2, primary), true);
            add(new MenuButton("Play again", 420, 225, 210, 46, 1.6f, () -> window.changeScene(1)), false);
            add(new MenuButton("All levels", 650, 225, 210, 46, 1.6f, () -> window.changeScene(6)), false);
        } else {
            primary = () -> window.changeScene(1);
            add(new MenuButton(won ? "Play again" : "Try again", 490, 300, 300, 54, 2, primary), true);
            add(new MenuButton("All levels", 535, 225, 210, 46, 1.6f, () -> window.changeScene(6)), false);
        }
    }

    private void add(MenuButton button, boolean main) {
        buttons.add(button.color(main ? MenuButton.AMBER : MenuButton.SLATE));
        for (var component : button.getRenderComponents()) {
            addRenderComponent(component);
        }
    }

    @Override
    public void update(double dt) {
        for (MenuButton button : buttons) {
            button.update(dt);
            if (Window.getScene() != this) return;
        }
        if (KeyListener.wasPressed(GLFW_KEY_ENTER)) {
            primary.run();
        } else if (KeyListener.wasPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().changeScene(6);
        }
    }
}
