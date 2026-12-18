package com.jade;

import com.component.Sprite;
import com.component.SpriteRenderer;
import com.dataStructure.AssetPool;
import com.dataStructure.Transform;
import com.physics.BoxBounds;
import com.prefabs.Prefabs;
import com.util.Constants;
import org.joml.Vector2f;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/**
 * What a new level starts with. Every level has the same base (ground, the keeper,
 * flag); the difficulty decides the gaps, enemies and blocks added to it.
 */
public final class LevelTemplate {
    public static final String EASY = "Easy", MEDIUM = "Medium", HARD = "Hard";
    private static final int LENGTH = 110, FLAG_TILE = 100;

    private LevelTemplate() {
    }

    /** The difficulty stored in a level file, or "" for levels made without one. */
    public static String difficultyOf(String level) {
        File file = new File("assets/levels/" + level + ".level");
        if (!file.exists()) return "";
        try (ZipFile zip = new ZipFile(file)) {
            return zip.getComment() == null ? "" : zip.getComment();
        } catch (IOException e) {
            return "";
        }
    }

    public static List<GameObject> build(String difficulty) {
        List<GameObject> objects = new ArrayList<>();
        int[] gaps, mites, beetles, embers, bricks;
        int gapWidth = 2;
        if (difficulty.equals(MEDIUM)) {
            gaps = new int[]{30, 55, 78};
            mites = new int[]{18, 26, 42, 50, 68, 88};
            beetles = new int[]{63};
            embers = new int[]{30, 31, 55, 56};
            bricks = new int[]{20, 21, 22, 70, 71};
        } else if (difficulty.equals(HARD)) {
            gapWidth = 3;
            gaps = new int[]{22, 36, 50, 64, 76, 90};
            mites = new int[]{14, 17, 31, 33, 45, 47, 59, 72, 85, 87};
            beetles = new int[]{28, 58, 97};
            embers = new int[]{23, 51, 77};
            bricks = new int[]{42, 43};
        } else if (difficulty.equals(EASY)) {
            gaps = new int[0];
            mites = new int[]{24, 48, 72};
            beetles = new int[0];
            embers = new int[]{14, 15, 16, 36, 37, 38, 60, 61, 62};
            bricks = new int[]{20, 21, 22, 44, 45};
        } else {
            gaps = mites = beetles = embers = bricks = new int[0];
        }

        Sprite ground = sprite("decorationsAndBlocks", 0);
        for (int x = 0; x < LENGTH; x++) {
            boolean gap = false;
            for (int start : gaps) {
                gap |= x >= start && x < start + gapWidth;
            }
            for (int y = 0; y < 2 && !gap; y++) {
                GameObject tile = new GameObject("Tile", new Transform(new Vector2f()), 0);
                tile.transform.scale.set(32, 32);
                tile.addComponent(new SpriteRenderer((Sprite) ground.copy()));
                tile.addComponent(new BoxBounds(Constants.TILE_WIDTH, Constants.TILE_HEIGHT, true, false));
                add(objects, tile, x, 0);
                tile.transform.position.y = y * 32;
            }
        }
        add(objects, Prefabs.HERO_PREFAB(), 3, 2);
        for (int x : mites) add(objects, Prefabs.MITE_PREFAB(0), x, 2);
        for (int x : beetles) add(objects, Prefabs.BEETLE(), x, 2);
        for (int x : embers) add(objects, Prefabs.EMBER(), x, 4);
        for (int x : bricks) add(objects, Prefabs.BRICK_BLOCK(), x, 5);
        int[] beaconTiles = difficulty.equals(EASY) ? new int[]{28, 52, 76}
                : difficulty.equals(MEDIUM) ? new int[]{40, 74}
                : difficulty.equals(HARD) ? new int[]{56} : new int[0];
        for (int x : beaconTiles) add(objects, Prefabs.BEACON(), x, 2);
        for (int y = 2; y < 10; y++) add(objects, Prefabs.EXIT_POST(), FLAG_TILE, y);
        add(objects, Prefabs.EXIT_LAMP(), FLAG_TILE, 10);
        return objects;
    }

    private static Sprite sprite(String sheet, int index) {
        return (Sprite) AssetPool.getSpritesheet("assets/spritesheets/" + sheet + ".png").sprites.get(index);
    }

    private static void add(List<GameObject> objects, GameObject object, int tileX, int tileY) {
        object.transform.position.set(tileX * 32, tileY * 32);
        objects.add(object);
    }
}
