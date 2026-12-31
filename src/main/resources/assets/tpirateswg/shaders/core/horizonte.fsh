#version 150

// O quadro do livro: noite no comeco, sol cada vez mais alto. Agua, nuvens e sol sao as texturas do proprio Minecraft.
uniform sampler2D Sampler0; // agua parada
uniform sampler2D Sampler1; // navio ja desenhado
uniform sampler2D Sampler3; // sol
uniform vec2 Size;
uniform float Time;
uniform float Rise; // 0 noite do naufrago, 1 sol alto
uniform vec3 Boat;  // lugar na largura, tamanho, existe

out vec4 fragColor;

const vec2 BOX = vec2(116.0, 92.0);
const float SEA = 60.7;
const vec2 SHEET = vec2(1280.0 / 1080.0, 1.0);
const float ROW = 1.0 - 860.0 / 1080.0;

float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
vec3 tone(vec3 a, vec3 b, vec3 c) { return Rise < 0.5 ? mix(a, b, Rise * 2.0) : mix(b, c, Rise * 2.0 - 1.0); }
vec4 ship(vec2 q) { // q em alturas de quadro, y para cima
    if (Boat.z < 0.5) return vec4(0.0);
    q.x += 0.05 * q.y * q.y * sin(Time * 0.9);
    vec2 uv = q / (SHEET * 1.02 * Boat.y) + vec2(0.5, ROW);
    uv.x = 1.0 - uv.x; // a proa aponta para o sol
    if (uv.x < 0.002 || uv.x > 0.998 || uv.y < 0.002 || uv.y > 0.998) return vec4(0.0);
    return textureLod(Sampler1, uv, 0.0);
}
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
// Altura da nuvem nesta coluna, em cubos. A base e reta, como no nosso ceu.
const float BASE = 9.0, PEAK = 13.0;
float heap(vec2 c) {
    float big = noise(c * 0.046 + 3.0), mid = noise(c * 0.125 + 11.0), fine = noise(c * 0.36 + 29.0);
    return clamp(floor((big * 0.62 + mid * 0.30 + fine * 0.18 - 0.57 - 0.60 * smoothstep(92.0, 52.0, c.y)) * 58.0), 0.0, PEAK);
}

void main() {
    vec2 p = gl_FragCoord.xy / Size * BOX;
    p.y = BOX.y - p.y; // de cima para baixo, como o livro
    vec3 top = tone(vec3(0.027, 0.043, 0.110), vec3(0.118, 0.173, 0.345), vec3(0.243, 0.471, 0.706));
    vec3 low = tone(vec3(0.078, 0.110, 0.227), vec3(0.878, 0.475, 0.290), vec3(0.965, 0.847, 0.596));
    vec3 deep = tone(vec3(0.045, 0.080, 0.170), vec3(0.200, 0.250, 0.420), vec3(0.160, 0.470, 0.640));
    vec3 fire = tone(vec3(0.85, 0.42, 0.26), vec3(1.0, 0.74, 0.40), vec3(1.0, 0.96, 0.80));
    vec2 sun = vec2(58.0, SEA + 13.0 - Rise * 62.0);
    float down = p.y - SEA;
    vec3 c;
    if (down < 0.0) {
        float k = clamp(p.y / SEA, 0.0, 1.0);
        c = mix(top, low, pow(k, 1.5));
        // Estrelas quadradas.
        vec2 cell = floor(p / 1.0);
        float star = hash(cell + 3.7), dim = clamp(1.0 - Rise * 1.7, 0.0, 1.0) * smoothstep(1.0, 0.5, k) * smoothstep(12.0, 30.0, length(p - sun));
        if (star > 0.991) c += vec3(0.80, 0.86, 1.0) * dim * (0.35 + 0.65 * abs(sin(Time * 0.8 + star * 900.0)));
        // Sol do jogo, com o clarao em volta.
        vec2 d = p - sun;
        c += fire * exp(-dot(d, d) / 520.0) * (0.26 + 0.16 * Rise);
        c += low * exp(-abs(d.x) / 44.0) * exp(down / 9.0) * 0.30 * smoothstep(0.02, 0.35, Rise) ;
        vec2 at = d / 76.0 + 0.5;
        if (all(greaterThan(at, vec2(0.0))) && all(lessThan(at, vec2(1.0)))) c += textureLod(Sampler3, at, 0.0).rgb * mix(fire, vec3(1.0), 0.25 * Rise) * vec3(1.0, 0.86, 0.72);
        // Nuvens como as do nosso ceu: montes de cubos, topo aceso, barriga na sombra.
        vec3 lit = tone(vec3(0.20, 0.25, 0.42), vec3(1.0, 0.70, 0.56), vec3(1.0, 1.0, 1.0)), shade = tone(vec3(0.075, 0.10, 0.20), vec3(0.42, 0.27, 0.40), vec3(0.60, 0.70, 0.84));
        vec3 dir = vec3((p.x - 58.0) / 58.0, -down / 58.0, 1.0);
        float drift = Time * 0.30, z = BASE / max(dir.y, 0.02);
        if (z < 190.0 && dir.y > 0.02) {
            // Anda de cubo em cubo pelo chao da nuvem ate bater numa parede ou sair por cima.
            vec2 cell = floor(vec2(dir.x * z + drift, z)), side;
            float way = dir.x < 0.0 ? -1.0 : 1.0, slope = max(abs(dir.x), 1e-4), t = z, kind = 0.0;
            // Fora da conta: o Veil perde os parenteses em volta de uma escolha com ?.
            float ahead = cell.x + max(way, 0.0);
            side.x = (ahead - drift) / (slope * way);
            side.y = cell.y + 1.0;
            for (int i = 0; i < 72; i++) {
                float y = dir.y * t - BASE, tall = heap(cell);
                if (y > PEAK || t > 190.0) break;
                if (tall > 0.5 && tall > y) {
                    float up = clamp((floor(y) + 0.6) / PEAK, 0.0, 1.0);
                    float face = kind < 0.5 ? 0.0 : kind < 1.5 ? 0.62 : 0.42;
                    // Quem tem vizinho mais alto fica na sombra dele.
                    float cover = clamp((heap(cell + vec2(sign(58.0 - p.x), 0.0)) - y) * 0.10, 0.0, 0.30);
                    float light = kind < 0.5 ? 0.10 + 0.07 * hash(cell) : face + 0.62 * up - cover + 0.05 * hash(cell + floor(y));
                    vec3 body = mix(shade, lit, clamp(light, 0.0, 1.0));
                    vec2 near = vec2(p.x, p.y) - sun;
                    body += fire * exp(-dot(near, near) / 420.0) * (0.30 + 0.25 * up) * smoothstep(0.02, 0.3, Rise);
                    c = mix(c, body, 0.96 * exp(-t * t / 17000.0));
                    break;
                }
                if (side.x < side.y) { t = side.x; cell.x += way; side.x += 1.0 / slope; kind = 1.0; }
                else { t = side.y; cell.y += 1.0; side.y += 1.0; kind = 2.0; }
            }
        }
    } else {
        float far = 1.0 / (down * 0.055 + 0.055);
        vec2 w = vec2((p.x - 58.0) * far * 0.115, far * 3.4);
        // Ondas em blocos: a crista clareia, o vale escurece.
        vec2 tile = floor(w * 4.0) / 4.0;
        float wave = sin(tile.y * 2.3 + Time * 1.1 + 1.2 * sin(tile.x * 0.7 + Time * 0.35)) * 0.6 + sin(tile.x * 1.7 - Time * 0.8 + tile.y) * 0.4;
        vec2 pix = (floor(fract(w * 0.5) * 16.0) + 0.5) / 16.0;
        // Pacotes de textura trocam a agua: a folha pode ter outro tamanho e outra quantidade de quadros.
        ivec2 leaf = textureSize(Sampler0, 0);
        float reel = max(1.0, floor(float(leaf.y) / float(leaf.x) + 0.5));
        float frame = floor(mod(Time * 10.0, reel)), next = mod(frame + 1.0, reel);
        float grain = mix(textureLod(Sampler0, vec2(pix.x, (pix.y + frame) / reel), 0.0).r, textureLod(Sampler0, vec2(pix.x, (pix.y + next) / reel), 0.0).r, fract(Time * 10.0));
        float close = smoothstep(0.5, 9.0, down);
        c = mix(mix(deep, low, 0.42), mix(deep, vec3(0.016, 0.031, 0.063), 0.36), clamp(down / 31.0, 0.0, 1.0));
        c *= 1.0 + close * ((grain - 0.68) * 1.5 + wave * 0.11);
        // Caminho do sol, feito de quadradinhos.
        float lane = 3.0 + down * 0.62, off = abs(floor(p.x) + 0.5 - 58.0 + 2.2 * wave * close);
        float glint = smoothstep(lane, lane * 0.25, off) * (0.35 + 0.65 * step(0.42, hash(vec2(floor(p.x / 2.0), floor(p.y)) + floor(Time * 3.0) * 0.37)));
        c += fire * glint * (0.16 + 0.50 * smoothstep(0.0, 0.5, Rise)) * (1.0 - down / 44.0);
        c += low * exp(-down * 0.9) * 0.25;
    }
    // Navio e reflexo.
    float foot = SEA + 5.0 + Boat.y * 12.0 + 0.5 * sin(Time * 1.4);
    vec2 q = vec2(p.x - Boat.x - 1.5 * sin(Time * 0.3), foot - p.y) / BOX.y;
    float roll = 0.030 * sin(Time * 0.9) + 0.012 * sin(Time * 1.7);
    vec2 r = mat2(cos(roll), -sin(roll), sin(roll), cos(roll)) * q;
    float water = 0.0035 * sin(floor(p.x) * 0.9 + Time * 2.0);
    vec3 body = tone(vec3(0.20, 0.24, 0.38), vec3(0.62, 0.47, 0.50), vec3(1.0, 0.98, 0.95));
    if (q.y > water) {
        vec4 s = ship(r);
        float rim = s.a * (1.0 - ship(r + vec2(0.007, 0.004)).a);
        c = mix(c, s.rgb * body + fire * rim * 0.45 * smoothstep(0.0, 0.3, Rise), s.a);
    } else {
        float jag = 0.010 * sin(floor(p.y * 1.2) * 2.1 + Time * 2.6) * (1.0 + 14.0 * -q.y);
        vec4 echo = ship(vec2(r.x + jag, -q.y * 1.3));
        c = mix(c, echo.rgb * body * 0.42 + deep * 0.12, echo.a * 0.62 * exp(q.y * 3.0));
        float foam = ship(vec2(r.x, 0.012)).a * smoothstep(-0.020, 0.0, q.y - water) * step(0.35, hash(vec2(floor(p.x), floor(Time * 5.0))));
        c = mix(c, tone(vec3(0.38, 0.45, 0.62), vec3(0.98, 0.84, 0.76), vec3(1.0)), foam * 0.7);
    }
    vec2 v = gl_FragCoord.xy / Size - 0.5;
    c *= 1.0 - 0.55 * dot(v, v);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
