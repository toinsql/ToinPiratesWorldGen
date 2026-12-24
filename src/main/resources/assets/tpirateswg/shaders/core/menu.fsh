#version 150

uniform sampler2D Sampler0; // o mar fotografado dentro do jogo
uniform sampler2D Sampler1; // o navio de blocos, desenhado agora e ja cortado na agua
uniform sampler2D Sampler3; // o mesmo navio de cabeca para baixo, so o que o mar espelha
uniform vec2 Size;
uniform float Time;
uniform vec2 Look; // rato, -1 a 1
uniform sampler2D Sampler2; // a hora seguinte, do mesmo lugar
uniform vec2 Hour;  // 0 noite, 1 fim da tarde, 2 dia; quanto ja virou a hora seguinte
uniform vec2 Place; // onde o navio fica na largura, tamanho dele
uniform vec3 Fade; // claridade, escuro dos paineis, tem navio

out vec4 fragColor;

const float SEA = 0.396;          // horizonte na foto
const vec2 SUN = vec2(0.488, 0.44); // sol na foto
const vec3 WARM = vec3(1.0, 0.72, 0.42);
const vec2 SHEET = vec2(1280.0 / 1080.0, 1.0);
const float ROW = 1.0 - 860.0 / 1080.0; // linha da agua na folha do navio

float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
vec2 swell(vec2 w, float t) {
    float a = noise(w + vec2(t * 0.5, t)) + 0.5 * noise(w * 2.1 + vec2(-t * 0.9, t * 1.4));
    float b = noise(w * 1.3 + vec2(7.0 - t * 0.6, t * 0.8)) + 0.5 * noise(w * 2.7 + vec2(t, 3.0 + t * 1.2));
    return vec2(a, b) / 1.5 - 0.5;
}
vec3 plate(vec2 uv) {
    vec2 at = vec2(clamp(uv.x, 0.001, 0.999), clamp(1.0 - uv.y, 0.001, 0.999));
    vec3 c = textureLod(Sampler0, at, 0.0).rgb;
    return Hour.y > 0.001 ? mix(c, textureLod(Sampler2, at, 0.0).rgb, Hour.y) : c;
}
// O que depende da hora: noite, tarde, dia.
vec3 hour(vec3 night, vec3 dusk, vec3 day) {
    float h = Hour.x + Hour.y;
    return h < 1.0 ? mix(night, dusk, h) : mix(dusk, day, h - 1.0);
}

// Folha em volta do pe do navio; y para cima, em alturas de tela.
vec2 leaf(vec2 q) { return q / (SHEET * 1.02 * Place.y) + vec2(0.5, ROW); }
bool off(vec2 uv) { return Fade.z < 0.5 || uv.x < 0.002 || uv.x > 0.998 || uv.y < 0.002 || uv.y > 0.998; }
vec4 ship(vec2 q) { vec2 uv = leaf(q); return off(uv) ? vec4(0.0) : textureLod(Sampler1, uv, 0.0); }
vec4 mirror(vec2 q) { vec2 uv = leaf(q); return off(uv) ? vec4(0.0) : textureLod(Sampler3, uv, 0.0) * smoothstep(0.0, 0.10, uv.y); }

void main() {
    float wide = Size.x / Size.y, ratio = 16.0 / 9.0;
    vec2 p = gl_FragCoord.xy / Size.y;
    // A foto cobre a tela inteira, com uma folga que anda com o rato.
    float fit = max(wide / ratio, 1.0) * 1.035;
    vec2 uv = (p - vec2(wide * 0.5, 0.5) - Look * vec2(0.006, -0.004)) / (vec2(ratio, 1.0) * fit) + 0.5;
    float down = SEA - uv.y;
    vec2 foot = vec2(wide * Place.x + Look.x * 0.012, 0.0);
    // Linha onde o casco encosta, um pouco abaixo do horizonte.
    foot.y = (SEA - 0.5 - 0.135) * fit + 0.5 + 0.0035 * sin(Time * 0.9);
    vec3 c;
    vec2 tilt = vec2(0.0);
    if (down <= 0.0) {
        // Nuvens andam devagar: duas copias da foto que se revezam sem emenda. Ilhas perto do horizonte ficam paradas.
        float move = smoothstep(0.05, 0.30, -down) * 0.034, t = Time / 46.0;
        float a = fract(t), b = fract(t + 0.5);
        c = mix(plate(uv + vec2((a - 0.5) * move, 0.0)), plate(uv + vec2((b - 0.5) * move, 0.0)), abs(a * 2.0 - 1.0));
    } else {
        float far = 0.10 / (down + 0.012);
        vec2 w = vec2((uv.x - 0.5) * far * 16.0, far * 9.0);
        tilt = swell(w, Time * 0.55);
        float amp = 0.006 + down * 0.060;
        // A onda da foto escorre para a frente e a foto se refaz por baixo.
        float t = Time * 0.16, a = fract(t), b = fract(t + 0.5);
        vec2 way = vec2(tilt.x * 0.9, tilt.y * 0.55) * amp;
        vec2 run = vec2(0.0, -0.030 * down);
        vec3 one = plate(vec2(uv.x, min(uv.y, SEA - 0.002)) + way + run * (a - 0.5) * 6.0 * step(0.03, down));
        vec3 two = plate(vec2(uv.x, min(uv.y, SEA - 0.002)) + way * vec2(-1.0, 1.0) + run * (b - 0.5) * 6.0 * step(0.03, down));
        c = mix(one, two, abs(a * 2.0 - 1.0));
        // Faiscas do sol nas cristas.
        float path = exp(-abs(uv.x - SUN.x + tilt.x * 0.03) / (0.030 + down * 0.30));
        float spark = smoothstep(0.17, 0.34, tilt.y + 0.10 * hash(floor(gl_FragCoord.xy / 2.0) + floor(Time * 7.0)));
        c += hour(vec3(0.30, 0.36, 0.50), WARM, vec3(0.9, 0.95, 1.0)) * path * spark * 0.22 * smoothstep(0.0, 0.03, down);
        // Esteira: nasce na popa e abre em V na direcao de quem olha. Contas no plano do mar, em tamanhos de navio.
        vec2 e = p - foot;
        float z = 1.3 * 0.135 / max(0.135 - e.y, 0.02);
        vec2 at = vec2(e.x * z / 1.183, 1.3 - z), bow = vec2(-0.309, -0.951);
        float back = -dot(at, bow) - 0.36, side = abs(at.x * bow.y - at.y * bow.x);
        if (Fade.z > 0.5 && back > 0.0) {
            float arm = 0.075 + back * 0.30, lace = noise(vec2(side * 34.0, back * 13.0 - Time * 1.5)) * 0.6 + noise(vec2(side * 80.0 + 9.0, back * 31.0 - Time * 2.6)) * 0.4;
            float edge = exp(-abs(side - arm) / (0.016 + back * 0.045)), churn = smoothstep(arm, 0.0, side) * exp(-back * 2.6);
            float wake = (edge * 0.8 * exp(-back * 1.5) + churn) * smoothstep(0.30, 0.72, lace) * smoothstep(0.0, 0.05, back);
            c = mix(c, hour(vec3(0.42, 0.50, 0.66), vec3(0.96, 0.84, 0.76), vec3(1.0)), clamp(wake, 0.0, 1.0) * 0.72);
        }
        // Reflexo do casco, quebrado pela onda: perto fica nitido, longe se desfaz.
        vec2 q = p - foot;
        float loose = clamp(-q.y * 2.2 + 0.10, 0.0, 1.0);
        vec4 echo = mirror(q + tilt * vec2(0.075, 0.055) * loose);
        c = mix(c, echo.rgb * hour(vec3(0.10, 0.13, 0.20), vec3(0.34, 0.31, 0.36), vec3(0.42, 0.50, 0.55)), echo.a * 0.70 * (1.0 - 0.55 * loose));
    }
    vec2 q = p - foot;
    vec4 s = ship(q);
    if (down > 0.0) {
        // Espuma so onde o casco encosta no mar: navio logo acima, reflexo logo abaixo.
        float lap = 0.5 + 0.5 * noise(vec2(p.x * 60.0, Time * 1.6));
        float touch = smoothstep(0.42, 0.85, lap) * ship(q + vec2(0.0, 0.003 + 0.009 * lap)).a * mirror(q - vec2(0.0, 0.004)).a * (1.0 - s.a);
        float splash = s.a * (1.0 - ship(q - vec2(0.0, 0.007 * lap)).a) * mirror(q - vec2(0.0, 0.010)).a;
        c = mix(c, hour(vec3(0.40, 0.46, 0.60), vec3(0.93, 0.84, 0.78), vec3(0.96, 0.99, 1.0)), clamp(touch * 0.55, 0.0, 1.0));
        s.a *= 1.0 - 0.6 * splash;
    }
    // Contraluz: o lado do sol acende, o resto fica na sombra azulada do fim da tarde.
    vec2 to = normalize(vec2(-0.8, 0.35));
    float rim = s.a * (1.0 - ship(q + to * 0.0045).a) + 0.5 * s.a * (1.0 - ship(q + to * 0.010).a);
    float lift = smoothstep(-0.10, 0.70, q.y);
    vec3 lit = s.rgb * mix(hour(vec3(0.42, 0.50, 0.72), vec3(0.78, 0.62, 0.62), vec3(0.80, 0.84, 0.90)), hour(vec3(0.62, 0.72, 0.98), vec3(1.18, 0.94, 0.78), vec3(1.05, 1.03, 1.0)), 0.35 + 0.65 * lift) + hour(vec3(0.20, 0.26, 0.40), WARM, vec3(0.35)) * rim * 0.42;
    c = mix(c, lit, s.a);
    // Vinheta e o lado escuro onde fica o menu.
    vec2 v = gl_FragCoord.xy / Size;
    c *= mix(1.0, 0.34, Fade.y * smoothstep(0.55, 0.0, v.x));
    c *= 1.0 - 0.38 * pow(length((v - 0.5) * vec2(1.05, 1.2)) * 1.25, 2.6);
    c += (hash(gl_FragCoord.xy * 0.173) - 0.5) * 0.008;
    fragColor = vec4(max(c, 0.0) * Fade.x, 1.0);
}
