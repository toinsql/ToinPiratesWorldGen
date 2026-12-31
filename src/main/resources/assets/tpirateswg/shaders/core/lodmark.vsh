#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal; // cor do salpico; o alfa de Color diz quanto dele ha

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


out vec3 at;
flat out vec4 tint;
flat out vec3 spot;
out vec3 sky; // cor do que esta atras: o ceu, ou o mar para quem fica abaixo do horizonte
out float haze;  // quanto dela ha

void main() {
    vec3 rel = Position + Offset;
    at = Position;
    float d = length(rel.xz);
    haze = clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x;
    float deep = clamp((d - Veil.y) / max(1.0, Reach.w - Veil.y), 0.0, 1.0);
    // O ar umido fica rente ao mar: o pe da ilha some antes e o cume continua recortado.
    float low = 0.72 + 0.38 * exp(-max(rel.y + Veil.z, 0.0) / 34.0);
    haze = 1.0 - (1.0 - haze) * exp(-Veil.x * low * deep * deep * sqrt(deep));
    float toward = max(rel.x / max(length(rel), 0.01) * sign(Glow.a), 0.0);
    sky = mix(FogColor.rgb, Glow.rgb, 0.45 * abs(Glow.a) * toward * toward * toward);
    // Sumir e tomar a cor do fundo: sem transparencia, uma passada so.
    if (rel.y < 0.0) sky = mix(Tide.rgb, sky, clamp((d * Veil.z / max(-rel.y, 0.01) - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0));
    haze = 1.0 - (1.0 - haze) * Tide.a * (1.0 - smoothstep(Reach.w - Haze.y, Reach.w, d));
    vec3 grey = vec3(0.299, 0.587, 0.114);
    tint = vec4(mix(Color.rgb, vec3(dot(Color.rgb, grey)), 0.22 * haze) * ColorModulator.rgb, 1.0 - Color.a);
    spot = mix(Normal, vec3(dot(Normal, grey)), 0.22 * haze) * ColorModulator.rgb;
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
}
