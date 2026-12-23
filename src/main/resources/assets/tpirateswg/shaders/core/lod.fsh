#version 150

in vec3 rel;
in vec4 tint;

uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform vec4 Reach; // recorte perto, inicio da nevoa, fim da nevoa, distancia em que some
uniform vec2 Haze;  // nevoa maxima, largura do sumico
uniform float Through; // com shaderpack: largura do degrade de entrada
uniform vec3 Sea;   // tempo, camera x, camera z; tempo zero = nao e mar

out vec4 fragColor;

void main() {
    float d = length(rel.xz);
    if (d < Reach.x) discard;
    float alpha = (1.0 - smoothstep(Reach.w - Haze.y, Reach.w, d)) * ColorModulator.a;
    if (Through > 0.0) {
        float enter = clamp((d - Reach.x) / Through, 0.0, 1.0);
        // Solido entra pontilhado: uma face meio transparente esconderia a que esta atras dela.
        if (Sea.x > 0.0) alpha *= enter;
        else if (enter < fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))))) discard;
    }
    if (alpha <= 0.004) discard;
    vec3 color = tint.rgb * ColorModulator.rgb;
    if (Sea.x > 0.0) {
        vec2 w = rel.xz + Sea.yz;
        float calm = clamp(1.0 - d / 700.0, 0.0, 1.0);
        float swell = sin(w.x * 0.11 + Sea.x * 0.9 + 1.7 * sin(w.y * 0.05)) * sin(w.y * 0.13 - Sea.x * 0.7 + 1.3 * sin(w.x * 0.04));
        color *= 1.0 + 0.07 * calm * swell;
    }
    float haze = clamp((d - Reach.y) / max(1.0, Reach.z - Reach.y), 0.0, 1.0) * Haze.x;
    // Com shaderpack a cor do ceu e do pacote: a nevoa vira transparencia e deixa o ceu dele aparecer.
    if (Through > 0.0) fragColor = vec4(color, alpha * (1.0 - haze));
    else fragColor = vec4(mix(color, FogColor.rgb, haze), alpha);
}
