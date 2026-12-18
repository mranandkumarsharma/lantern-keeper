package com.jade;

import com.ui.buttons.MenuButton;
import com.util.Constants;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

/** Choosing what to play: the difficulty, then one of the unlocked levels. */
public class StageScene extends Scene {
    private static final Vector4f WHITE = new Vector4f(1, 1, 1, 1);
    private static final Vector4f DIM = new Vector4f(0.40f, 0.43f, 0.55f, 1);
    private final List<MenuButton> buttons = new ArrayList<>();

    public StageScene() {
        super.Scene("Choose a level");
    }

    @Override
    public void init() {
        com.dataStructure.AssetPool.getSound("assets/sounds/theme.wav").stop();
        com.dataStructure.AssetPool.getSound("assets/sounds/invincible.wav").stop();
        Window window = Window.getWindow();
        window.setColor(Constants.SKY_COLOR);

        Backdrop.scenery(this);
        Backdrop.title(this, "SELECT A LEVEL", 590, 3.6f);

        // Difficulty, as one segmented control.
        Backdrop.panel(this, 424, 498, 432, 56);
        Difficulty[] all = Difficulty.values();
        for (int i = 0; i < all.length; i++) {
            Difficulty d = all[i];
            add(new MenuButton(d.label, 432 + i * 140, 504, 136, 44, 1.6f, () -> {
                window.setDifficulty(d);
                window.changeScene(6);
            }), d == window.difficulty() ? MenuButton.SELECTED : MenuButton.SLATE);
        }
        Backdrop.text(this, "Lantern lasts " + (int) window.difficulty().burnTime + " seconds",
                640, 466, 1.3f, MenuButton.MUTED);

        for (int n = 1; n <= LevelTemplate.STAGES; n++) {
            card(window, n, 90 + (n - 1) * 224);
        }

        add(new MenuButton("Back", 420, 90, 200, 48, 1.7f, () -> window.changeScene(3)), MenuButton.SLATE);
        add(new MenuButton("My levels", 660, 90, 200, 48, 1.7f,
                () -> window.openLevelList(0, true)), MenuButton.SLATE);
    }

    private void card(Window window, int n, float x) {
        boolean open = window.isUnlocked(n);
        boolean done = n <= window.completed();
        boolean current = open && !done;
        float y = 180;
        MenuButton card = new MenuButton("", x, y, 204, 252, 1, () -> {
            Constants.CURRENT_LEVEL = "Level " + n;
            window.changeScene(1);
        });
        Vector4f face = open ? new Vector4f(0.105f, 0.125f, 0.22f, 1) : new Vector4f(0.065f, 0.075f, 0.135f, 1);
        card.color(face);
        for (var component : card.getRenderComponents()) {
            addRenderComponent(component);
        }
        if (open) buttons.add(card);

        float middle = x + 102;
        Backdrop.text(this, "LEVEL " + n, middle, y + 222, 1.2f, current ? MenuButton.AMBER : DIM);
        Backdrop.text(this, LevelTemplate.nameOf(n), middle, y + 192, 1.7f, open ? WHITE : DIM);
        if (open) {
            String[] facts = LevelTemplate.factsOf(n);
            for (int i = 0; i < facts.length; i++) {
                Backdrop.text(this, facts[i], middle, y + 146 - i * 26, 1.3f, MenuButton.MUTED);
            }
            // Only the level to play next is highlighted.
            if (current) {
                Backdrop.box(this, x + 22, y + 20, 160, 40, 10, MenuButton.AMBER, 2);
                Backdrop.text(this, "Play", middle, y + 31, 1.5f, MenuButton.INK);
            } else {
                Backdrop.text(this, "Completed", middle, y + 31, 1.4f, MenuButton.MUTED);
            }
        } else {
            padlock(middle, y + 92, face);
            Backdrop.text(this, "Finish level " + (n - 1), middle, y + 31, 1.3f, DIM);
        }
    }

    private void padlock(float x, float y, Vector4f face) {
        Backdrop.box(this, x - 17, y + 8, 34, 44, 17, DIM, 2);
        Backdrop.box(this, x - 10, y + 15, 20, 30, 10, face, 2);
        Backdrop.box(this, x - 25, y - 14, 50, 40, 8, DIM, 2);
        Backdrop.box(this, x - 4, y - 2, 8, 16, 4, face, 2);
    }

    private void add(MenuButton button, Vector4f color) {
        buttons.add(button.color(color));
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
        if (KeyListener.wasPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().changeScene(3);
        }
    }
}
