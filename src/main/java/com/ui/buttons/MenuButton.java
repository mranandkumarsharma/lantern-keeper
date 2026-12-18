package com.ui.buttons;

import com.renderer.quads.Label;
import com.renderer.quads.Rectangle;
import com.util.Constants;
import org.joml.Vector2f;
import org.joml.Vector4f;

import java.util.List;

/** A centred button with a caption, for the menu screens. */
public class MenuButton extends JButton {
    /** The one accent, kept for the main action on a screen. */
    public static final Vector4f AMBER = new Vector4f(0.91f, 0.70f, 0.37f, 1);
    public static final Vector4f SLATE = new Vector4f(0.13f, 0.15f, 0.24f, 1);
    /** The chosen option in a group: a lighter fill with amber lettering. */
    public static final Vector4f SELECTED = new Vector4f(0.22f, 0.24f, 0.36f, 1);
    /** A destructive action: neutral fill, red lettering. */
    public static final Vector4f RED = new Vector4f(0.14f, 0.15f, 0.24f, 1);
    private static final Vector4f RED_TEXT = new Vector4f(0.93f, 0.52f, 0.52f, 1);
    public static final Vector4f GREEN = SLATE;
    public static final Vector4f BLUE = SLATE;
    public static final Vector4f ORANGE = SLATE;
    public static final Vector4f GRAY = SLATE;
    /** Text on amber, and the colour of quiet text on dark panels. */
    public static final Vector4f INK = new Vector4f(0.07f, 0.08f, 0.14f, 1);
    public static final Vector4f MUTED = new Vector4f(0.62f, 0.66f, 0.80f, 1);
    private static final Vector4f OUTLINE = new Vector4f(1, 1, 1, 0.10f);

    private final Runnable action;
    private Vector4f color = SLATE;
    private final List<Rectangle> caption;

    public MenuButton(String caption, float y, Runnable action) {
        this(caption, (1280 - 260) / 2.0f, y, 260, 50, 2, action);
    }

    public MenuButton(String caption, float x, float y, float width, float height, float scale, Runnable action) {
        this.action = action;
        float radius = Math.min(12, height / 3);
        Vector4f corners = new Vector4f(radius, radius, radius, radius);
        Vector4f shade = new Vector4f(0, 0, 0, 0.35f);
        Rectangle shadow = new Rectangle(shade, new Vector4f(corners), shade, 0.1f);
        shadow.setSize(new Vector2f(width, height));
        shadow.setPosX(x + 3);
        shadow.setPosY(y - 4);
        shadow.setZIndex(1);
        this.renderComponents.add(shadow);

        this.mainComp = new Rectangle(color, corners, OUTLINE, 1.5f);
        this.mainComp.setSize(new Vector2f(width, height));
        this.mainComp.setPosX(x);
        this.mainComp.setPosY(y);
        this.mainComp.setZIndex(2);
        this.renderComponents.add(mainComp);

        float textY = y + (height - Constants.DEFAULT_FONT_TEXTURE.getLineHeight() * scale) / 2.0f - scale;
        List<Rectangle> text = centredText(caption, textY, scale);
        for (Rectangle rect : text) {
            rect.setPosX(rect.getPosX() + x + width / 2.0f - 640);
        }
        this.renderComponents.addAll(text);
        this.caption = text;
    }

    /** Text centred across the screen, drawn at a multiple of the font's size. */
    public static List<Rectangle> centredText(String text, float y, float scale) {
        float x = (1280 - Constants.DEFAULT_FONT_TEXTURE.getWidthOf(text) * scale) / 2.0f;
        Label label = new Label(Constants.DEFAULT_FONT_TEXTURE, text, new Vector2f(x, y));
        label.setZIndex(3);
        for (Rectangle rect : label.getRenderComponents()) {
            rect.setPosX(x + (rect.getPosX() - x) * scale);
            rect.setWidth(rect.getWidth() * scale);
            rect.setHeight(rect.getHeight() * scale);
        }
        return label.getRenderComponents();
    }

    public MenuButton color(Vector4f color) {
        this.color = color;
        mainComp.setColor(color);
        for (Rectangle rect : caption) {
            rect.setColor(color.equals(AMBER) ? INK : color.equals(SELECTED) ? AMBER
                    : color.equals(RED) ? RED_TEXT : new Vector4f(0.90f, 0.91f, 0.96f, 1));
        }
        return this;
    }

    @Override
    public void update(double dt) {
        float light = mouseInButton() ? 0.09f : 0;
        mainComp.setColor(Math.min(1, color.x + light), Math.min(1, color.y + light),
                Math.min(1, color.z + light), color.w);
        super.update(dt);
    }

    @Override
    public void clicked() {
        action.run();
    }

    @Override
    public String serialize(int tabSize) {
        return "";
    }
}
