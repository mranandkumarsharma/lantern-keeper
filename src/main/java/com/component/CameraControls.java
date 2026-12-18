package com.component;

import static org.lwjgl.glfw.GLFW.*;

import com.jade.KeyListener;

import com.jade.Camera;

import com.jade.Component;
import com.jade.MouseListener;
import com.jade.Window;

import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_3;

public class CameraControls extends Component {

    private float mouseSensitivity = 15.0f;

    public CameraControls() {

    }

    @Override
    public void update(double dt) {
        Camera camera = Window.getScene().camera;
        if (MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_3)) {
            camera.position().x += MouseListener.getDx() * dt * mouseSensitivity;
            camera.position().y += MouseListener.getDy() * dt * mouseSensitivity;
        }
        // Trackpads have no middle button: scroll with two fingers or A / D.
        if (!Window.getScene().inJWindow(MouseListener.positionScreenCoords())) {
            float scroll = Math.abs(MouseListener.getScrollX()) > Math.abs(MouseListener.getScrollY())
                    ? MouseListener.getScrollX() : MouseListener.getScrollY();
            camera.position().x = Math.max(0, camera.position().x - scroll * 16);
        }
        if (KeyListener.isKeyPressed(GLFW_KEY_D)) {
            camera.position().x += 600 * dt;
        } else if (KeyListener.isKeyPressed(GLFW_KEY_A)) {
            camera.position().x = (float) Math.max(0, camera.position().x - 600 * dt);
        }
    }

    @Override
    public Component copy() {
        return null;
    }

    @Override
    public String serialize(int tabSize) {
        return "";
    }
}
