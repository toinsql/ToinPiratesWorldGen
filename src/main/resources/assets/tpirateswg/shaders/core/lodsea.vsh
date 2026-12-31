#version 150

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform vec3 Offset;
uniform vec4 Reach;
// Cor da agua em 16 direcoes, quatro por matriz.
uniform mat4 Round0;
uniform mat4 Round1;
uniform mat4 Round2;
uniform mat4 Round3;

out vec4 tint;

vec3 side(int i) { return (i < 4 ? Round0[i] : i < 8 ? Round1[i - 4] : i < 12 ? Round2[i - 8] : Round3[i - 12]).rgb; }

// Os aneis do disco ficam onde a nevoa comeca e acaba: entre eles ela e reta e a placa so interpola.
void main() {
    vec3 rel = Position + Offset;
    float k = atan(rel.z, rel.x) / 6.28318531 * 16.0 + 16.0;
    int i = int(k);
    vec3 sea = mix(side(i & 15), side((i + 1) & 15), fract(k));
    tint = vec4(mix(sea * ColorModulator.rgb, FogColor.rgb, clamp((length(rel.xz) - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0)), ColorModulator.a);
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
