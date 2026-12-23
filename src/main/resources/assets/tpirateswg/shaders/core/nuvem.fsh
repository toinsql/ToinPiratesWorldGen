#version 150

in vec3 rel;
in vec4 tint; // luz de cima, escuro da tempestade, vazio, corpo
flat in vec3 face;

uniform vec4 Day;   // cor da hora, transparencia geral
uniform vec4 Dawn;  // cor do nascer e do por do sol, forca
uniform vec3 Sun;
uniform vec4 Haze;  // cor do horizonte, distancia em que some
uniform vec4 Flash; // relampago dentro da nuvem

out vec4 fragColor;

void main() {
    float d = length(rel);
    float edge = 1.0 - smoothstep(Haze.a * 0.62, Haze.a * 0.98, length(rel.xz));
    float body = tint.a * Day.a * edge * smoothstep(1.5, 13.0, d);
    if (body < 0.004) discard;
    float side = face.y > 0.5 ? 1.0 : face.y < -0.5 ? 0.60 : abs(face.x) > 0.5 ? 0.86 : 0.76;
    float light = tint.r * side;
    // Sombra puxa para o azul do ceu; parte clara fica quase branca.
    vec3 shade = mix(vec3(0.50, 0.57, 0.71), vec3(0.985, 0.99, 1.0), smoothstep(0.10, 1.06, light));
    shade *= mix(vec3(1.0), vec3(0.46, 0.49, 0.55), tint.g * (1.0 - 0.35 * tint.r));
    vec3 color = Day.rgb * shade;
    float toward = max(dot(face, Sun), 0.0), behind = pow(max(dot(rel / d, Sun), 0.0), 6.0);
    color = mix(color, Dawn.rgb * (0.55 + 0.6 * light), Dawn.a * (1.0 - 0.6 * tint.g) * clamp(0.18 + 0.5 * toward + 0.45 * behind, 0.0, 0.85));
    float bolt = Flash.a * exp(-length(rel - Flash.xyz) / 120.0) * (0.25 + 0.75 * tint.g);
    color += vec3(0.80, 0.86, 1.0) * bolt * (0.55 + 0.45 * side);
    color = mix(color, Haze.rgb, 0.62 * smoothstep(0.12, 0.95, d / Haze.a));
    fragColor = vec4(color, body);
}
