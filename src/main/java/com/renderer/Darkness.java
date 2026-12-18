package com.renderer;

import com.dataStructure.AssetPool;
import org.joml.Vector3f;

import java.util.List;

import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.glDrawArrays;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

/** Covers the level in darkness except around the given lights, and draws the gauge. */
public class Darkness {
    private static final int MAX_LIGHTS = 16;
    private final Shader shader = AssetPool.getShader("assets/shaders/darkness.glsl");
    private final int vao = glGenVertexArrays();

    public void dispose() {
        org.lwjgl.opengl.GL30.glDeleteVertexArrays(vao);
    }

    /** @param lights x, y and radius of each light, in screen units */
    public void render(List<Vector3f> lights, float fuel, int beacons, int lit) {
        shader.use();
        int count = Math.min(lights.size(), MAX_LIGHTS);
        for (int i = 0; i < count; i++) {
            shader.uploadVec3f("uLights[" + i + "]", lights.get(i));
        }
        shader.uploadInt("uCount", count);
        shader.uploadFloat("uFuel", fuel);
        shader.uploadInt("uBeacons", beacons);
        shader.uploadInt("uLit", lit);
        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, 3);
        glBindVertexArray(0);
        shader.detach();
    }
}
