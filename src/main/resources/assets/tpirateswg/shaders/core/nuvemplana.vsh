#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Offset;
uniform vec3 Slab; // profundidade do jogo ate a borda, e a da vista distante dali em diante
uniform vec4 Day;  // cor da hora, transparencia geral
uniform vec4 Dawn; // cor do nascer e do por do sol, forca
uniform vec4 Haze; // cor do horizonte, distancia em que some

out vec4 tint;

// Toda a cor e feita por canto de quadrado: o video so preenche.
void main() {
    vec3 rel = Position + Offset;
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
    if (gl_Position.w > 1.0) gl_Position.z = min(gl_Position.w * Slab.x - Slab.y, gl_Position.w - Slab.z);
    float d = length(rel.xz) / Haze.a;
    vec3 color = Day.rgb * mix(vec3(0.95, 0.965, 1.0), vec3(0.42, 0.45, 0.52), Color.g);
    color = mix(color, Dawn.rgb * 0.95, Dawn.a * 0.45 * (1.0 - 0.6 * Color.g));
    color = mix(color, Haze.rgb, 0.6 * smoothstep(0.2, 0.95, d));
    tint = vec4(color, Day.a * 0.86 * (1.0 - smoothstep(0.62, 0.97, d)));
}
