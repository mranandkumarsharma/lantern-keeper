package com.component;

import com.jade.LevelEditorScene;

import java.util.Deque;

import java.util.ArrayDeque;

import com.component.bricks.RuneBlock;
import com.dataStructure.Tuple;
import com.jade.*;
import com.renderer.RenderComponent;
import com.util.Constants;
import com.util.JMath;
import org.joml.Vector2f;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

public class LevelEditorControls extends Component {
    private float debounceTime = 0.1f;
    private float debounceLeft = 0.0f;
    private float keyDebounceTime = 0.1f;
    private float keyDebounceLeft = 0.0f;
    private boolean placingBlocks = false;

    int gridWidth, gridHeight;
    AnimationMachine machine = null;

    private float screenX, screenY;
    private List<GameObject> selected;
    private GameObject objToCopy = null;

    private boolean runeBlockSelected = false;
    private boolean tunnelSelected = false;

    /** One object added or removed; a stroke is everything done by one press. */
    private static final class Change {
        GameObject object;
        final boolean added;

        Change(GameObject object, boolean added) {
            this.object = object;
            this.added = added;
        }
    }

    private final Deque<List<Change>> history = new ArrayDeque<>();
    private List<Change> stroke = new ArrayList<>();
    private final Deque<List<Change>> undone = new ArrayDeque<>();
    private boolean undoWasDown = false;

    public LevelEditorControls(int gridWidth, int gridHeight) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.selected = new ArrayList<>();
    }

    public void gameObjectAdded(GameObject objToCopy) {
        placingBlocks = true;
        machine = gameObject.getComponent(AnimationMachine.class);
        SpriteRenderer renderer = gameObject.getComponent(SpriteRenderer.class);
        renderer.sprite = objToCopy.getComponent(SpriteRenderer.class).sprite;
        renderer.color = Constants.COLOR_HALF_ALPHA;

        // Fancy footwork if its a tunnel...
        // I need to make sure it calls the constructor and not the copy method
        // so that it has a unique id
        if (objToCopy.getComponent(Tunnel.class) != null) {
            this.objToCopy = objToCopy.copy();
            Tunnel tunnel = this.objToCopy.getComponent(Tunnel.class);
            this.objToCopy.removeComponent(Tunnel.class);
            this.objToCopy.addComponent(new Tunnel(tunnel.isEntrance(), tunnel.getType()));
            this.gameObject.transform.scale.x = 64;
            this.gameObject.transform.scale.y = 64;
        } else {
            this.objToCopy = objToCopy.copy();
            this.gameObject.transform.scale.x = 32;
            this.gameObject.transform.scale.y = 32;
        }
    }

    public void gameObjectRemoved() {
        placingBlocks = false;
        machine = null;
        SpriteRenderer renderer = gameObject.getComponent(SpriteRenderer.class);
        renderer.color = Constants.COLOR_CLEAR;
    }

    private void calculateGameObjectPosition() {
        screenX = (float)Math.floor((MouseListener.positionScreenCoords().x + Window.getScene().camera.position().x) / gridWidth);
        screenY= (float)Math.floor((MouseListener.positionScreenCoords().y + Window.getScene().camera.position().y) / gridHeight);
        this.gameObject.transform.position.x = screenX * gridWidth;
        this.gameObject.transform.position.y = screenY * gridHeight;
    }

    private void placeGameObject() {
        if (objToCopy == null || Window.getScene().inJWindow(MouseListener.positionScreenCoords())) return;

        float x = screenX * gridWidth, y = screenY * gridHeight;
        boolean isHero = objToCopy.getComponent(PlayerController.class) != null;
        // Tunnels are two tiles wide and high, so test areas, not just the corner cell.
        for (GameObject other : objectsIn(x, y, x + Math.abs(gameObject.transform.scale.x),
                y + Math.abs(gameObject.transform.scale.y))) {
            if (!isHero || other.getComponent(PlayerController.class) == null) return;
        }

        GameObject object = objToCopy.copy();
        object.removeComponent(LevelEditorControls.class);
        Tunnel tunnel = object.getComponent(Tunnel.class);
        if (tunnel != null) {
            // Every tunnel needs its own id.
            object.removeComponent(Tunnel.class);
            object.addComponent(new Tunnel(tunnel.isEntrance(), tunnel.getType()));
        }
        object.transform.position = new Vector2f(x, y);
        object.zIndex = Constants.Z_INDEX;
        object.start();

        if (isHero) {
            // There is only one Hero: placing him again moves him.
            LevelEditorScene scene = (LevelEditorScene) Window.getScene();
            for (GameObject old : scene.getGameObjectsWithComponent(PlayerController.class)) {
                remove(old);
            }
        }
        Window.getScene().safeAddGameObject(object);
        stroke.add(new Change(object, true));
    }

    /** Objects on the current layer that overlap the given area. */
    private List<GameObject> objectsIn(float left, float bottom, float right, float top) {
        List<GameObject> found = new ArrayList<>();
        for (GameObject go : ((LevelEditorScene) Window.getScene()).objects()) {
            float x = go.transform.position.x, y = go.transform.position.y;
            if (go.zIndex == Constants.Z_INDEX && x < right && x + Math.abs(go.transform.scale.x) > left
                    && y < top && y + Math.abs(go.transform.scale.y) > bottom) {
                found.add(go);
            }
        }
        return found;
    }

    private void remove(GameObject go) {
        Window.getScene().deleteGameObject(go);
        stroke.add(new Change(go, false));
    }

    private void eraseUnderMouse() {
        if (Window.getScene().inJWindow(MouseListener.positionScreenCoords())) return;
        deselectAll();
        float x = MouseListener.positionScreenCoords().x + Window.getScene().camera.position().x;
        float y = MouseListener.positionScreenCoords().y + Window.getScene().camera.position().y;
        for (GameObject go : objectsIn(x, y, x, y)) {
            remove(go);
        }
    }

    public void undo() {
        List<Change> last = history.poll();
        if (last != null) undone.push(invert(last));
    }

    public void redo() {
        List<Change> next = undone.poll();
        if (next != null) history.push(invert(next));
    }

    /** Swap everything on screen for a new set of objects, as one undoable step. */
    public void replaceAll(List<GameObject> objects) {
        deselectAll();
        gameObjectRemoved();
        for (GameObject old : ((LevelEditorScene) Window.getScene()).objects()) {
            remove(old);
        }
        for (GameObject object : objects) {
            object.start();
            Window.getScene().safeAddGameObject(object);
            stroke.add(new Change(object, true));
        }
    }

    /** Reverses a stroke and returns what that did, so it can be reversed again. */
    private List<Change> invert(List<Change> changes) {
        deselectAll();
        // Work out the net effect first: an object added and then removed within
        // one stroke (dragging Hero does that) must not come back.
        List<GameObject> restore = new ArrayList<>();
        List<Change> done = new ArrayList<>();
        for (int i = changes.size() - 1; i >= 0; i--) {
            Change change = changes.get(i);
            if (!change.added) {
                restore.add(change.object);
            } else if (!restore.remove(change.object)) {
                Window.getScene().deleteGameObject(change.object);
                done.add(new Change(change.object, false));
            }
        }
        for (GameObject old : restore) {
            // A removed object cannot be drawn again, so put back a copy.
            GameObject copy = old.copy();
            List<List<Change>> all = new ArrayList<>(history);
            all.addAll(undone);
            all.add(done);
            for (List<Change> list : all) {
                for (Change c : list) {
                    if (c.object == old) c.object = copy;
                }
            }
            Window.getScene().safeAddGameObject(copy);
            done.add(new Change(copy, true));
        }
        return done;
    }

    private boolean leftMouseButtonClicked() {
        return MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_1) &&
                debounceLeft < 0 && !Window.getScene().inJWindow(MouseListener.positionScreenCoords());
    }

    private boolean leftMouseButtonClickedNoDebounce() {
        return MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_1);
    }

    private boolean shiftKey() {
        return KeyListener.isKeyPressed(GLFW_KEY_LEFT_SHIFT);
    }

    private boolean deleteKey() {
        return KeyListener.isKeyPressed(GLFW_KEY_DELETE);
    }

    private boolean escapeKeyPressed() {
        return KeyListener.isKeyPressed(GLFW_KEY_ESCAPE);
    }

    private boolean arrowKeyPressed() {
        return (KeyListener.isKeyPressed(GLFW_KEY_UP) || KeyListener.isKeyPressed(GLFW_KEY_DOWN) ||
                KeyListener.isKeyPressed(GLFW_KEY_LEFT) || KeyListener.isKeyPressed(GLFW_KEY_RIGHT)) && keyDebounceLeft < 0.0f;
    }

    private void selectGameObject() {
        if (runeBlockSelected) {
            deselectAll();
            runeBlockSelected = false;
        } else if (tunnelSelected) {
            deselectAll();
            tunnelSelected = false;
        }

        Tuple<Integer> gridPos = new Tuple<>((int)(screenX * gridWidth), (int)(screenY * gridHeight), Constants.Z_INDEX);
        GameObject obj = Window.getScene().getWorldPartition().get(gridPos);
        if (obj != null) {
            RuneBlock runeBlock = obj.getComponent(RuneBlock.class);
            Tunnel tunnel = obj.getComponent(Tunnel.class);
            if (runeBlock == null && !selected.contains(obj) && tunnel == null) {
                obj.getComponent(SpriteRenderer.class).color = Constants.COLOR_GREEN;
                selected.add(obj);
            } else if (runeBlock != null) {
                deselectAll();
                obj.getComponent(SpriteRenderer.class).color = Constants.COLOR_GREEN;
                selected.add(obj);
                runeBlock.blockSelected();
                runeBlockSelected = true;
            } else if (tunnel != null) {
                deselectAll();
                obj.getComponent(SpriteRenderer.class).color = Constants.COLOR_RED;
                selected.add(obj);
                tunnel.blockSelected();
                tunnelSelected = true;
            } else {
                obj.getComponent(SpriteRenderer.class).color = Constants.COLOR_WHITE;
                selected.remove(obj);
            }
        }
    }

    private void deselectAll() {
        for (GameObject go : selected) {
            go.getComponent(SpriteRenderer.class).color = Constants.COLOR_WHITE;
            if (go.getComponent(RuneBlock.class) != null) {
                go.getComponent(RuneBlock.class).deselectBlock();
            } else if (go.getComponent(Tunnel.class) != null) {
                go.getComponent(Tunnel.class).blockDeselected();
            }
        }
        selected.clear();
    }

    private void deleteSelected() {
        for (GameObject go : selected) {
            remove(go);
        }
        selected.clear();
    }

    private void moveSelectedObjects() {
        Vector2f direction = new Vector2f(0, 0);
        if (KeyListener.isKeyPressed(GLFW_KEY_UP)) {
            direction.y = 1;
        } else if (KeyListener.isKeyPressed(GLFW_KEY_DOWN)) {
            direction.y = -1;
        }
        if (KeyListener.isKeyPressed(GLFW_KEY_LEFT)) {
            direction.x = -1;
        } else if (KeyListener.isKeyPressed(GLFW_KEY_RIGHT)) {
            direction.x = 1;
        }

        for (GameObject go : selected) {
            Window.getScene().moveGameObject(go, direction);
        }
    }

    @Override
    public void update(double dt) {
        debounceLeft -= dt;
        keyDebounceLeft -= dt;
        calculateGameObjectPosition();

        boolean erasing = MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_2);
        boolean drawing = placingBlocks && leftMouseButtonClickedNoDebounce();
        if (!erasing && !drawing && !stroke.isEmpty()) {
            history.push(stroke);
            undone.clear();
            stroke = new ArrayList<>();
        }
        boolean undoKey = KeyListener.isKeyPressed(GLFW_KEY_Z) && (KeyListener.isKeyPressed(GLFW_KEY_LEFT_SUPER)
                || KeyListener.isKeyPressed(GLFW_KEY_LEFT_CONTROL) || KeyListener.isKeyPressed(GLFW_KEY_RIGHT_SUPER));
        if (undoKey && !undoWasDown && !erasing && !drawing) {
            if (KeyListener.isKeyPressed(GLFW_KEY_LEFT_SHIFT)) {
                redo();
            } else {
                undo();
            }
        }
        undoWasDown = undoKey;
        if (erasing) {
            eraseUnderMouse();
            return;
        }

        if (placingBlocks) {
            if (selected.size() > 0) {
                deselectAll();
            }
            if (leftMouseButtonClickedNoDebounce()) {
                placeGameObject();
            }
        }

        if (!placingBlocks) {
            if (leftMouseButtonClicked()) {
                debounceLeft = debounceTime;
                if (shiftKey()) {
                    selectGameObject();
                } else {
                    deselectAll();
                    selectGameObject();
                }
            } else if (deleteKey() || KeyListener.isKeyPressed(GLFW_KEY_BACKSPACE)) {
                deleteSelected();
            } else if (arrowKeyPressed()) {
                moveSelectedObjects();
                keyDebounceLeft = keyDebounceTime;
            }
        }

        if (escapeKeyPressed()) {
            SpriteRenderer renderer = gameObject.getComponent(SpriteRenderer.class);
            if (renderer != null) {
                gameObjectRemoved();
            }
        }
    }

    @Override
    public Component copy() {
        return null;
    }

    @Override
    public String serialize(int tabSize) {
        return "";
    }
}
