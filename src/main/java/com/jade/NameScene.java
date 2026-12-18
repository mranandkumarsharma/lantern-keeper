package com.jade;

import com.renderer.quads.Rectangle;
import com.ui.buttons.MenuButton;
import com.util.Constants;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/** Asks for a new level's name, then creates it from the template for the chosen difficulty. */
public class NameScene extends Scene {
    private final StringBuilder name = new StringBuilder();
    private final List<Rectangle> shown = new ArrayList<>();
    private String problem = "";
    private boolean redraw = true;
    private final List<MenuButton> buttons = new ArrayList<>();
    private boolean backspaceWasDown = false;

    public NameScene() {
        super.Scene("New level");
    }

    @Override
    public void init() {
        Window.getWindow().setColor(Constants.SKY_COLOR);
        KeyListener.takeTyped();
        Backdrop.scenery(this);
        Backdrop.panel(this, 310, 140, 660, 450);
        Backdrop.panel(this, 390, 420, 500, 70);
        difficultyButton(LevelTemplate.EASY, 355, MenuButton.GREEN);
        difficultyButton(LevelTemplate.MEDIUM, 555, MenuButton.ORANGE);
        difficultyButton(LevelTemplate.HARD, 755, MenuButton.RED);
    }

    private void difficultyButton(String difficulty, float x, org.joml.Vector4f color) {
        MenuButton button = new MenuButton(difficulty, x, 290, 170, 46, 2, () -> create(difficulty)).color(color);
        buttons.add(button);
        for (var component : button.getRenderComponents()) {
            addRenderComponent(component);
        }
    }

    @Override
    public void update(double dt) {
        for (char c : KeyListener.takeTyped().toCharArray()) {
            if ((Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == ' ') && name.length() < 20) {
                name.append(c);
                problem = "";
                redraw = true;
            }
        }
        boolean backspace = KeyListener.isKeyPressed(GLFW_KEY_BACKSPACE);
        if (backspace && !backspaceWasDown && name.length() > 0) {
            name.setLength(name.length() - 1);
            problem = "";
            redraw = true;
        }
        backspaceWasDown = backspace;

        if (KeyListener.isKeyPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().changeScene(0);
            return;
        }
        for (MenuButton button : buttons) {
            button.update(dt);
            if (Window.getScene() != this) return;
        }
        if (redraw) {
            draw();
        }
    }

    private void draw() {
        redraw = false;
        for (Rectangle rect : shown) {
            rect.setPosX(-5000);
        }
        shown.clear();
        line("Name your new level", 525, 3);
        line(name + "_", 437, 2.5f);
        line("Then click a difficulty:", 370, 1.5f);
        line(problem, 210, 1.5f);
        line("Esc: cancel", 160, 1.5f);
    }

    private void line(String text, float y, float scale) {
        for (Rectangle rect : MenuButton.centredText(text, y, scale)) {
            shown.add(rect);
            addRenderComponent(rect);
        }
    }

    private void create(String difficulty) {
        String chosen = name.toString().trim();
        String wanted = null;
        if (chosen.isEmpty()) {
            wanted = "Type a name first.";
        } else if (new File("assets/levels/" + chosen + ".level").exists()) {
            wanted = "A level with that name already exists.";
        }
        if (wanted != null) {
            redraw |= !wanted.equals(problem);
            problem = wanted;
            return;
        }

        gameObjects.addAll(LevelTemplate.build(difficulty));
        if (!export(chosen, difficulty)) {
            gameObjects.clear();
            problem = "Could not save that level. Try another name.";
            redraw = true;
            return;
        }
        Constants.CURRENT_LEVEL = chosen;
        Window.getWindow().changeScene(0);
    }
}
