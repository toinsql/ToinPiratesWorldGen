#version 150

in vec3 rel;
flat in vec4 tint;
flat in vec3 spot;
in vec2 mist;

uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform vec3 Offset;
uniform vec4 Glow;  // cor do sol baixo
uniform vec4 Reach; // recorte perto, inicio da nevoa, fim da nevoa, distancia em que some
uniform vec2 Haze;  // nevoa maxima, largura do sumico
uniform float Through; // com shaderpack: largura do degrade de entrada
uniform vec3 Sea;   // tempo, camera x, camera z; tempo zero = nao e mar

uniform sampler2D Scene;      // a imagem ja pronta do pacote, para o mar de longe continuar a agua dele
uniform sampler2D SceneDepth;
uniform mat4 Seen;            // camera do jogo e a inversa
uniform mat4 Unseen;
uniform float Rim;            // passe da emenda: so o fio de pixels entre a agua de verdade e o vazio
uniform float Mute;           // passada que so marca a profundidade: nao ha cor a calcular
uniform float Dusk;           // sol baixo: a agua fica laranja e nao pode ser confundida com sargaco
uniform int Fan;               // quantas direcoes o leque da agua le para cada lado
uniform float Edge;           // onde a agua de verdade termina; zero = nao ha o que copiar

out vec4 fragColor;

// Cor da agua do pacote na direcao e distancia dadas. O alfa diz se ali havia mesmo agua.
vec4 water(vec2 dir, float at) {
    vec4 p = Seen * vec4(dir.x * at, rel.y, dir.y * at, 1.0);
    if (p.w <= 0.1) return vec4(0.0);
    vec2 uv = p.xy / p.w * 0.5 + 0.5;
    vec2 rim = smoothstep(vec2(0.0), vec2(0.04), uv) * smoothstep(vec2(0.0), vec2(0.04), 1.0 - uv);
    if (rim.x * rim.y <= 0.0) return vec4(0.0);
    float z = textureLod(SceneDepth, uv, 0.0).r;
    if (z >= 1.0) return vec4(0.0);
    vec4 back = Unseen * vec4(uv * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
    // Ha pacote que grava a profundidade do fundo, nao a da superficie. Visto daqui de cima, tudo o que esta abaixo do nivel e agua.
    float off = back.y / back.w - rel.y;
    vec3 seen = textureLod(Scene, uv, 0.0).rgb;
    // Sargaco e folha flutuante nao sao agua: sem isto apareceriam espelhados no mar de longe.
    float plant = smoothstep(0.02, 0.10, seen.g - seen.b) * (1.0 - Dusk);
    return vec4(seen, rim.x * rim.y * (1.0 - smoothstep(2.5, 5.0, off)) * (1.0 - plant));
}

float dice(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

void main() {
    float d = length(rel.xz);
    if (d < Reach.x) discard;
    if (Rim > 0.0) {
        // O pacote mistura o ultimo pixel da agua com o ceu claro e sobra um fio branco. Aqui ele e recoberto.
        vec2 size = vec2(textureSize(SceneDepth, 0));
        vec2 uv = gl_FragCoord.xy / (size * 2.0);
        float z = textureLod(SceneDepth, uv, 0.0).r;
        // A copia tem metade do tamanho: cada ponto dela fala por quatro pixels, e o da borda pode estar dos dois lados.
        bool void_ = z >= 1.0;
        if (!void_) {
            vec4 back = Unseen * vec4(uv * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
            if (back.y / back.w - rel.y > 5.0) discard;
        }
        float shut = min(min(textureLod(SceneDepth, uv + vec2(0.0, 1.0) / size, 0.0).r, textureLod(SceneDepth, uv - vec2(0.0, 1.0) / size, 0.0).r),
                min(textureLod(SceneDepth, uv + vec2(1.0, 0.0) / size, 0.0).r, textureLod(SceneDepth, uv - vec2(1.0, 0.0) / size, 0.0).r));
        if (void_ && shut >= 1.0) discard;
        float open_ = textureLod(SceneDepth, uv + vec2(0.0, 1.0) / size, 0.0).r;
        open_ = max(open_, textureLod(SceneDepth, uv + vec2(1.0, 0.0) / size, 0.0).r);
        open_ = max(open_, textureLod(SceneDepth, uv - vec2(1.0, 0.0) / size, 0.0).r);
        open_ = max(open_, textureLod(SceneDepth, uv - vec2(0.0, 1.0) / size, 0.0).r);
        if (!void_ && open_ < 1.0) discard;
    }
    float alpha = (1.0 - smoothstep(Reach.w - Haze.y, Reach.w, d)) * ColorModulator.a;
    if (Through > 0.0) {
        float enter = clamp((d - Reach.x) / Through, 0.0, 1.0);
        // Solido entra pontilhado: uma face meio transparente esconderia a que esta atras dela.
        if (Sea.x > 0.0) alpha *= enter;
        else if (enter < fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))))) discard;
    }
    if (alpha <= 0.004) discard;
    if (Mute > 0.0) {
        fragColor = vec4(0.0);
        return;
    }
    // Flores no pasto, frestas na copa, grao da pedra: um ponto por bloco. Longe os pontos crescem junto com o pixel, em vez de
    // virar uma cor so: papoula misturada com capim daria marrom, e de verdade se veem os dois.
    float share = 1.0 - tint.a;
    vec3 face = tint.rgb;
    if (share > 0.004) {
        vec3 cell = rel - Offset + 0.01; // a face cai na divisa entre dois blocos: o empurrao escolhe um
        vec3 size = exp2(ceil(log2(max(fwidth(cell) * 0.8, vec3(1.0)))));
        face = mix(face, spot, step(dice(floor(cell / size)), share));
    }
    vec3 color = face * ColorModulator.rgb;
    if (Sea.x > 0.0) {
        vec2 w = rel.xz + Sea.yz;
        float calm = clamp(1.0 - d / 700.0, 0.0, 1.0);
        float swell = calm <= 0.0 ? 0.0 : sin(w.x * 0.11 + Sea.x * 0.9 + 1.7 * sin(w.y * 0.05)) * sin(w.y * 0.13 - Sea.x * 0.7 + 1.3 * sin(w.x * 0.04));
        if (Edge > 0.0) {
            vec2 dir = rel.xz / max(d, 0.01);
            vec2 turn = vec2(-dir.y, dir.x);
            // O mapa pode ainda nao ter chegado ate Edge: anda para dentro ate achar agua e depois afina o ponto. Com o mapa cheio, para na primeira.
            float shore = Edge;
            float last = Edge;
            bool hit = false;
            vec2 ahead = dir;
            // No canto da tela a agua desta direcao pode estar fora da imagem: vale a da direcao vizinha.
            for (int n = 0; n < 5 && !hit; n++) {
                float lean = 0.12 * float((n + 1) / 2);
                if (n % 2 == 1) { lean = -lean; }
                dir = normalize(ahead + turn * lean);
                shore = Edge;
                last = Edge;
                for (int s = 0; s < 12; s++) {
                    if (water(dir, shore * 0.98).a > 0.3) { hit = true; break; }
                    last = shore;
                    shore *= 0.88;
                }
            }
            if (!hit) { shore = Edge; }
            else if (shore < Edge) {
                for (int s = 0; s < 4; s++) {
                    float half_ = 0.5 * shore + 0.5 * last;
                    if (water(dir, half_ * 0.98).a > 0.3) { shore = half_; } else { last = half_; }
                }
            }
            // O tom geral vem de um leque na borda; o detalhe, da agua logo antes dela, espelhada.
            vec4 sum = vec4(0.0);
            for (int i = -Fan; i <= Fan; i++) for (int k = 0; k < 4; k += Fan > 2 ? 1 : 2) {
                vec2 w2 = normalize(dir + turn * float(i) * 0.3 / float(Fan));
                vec4 c = water(w2, shore * (0.97 - 0.10 * float(k) - 0.012 * abs(float(i))));
                sum += vec4(c.rgb * c.a, c.a);
            }
            float out_ = d / shore - 1.0;
            vec4 near = water(dir, shore * (0.96 - 0.52 * (1.0 - exp(-max(out_, 0.0) * 1.2))));
            // O Veil reescreve o shader e perde os parenteses em volta de uma escolha com ?: a conta muda sem dar erro.
            float share_ = 4.4;
            if (Fan > 2) { share_ = 1.0; }
            float trust = smoothstep(2.0, 12.0, sum.a * share_);
            // Perto da emenda vale o leque; ao longe, a cor media medida, que nao tem listra.
            vec3 tone = mix(color, sum.rgb / max(sum.a, 0.001), trust * (0.30 + 0.70 * exp(-max(out_, 0.0) * 2.2)));
            color = mix(tone, near.rgb, near.a * trust * exp(-max(out_, 0.0) * 1.6));
            color *= 1.0 + 0.03 * calm * swell * clamp(out_ * 2.0, 0.0, 1.0);
        } else color *= 1.0 + 0.07 * calm * swell;
    }
    // O mar tem faces de centenas de blocos: so nele a nevoa e por pixel.
    float haze = Sea.x > 0.0 ? clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x : mist.x;
    // Com shaderpack a cor do ceu e do pacote: a nevoa vira transparencia e deixa o ceu dele aparecer.
    if (Through > 0.0) fragColor = vec4(color, alpha * (1.0 - haze));
    else fragColor = vec4(mix(color, mix(FogColor.rgb, Glow.rgb, mist.y), haze), alpha);
}
