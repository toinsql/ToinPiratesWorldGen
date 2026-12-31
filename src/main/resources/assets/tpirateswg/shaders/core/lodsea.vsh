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

// Os aneis do disco ficam onde a nevoa comeca e acaba: entre eles ela e reta e a placa so interpola.
void main() {
    vec3 rel = Position + Offset;
    // Sem funcao, sem escolha com ? e sem parenteses que mudem a conta: o Veil os perde ao recompilar.
    float k = atan(rel.z, rel.x) / 6.28318531 * 16.0 + 16.0;
    int i = int(k) & 15;
    int j = i + 1 & 15;
    vec4 one = Round3[i & 3];
    if (i < 12) { one = Round2[i & 3]; }
    if (i < 8) { one = Round1[i & 3]; }
    if (i < 4) { one = Round0[i & 3]; }
    vec4 two = Round3[j & 3];
    if (j < 12) { two = Round2[j & 3]; }
    if (j < 8) { two = Round1[j & 3]; }
    if (j < 4) { two = Round0[j & 3]; }
    vec3 sea = mix(one.rgb, two.rgb, fract(k));
    tint = vec4(mix(sea * ColorModulator.rgb, FogColor.rgb, clamp((length(rel.xz) - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0)), ColorModulator.a);
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
