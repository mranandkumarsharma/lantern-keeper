package com.jade;

import com.component.*;
import com.dataStructure.AssetPool;
import com.dataStructure.Tuple;
import com.physics.BoxBounds;
import com.util.Constants;
import java.util.List;
import java.util.ArrayList;
import org.joml.Vector3f;
import com.renderer.Darkness;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

public class LevelScene extends Scene {
    private final Lantern lantern = new Lantern(Window.getWindow().difficulty().burnTime);
    private Darkness darkness;

    public LevelScene(String name) {
        super.Scene(name);
    }

    @Override
    public void init() {
        importLevel(Constants.CURRENT_LEVEL);
        Window.getWindow().setColor(Constants.CAVE_COLOR);
        AssetPool.getSound("assets/sounds/theme.wav").play();
    }


    public Lantern lantern() {
        return lantern;
    }

    @Override
    public void render() {
        super.render();
        if (darkness == null) darkness = new Darkness();

        List<Vector3f> lights = new ArrayList<>();
        GameObject hero = findObjectWithComponent(PlayerController.class);
        if (hero != null) {
            lights.add(light(hero, lantern.radius()));
        }
        int beacons = 0, lit = 0;
        for (GameObject go : getGameObjectsWithComponent(Beacon.class)) {
            beacons++;
            if (go.getComponent(Beacon.class).isLit()) {
                lit++;
                Vector3f light = light(go, 230);
                // Only lights that can be seen use up the shader's slots.
                if (light.x > -230 && light.x < 1280 + 230) lights.add(light);
            }
        }
        darkness.render(lights, lantern.fuel(), beacons, lit);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (darkness != null) darkness.dispose();
    }

    private Vector3f light(GameObject go, float radius) {
        return new Vector3f(go.transform.position.x + 16 - camera.position().x,
                go.transform.position.y + 24 - camera.position().y, radius);
    }

    @Override
    public void update(double dt) {
        lantern.burn(dt);
        for (GameObject go : gameObjects) {
            if (go.getComponent(PlayerController.class) != null || go.transform.position.x > this.camera.position().x && go.transform.position.x + go.transform.scale.x < this.camera.position().x + 32.0f * 40f + 128) {
                go.update(dt);
            } else if (go.transform.position.x + go.transform.scale.x < this.camera.position().x || go.transform.position.y + go.transform.scale.y < Constants.CAMERA_OFFSET_Y_2) {
                deleteGameObject(go);
            }
        }

        if (KeyListener.wasPressed(GLFW_KEY_ESCAPE)) {
            Window.getWindow().leaveLevel();
        }

        if (objsToDelete.size() > 0) {
            boolean removedSolid = false;
            for (GameObject obj : objsToDelete) {
                Tuple<Integer> gridCoords = obj.getGridCoords();
                BoxBounds removed = obj.getComponent(BoxBounds.class);
                if (removed != null && removed.isStatic) {
                    removedSolid = true;
                    worldPartition.remove(gridCoords);
                } else {
                    worldPartition.remove(gridCoords, obj);
                }
                this.gameObjects.remove(obj);
                this.renderer.deleteGameObject(obj);
                this.physics.deleteGameObject(obj);
            }
            if (removedSolid) for (GameObject obj : worldPartition.values()) {
                BoxBounds bounds = obj.getComponent(BoxBounds.class);
                if (bounds != null && bounds.isStatic) {
                    bounds.start();
                }
            }
            objsToDelete.clear();
        }

        if (objsToAdd.size() > 0) {
            for (GameObject g : objsToAdd) {
                gameObjects.add(g);
                renderer.add(g);
                physics.addGameObject(g);

                if (g.getComponent(BoxBounds.class) != null && g.getComponent(BoxBounds.class).isStatic) {
                    Tuple<Integer> gridPos = g.getGridCoords();
                    worldPartition.put(gridPos, g);
                }
            }

            for (GameObject g : objsToAdd) {
                g.start();
            }
            objsToAdd.clear();
        }
    }
}
