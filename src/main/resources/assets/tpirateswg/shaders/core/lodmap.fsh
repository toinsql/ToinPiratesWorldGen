#version 150

in vec4 face;
in vec4 air;

uniform vec4 ColorModulator;
uniform sampler2D Atlas;
uniform vec3 Page; // canto do pedaco no atlas e qual das copias menores usar

out vec4 fragColor;

void main() {
    int code = int(face.w + 0.5), kind = code & 7, strip = (code >> 5) * 4, far = int(Page.z);
    ivec2 t = ivec2(floor(face.xy));
    if (kind == 1) t = ivec2(strip + (t.y & 3), t.x);
    else if (kind == 2) t.y = strip + (t.y & 3);
    else if (kind >= 3) t.y = strip + (t.y & 15);
    t = clamp(t, ivec2(0), ivec2(63)) + ivec2(code >> 3 & 1, code >> 4 & 1) * 64;
    vec3 color = texelFetch(Atlas, (ivec2(Page.xy) + t) >> far, far).rgb * ColorModulator.rgb * face.z;
    fragColor = vec4(mix(color, air.rgb, air.a), 1.0);
}
