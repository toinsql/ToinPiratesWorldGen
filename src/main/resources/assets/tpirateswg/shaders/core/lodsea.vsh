#version 150

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform vec3 Offset;
uniform vec4 Reach;

out vec4 tint;

// Os aneis do disco ficam onde a nevoa comeca e acaba: entre eles ela e reta e a placa so interpola.
void main() {
    vec3 rel = Position + Offset;
    tint = vec4(mix(ColorModulator.rgb, FogColor.rgb, clamp((length(rel.xz) - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0)), ColorModulator.a);
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
