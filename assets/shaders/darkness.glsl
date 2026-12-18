#type vertex
#version 330 core
out vec2 screen;

void main()
{
    // One triangle that covers the whole window; no vertex data needed.
    vec2 corner = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    screen = corner * vec2(1280.0, 672.0);
    gl_Position = vec4(corner * 2.0 - 1.0, 0.0, 1.0);
}

#type fragment
#version 330 core
uniform vec3 uLights[16];   // x, y, radius
uniform int uCount;
uniform float uFuel;
uniform int uBeacons;
uniform int uLit;

in vec2 screen;
out vec4 color;

void main()
{
    float light = 0.0;
    for (int i = 0; i < uCount; i++) {
        float d = distance(screen, uLights[i].xy);
        light = max(light, 1.0 - smoothstep(uLights[i].z * 0.45, uLights[i].z, d));
    }
    color = vec4(0.02, 0.02, 0.07, (1.0 - light) * 0.97);

    // Fuel gauge, top left.
    vec2 p = screen - vec2(24.0, 636.0);
    if (p.x >= -3.0 && p.x <= 243.0 && p.y >= -3.0 && p.y <= 17.0) {
        color = vec4(0.9, 0.9, 0.95, 1.0);
        if (p.x >= 0.0 && p.x <= 240.0 && p.y >= 0.0 && p.y <= 14.0) {
            color = p.x <= 240.0 * uFuel ? vec4(1.0, 0.66, 0.16, 1.0) : vec4(0.12, 0.12, 0.18, 1.0);
        }
    }
    // One dot for each beacon; filled once it is lit.
    for (int i = 0; i < uBeacons; i++) {
        float d = distance(screen, vec2(290.0 + float(i) * 26.0, 643.0));
        if (d < 9.0) {
            color = (i < uLit || d > 6.0) ? vec4(1.0, 0.8, 0.3, 1.0) : vec4(0.12, 0.12, 0.18, 1.0);
        }
    }
}
