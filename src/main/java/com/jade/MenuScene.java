package com.jade;

import com.dataStructure.AssetPool;
import com.renderer.quads.Rectangle;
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
        AssetPool.getSound("assets/sounds/main-theme-overworld.ogg").stop();
        AssetPool.getSound("assets/sounds/invincible.ogg").stop();
        Window.getWindow().setColor(Constants.SKY_COLOR);
        Window window = Window.getWindow();

        Backdrop.scenery(this);
        if (!settings) {
            Backdrop.title(this, "SUPER MARIO", 500, 7);
            Backdrop.panel(this, 470, 230, 340, 220);
            button("Play", 355, () -> window.changeScene(1)).color(MenuButton.GREEN);
            button("Settings", 270, () -> window.changeScene(4));
        } else {
            Backdrop.title(this, "SETTINGS", 560, 4);
            Backdrop.panel(this, 470, 270, 340, 260);
            button("Sound: " + (window.isSoundOn() ? "On" : "Off"), 450, () -> {
                window.toggleSound();
                window.changeScene(4);
            }).color(window.isSoundOn() ? MenuButton.GREEN : MenuButton.GRAY);
            button("Level Editor", 370, () -> window.changeScene(0)).color(MenuButton.ORANGE);
            button("Back", 290, () -> window.changeScene(3)).color(MenuButton.GRAY);
            Backdrop.panel(this, 300, 150, 680, 100);
            text("Move: arrows or A / D     Jump: Space / Up / W     Fireball (fire Mario only): S or Down", 207, 1.35f);
            text("Esc: leave a level     M: leave the editor (saves the level)", 172, 1.35f);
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

    private void text(String caption, float y, float scale) {
        for (Rectangle rect : MenuButton.centredText(caption, y, scale)) {
            addRenderComponent(rect);
        }
    }

    @Override
    public void update(double dt) {
        for (MenuButton button : buttons) {
            button.update(dt);
            if (Window.getScene() != this) return;
        }
        if (settings && KeyListener.isKeyPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().changeScene(3);
        }
    }
}
