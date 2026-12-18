package com.jade;

import com.dataStructure.Tuple;
import com.file.Parser;
import com.physics.BoxBounds;
import com.physics.Physics;
import com.renderer.Renderer;
import com.renderer.UIRenderComponent;
import com.ui.JWindow;
import com.util.Constants;
import org.joml.Vector2f;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public abstract class Scene {
    String name;
    public Camera camera;
    public Physics physics;
    List<GameObject> gameObjects;
    Map<Tuple<Integer>, GameObject> worldPartition;
    List<GameObject> objsToDelete;
    List<GameObject> objsToAdd;
    List<JWindow> jWindows;
    Renderer renderer;

    public void Scene(String name) {
        this.name = name;
        this.camera = new Camera(new Vector2f());
        this.gameObjects = new ArrayList<>();
        this.renderer = new Renderer(this.camera);
        this.worldPartition = new HashMap<>();
        this.jWindows = new ArrayList<>();
        this.objsToDelete = new ArrayList<>();
        this.objsToAdd = new ArrayList<>();
        this.physics = new Physics();
    }

    public void init() {

    }

    public void start() {
        for (GameObject g : gameObjects) {
            for (Component c : g.getAllComponents()) {
                c.start();
            }
        }

        for (JWindow win : jWindows) {
            win.start();
            for (UIRenderComponent comp : win.getAllRenderComponents()) {
                renderer.add(comp);
            }
        }
    }

    public void moveGameObject(GameObject g, Vector2f direction) {
        Tuple<Integer> oldCoords = g.getGridCoords();
        Tuple<Integer> newCoords = new Tuple<>(oldCoords.x + (int)(direction.x * Constants.TILE_WIDTH),
                oldCoords.y + (int)(direction.y * Constants.TILE_HEIGHT), oldCoords.z);

        if (!worldPartition.containsKey(newCoords)) {
            worldPartition.remove(oldCoords);
            g.transform.position.x = newCoords.x;
            g.transform.position.y = newCoords.y;
            worldPartition.put(newCoords, g);
        }
    }

    public <T extends Component> GameObject findObjectWithComponent(Class<T> c) {
        for (GameObject g : gameObjects) {
            if (g.getComponent(c) != null) {
                return g;
            }
        }
        return null;
    }

    public <T extends Component> List<GameObject> getGameObjectsWithComponent(Class<T> c) {
        List<GameObject> result = new ArrayList<>();
        for (GameObject g : gameObjects) {
            if (g.getComponent(c) != null) {
                result.add(g);
            }
        }
        return result;
    }

    /** Releases what this scene holds outside the Java heap. */
    public void dispose() {
        renderer.dispose();
    }

    /** Whether a solid block covers the point (x, y) on the given layer. */
    private boolean solidAt(float x, float y, int layer) {
        // Tunnels are two tiles wide and high but sit in one cell, so look left and down too.
        for (int dx = 0; dx <= 1; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                GameObject go = worldPartition.get(new Tuple<>(
                        ((int) Math.floor(x / Constants.TILE_WIDTH) - dx) * Constants.TILE_WIDTH,
                        ((int) Math.floor(y / Constants.TILE_HEIGHT) - dy) * Constants.TILE_HEIGHT, layer));
                if (go == null) continue;
                BoxBounds box = go.getComponent(BoxBounds.class);
                if (box != null && box.isStatic
                        && x < go.transform.position.x + box.getWidth() && y < go.transform.position.y + box.getHeight()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True when something standing on the ground is about to walk off it. */
    public boolean atLedge(GameObject walker, boolean goingLeft) {
        float left = walker.transform.position.x;
        float right = left + Math.abs(walker.transform.scale.x);
        float below = walker.transform.position.y - 8;
        int layer = walker.zIndex;
        boolean standing = solidAt(left + 2, below, layer) || solidAt(right - 2, below, layer);
        return standing && !solidAt(goingLeft ? left - 1 : right + 1, below, layer);
    }

    public void addGameObject(GameObject g) {
        gameObjects.add(g);
        renderer.add(g);
        physics.addGameObject(g);
        Tuple<Integer> gridPos = g.getGridCoords();
        worldPartition.put(gridPos, g);
    }

    public void safeAddGameObject(GameObject g) {
        objsToAdd.add(g);
    }

    public JWindow getJWindow(String title) {
        for (JWindow win : jWindows) {
            if (win.getTitle().equals(title)) {
                return win;
            }
        }
        return null;
    }

    public void addLowUI(UIRenderComponent comp) {
        this.renderer.addLow(comp);
    }

    public void addRenderComponent(UIRenderComponent comp) {
        this.renderer.add(comp);
    }

    public void addJWindow(JWindow win) {
        this.jWindows.add(win);
    }

    public void deleteGameObject(GameObject g) {
        objsToDelete.add(g);
    }

    public Map<Tuple<Integer>, GameObject> getWorldPartition() {
        return this.worldPartition;
    }

    public boolean inJWindow(Vector2f position) {
        for (JWindow win : jWindows) {
            if (win.pointInWindow(position)) {
                return true;
            }
        }
        return false;
    }

    public abstract void update(double dt);

    public void render() {
        renderer.render();
    }

    public void importLevel(String filename) {
        if (gameObjects.size() > 0) {
            objsToAdd.clear();
            objsToDelete.clear();
            gameObjects.clear();
            physics.reset();
            renderer.resetLevel();
            worldPartition.clear();

            // If we are in a LevelEditorScene make sure to copy the mouse cursor GameObject to the renderer.
            // Maybe find a better way to do this?
            if (this instanceof LevelEditorScene) {
                LevelEditorScene scene = (LevelEditorScene)this;
                renderer.add(scene.mouseCursor);
            }
        }

        Parser.openLevelFile(filename);
        GameObject go = Parser.parseGameObject();
        while (go != null) {
            addGameObject(go);
            go = Parser.parseGameObject();
        }
    }

    /** Saves the level. Returns false, leaving any earlier save untouched, if that fails. */
    public boolean export(String filename) {
        return export(filename, LevelTemplate.difficultyOf(filename));
    }

    boolean export(String filename, String difficulty) {
        Path level = Path.of("assets/levels", filename + ".level");
        Path unfinished = Path.of("assets/levels", filename + ".level.tmp");
        try {
            try (FileOutputStream file = new FileOutputStream(unfinished.toFile());
                 ZipOutputStream zip = new ZipOutputStream(file)) {
                zip.putNextEntry(new ZipEntry(filename + ".json"));
                int i = 0;
                for (GameObject go : gameObjects) {
                    String str = go.serialize(0);
                    if (str.compareTo("") != 0) {
                        zip.write(str.getBytes());
                        if (i != gameObjects.size() - 1) {
                            zip.write(",\n".getBytes());
                        }
                    }
                    i++;
                }
                zip.closeEntry();
                zip.setComment(difficulty);
                zip.finish();
                // On disk before the rename, or a power cut could leave an empty level.
                file.getFD().sync();
            }
            // The old level is replaced in one step: it is never half written.
            Files.move(unfinished, level, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save level " + level + ": " + e);
            return false;
        } finally {
            unfinished.toFile().delete();
        }
    }
}
