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

    /** The five built-in levels are files called "Level 1" to "Level 5". */
    public static final int STAGES = 5;

    private static final String[] NAMES = {"Threshold", "Broken Path", "Stone Teeth", "Long Dark", "Last Beacon"};

    public static String nameOf(int stage) {
        return NAMES[stage - 1];
    }

    /** Short facts for a level's card. */
    public static String[] factsOf(int stage) {
        Plan p = plan("Stage " + stage);
        return new String[]{count(p.mites.length + p.beetles.length, "enemy", "enemies"),
                count(p.gaps.length, "gap", "gaps"), count(p.pillars.length, "wall", "walls")};
    }

    private static String count(int n, String one, String many) {
        return n + " " + (n == 1 ? one : many);
    }

    /** The stage number of a built-in level, or 0 for any other. */
    public static int stageOf(String level) {
        for (int n = 1; n <= STAGES; n++) {
            if (level.equals("Level " + n)) return n;
        }
        return 0;
    }

    /** What goes where, in tiles. Gaps are {start, width}; pillars are {x, height}. */
    private static final class Plan {
        int flag = 100;
        int[][] gaps = {}, pillars = {};
        int[] mites = {}, beetles = {}, embers = {}, bricks = {}, beacons = {};
    }

    private static Plan plan(String kind) {
        Plan p = new Plan();
        switch (kind) {
            case EASY -> {
                p.mites = new int[]{24, 48, 72};
                p.embers = new int[]{14, 15, 16, 36, 37, 38, 60, 61, 62};
                p.bricks = new int[]{20, 21, 22, 44, 45};
                p.beacons = new int[]{28, 52, 76};
            }
            case MEDIUM -> {
                p.gaps = new int[][]{{30, 2}, {55, 2}, {78, 2}};
                p.mites = new int[]{18, 26, 42, 50, 68, 88};
                p.beetles = new int[]{63};
                p.embers = new int[]{30, 31, 55, 56};
                p.bricks = new int[]{20, 21, 22, 70, 71};
                p.beacons = new int[]{40, 74};
            }
            case HARD -> {
                p.gaps = new int[][]{{22, 3}, {36, 3}, {50, 3}, {64, 3}, {76, 3}, {90, 3}};
                p.mites = new int[]{14, 17, 31, 33, 45, 47, 59, 72, 85, 87};
                p.beetles = new int[]{28, 58, 97};
                p.embers = new int[]{23, 51, 77};
                p.bricks = new int[]{42, 43};
                p.beacons = new int[]{56};
            }
            case "Stage 1" -> {
                p.flag = 80;
                p.mites = new int[]{26, 54};
                p.embers = new int[]{14, 15, 16, 34, 35, 36, 62, 63};
                p.bricks = new int[]{20, 21, 22, 44, 45};
                p.beacons = new int[]{30, 58};
            }
            case "Stage 2" -> {
                p.flag = 100;
                p.gaps = new int[][]{{34, 2}, {68, 2}};
                p.mites = new int[]{20, 48, 58, 82};
                p.pillars = new int[][]{{78, 1}};
                p.embers = new int[]{14, 15, 34, 35, 68, 69};
                p.bricks = new int[]{24, 25, 26, 54, 55};
                p.beacons = new int[]{42, 74};
            }
            case "Stage 3" -> {
                p.flag = 120;
                p.gaps = new int[][]{{26, 2}, {50, 3}, {76, 2}, {100, 3}};
                p.pillars = new int[][]{{40, 2}, {90, 2}};
                p.mites = new int[]{18, 33, 36, 60, 66, 84, 108};
                p.beetles = new int[]{70};
                p.embers = new int[]{26, 27, 50, 51, 100, 101};
                p.bricks = new int[]{14, 15, 62, 63};
                p.beacons = new int[]{44, 86};
            }
            case "Stage 4" -> {
                p.flag = 140;
                p.gaps = new int[][]{{24, 3}, {42, 2}, {60, 3}, {80, 3}, {102, 3}, {124, 3}};
                p.pillars = new int[][]{{34, 2}, {71, 2}, {93, 3}, {115, 2}};
                p.mites = new int[]{16, 30, 50, 53, 67, 86, 89, 110, 132};
                p.beetles = new int[]{56, 98, 120};
                p.embers = new int[]{42, 43, 80, 81, 124, 125};
                p.bricks = new int[]{18, 19, 74, 75};
                p.beacons = new int[]{48, 108};
            }
            case "Stage 5" -> {
                p.flag = 160;
                p.gaps = new int[][]{{20, 3}, {34, 3}, {50, 3}, {66, 3}, {84, 3}, {102, 3}, {120, 3}, {140, 3}};
                p.pillars = new int[][]{{28, 2}, {59, 3}, {93, 3}, {111, 2}, {131, 3}};
                p.mites = new int[]{15, 25, 40, 43, 55, 72, 75, 90, 97, 115, 127, 148, 152};
                p.beetles = new int[]{46, 79, 108, 136, 155};
                p.embers = new int[]{34, 35, 84, 85, 140, 141};
                p.bricks = new int[]{38, 39};
                p.beacons = new int[]{63, 125};
            }
            default -> {
            }
        }
        return p;
    }

    public static List<GameObject> build(String kind) {
        List<GameObject> objects = new ArrayList<>();
        Plan plan = plan(kind);
        Sprite ground = sprite("decorationsAndBlocks", 0);
        for (int x = 0; x < plan.flag + 10; x++) {
            boolean gap = false;
            for (int[] g : plan.gaps) {
                gap |= x >= g[0] && x < g[0] + g[1];
            }
            for (int y = 0; y < 2 && !gap; y++) {
                add(objects, block(ground), x, y);
            }
        }
        add(objects, Prefabs.HERO_PREFAB(), 3, 2);
        for (int[] pillar : plan.pillars) {
            for (int y = 0; y < pillar[1]; y++) add(objects, block(ground), pillar[0], 2 + y);
        }
        for (int x : plan.mites) add(objects, Prefabs.MITE_PREFAB(0), x, 2);
        for (int x : plan.beetles) add(objects, Prefabs.BEETLE(), x, 2);
        for (int x : plan.embers) add(objects, Prefabs.EMBER(), x, 4);
        for (int x : plan.bricks) add(objects, Prefabs.BRICK_BLOCK(), x, 5);
        for (int x : plan.beacons) add(objects, Prefabs.BEACON(), x, 2);
        for (int y = 2; y < 10; y++) add(objects, Prefabs.EXIT_POST(), plan.flag, y);
        add(objects, Prefabs.EXIT_LAMP(), plan.flag, 10);
        return objects;
    }

    private static GameObject block(Sprite ground) {
        GameObject tile = new GameObject("Tile", new Transform(new Vector2f()), 0);
        tile.transform.scale.set(32, 32);
        tile.addComponent(new SpriteRenderer((Sprite) ground.copy()));
        tile.addComponent(new BoxBounds(Constants.TILE_WIDTH, Constants.TILE_HEIGHT, true, false));
        return tile;
    }

    private static Sprite sprite(String sheet, int index) {
        return (Sprite) AssetPool.getSpritesheet("assets/spritesheets/" + sheet + ".png").sprites.get(index);
    }

    private static void add(List<GameObject> objects, GameObject object, int tileX, int tileY) {
        object.transform.position.set(tileX * 32, tileY * 32);
        objects.add(object);
    }
}
