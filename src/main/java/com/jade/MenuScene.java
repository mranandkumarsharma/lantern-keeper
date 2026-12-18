package com.jade;

import com.dataStructure.AssetPool;
import com.ui.buttons.MenuButton;
import com.util.Constants;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

/** The start screen (Play, Settings) and its settings page. */
public class MenuScene extends Scene {
    private final boolean settings;
    private final List<MenuButton> buttons = new ArrayList<>();

    public MenuScene(boolean settings) {
        super.Scene(settings ? "Settings" : "Menu");
        this.settings = settings;
    }

    @Override
    public void init() {
        AssetPool.getSound("assets/sounds/theme.wav").stop();
        AssetPool.getSound("assets/sounds/invincible.wav").stop();
        Window.getWindow().setColor(Constants.SKY_COLOR);
        Window window = Window.getWindow();

        Backdrop.scenery(this);
        if (!settings) {
            Backdrop.sprite(this, "character_and_enemies_32", 0, 592, 520, 96, 96);
            Backdrop.title(this, "LANTERN KEEPER", 440, 5.2f);
            Backdrop.text(this, "Keep the light alive.", 640, 388, 1.7f, MenuButton.MUTED);
            button("Play", 275, () -> window.changeScene(6)).color(MenuButton.AMBER);
            button("Settings", 205, () -> window.changeScene(4));
            int done = window.completed();
            Backdrop.text(this, done + " of " + LevelTemplate.STAGES + " levels completed",
                    640, 160, 1.3f, MenuButton.MUTED);
        } else {
            Backdrop.title(this, "SETTINGS", 585, 3.6f);
            Backdrop.panel(this, 440, 292, 400, 248);
            button("Sound: " + (window.isSoundOn() ? "On" : "Off"), 465, () -> {
                window.toggleSound();
                window.changeScene(4);
            }).color(window.isSoundOn() ? MenuButton.GREEN : MenuButton.SLATE);
            button("Level editor", 390, () -> window.changeScene(0));
            button("Back", 315, () -> window.changeScene(3));

            Backdrop.panel(this, 390, 70, 500, 190);
            Backdrop.text(this, "CONTROLS", 640, 226, 1.3f, MenuButton.AMBER);
            String[][] controls = {{"Move", "Arrows or A / D"}, {"Jump", "Space, Up or W"},
                    {"Fireball", "S or Down"}, {"Leave a level", "Esc"}, {"Leave the editor", "M"}};
            for (int i = 0; i < controls.length; i++) {
                float y = 194 - i * 27;
                Backdrop.text(this, controls[i][0], 530, y, 1.3f, MenuButton.MUTED);
                Backdrop.text(this, controls[i][1], 745, y, 1.3f, new org.joml.Vector4f(1, 1, 1, 1));
            }
        }
    }

    private MenuButton button(String caption, float y, Runnable action) {
        MenuButton button = new MenuButton(caption, y, action);
        buttons.add(button);
        for (var component : button.getRenderComponents()) {
            addRenderComponent(component);
        }
        return button;
    }

    @Override
    public void update(double dt) {
        for (MenuButton button : buttons) {
            button.update(dt);
            if (Window.getScene() != this) return;
        }
        if (settings && KeyListener.wasPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().changeScene(3);
        }
    }
}
