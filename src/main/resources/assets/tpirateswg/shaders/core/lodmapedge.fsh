#version 150

in vec2 at;
flat in ivec4 key;
flat in vec3 light;
flat in vec3 sky;
in float haze;
in vec3 rel;

uniform sampler2D Atlas;
uniform vec3 Page; // canto do pedaco no atlas e qual das copias menores usar
uniform vec4 ColorModulator;
uniform vec4 Reach;
uniform vec2 Haze;
uniform float Through; // com shaderpack: largura do degrade de entrada
uniform float Mute;    // passada que so marca a profundidade: nao ha cor a calcular

out vec4 fragColor;

void main() {
    float d = length(rel.xz);
    if (d < Reach.x) discard;
    float alpha = (1.0 - smoothstep(Reach.w - Haze.y, Reach.w, d)) * ColorModulator.a;
    // Solido entra pontilhado: uma face meio transparente esconderia a que esta atras dela.
    if (Through > 0.0 && (d - Reach.x) / Through < fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))))) discard;
    if (alpha <= 0.004) discard;
    if (Mute > 0.0) {
        fragColor = vec4(0.0);
        return;
    }
    ivec2 t = ivec2(floor(at));
    if (key.x == 1) t = ivec2(key.w + (t.y & 3), t.x);
    else if (key.x == 2) t.y = key.w + (t.y & 3);
    else if (key.x >= 3) t.y = key.w + (t.y & 15);
    t = clamp(t, ivec2(0), ivec2(63)) + key.yz;
    int far = int(Page.z);
    vec3 color = texelFetch(Atlas, (ivec2(Page.xy) + t) >> far, far).rgb;
    color *= light;
    // Com shaderpack a cor do ceu e do pacote: a nevoa vira transparencia e deixa o ceu dele aparecer.
    if (Through > 0.0) fragColor = vec4(color, alpha * (1.0 - haze));
    else fragColor = vec4(mix(color, sky, haze), alpha);
}
