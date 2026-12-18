package com.jade;

import com.component.LevelEditorControls;
import com.renderer.quads.Rectangle;
import com.ui.buttons.MenuButton;
import com.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** The row of buttons along the top of the level editor. */
class Toolbar {
    static final float BOTTOM = 636;

    private final LevelEditorScene scene;
    private final List<MenuButton> buttons = new ArrayList<>();
    private double deleteAsked = 0;

    Toolbar(LevelEditorScene scene) {
        this.scene = scene;
    }

    void start() {
        Rectangle back = new Rectangle(Constants.BG_COLOR);
        back.setZIndex(1);
        back.setPosX(0);
        back.setPosY(BOTTOM);
        back.setWidth(1280);
        back.setHeight(672 - BOTTOM);
        scene.addRenderComponent(back);

        LevelEditorControls controls = scene.mouseCursor.getComponent(LevelEditorControls.class);
        button("Undo", controls::undo);
        button("Redo", controls::redo);
        button("Save", MenuButton.GREEN, () -> {
            if (save()) scene.hint("Saved " + Constants.CURRENT_LEVEL, 2);
        });
        button("Test", MenuButton.ORANGE, () -> {
            if (!save()) return;
            Window.getWindow().changeScene(1);
        });
        button("Restart", () -> {
            controls.replaceAll(LevelTemplate.build(LevelTemplate.difficultyOf(Constants.CURRENT_LEVEL)));
            scene.camera.position().x = 0;
            scene.hint("Level restarted from its starting layout. Undo brings your blocks back.", 4);
        });
        button("Delete", MenuButton.RED, this::delete);
        button("New", () -> {
            if (!save()) return;
            Window.getWindow().changeScene(5);
        });
        button("Open", () -> {
            if (!save()) return;
            Window.getWindow().openLevelList(0);
        });
        button("Menu", () -> {
            if (!save()) return;
            Window.getWindow().changeScene(3);
        });

        String difficulty = LevelTemplate.difficultyOf(Constants.CURRENT_LEVEL);
        String title = Constants.CURRENT_LEVEL + (difficulty.isEmpty() || difficulty.startsWith("Stage") ? "" : "  (" + difficulty + ")");
        for (Rectangle rect : MenuButton.centredText(title, 646, 1.5f)) {
            rect.setPosX(rect.getPosX() + 1070 - 640);
            scene.addRenderComponent(rect);
        }
    }

    private void button(String caption, org.joml.Vector4f color, Runnable action) {
        button(caption, action).color(color);
    }

    private MenuButton button(String caption, Runnable action) {
        MenuButton button = new MenuButton(caption, 8 + buttons.size() * 94, 640, 88, 28, 1.5f, action);
        buttons.add(button);
        for (var component : button.getRenderComponents()) {
            scene.addRenderComponent(component);
        }
        return button;
    }

    private boolean save() {
        boolean saved = scene.export(Constants.CURRENT_LEVEL);
        if (!saved) {
            scene.hint("Could not save " + Constants.CURRENT_LEVEL + ". Your last save is unchanged.", 5);
        }
        return saved;
    }

    private void delete() {
        String level = Constants.CURRENT_LEVEL;
        if (LevelTemplate.stageOf(level) > 0) {
            scene.hint("The built-in levels cannot be deleted. Restart puts one back.", 3);
        } else if (deleteAsked <= 0) {
            deleteAsked = 4;
            scene.hint("Click Delete again to delete \"" + level + "\".", 4);
        } else {
            // Moved aside rather than erased, so a mistake can be undone.
            File file = new File("assets/levels/" + level + ".level");
            try {
                if (file.exists()) {
                    File bin = new File("assets/levels/deleted");
                    Files.createDirectories(bin.toPath());
                    Files.move(file.toPath(), new File(bin, level + "-" + System.currentTimeMillis() + ".level").toPath());
                }
                Constants.CURRENT_LEVEL = "Level 1";
                Window.getWindow().openLevelList(0);
            } catch (IOException e) {
                scene.hint("Could not delete: " + e.getMessage(), 4);
            }
        }
    }

    void update(double dt) {
        deleteAsked -= dt;
        for (MenuButton button : buttons) {
            button.update(dt);
            if (Window.getScene() != scene) return;
        }
    }
}
