package com.jade;

import com.renderer.Texture;
import com.renderer.quads.Rectangle;
import com.dataStructure.AssetPool;
import com.ui.buttons.MenuButton;
import com.util.Constants;
import org.joml.Vector2f;
import org.joml.Vector4f;

/** The scenery, panels and headings shared by the menu pages. */
final class Backdrop {
    private Backdrop() {
    }

    static void scenery(Scene scene) {
        // Hills, then clouds, then the ground in front.
        hill(scene, 40, 48);
        hill(scene, 1010, 48);
        cloud(scene, 90, 500, 40);
        cloud(scene, 1040, 540, 48);
        cloud(scene, 930, 390, 28);
        cloud(scene, 250, 350, 28);
        for (int x = 0; x < 1280; x += 48) {
            tile(scene, "decorationsAndBlocks", 0, x, 0, 48, 48);
        }
        tile(scene, "character_and_enemies_32", 0, 230, 48, 64, 64);
        tile(scene, "character_and_enemies_32", 14, 990, 48, 56, 56);
        tile(scene, "items", 0, 190, 200, 48, 48);
        tile(scene, "items", 0, 1042, 200, 48, 48);
    }

    private static void hill(Scene scene, float x, float y) {
        tile(scene, "decorationsAndBlocks", 45, x, y, 64, 64);
        tile(scene, "decorationsAndBlocks", 46, x + 64, y, 64, 64);
        tile(scene, "decorationsAndBlocks", 47, x + 128, y, 64, 64);
        tile(scene, "decorationsAndBlocks", 39, x + 64, y + 64, 64, 64);
    }

    private static void cloud(Scene scene, float x, float y, float size) {
        for (int i = 0; i < 3; i++) {
            tile(scene, "decorationsAndBlocks", 55 + i, x + i * size, y, size, size);
            tile(scene, "decorationsAndBlocks", 52 + i, x + i * size, y + size, size, size);
        }
    }

    private static void tile(Scene scene, String sheet, int index, float x, float y, float width, float height) {
        com.component.Sprite sprite = (com.component.Sprite) AssetPool.getSpritesheet(
                "assets/spritesheets/" + sheet + ".png").sprites.get(index);
        Rectangle rect = new Rectangle(sprite, new Vector2f(width, height));
        rect.setPosX(x);
        rect.setPosY(y);
        scene.addRenderComponent(rect);
    }

    /** A rounded, outlined box behind a group of controls. */
    static void panel(Scene scene, float x, float y, float width, float height) {
        Rectangle panel = new Rectangle(Constants.BG_COLOR, new Vector4f(18, 18, 18, 18),
                new Vector4f(1, 1, 1, 0.55f), 2.5f);
        panel.setSize(new Vector2f(width, height));
        panel.setPosX(x);
        panel.setPosY(y);
        panel.setZIndex(1);
        scene.addRenderComponent(panel);
    }

    /** A large heading with a drop shadow. */
    static void title(Scene scene, String text, float y, float scale) {
        for (Rectangle rect : MenuButton.centredText(text, y - scale, scale)) {
            rect.setPosX(rect.getPosX() + scale);
            rect.setColor(0, 0, 0, 0.6f);
            rect.setZIndex(2);
            scene.addRenderComponent(rect);
        }
        for (Rectangle rect : MenuButton.centredText(text, y, scale)) {
            scene.addRenderComponent(rect);
        }
    }
}
