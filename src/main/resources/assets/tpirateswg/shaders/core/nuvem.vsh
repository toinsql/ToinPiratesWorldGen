#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Offset;
uniform vec3 Slab; // profundidade do jogo ate a borda, e a da vista distante dali em diante

out vec3 rel;
out vec4 tint;
flat out vec3 face;

void main() {
    rel = Position + Offset;
    tint = Color;
    face = Normal;
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
    if (gl_Position.w > 1.0) gl_Position.z = min(gl_Position.w * Slab.x - Slab.y, gl_Position.w - Slab.z);
}
