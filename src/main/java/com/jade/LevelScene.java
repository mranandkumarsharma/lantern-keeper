package com.jade;

import com.component.*;
import com.dataStructure.AssetPool;
import com.dataStructure.Tuple;
import com.physics.BoxBounds;
import com.util.Constants;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

public class LevelScene extends Scene {

    public LevelScene(String name) {
        super.Scene(name);
    }

    @Override
    public void init() {
        importLevel(Constants.CURRENT_LEVEL);
        Window.getWindow().setColor(Constants.SKY_COLOR);
        AssetPool.getSound("assets/sounds/main-theme-overworld.ogg").play();
    }


    @Override
    public void update(double dt) {
        for (GameObject go : gameObjects) {
            if (go.getComponent(PlayerController.class) != null || go.transform.position.x > this.camera.position().x && go.transform.position.x + go.transform.scale.x < this.camera.position().x + 32.0f * 40f + 128) {
                go.update(dt);
            } else if (go.transform.position.x + go.transform.scale.x < this.camera.position().x || go.transform.position.y + go.transform.scale.y < Constants.CAMERA_OFFSET_Y_2) {
                deleteGameObject(go);
            }
        }

        if (KeyListener.isKeyPressed(GLFW_KEY_ESCAPE)) {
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
