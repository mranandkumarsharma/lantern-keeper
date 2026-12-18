package com.jade;

import com.ui.buttons.MenuButton;
import com.util.Constants;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

/** Choosing one of the levels, to edit or to play. */
public class LevelListScene extends Scene {
    private static final int PER_PAGE = 7;
    private final List<MenuButton> buttons = new ArrayList<>();
    private final int page;

    private final boolean toPlay;

    public LevelListScene(int page, boolean toPlay) {
        this.toPlay = toPlay;
        super.Scene("Open level");
        this.page = page;
    }

    @Override
    public void init() {
        Window.getWindow().setColor(Constants.SKY_COLOR);
        String[] files = new File("assets/levels").list((dir, file) -> file.endsWith(".level"));
        if (files == null) files = new String[0];
        if (toPlay) {
            // The five built-in levels are played from their own screen, in order.
            files = Arrays.stream(files)
                    .filter(f -> LevelTemplate.stageOf(f.substring(0, f.length() - ".level".length())) == 0)
                    .toArray(String[]::new);
        }
        Arrays.sort(files, String.CASE_INSENSITIVE_ORDER);

        Backdrop.scenery(this);
        // The panel is only as tall as the list on this page.
        int rows = Math.max(1, Math.min(files.length - page * PER_PAGE, PER_PAGE));
        Backdrop.panel(this, 420, 566 - rows * 56 - 10, 440, rows * 56 + 10);
        Backdrop.title(this, toPlay ? "Play a level" : "Open a level", 590, 3.5f);
        for (int i = page * PER_PAGE; i < Math.min(files.length, (page + 1) * PER_PAGE); i++) {
            String level = files[i].substring(0, files[i].length() - ".level".length());
            String difficulty = LevelTemplate.difficultyOf(level);
            String caption = difficulty.isEmpty() || difficulty.startsWith("Stage") ? level : level + "  (" + difficulty + ")";
            add(new MenuButton(caption, 440, 510 - (i - page * PER_PAGE) * 56, 400, 46, 2, () -> {
                Constants.CURRENT_LEVEL = level;
                Window.getWindow().changeScene(toPlay ? 1 : 0);
            }));
        }
        if (page > 0) {
            add(new MenuButton("Previous", 260, 70, 170, 46, 2, () -> Window.getWindow().openLevelList(page - 1, toPlay)));
        }
        if ((page + 1) * PER_PAGE < files.length) {
            add(new MenuButton("Next", 850, 70, 170, 46, 2, () -> Window.getWindow().openLevelList(page + 1, toPlay)));
        }
        add(new MenuButton("Back", 555, 70, 170, 46, 2, () -> Window.getWindow().changeScene(toPlay ? 6 : 0)).color(MenuButton.GRAY));
    }

    private void add(MenuButton button) {
        buttons.add(button);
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
            Window.getWindow().changeScene(toPlay ? 6 : 0);
        }
    }
}
