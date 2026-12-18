package com.jade;

import static org.lwjgl.openal.AL10.*;

import com.util.Constants;
import com.util.Time;

import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import org.joml.Vector4f;
import org.lwjgl.Version;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11.GL_DEPTH;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Window {
    public boolean isInEditor = true;

    private static Window window = null;
    private Scene currentScene = null;
    // Replaced scenes may still be finishing their update, so free them afterwards.
    private final List<Scene> retired = new ArrayList<>();
    private long glfwWindow = 0L;
    private int width, height;
    private String title;
    private float aspect;
    private Vector4f clearColor = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);

    private long audioContext;
    private long audioDevice;

    public boolean isRunning = false;

    /** Game logic advances in steps of this length whatever the screen's refresh rate. */
    public static final float STEP = 1 / 60f;
    private double unsimulated = 0;
    private int sceneAfterLevel = 6;
    private final Preferences preferences = Preferences.userRoot().node("lantern-keeper");
    private boolean soundOn = preferences.getBoolean("sound", true);
    private Difficulty difficulty = Difficulty.valueOf(preferences.get("difficulty", "NORMAL"));

    public static void windowSizeCallback(long window, int width, int height) {
        Window.getWindow().setWidth(width);
        Window.getWindow().setHeight(height);
        Window.getWindow().setAspect(width / height);
        if (Window.getScene() != null) {
            Window.getScene().camera.adjustPerspective();
        }
    }

    public Window() {
        this.width = Constants.SCREEN_WIDTH;
        this.height = Constants.SCREEN_HEIGHT;
        this.title = Constants.SCREEN_TITLE;
        this.aspect = width / height;
    }

    public void run() {
        System.out.println("Hello LWJGL " + Version.getVersion() + "!");

        init();
        loop();

        // Free the window callbacks and destroy the window
        glfwFreeCallbacks(glfwWindow);
        glfwDestroyWindow(glfwWindow);

        // Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    public void init() {
        // Setup an error callback. The default implementation
        // will print the error message in System.err.
        GLFWErrorCallback.createPrint(System.err).set();

        // Initialize GLFW. Most GLFW functions will not work before doing this.
        if ( !glfwInit() )
            throw new IllegalStateException("Unable to initialize GLFW");

        // Configure GLFW
        glfwDefaultWindowHints(); // optional, the current window hints are already the default
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // the window will stay hidden after creation
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE); // the window will be resizable
        glfwWindowHint(GLFW_MAXIMIZED, GLFW_TRUE);
        // macOS only offers modern OpenGL as a forward-compatible core profile.
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        // Create the window
        glfwWindow = glfwCreateWindow(this.width, this.height, this.title, NULL, NULL);
        if ( glfwWindow == NULL )
            throw new RuntimeException("Failed to create the GLFW window");

        // Setup a key callback. It will be called every time a key is pressed, repeated or released.
        glfwSetKeyCallback(glfwWindow, (window, key, scancode, action, mods) -> {
            if ( key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE )
                glfwSetWindowShouldClose(window, true); // We will detect this in the rendering loop
        });

        // On high-density screens the framebuffer is larger than the window:
        // drawing uses pixels, while the mouse and camera use window units.
        glfwSetFramebufferSizeCallback(glfwWindow, (w, pixelsWide, pixelsHigh) -> glViewport(0, 0, pixelsWide, pixelsHigh));
        glfwSetWindowSizeCallback(glfwWindow, Window::windowSizeCallback);
        glfwSetCursorPosCallback(glfwWindow, MouseListener::mousePosCallback);
        glfwSetMouseButtonCallback(glfwWindow, MouseListener::mouseButtonCallback);
        glfwSetScrollCallback(glfwWindow, MouseListener::mouseScrollCallback);
        glfwSetKeyCallback(glfwWindow, KeyListener::keyCallback);
        glfwSetCharCallback(glfwWindow, KeyListener::charCallback);

        // Make the OpenGL context current
        glfwMakeContextCurrent(glfwWindow);
        // Enable v-sync
        glfwSwapInterval(1);

        // Make the window visible
        glfwShowWindow(glfwWindow);

        // The window starts maximized and no resize event reports that first
        // size, so read it here; mouse positions depend on it.
        int[] windowWidth = new int[1], windowHeight = new int[1];
        glfwGetWindowSize(glfwWindow, windowWidth, windowHeight);
        windowSizeCallback(glfwWindow, windowWidth[0], windowHeight[0]);

        // Initialize audio device
        String defaultDeviceName = alcGetString(0, ALC_DEFAULT_DEVICE_SPECIFIER);
        audioDevice = alcOpenDevice(defaultDeviceName);

        int[] attributes = {0};
        audioContext = alcCreateContext(audioDevice, attributes);
        alcMakeContextCurrent(audioContext);

        ALCCapabilities alcCapabilities = ALC.createCapabilities(audioDevice);
        ALCapabilities alCapabilities = AL.createCapabilities(alcCapabilities);

        if(!alCapabilities.OpenAL10) {
            assert false : "Audio Library not supported.";
        }

        // This line is critical for LWJGL's interoperation with GLFW's
        // OpenGL context, or any context that is managed externally.
        // LWJGL detects the context that is current in the current thread,
        // creates the GLCapabilities instance and makes the OpenGL
        // bindings available for use.
        GL.createCapabilities();

        glDisable(GL_DEPTH_TEST);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        alListenerf(AL_GAIN, soundOn ? 1 : 0);
        Assets.load();
        changeScene(3);
    }

    public static Scene getScene() {
        return getWindow().currentScene;
    }

    private void loop() {
        float lastFrameTime = Time.getTime();
        // Run the rendering loop until the user has attempted to close
        // the window or has pressed the ESCAPE key.
        this.isRunning = true;
        while ( !glfwWindowShouldClose(glfwWindow) ) {
            float time = Time.getTime();
            float deltaTime = time - lastFrameTime;
            lastFrameTime = time;

            glfwPollEvents();

            this.advance(deltaTime);

            // Set the clear color
            glClearColor(clearColor.x, clearColor.y, clearColor.z, clearColor.w);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // clear the framebuffer
            glEnable(GL_DEPTH);

            this.currentScene.render();

            glfwSwapBuffers(glfwWindow); // swap the color buffers
        }

        this.isRunning = false;
        alcDestroyContext(audioContext);
        alcCloseDevice(audioDevice);
    }

    public void advance(double frameTime) {
        // Cap long pauses (loading, dialogs) so the game does not jump ahead.
        unsimulated += Math.min(frameTime, 0.1);
        while (unsimulated >= STEP) {
            update(STEP);
            unsimulated -= STEP;
        }
    }

    /** Back to wherever the level was started from: the menu or the editor. */
    public void leaveLevel() {
        changeScene(sceneAfterLevel);
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty chosen) {
        difficulty = chosen;
        preferences.put("difficulty", chosen.name());
    }

    /** The highest built-in level finished, 0 at the start. */
    public int completed() {
        return preferences.getInt("completed", 0);
    }

    /** A built-in level opens once the one before it has been finished. */
    public boolean isUnlocked(int stage) {
        return stage <= completed() + 1;
    }

    /** The exit was reached. Testing from the editor does not count towards progress. */
    public void completeLevel() {
        if (sceneAfterLevel == 0) {
            leaveLevel();
            return;
        }
        int stage = LevelTemplate.stageOf(Constants.CURRENT_LEVEL);
        if (stage > completed()) preferences.putInt("completed", stage);
        showResult(true);
    }

    public void failLevel() {
        if (sceneAfterLevel == 0) {
            leaveLevel();
        } else {
            showResult(false);
        }
    }

    private void showResult(boolean won) {
        retireCurrentScene();
        isInEditor = false;
        currentScene = new ResultScene(won);
        currentScene.init();
        currentScene.start();
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void toggleSound() {
        soundOn = !soundOn;
        preferences.putBoolean("sound", soundOn);
        alListenerf(AL_GAIN, soundOn ? 1 : 0);
    }

    private void retireCurrentScene() {
        if (currentScene != null) retired.add(currentScene);
    }

    public void openLevelList(int page) {
        openLevelList(page, false);
    }

    /** Lists the levels, to play one or to edit it. */
    public void openLevelList(int page, boolean toPlay) {
        retireCurrentScene();
        isInEditor = false;
        currentScene = new LevelListScene(page, toPlay);
        currentScene.init();
        currentScene.start();
    }

    public void changeScene(int scene) {
        if (scene == 1) {
            // Going on to the next level keeps the place we started from.
            if (!(currentScene instanceof LevelScene) && !(currentScene instanceof ResultScene)) {
                sceneAfterLevel = currentScene instanceof LevelEditorScene ? 0 : 6;
            }
        }
        retireCurrentScene();
        switch (scene) {
            case 0:
                isInEditor = true;
                currentScene = new LevelEditorScene("Level Editor");
                currentScene.init();
                currentScene.start();
                break;
            case 1:
                isInEditor = false;
                currentScene = new LevelScene("Level");
                currentScene.init();
                currentScene.start();
                break;
            case 2:
                isInEditor = false;
                currentScene = new TestScene("Test");
                currentScene.init();
                currentScene.start();
                break;
            case 5:
                isInEditor = false;
                currentScene = new NameScene();
                currentScene.init();
                currentScene.start();
                break;
            case 6:
                isInEditor = false;
                currentScene = new StageScene();
                currentScene.init();
                currentScene.start();
                break;
            case 3:
            case 4:
                isInEditor = false;
                currentScene = new MenuScene(scene == 4);
                currentScene.init();
                currentScene.start();
                break;
            default:
                System.out.println("Do not know what this scene is.");
                currentScene = null;
                break;
        }
    }

    public void setColor(Vector4f color) {
        this.clearColor.x = color.x;
        this.clearColor.y = color.y;
        this.clearColor.z = color.z;
        this.clearColor.w = color.w;
    }

    public static Window getWindow() {
        if (Window.window == null) {
            Window.window = new Window();
        }

        return Window.window;
    }

    public void update(double dt) {
        currentScene.update(dt);
        if (currentScene instanceof LevelScene)
            currentScene.physics.update(dt);
        MouseListener.endFrame();
        KeyListener.endFrame();
        retired.forEach(Scene::dispose);
        retired.clear();
    }

    public void setWidth(int width) {
        this.width = width;
    }
    public void setHeight(int height) {
        this.height = height;
    }
    public int getWidth() {
        return this.width;
    }
    public int getHeight() {
        return this.height;
    }
    public void setAspect(float val) {
        this.aspect = val;
    }
    public float getAsepct() {
        return this.aspect;
    }
}
