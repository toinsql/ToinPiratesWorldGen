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
uniform vec4 Tide;  // cor do mar e quanto da vista o tempo deixa passar
uniform vec4 Glow;  // cor do sol baixo; o sinal do alfa diz de que lado ele esta


// So dois pacotes por canto: cada um a mais custa em toda face, mesmo na que ninguem ve.
out vec4 face; // lugar na face em blocos, luz do lado, e num numero so: jeito, parte do atlas e faixa
out vec4 air;  // cor do que esta atras (o ceu, ou o mar para quem fica abaixo do horizonte) e quanto dela ja tomou a face

void main() {
    vec3 rel = Position + Offset;
    float code = floor(Color.r * 255.0 + 0.5), kind = mod(code, 8.0);
    face = vec4(kind == 0.0 || kind == 5.0 ? Position.xz : kind == 1.0 || kind == 3.0 ? Position.zy : Position.xy, Color.g, code + 32.0 * floor(Color.b * 63.75 + 0.5));
    float d = length(rel.xz);
    float haze = clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x;
    float deep = clamp((d - Veil.y) / max(1.0, Reach.w - Veil.y), 0.0, 1.0);
    // O ar umido fica rente ao mar: o pe da ilha some antes e o cume continua recortado.
    float low = 0.72 + 0.38 * exp(-max(rel.y + Veil.z, 0.0) / 34.0);
    haze = 1.0 - (1.0 - haze) * exp(-Veil.x * low * deep * deep * sqrt(deep));
    float toward = max(rel.x / max(length(rel), 0.01) * sign(Glow.a), 0.0);
    vec3 sky = mix(FogColor.rgb, Glow.rgb, 0.45 * abs(Glow.a) * toward * toward * toward);
    // Sumir e tomar a cor do fundo. Sem transparencia nao ha avesso aparecendo nem ordem de desenho, e a placa trabalha uma vez so.
    if (rel.y < 0.0) sky = mix(Tide.rgb, sky, clamp((d * Veil.z / max(-rel.y, 0.01) - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0));
    haze = 1.0 - (1.0 - haze) * Tide.a * (1.0 - smoothstep(Reach.w - Haze.y, Reach.w, d));
    air = vec4(sky, haze);
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
