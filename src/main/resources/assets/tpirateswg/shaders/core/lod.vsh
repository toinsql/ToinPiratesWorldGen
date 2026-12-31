#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal; // cor do salpico; o alfa de Color diz quanto dele ha

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Offset;
uniform vec3 Slab; // com shaderpack: os dois termos da profundidade do jogo e a distancia em que a vista comeca

uniform vec4 Reach; // recorte perto, inicio da nevoa, fim da nevoa, distancia em que some
uniform vec2 Haze;  // nevoa maxima, largura do sumico
uniform vec3 Veil;  // forca da bruma, onde ela comeca, altura do olho sobre o mar; forca zero = so a nevoa comum
uniform vec4 Glow;  // cor do sol baixo; o sinal do alfa diz de que lado ele esta

out vec3 rel;
flat out vec4 tint; // cor e salpico sao da face inteira: nada a interpolar
flat out vec3 spot;
out vec2 mist; // quanta nevoa ha e quanto o sol baixo a acende

void main() {
    rel = Position + Offset;
    tint = Color;
    spot = Normal;
    // A nevoa e calculada por vertice: as faces tem poucos blocos e a conta por pixel sairia cara.
    float d = length(rel.xz), haze = clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x;
    mist = vec2(haze, 0.0);
    if (Veil.x > 0.0) {
        float deep = clamp((d - Veil.y) / max(1.0, Reach.w - Veil.y), 0.0, 1.0);
        // O ar umido fica rente ao mar: o pe da ilha some antes e o cume continua recortado.
        float low = 0.72 + 0.38 * exp(-max(rel.y + Veil.z, 0.0) / 34.0);
        mist.x = 1.0 - (1.0 - haze) * exp(-Veil.x * low * deep * deep * sqrt(deep));
        // Antes de sumir a cor perde forca, como nas ilhas de verdade no horizonte.
        vec3 light = vec3(0.299, 0.587, 0.114);
        tint.rgb = mix(tint.rgb, vec3(dot(tint.rgb, light)), 0.22 * mist.x);
        spot = mix(spot, vec3(dot(spot, light)), 0.22 * mist.x);
        if (Glow.a != 0.0) {
            float toward = max(rel.x / max(length(rel), 0.01) * sign(Glow.a), 0.0);
            mist.y = 0.45 * abs(Glow.a) * toward * toward * toward;
        }
    }
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
    if (Slab.x > 0.0) {
        // A profundidade do jogo e reta e a nevoa do pacote e redonda: o limite acompanha a direcao do olhar.
        float far = length(rel), side = clamp(gl_Position.w / max(far, 0.01), 0.2, 1.0);
        gl_Position.z = gl_Position.w * (Slab.x - Slab.y / (Slab.z * side * mix(1.0, 1.08, clamp(far / 2400.0, 0.0, 1.0))));
    }
}
