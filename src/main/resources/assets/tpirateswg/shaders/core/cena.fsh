#version 150

uniform sampler2D Sampler0; // quadro de agora: Y em cima, Cb e Cr lado a lado embaixo
uniform sampler2D Sampler1; // quadro seguinte
uniform vec2 Crop;  // parte do quadro que cabe na tela
uniform vec4 Sheet; // folha guardada e parte util, em pontos
uniform vec3 Fade;  // luz, opacidade, quanto ja virou o quadro seguinte

in vec2 uv;
out vec4 fragColor;

vec3 see(sampler2D s, vec2 p) {
    vec2 at = clamp(p * Sheet.zw, vec2(0.5), Sheet.zw - 0.5);
    vec2 full = vec2(Sheet.x, Sheet.y * 1.5), c = clamp(at * 0.5, vec2(0.5), Sheet.zw * 0.5 - 0.5);
    return vec3(texture(s, at / full).r, texture(s, (c + vec2(0.0, Sheet.y)) / full).r, texture(s, (c + vec2(Sheet.x * 0.5, Sheet.y)) / full).r);
}

void main() {
    vec2 p = (vec2(uv.x, 1.0 - uv.y) - 0.5) * Crop + 0.5;
    vec3 c = mix(see(Sampler0, p), see(Sampler1, p), Fade.z);
    // BT.709, faixa de video.
    float y = 1.16438 * (c.x - 0.0627451); float u = c.y - 0.5019608, v = c.z - 0.5019608;
    vec3 rgb = vec3(y + 1.79274 * v, y - 0.21325 * u - 0.53291 * v, y + 2.11240 * u);
    fragColor = vec4(clamp(rgb, 0.0, 1.0) * Fade.x, Fade.y);
}
