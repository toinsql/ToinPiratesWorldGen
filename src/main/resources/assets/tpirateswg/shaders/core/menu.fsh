#version 150

uniform sampler2D Sampler0; // o galeao
uniform vec2 Size;
uniform float Time;
uniform vec2 Look; // rato, -1 a 1
uniform vec2 Fade; // claridade, escuro dos paineis

out vec4 fragColor;

const float ROWS = 300.0;    // a cena inteira em pixels grandes, como o jogo
const float SEA = 0.335;     // altura do horizonte
const vec3 WARM = vec3(1.0, 0.70, 0.36);

float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
float fbm(vec2 p) { float s = 0.0, a = 0.5; for (int i = 0; i < 5; i++) { s += a * noise(p); p = p * 2.03 + 17.1; a *= 0.5; } return s; }

vec3 sky(vec2 p, vec2 sun) {
    float h = clamp((p.y - SEA) / (1.0 - SEA), 0.0, 1.0);
    vec3 c = mix(vec3(0.98, 0.56, 0.28), vec3(0.78, 0.30, 0.34), smoothstep(0.0, 0.22, h));
    c = mix(c, vec3(0.32, 0.18, 0.38), smoothstep(0.16, 0.50, h));
    c = mix(c, vec3(0.06, 0.08, 0.20), smoothstep(0.42, 1.0, h));
    float d = length((p - sun) * vec2(0.8, 1.0));
    c += WARM * (0.55 * exp(-d * 5.0) + 0.22 * exp(-d * 1.8));
    return c;
}

vec3 heaven(vec2 p, vec2 sun) {
    vec3 c = sky(p, sun);
    float h = p.y - SEA;
    // Estrelas acordando no alto.
    vec2 cell = floor(p * ROWS / 3.0);
    float star = step(0.9965, hash(cell)) * smoothstep(0.30, 0.60, h) * (0.55 + 0.45 * sin(Time * 1.6 + hash(cell + 3.1) * 40.0));
    c += vec3(0.85, 0.88, 1.0) * star * 0.8;
    // O sol quadrado do jogo, com o seu halo.
    vec2 q = abs(p - sun);
    float box = max(q.x, q.y);
    c = mix(c, vec3(1.0, 0.86, 0.58), 0.55 * step(box, 0.082));
    c = mix(c, vec3(1.0, 0.97, 0.84), step(box, 0.062));
    // Tres camadas de nuvem, acesas por baixo.
    for (int k = 0; k < 3; k++) {
        float n = float(k), depth = 1.0 / (0.20 + max(h, 0.0) * (1.7 - 0.35 * n));
        vec2 u = vec2((p.x - 0.5 - Look.x * 0.006 * (n + 1.0)) * depth * 0.95 + Time * 0.007 * (n + 1.0) + n * 7.0, h * 5.2 + n * 3.7 + depth * 0.3);
        float f = fbm(u * vec2(1.5, 1.9));
        float cut = 0.50 + 0.03 * n;
        float body = smoothstep(cut, cut + 0.10, f) * smoothstep(0.015, 0.12, h) * (1.0 - 0.45 * smoothstep(0.35, 0.65, h));
        // Degraus de sombra, como blocos.
        float up = fbm((u + vec2((sun.x - p.x) * 0.10, -0.10)) * vec2(1.5, 1.9));
        float lit = clamp((f - up) * 4.5 + 0.45, 0.0, 1.0);
        lit = floor(lit * 5.0) / 5.0;
        vec3 dark = mix(vec3(0.42, 0.20, 0.32), vec3(0.13, 0.12, 0.26), smoothstep(0.08, 0.5, h));
        vec3 bright = mix(vec3(1.0, 0.66, 0.36), vec3(0.80, 0.42, 0.44), smoothstep(0.05, 0.5, h)) + WARM * 0.35 * exp(-length(p - sun) * 3.0);
        c = mix(c, mix(dark, bright, lit), body * (0.88 - 0.16 * n));
    }
    // Ilhas no horizonte, cada vez mais apagadas.
    for (int k = 0; k < 3; k++) {
        float n = float(k), x = p.x * (2.2 + n * 0.8) + n * 31.0 + Look.x * 0.004 * n;
        float hill = pow(noise(vec2(x * 1.3, n + 4.0)), 3.0) * 0.17 + 0.030 * noise(vec2(x * 6.0, n)) + 0.012 * noise(vec2(x * 26.0, n));
        hill = (hill - 0.052 + 0.014 * n) * smoothstep(0.02, 0.35, abs(p.x - sun.x));
        if (h < hill && h >= 0.0) c = mix(c, mix(vec3(0.15, 0.09, 0.19), vec3(0.72, 0.36, 0.34), 0.80 - 0.26 * n), 0.96);
    }
    return c;
}

// Navio em uv da imagem; y para cima. Balanca em volta da linha da agua.
vec4 ship(vec2 p, float wide, bool mirror) {
    float tall = 280.0 / 413.0, scale = 0.80;
    vec2 foot = vec2(wide * 0.655 + Look.x * 0.012, SEA - 0.066 + 0.0045 * sin(Time * 0.9));
    vec2 q = p - foot;
    if (mirror) q.y = -q.y;
    float a = 0.020 * sin(Time * 0.62) + 0.008 * sin(Time * 1.13);
    q = mat2(cos(a), -sin(a), sin(a), cos(a)) * q;
    vec2 uv = vec2(q.x / scale + 0.5, q.y / (scale * tall) + 0.10);
    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);
    return textureLod(Sampler0, vec2(uv.x, 1.0 - uv.y), 0.0);
}

void main() {
    float step_ = max(1.0, floor(Size.y / ROWS));
    vec2 px = (floor(gl_FragCoord.xy / step_) + 0.5) * step_;
    vec2 p = px / Size.y;
    float wide = Size.x / Size.y;
    vec2 sun = vec2(wide * 0.655 - 0.455 - Look.x * 0.004, SEA + 0.105);
    vec3 c;
    if (p.y >= SEA) c = heaven(p, sun);
    else {
        // O mar em perspectiva: ondas largas perto, risco fino no horizonte.
        float down = SEA - p.y, far = 0.055 / (down + 0.004);
        vec2 w = vec2((p.x - wide * 0.5) * far * 9.0, far * 11.0);
        float t = Time * 0.55;
        float a = fbm(w * vec2(0.55, 1.0) + vec2(t * 0.35, t)) - 0.5, b = noise(w * vec2(1.7, 3.4) + vec2(-t * 0.8, t * 1.7)) - 0.5;
        float tilt = (a * 0.9 + b * 0.45);
        vec2 back = vec2(p.x + tilt * 0.05 * (0.4 + down * 3.0), SEA + down * (1.15 + tilt * 1.5) + abs(tilt) * 0.05);
        vec3 seen = sky(back, sun);
        float fres = mix(0.90, 0.26, smoothstep(0.0, 0.30, down));
        vec3 deep = mix(vec3(0.10, 0.17, 0.27), vec3(0.02, 0.06, 0.12), smoothstep(0.0, 0.33, down));
        c = mix(deep, seen * vec3(0.86, 0.80, 0.90), fres * (0.62 + 0.75 * tilt));
        // Caminho de luz ate quem olha.
        float path = exp(-abs(p.x - sun.x + tilt * 0.10) / (0.030 + down * 0.34));
        float spark = smoothstep(0.10, 0.34, tilt + 0.16 * hash(floor(px / step_) + floor(Time * 5.0)));
        c += vec3(1.0, 0.72, 0.38) * path * (0.18 + 1.05 * spark) * (1.0 - 0.45 * smoothstep(0.0, 0.33, down));
        // Crista clara de vez em quando.
        c += vec3(0.75, 0.62, 0.62) * smoothstep(0.24, 0.34, a + b * 0.25) * smoothstep(0.02, 0.12, down) * 0.32;
        vec4 echo = ship(p + vec2(tilt * 0.030, tilt * 0.022), wide, true);
        c = mix(c, echo.rgb * 0.42 + vec3(0.02, 0.03, 0.06), echo.a * 0.62 * (1.0 - smoothstep(0.05, 0.30, down)));
    }
    vec4 s = ship(p, wide, false);
    // O casco entra na agua com um fio de espuma.
    float water = SEA - 0.066 + 0.0035 * sin(p.x * 60.0 + Time * 1.7);
    if (p.y > water) c = mix(c, s.rgb + WARM * 0.05, s.a);
    else if (p.y > water - 0.008) { float under = ship(vec2(p.x, water + 0.012), wide, false).a; c = mix(c, vec3(0.95, 0.80, 0.70), under * 0.65); }
    // Vinheta e o lado escuro onde fica o menu.
    vec2 v = vec2(p.x / wide, p.y);
    c *= mix(1.0, 0.36, Fade.y * smoothstep(0.52, 0.0, v.x));
    c *= 1.0 - 0.42 * pow(length((v - 0.5) * vec2(1.05, 1.2)) * 1.25, 2.6);
    c = mix(c, c * c * (3.0 - 2.0 * c), 0.35);
    c += (hash(gl_FragCoord.xy * 0.173) - 0.5) * 0.012;
    fragColor = vec4(max(c, 0.0) * Fade.x, 1.0);
}
