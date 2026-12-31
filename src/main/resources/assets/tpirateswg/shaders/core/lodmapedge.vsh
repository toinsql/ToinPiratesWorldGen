#version 150

in vec3 Position;
in vec4 Color;  // jeito de achar o ponto e parte do atlas, luz do lado, faixa

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform vec3 Offset;
uniform vec4 Reach; // recorte perto, inicio da nevoa, fim da nevoa, distancia em que some
uniform vec2 Haze;  // nevoa maxima, largura do sumico
uniform vec3 Veil;  // forca da bruma, onde ela comeca, altura do olho sobre o mar
uniform vec4 Glow;  // cor do sol baixo; o sinal do alfa diz de que lado ele esta
uniform vec3 Slab; // com shaderpack: os dois termos da profundidade do jogo e a distancia em que a vista comeca


out vec2 at;       // lugar na face, em blocos
flat out ivec4 key; // jeito, parte do atlas (x, y), faixa
flat out vec3 light;
flat out vec3 sky; // cor da nevoa: quase nao muda numa face
out float haze;  // quanto dela ha
out vec3 rel;

void main() {
    rel = Position + Offset;
    int code = int(Color.r * 255.0 + 0.5), kind = code & 7, slot = code >> 3;
    key = ivec4(kind, (slot & 1) * 64, (slot >> 1) * 64, int(Color.b * 255.0 + 0.5));
    at = kind == 0 || kind == 5 ? Position.xz : kind == 1 || kind == 3 ? Position.zy : Position.xy;
    light = ColorModulator.rgb * Color.g;
    float d = length(rel.xz);
    haze = clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x;
    float deep = clamp((d - Veil.y) / max(1.0, Reach.w - Veil.y), 0.0, 1.0);
    // O ar umido fica rente ao mar: o pe da ilha some antes e o cume continua recortado.
    float low = 0.72 + 0.38 * exp(-max(rel.y + Veil.z, 0.0) / 34.0);
    haze = 1.0 - (1.0 - haze) * exp(-Veil.x * low * deep * deep * sqrt(deep));
    float toward = max(rel.x / max(length(rel), 0.01) * sign(Glow.a), 0.0);
    sky = mix(FogColor.rgb, Glow.rgb, 0.45 * abs(Glow.a) * toward * toward * toward);
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
    if (Slab.x > 0.0) {
        // A profundidade do jogo e reta e a nevoa do pacote e redonda: o limite acompanha a direcao do olhar.
        float far = length(rel), side = clamp(gl_Position.w / max(far, 0.01), 0.2, 1.0);
        gl_Position.z = gl_Position.w * (Slab.x - Slab.y / (Slab.z * side * mix(1.0, 1.08, clamp(far / 2400.0, 0.0, 1.0))));
    }
}
