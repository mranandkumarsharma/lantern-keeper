package com.jade;

import java.util.List;

import com.component.*;
import com.dataStructure.AssetPool;
import com.dataStructure.Transform;
import com.dataStructure.Tuple;
import com.physics.BoxBounds;
import com.prefabs.Prefabs;
import com.ui.*;
import com.ui.buttons.*;
import com.util.Constants;
import org.joml.Vector2f;


import static org.lwjgl.glfw.GLFW.*;

public class LevelEditorScene extends Scene {
    private Grid grid;
    private CameraControls cameraControls;
    public GameObject mouseCursor;
    private final HintBar hintBar = new HintBar();
    private final Toolbar toolbar = new Toolbar(this);

    public LevelEditorScene(String name) {
        super.Scene(name);
        grid = new Grid();
        cameraControls = new CameraControls();
        mouseCursor = new GameObject("Mouse Cursor", new Transform(new Vector2f(0.0f, 0.0f)), -10);
    }

    @Override
    public void init() {
        if (AssetPool.hasSound("assets/sounds/theme.wav")) {
            AssetPool.getSound("assets/sounds/theme.wav").stop();
        }

        Window.getWindow().setColor(Constants.CAVE_COLOR);
        grid.start();
        cameraControls.start();

        mouseCursor.addComponent(new LevelEditorControls(32, 32));
        mouseCursor.addComponent(new SpriteRenderer((Sprite)AssetPool.getSpritesheet("assets/spritesheets/decorationsAndBlocks.png").sprites.get(0).copy()));
        mouseCursor.transform.scale.x = 32;
        mouseCursor.transform.scale.y = 32;
        mouseCursor.getComponent(SpriteRenderer.class).color = Constants.COLOR_CLEAR;
        mouseCursor.start();
        renderer.add(mouseCursor);

        initLevelEditorComponents();
        hintBar.start();
        toolbar.start();
        importLevel(Constants.CURRENT_LEVEL);
    }

    private void initLevelEditorComponents() {
        Spritesheet decorationsAndBlocks = AssetPool.getSpritesheet("assets/spritesheets/decorationsAndBlocks.png");
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");
        Spritesheet icons = AssetPool.getSpritesheet("assets/spritesheets/icons.png");

        JWindow tunnelSelection = new JWindow("Exit Tunnel Selection", new Vector2f(-1000, 0), new Vector2f(170, 130));
        // Add tunnels
        for (int i=0; i < 4; i++) {
            tunnelSelection.addUIElement(new Button(icons.sprites.get(i + 5), new Vector2f(0, 0), new Vector2f(32, 32), Prefabs.TUNNEL_EXIT(i), "Tunnel exit"));
        }
        this.addJWindow(tunnelSelection);

        JWindow runeBlockSelector = new JWindow("Rune Block Type", new Vector2f(-1000, 0), new Vector2f(140, 100));
        runeBlockSelector.addUIElement(new ButtonRuneBlock(0));
        runeBlockSelector.addUIElement(new ButtonRuneBlock(1));
        runeBlockSelector.addUIElement(new ButtonRuneBlock(2));
        this.addJWindow(runeBlockSelector);
        Prefabs.setRuneBlockWindow(runeBlockSelector);

        JWindow blockSelector = new JWindow("Blocks", new Vector2f(20, 320), new Vector2f(520, 305));
        int current = 0;
        while (current < decorationsAndBlocks.sprites.size()) {
            GameObject tile = new GameObject("Tile", new Transform(new Vector2f(0, 0)), 0);
            tile.transform.scale.x = 32;
            tile.transform.scale.y = 32;
            tile.addComponent(new SpriteRenderer((Sprite)decorationsAndBlocks.sprites.get(current).copy()));
            tile.addComponent(new BoxBounds(Constants.TILE_WIDTH, Constants.TILE_HEIGHT, true, false));
            Button button = new Button(decorationsAndBlocks.sprites.get(current), new Vector2f(0, 0), new Vector2f(28, 28), tile, "Solid block");
            blockSelector.addUIElement(button);
            current++;
        }

        blockSelector.beginTab("Prefabs");
        blockSelector.addUIElement(new Button(icons.sprites.get(0), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.HERO_PREFAB(), "Keeper: where you start (only one)"));
        // Add mites
        for (int i=0; i < 4; i++) {
            blockSelector.addUIElement(new Button(icons.sprites.get(i + 1), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.MITE_PREFAB(i), "Cave mite"));
        }
        blockSelector.addUIElement(new Button(icons.sprites.get(9), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.RUNE_BLOCK(), "Rune block: after placing, press Esc and click it to choose ember, power-up or sunSpark"));
        blockSelector.addUIElement(new Button(icons.sprites.get(10), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.BRICK_BLOCK(), "Brick: a grown keeper can break it"));
        // Add tunnels
        for (int i=0; i < 4; i++) {
            blockSelector.addUIElement(new Button(icons.sprites.get(i + 5), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.TUNNEL_ENTRANCE(i), "Tunnel entrance: after placing, press Esc and click it to add its exit"));
        }
        blockSelector.addUIElement(new Button(icons.sprites.get(14), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.EMBER(), "Ember: feeds the lantern"));
        blockSelector.addUIElement(new Button(icons.sprites.get(15), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.BEETLE(), "Shell beetle"));
        blockSelector.addUIElement(new Button(items.sprites.get(6), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.EXIT_LAMP(), "Exit lamp: finishes the level"));
        blockSelector.addUIElement(new Button(items.sprites.get(33), new Vector2f(0, 0), new Vector2f(44, 44), Prefabs.EXIT_POST(), "Exit post: finishes the level"));
        blockSelector.addUIElement(new Button((com.component.Sprite) AssetPool.getSpritesheet("assets/spritesheets/beacon.png")
                .sprites.get(1), new Vector2f(0, 0), new Vector2f(22, 44), Prefabs.BEACON(), "Beacon: lights up and refills the lantern"));
        blockSelector.endTab();
        this.addJWindow(blockSelector);

        JWindow layerIndicator = new JWindow("Layer", new Vector2f(1205, 552), new Vector2f(61, 72));
        layerIndicator.addUIElement(new ZIndexButton());
        this.addJWindow(layerIndicator);
    }

    /** Show a line in the bar at the bottom: for this step, or for some seconds. */
    public void hint(String text, double seconds) {
        hintBar.say(text, seconds);
    }

    public List<GameObject> objects() {
        return gameObjects;
    }

    @Override
    public boolean inJWindow(Vector2f position) {
        // The toolbar blocks placing and erasing, like the panels do.
        return position.y >= Toolbar.BOTTOM || super.inJWindow(position);
    }

    @Override
    public void update(double dt) {
        hintBar.beginStep(dt);
        cameraControls.update(dt);
        grid.update(dt);
        mouseCursor.update(dt);

        for (GameObject go : gameObjects) {
           go.update(dt);
        }

        // Update level editor components
        for (JWindow win : jWindows) {
            win.update(dt);
        }
        toolbar.update(dt);
        if (Window.getScene() != this) return;
        hintBar.show();

        if (KeyListener.isKeyPressed(GLFW_KEY_LEFT_CONTROL) && KeyListener.isKeyPressed(GLFW_KEY_S)) {
            if (export(Constants.CURRENT_LEVEL)) {
                hint("Saved " + Constants.CURRENT_LEVEL, 2);
            } else {
                hint("Could not save " + Constants.CURRENT_LEVEL, 5);
            }
        }

        if (KeyListener.isKeyPressed(GLFW_KEY_M)) {
            if (export(Constants.CURRENT_LEVEL)) {
                Window.getWindow().changeScene(3);
                return;
            }
            hint("Could not save " + Constants.CURRENT_LEVEL + ", so the editor stays open.", 5);
        }

        if (objsToDelete.size() > 0) {
            for (GameObject go : objsToDelete) {
                gameObjects.remove(go);
                renderer.deleteGameObject(go);
                worldPartition.remove(go.getGridCoords(), go);
            }
            objsToDelete.clear();
        }

        if (objsToAdd.size() > 0) {
            for (GameObject g : objsToAdd) {
                gameObjects.add(g);
                renderer.add(g);
                physics.addGameObject(g);
                Tuple<Integer> gridPos = g.getGridCoords();
                worldPartition.put(gridPos, g);
            }

            for (GameObject g : objsToAdd) {
                g.start();
            }
            objsToAdd.clear();
        }
    }
}
