#version 150

in vec3 ray;

uniform vec4 Power;  // aurora, eclipse, arco-iris, estrelas
uniform vec3 Sun;    // direcao do sol
uniform float Time;  // segundos

uniform vec4 Mist;   // nevoeiro por cima do pacote de shader: cor e forca
uniform mat4 Unseen;
uniform sampler2D SceneDepth;
uniform sampler2D Scene;

out vec4 fragColor;

float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

// Uma cortina: a crista fina de um ruido dobrado sobre si mesmo.
float curtain(vec2 p, float t) {
    vec2 w = p + 1.1 * vec2(noise(p * 0.55 + t * 0.05), noise(p * 0.55 + 17.0 - t * 0.04)) - 0.55;
    float s = noise(w * vec2(0.55, 1.25) + vec2(t * 0.03, 0.0));
    float band = 1.0 - abs(2.0 * s - 1.0);
    return pow(band, 9.0);
}

vec3 aurora(vec3 d, float start) {
    if (d.y < 0.03) return vec3(0.0);
    vec3 sum = vec3(0.0);
    const int N = 26;
    for (int i = 0; i < N; i++) {
        float h = (float(i) + start) / float(N);
        vec2 p = d.xz / (d.y + 0.10) * (0.95 + 0.75 * h);
        float c = curtain(p, Time);
        // Raios finos que correm pela cortina.
        float rays = 0.55 + 0.9 * noise(vec2((p.x + p.y * 0.6) * 9.0 + Time * 0.35, Time * 0.25)) * noise(vec2((p.x - p.y) * 3.0 - Time * 0.2, 4.0));
        vec3 tone = mix(mix(vec3(0.12, 1.0, 0.45), vec3(0.10, 0.75, 0.95), smoothstep(0.1, 0.5, h)), vec3(0.80, 0.22, 0.90), smoothstep(0.45, 1.0, h));
        float fade = smoothstep(0.0, 0.06, h) * exp(-2.9 * h);
        sum += tone * c * rays * fade;
    }
    float breathe = 0.75 + 0.25 * sin(Time * 0.23) + 0.35 * noise(vec2(d.x * 1.5 + Time * 0.07, d.z * 1.5));
    return sum * (3.4 / float(N)) * breathe * smoothstep(0.03, 0.30, d.y);
}

void main() {
    vec3 d = normalize(ray);
    if (Mist.a > 0.0) {
        vec2 uv = gl_FragCoord.xy / (vec2(textureSize(SceneDepth, 0)) * 2.0);
        float z = textureLod(SceneDepth, uv, 0.0).r, f = 1.0;
        if (z < 1.0) {
            vec4 back = Unseen * vec4(uv * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
            float far = max(length(back.xyz / back.w) - 4.0, 0.0);
            f = 1.0 - exp(-far / 26.0);
        }
        // Fica rente ao mar: para cima o ceu volta aos poucos.
        f *= Mist.a * mix(1.0, 0.45, smoothstep(0.15, 0.95, d.y));
        f += (hash(gl_FragCoord.xy * 0.137) - 0.5) * 0.008;
        f = clamp(f, 0.0, 1.0);
        fragColor = vec4(Mist.rgb * f, f);
        return;
    }
    if (Mist.a < 0.0) {
        // Mare de luz com pacote: o que ja e espuma clara sobre a agua acende. Mist.r e a altura do mar vista da camera.
        vec2 uv = gl_FragCoord.xy / (vec2(textureSize(SceneDepth, 0)) * 2.0);
        float z = textureLod(SceneDepth, uv, 0.0).r;
        if (z >= 1.0) discard;
        vec4 back = Unseen * vec4(uv * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
        vec3 at = back.xyz / back.w;
        float sea = 1.0 - smoothstep(3.5, 6.0, abs(at.y - Mist.r));
        if (length(at) < 2.0) sea = 0.0;
        vec3 seen = textureLod(Scene, uv, 0.0).rgb;
        float foam = smoothstep(0.13, 0.42, dot(seen, vec3(0.3, 0.5, 0.2)));
        float k = -Mist.a * sea;
        fragColor = vec4((vec3(0.04, 0.78, 0.72) * foam + vec3(0.0, 0.045, 0.06)) * k, 0.0);
        return;
    }
    vec3 light = vec3(0.0);
    float cover = 0.0;
    float grain = hash(gl_FragCoord.xy * 0.137);

    if (Power.x > 0.003) light += aurora(d, grain) * Power.x;

    if (Power.y > 0.003) {
        float e = Power.y;
        // Base do sol, no mesmo tamanho e no mesmo pixel do sol do jogo.
        vec3 side = normalize(cross(Sun, vec3(0.0, 0.0, 1.0)));
        vec3 up = cross(side, Sun);
        float front = dot(d, Sun);
        vec2 q = vec2(dot(d, side), dot(d, up)) / max(front, 0.001);
        if (front > 0.0) {
            const float PIXEL = 0.0125;
            vec2 px = (floor(q / PIXEL) + 0.5) * PIXEL;
            // A lua entra de lado e para no meio.
            vec2 moon = vec2(1.0, 0.35) * 0.30 * (1.0 - smoothstep(0.0, 0.92, e));
            // O sol do jogo e quadrado: a lua tambem e, e cobre ele inteiro.
            float r = max(abs(px.x), abs(px.y)), m = max(abs(px.x - moon.x), abs(px.y - moon.y));
            float total = smoothstep(0.90, 1.0, e);
            float a = atan(px.y, px.x);
            float stream = 0.55 + 0.45 * sin(a * 3.0 + 0.6 * sin(Time * 0.15)) * sin(a * 7.0 - Time * 0.06) + 0.35 * noise(vec2(a * 4.0, Time * 0.12));
            float corona = exp(-max(r - 0.12, 0.0) * (13.0 - 5.0 * stream)) * total;
            float rim = smoothstep(0.035, 0.0, abs(r - 0.137)) * total;
            light += vec3(0.86, 0.92, 1.0) * corona * 0.85 + vec3(1.0, 0.42, 0.55) * rim * 0.55;
            // Halo largo e o anel de diamante na entrada e na saida.
            light += vec3(0.35, 0.40, 0.75) * exp(-r * 3.2) * 0.35 * total;
            float gem = smoothstep(0.80, 0.93, e) * (1.0 - smoothstep(0.95, 1.0, e));
            vec2 spark = q - normalize(vec2(-1.0, -0.35)) * 0.125;
            light += vec3(1.0, 0.95, 0.82) * gem * (0.020 / (abs(spark.x) + 0.012) * exp(-abs(spark.y) * 34.0) + 0.020 / (abs(spark.y) + 0.012) * exp(-abs(spark.x) * 34.0));
            float disc = step(m, 0.13) * smoothstep(0.0, 0.05, e);
            cover = max(cover, disc);
            light *= 1.0 - disc;
        }
        // Crepusculo em volta do horizonte inteiro.
        light += vec3(1.0, 0.38, 0.12) * exp(-abs(d.y) * 8.0) * 0.34 * smoothstep(0.5, 1.0, e);
    }

    if (Power.z > 0.003) {
        float a = degrees(acos(clamp(dot(d, -Sun), -1.0, 1.0)));
        for (int k = 0; k < 2; k++) {
            // Sem operador ternario entre parenteses: o Veil perde os parenteses ao remontar o shader.
            float t = (a - 39.5) / 3.6, gain = 0.50;
            if (k > 0) { t = 1.0 - (a - 50.0) / 5.0; gain = 0.17; }
            if (t <= -0.1 || t >= 1.1) continue;
            vec3 hue = clamp(vec3(1.6 - abs(t - 1.0) * 3.2, 1.35 - abs(t - 0.52) * 3.4, 1.4 - abs(t - 0.12) * 3.4), 0.0, 1.0);
            // Mistura com o ceu em vez de somar: no azul claro do meio-dia a soma estoura e as cores somem.
            float ink = smoothstep(-0.1, 0.12, t) * smoothstep(1.1, 0.88, t) * gain * Power.z * smoothstep(-0.02, 0.16, d.y);
            light += mix(vec3(0.95), hue, 0.85) * ink;
            cover = max(cover, ink);
        }
        // Dentro do arco o ceu e mais claro.
        light += vec3(0.05) * smoothstep(40.0, 30.0, a) * Power.z * smoothstep(0.0, 0.2, d.y);
    }

    if (Power.w > 0.003 && d.y > 0.0) {
        for (int n = 0; n < 16; n++) {
            float period = 1.9 + 0.8 * float(n % 3), clock = Time / period + float(n) * 0.37, cell = floor(clock), t = fract(clock) * period;
            vec2 s = vec2(hash(vec2(cell, float(n) + 0.5)), hash(vec2(float(n) + 3.7, cell + 0.31)));
            if (hash(vec2(cell + 9.1, float(n))) > 0.45 + 0.5 * Power.w) continue;
            float az = s.x * 6.2831853, el = 0.32 + 0.85 * s.y;
            vec3 a = vec3(cos(az) * cos(el), sin(el), sin(az) * cos(el));
            vec3 way = normalize(vec3(-0.75, -0.62, 0.35) - a * dot(vec3(-0.75, -0.62, 0.35), a));
            float life = 0.75, run = t / life;
            if (run > 1.6) continue;
            vec3 head = normalize(a + way * min(run, 1.0) * 0.55);
            // A cauda segue o arco do ceu: medida no plano do voo, e nao na reta que sai da cabeca.
            if (dot(d, head) < 0.5) continue;
            vec3 dir = normalize(way - head * dot(way, head));
            float along = -dot(d, dir), off = abs(dot(d, cross(head, dir)));
            float tail = 0.50 * min(run * 2.0, 1.0);
            float body = step(0.0, along) * exp(-along / max(tail, 0.01) * 3.2) * exp(-off * (260.0 + 700.0 * max(along, 0.0)));
            float core = exp(-length(d - head) * 300.0);
            float fade = smoothstep(1.6, 1.0, run) * smoothstep(0.0, 0.08, run);
            vec3 tone = mix(vec3(0.75, 0.88, 1.0), vec3(1.0, 0.85, 0.55), hash(vec2(cell, float(n) * 2.0)));
            light += (tone * body * 2.4 + vec3(1.0) * core * 2.0 * step(run, 1.05)) * fade * smoothstep(0.0, 0.1, d.y);
        }
    }
    if (cover < 0.002 && max(light.r, max(light.g, light.b)) < 0.003) discard;
    // Um sopro de ruido evita faixas de cor no escuro.
    light += (grain - 0.5) * 0.006;
    fragColor = vec4(max(light, 0.0), cover);
}
