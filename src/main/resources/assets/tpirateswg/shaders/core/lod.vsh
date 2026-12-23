#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Offset;

out vec3 rel;
out vec4 tint;

void main() {
    rel = Position + Offset;
    tint = Color;
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
