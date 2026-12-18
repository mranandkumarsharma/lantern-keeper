package com.util;

import com.renderer.fonts.FontTexture;
import org.joml.Vector2f;
import org.joml.Vector4f;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.RenderingHints;

public class Constants {
    public static final int SCREEN_WIDTH = 32 * 32;
    public static final int SCREEN_HEIGHT = 32 * 18;
    public static final String SCREEN_TITLE = "Lantern Keeper";

    public static final float GRAVITY = -800;
    public static final float TERMINAL_VELOCITY = 1900;

    public static final int TILE_WIDTH = 32;
    public static final int TILE_HEIGHT = 32;

    public static FontMetrics FONT_METRICS;
    public static String CURRENT_LEVEL = "Level 1";
    public static int Z_INDEX = 0;
    public static final int CAMERA_OFFSET_X = 32 * 12;
    public static final int CAMERA_OFFSET_Y_1 = 0;
    public static final int CAMERA_OFFSET_Y_2 = 0 - (32 * 21);

    // =========================================================================
    // GUI Colors
    // =========================================================================
    public static final Vector4f BG_COLOR = new Vector4f(0.075f, 0.090f, 0.165f, 0.94f);
    public static final Vector4f TITLE_BG_COLOR = new Vector4f(0.07f, 0.09f, 0.18f, 1.0f);
    public static final Vector4f BUTTON_COLOR = new Vector4f(0.16f, 0.21f, 0.40f, 1.0f);
    public static final Vector4f ACTIVE_TAB = new Vector4f(0.22f, 0.24f, 0.36f, 1.00f);
    public static final Vector4f HOT_TAB = new Vector4f(0.22f, 0.24f, 0.36f, 0.70f);
    public static final Vector4f COLOR_CLEAR = new Vector4f(0.0f, 0.0f, 0.0f, 0.0f);
    public static final Vector4f COLOR_HALF_ALPHA = new Vector4f(1.0f, 1.0f, 1.0f, 0.5f);
    public static final Vector4f COLOR_WHITE = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
    public static final Vector4f COLOR_BLACK = new Vector4f(0.0f, 0.0f, 0.0f, 1.0f);
    public static final Vector4f COLOR_GREEN = new Vector4f(0.0f, 1.0f, 0.0f, 1.0f);
    public static final Vector4f COLOR_BLUE = new Vector4f(0.0f,  0.0f, 1.0f, 1.0f);
    public static final Vector4f COLOR_RED = new Vector4f(1f, 0f, 0f, 1f);
    public static final Vector4f COLOR_CYAN = new Vector4f(0.58f, 0.929f, 1f, 1f);
    public static final Vector4f COLOR_PURPLE = new Vector4f(0.671f, 0f, 1f, 1f);
    public static final Vector4f COLOR_ORANGE = new Vector4f(1f, 0.647f, 0f, 1f);
    public static final Vector4f SKY_COLOR = new Vector4f(46f / 255f, 56f / 255f, 98f / 255f, 1.0f);
    public static final Vector4f CAVE_COLOR = new Vector4f(58f / 255f, 52f / 255f, 74f / 255f, 1.0f);
    public static final Vector4f COLOR_GRAY = new Vector4f(0.7f, 0.7f, 0.7f, 1.0f);

    // =========================================================================
    // GUI constraints
    // =========================================================================
    public static final Vector2f PADDING = new Vector2f(6, 6);
    public static final Vector2f TAB_TITLE_PADDING = new Vector2f(10, 3);
    public static final Vector2f MARGIN = new Vector2f(4, 0);

    public static final FontTexture DEFAULT_FONT_TEXTURE = new FontTexture(new Font("Arial", Font.BOLD, 12), "US-ASCII");
    public static final FontTexture LARGE_FONT_TEXTURE = new FontTexture(new Font("Arial", Font.PLAIN, 36), "US-ASCII");
}
