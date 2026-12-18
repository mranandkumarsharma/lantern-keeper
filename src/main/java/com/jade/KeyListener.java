package com.jade;

import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;

public class KeyListener {
    private static KeyListener instance;
    private boolean keyPressed[] = new boolean[350];

    private final StringBuilder typed = new StringBuilder();

    private KeyListener() {}

    public static void charCallback(long window, int codepoint) {
        if (codepoint < 128 && get().typed.length() < 64) get().typed.append((char) codepoint);
    }

    /** Characters typed since the last call. */
    public static String takeTyped() {
        String text = get().typed.toString();
        get().typed.setLength(0);
        return text;
    }

    public static void keyCallback(long window, int key, int scancode, int action, int mods) {
        if (key < 0 || key >= get().keyPressed.length) return;
        if (action == GLFW_PRESS) {
            get().keyPressed[key] = true;
        } else if (action == GLFW_RELEASE) {
            get().keyPressed[key] = false;
        }
    }

    public static KeyListener get() {
        if (instance == null) {
            instance = new KeyListener();
        }

        return instance;
    }

    public static boolean isKeyPressed(int keyCode) {
        return get().keyPressed[keyCode];
    }
}
