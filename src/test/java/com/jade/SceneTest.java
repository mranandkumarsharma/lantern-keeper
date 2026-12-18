package com.jade;

import com.dataStructure.Transform;
import com.physics.BoxBounds;
import org.joml.Vector2f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Scene logic that needs no window: saving and ledge detection. */
class SceneTest {
    private static final String NAME = "unit-test-level";
    private static final Path FILE = Path.of("assets/levels", NAME + ".level");

    private static final class EmptyScene extends Scene {
        EmptyScene() {
            super.Scene("test");
        }

        @Override
        public void update(double dt) {
        }
    }

    private static GameObject block(float x, float y) {
        GameObject block = new GameObject("Tile", new Transform(new Vector2f(x, y)), 0);
        block.transform.scale.set(32, 32);
        block.addComponent(new BoxBounds(32, 32, true, false));
        return block;
    }

    @AfterEach
    void removeTestLevel() throws IOException {
        Files.deleteIfExists(FILE);
    }

    @Test
    void failedSaveKeepsTheEarlierFile() throws IOException {
        Scene scene = new EmptyScene();
        scene.addGameObject(block(0, 0));
        assertTrue(scene.export(NAME));
        byte[] saved = Files.readAllBytes(FILE);

        scene.addGameObject(new GameObject("broken", new Transform(new Vector2f(64, 0)), 0) {
            @Override
            public String serialize(int tabSize) {
                throw new IllegalStateException("cannot be written");
            }
        });

        assertFalse(scene.export(NAME));
        assertArrayEquals(saved, Files.readAllBytes(FILE));
        assertFalse(Files.exists(Path.of(FILE + ".tmp")));
    }

    @Test
    void walkerSeesALedgeOnlyOnTheOpenSide() {
        Scene scene = new EmptyScene();
        for (int x = 0; x < 3; x++) scene.addGameObject(block(x * 32, 32));
        GameObject walker = new GameObject("walker", new Transform(new Vector2f(64, 64)), 0);
        walker.transform.scale.set(32, 32);

        assertTrue(scene.atLedge(walker, false), "nothing to the right");
        assertFalse(scene.atLedge(walker, true), "ground to the left");

        walker.transform.position.y = 200;
        assertFalse(scene.atLedge(walker, false), "a falling walker does not turn");
    }
}
