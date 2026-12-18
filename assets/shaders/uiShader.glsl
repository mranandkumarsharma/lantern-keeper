#type vertex
#version 330 core
layout (location = 0) in vec3 aPos;
layout (location = 1) in vec4 aColor;
layout (location = 2) in vec2 aTexCoords;
layout (location = 3) in vec4 borderRadius;
layout (location = 4) in vec4 borderColor;
layout (location = 5) in float borderWidth;
layout (location = 6) in vec2 dimensions;
layout (location = 7) in float texSlot;

out vec3 fPos;
out vec4 fColor;
out vec2 fTexCoords;
out vec4 fBorderRadius;
out vec4 fBorderColor;
out float fBorderWidth;
out vec2 fDimensions;
out float fTexSlot;

uniform mat4 uView;
uniform mat4 uProjection;

void main()
{
    fPos = aPos;
    fColor = aColor;
    fTexCoords = aTexCoords;
    fBorderRadius = borderRadius;
    fBorderColor = borderColor;
    fBorderWidth = borderWidth;
    fDimensions = dimensions;
    fTexSlot = texSlot;

    gl_Position = uProjection * uView * vec4(aPos, 1.0);
}

#type fragment
#version 330 core
uniform float uAspect;

out vec4 color;

in vec3 fPos;
in vec4 fColor;
in vec2 fTexCoords;
in vec4 fBorderRadius;
in vec4 fBorderColor;
in float fBorderWidth;
in vec2 fDimensions;
in float fTexSlot;

uniform sampler2D TEX_1;
uniform sampler2D TEX_2;
uniform sampler2D TEX_3;
uniform sampler2D TEX_4;
uniform sampler2D TEX_5;
uniform sampler2D TEX_6;
uniform sampler2D TEX_7;

void main()
{
    vec4 texColor = vec4(1, 1, 1, 1);
    if (fTexSlot > 0) {
        if (fTexSlot < 2) {
            texColor = texture(TEX_1, fTexCoords);
        } else if (fTexSlot < 3) {
            texColor = texture(TEX_2, fTexCoords);
        } else if (fTexSlot < 4) {
            texColor = texture(TEX_3, fTexCoords);
        } else if (fTexSlot < 5) {
            texColor = texture(TEX_4, fTexCoords);
        } else if (fTexSlot < 6) {
            texColor = texture(TEX_5, fTexCoords);
        } else if (fTexSlot < 7) {
            texColor = texture(TEX_6, fTexCoords);
        } else if (fTexSlot < 8) {
            texColor = texture(TEX_7, fTexCoords);
        }
    }

    if (fBorderWidth > 0) {
        // Signed distance to a rounded rectangle, for anti-aliased edges.
        vec2 pos = fTexCoords * fDimensions;
        bool right = pos.x > fDimensions.x * 0.5;
        bool top = pos.y > fDimensions.y * 0.5;
        float radius = top ? (right ? fBorderRadius.y : fBorderRadius.x)
                           : (right ? fBorderRadius.w : fBorderRadius.z);
        vec2 q = abs(pos - fDimensions * 0.5) - fDimensions * 0.5 + radius;
        float distance = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
        float edge = max(fwidth(distance), 0.0001);
        color = mix(fColor, fBorderColor, clamp(0.5 + (distance + fBorderWidth) / edge, 0.0, 1.0));
        color.a *= clamp(0.5 - distance / edge, 0.0, 1.0);
    } else if (fTexSlot > 0) {
        color = texColor * fColor;
    } else {
        color = fColor;
    }
}
