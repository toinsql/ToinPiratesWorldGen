#version 150

in vec3 at;
flat in vec4 tint;
flat in vec3 spot;
in vec3 sky;
in float haze;

uniform float Grain; // lado do ponto do salpico, em blocos

out vec4 fragColor;

float dice(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

void main() {
    vec3 color = dice(floor((at + 0.01) / Grain)) < tint.a ? spot : tint.rgb;
    fragColor = vec4(mix(color, sky, haze), 1.0);
}
