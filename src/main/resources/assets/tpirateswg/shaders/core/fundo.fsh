#version 150

uniform sampler2D Sampler0; // a superficie fotografada por baixo, dentro do jogo
uniform vec2 Size;
uniform float Time;
uniform vec2 Deep; // quanto ja afundou, quanto da cena ja apareceu

out vec4 fragColor;

float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

void main() {
    float wide = Size.x / Size.y, ratio = 16.0 / 9.0;
    vec2 p = gl_FragCoord.xy / Size.y;
    vec2 c = p - vec2(wide * 0.5, 0.5);
    // Afundar: a superficie encolhe para longe e fica no alto.
    float zoom = mix(0.62, 0.96, Deep.x);
    vec2 uv = c * zoom / (vec2(ratio, 1.0) * max(wide / ratio, 1.0)) + vec2(0.5, 0.60 - 0.10 * Deep.x);
    float t = Time * 0.45;
    vec2 w = vec2(noise(p * 5.0 + vec2(t, t * 0.7)) + 0.5 * noise(p * 11.0 - t), noise(p * 5.0 + vec2(9.0 - t * 0.8, t)) + 0.5 * noise(p * 11.0 + t + 4.0)) / 1.5 - 0.5;
    uv += w * 0.022;
    vec3 col = textureLod(Sampler0, vec2(clamp(uv.x, 0.002, 0.998), clamp(1.0 - uv.y, 0.002, 0.998)), 0.0).rgb;
    // A pele do mar por baixo: malha de luz em quadradinhos, presa a superficie que fica para tras.
    vec2 q0 = c * zoom - vec2(0.0, 0.42 + 0.10 * Deep.x);
    float away = 0.10 + abs(q0.y) * 0.9;
    vec2 net = floor(vec2(q0.x / away, 1.0 / away) * 26.0) / 26.0;
    float ripple = abs(noise(net * 3.0 + vec2(t, -t * 0.6)) - noise(net * 3.0 + vec2(7.0 - t * 0.8, t)));
    col += vec3(0.30, 0.62, 0.60) * pow(1.0 - min(ripple * 3.4, 1.0), 3.0) * smoothstep(0.62, 0.10, length(q0 * vec2(0.7, 1.0))) * 0.55;
    float lum = dot(col, vec3(0.3, 0.5, 0.2));
    // Raios descem da claridade, em faixas que se mexem devagar.
    vec2 from = vec2(wide * 0.5, 1.25);
    vec2 d = p - from;
    float ang = atan(d.x, -d.y);
    float ray = noise(vec2(ang * 13.0, Time * 0.16)) * noise(vec2(ang * 29.0 + 5.0, Time * 0.23));
    col += vec3(0.42, 0.78, 0.82) * smoothstep(0.22, 0.75, ray) * smoothstep(1.35, 0.25, length(d)) * 0.42 * (1.0 - 0.75 * Deep.x);
    // O azul engole tudo de baixo para cima.
    float under = smoothstep(1.05, -0.05, p.y + 0.30 * (1.0 - Deep.x));
    col = mix(col, mix(vec3(0.020, 0.105, 0.150), vec3(0.002, 0.012, 0.028), Deep.x), clamp(under * (0.55 + 0.55 * Deep.x), 0.0, 0.97));
    col *= mix(1.0, 0.42, Deep.x);
    // Poeira do mar parada na agua, passando para cima enquanto se desce.
    for (int k = 0; k < 2; k++) {
        float s = 26.0 + 22.0 * float(k);
        vec2 q = p * s - vec2(sin(Time * 0.2 + float(k)), Time * (0.55 - 0.2 * float(k)) * 2.0) * vec2(1.0, 1.0);
        vec2 cell = floor(q);
        vec2 at = fract(q) - 0.5 - (vec2(hash(cell), hash(cell + 7.0)) - 0.5) * 0.7;
        float on = step(0.90, hash(cell + 3.0));
        col += vec3(0.55, 0.75, 0.75) * on * step(max(abs(at.x), abs(at.y)), 0.045) * 0.35 * (0.3 + lum);
    }
    vec2 v = gl_FragCoord.xy / Size - 0.5;
    col *= 1.0 - 0.75 * pow(length(v * vec2(1.05, 1.15)) * 1.25, 2.2);
    fragColor = vec4(max(col, 0.0), Deep.y);
}
