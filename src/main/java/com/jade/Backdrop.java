package com.jade;

import com.component.Sprite;
import com.dataStructure.AssetPool;
import com.renderer.quads.Rectangle;
import com.ui.buttons.MenuButton;
import com.util.Constants;
import org.joml.Vector2f;
import org.joml.Vector4f;

import java.util.Random;

/** The background, panels and lettering shared by the menu screens. */
final class Backdrop {
    private static final Vector4f TOP = new Vector4f(0.035f, 0.040f, 0.085f, 1);
    private static final Vector4f BOTTOM = new Vector4f(0.105f, 0.095f, 0.180f, 1);
    private static final Vector4f PANEL = new Vector4f(0.075f, 0.090f, 0.165f, 0.94f);

    private Backdrop() {
    }

    /** A dark cave: a soft gradient, lantern light, drifting embers and far-off rocks. */
    static void scenery(Scene scene) {
        for (int i = 0; i < 28; i++) {
            box(scene, -4, i * 24, 1288, 27, 0, new Vector4f(BOTTOM).lerp(TOP, i / 27f), 0);
        }
        for (int i = 0; i < 14; i++) {
            float radius = 520 - i * 32;
            box(scene, 640 - radius, 430 - radius, radius * 2, radius * 2, radius,
                    new Vector4f(0.95f, 0.66f, 0.35f, 0.005f), 0);
        }
        for (int i = 0; i < 18; i++) {
            float size = 80 + (i * 37) % 60;
            Rectangle rock = sprite(scene, "decorationsAndBlocks", 39, i * 74 - 20, 0, size, size * 0.8f);
            rock.setColor(0.22f, 0.22f, 0.34f, 1);
        }
        Random random = new Random(7);
        for (int i = 0; i < 46; i++) {
            float size = 2 + random.nextInt(3);
            box(scene, random.nextInt(1280), 60 + random.nextInt(600), size, size, size / 2,
                    new Vector4f(1, 0.75f, 0.35f, 0.08f + random.nextFloat() * 0.18f), 0);
        }
    }

    /** A rounded rectangle of one colour. */
    static Rectangle box(Scene scene, float x, float y, float width, float height, float radius,
                         Vector4f color, int layer) {
        Rectangle rect = new Rectangle(color, new Vector4f(radius, radius, radius, radius), color, 0.1f);
        rect.setSize(new Vector2f(width, height));
        rect.setPosX(x);
        rect.setPosY(y);
        rect.setZIndex(layer);
        scene.addRenderComponent(rect);
        return rect;
    }

    static Rectangle sprite(Scene scene, String sheet, int index, float x, float y, float width, float height) {
        Sprite sprite = (Sprite) AssetPool.getSpritesheet("assets/spritesheets/" + sheet + ".png").sprites.get(index);
        Rectangle rect = new Rectangle(sprite, new Vector2f(width, height));
        rect.setPosX(x);
        rect.setPosY(y);
        scene.addRenderComponent(rect);
        return rect;
    }

    /** A card behind a group of controls, with a fine edge and a shadow. */
    static void panel(Scene scene, float x, float y, float width, float height) {
        box(scene, x + 4, y - 6, width, height, 20, new Vector4f(0, 0, 0, 0.35f), 1);
        box(scene, x - 1.5f, y - 1.5f, width + 3, height + 3, 21, new Vector4f(0.30f, 0.32f, 0.48f, 1), 1);
        box(scene, x, y, width, height, 20, PANEL, 1);
    }

    /** A line of text centred on x, in the given colour. */
    static void text(Scene scene, String text, float centre, float y, float scale, Vector4f color) {
        for (Rectangle rect : MenuButton.centredText(text, y, scale)) {
            rect.setPosX(rect.getPosX() + centre - 640);
            rect.setColor(color);
            scene.addRenderComponent(rect);
        }
    }

    static void title(Scene scene, String text, float y, float scale) {
        text(scene, text, 640, y, scale, new Vector4f(1, 1, 1, 1));
        box(scene, 610, y - 14, 60, 4, 2, MenuButton.AMBER, 2);
    }
}
