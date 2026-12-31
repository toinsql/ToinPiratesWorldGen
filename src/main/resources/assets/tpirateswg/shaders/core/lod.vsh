#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal; // cor do salpico; o alfa de Color diz quanto dele ha

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Offset;
uniform vec3 Slab; // com shaderpack: os dois termos da profundidade do jogo e a distancia em que a vista comeca

out vec3 rel;
out vec4 tint;
out vec3 spot;
out vec3 cell;

void main() {
    rel = Position + Offset;
    tint = Color;
    spot = Normal;
    cell = Position + 0.01; // a face cai na divisa entre dois blocos: o empurrao escolhe um
    gl_Position = ProjMat * ModelViewMat * vec4(rel, 1.0);
    if (Slab.x > 0.0) {
        // A profundidade do jogo e reta e a nevoa do pacote e redonda: o limite acompanha a direcao do olhar.
        float far = length(rel), side = clamp(gl_Position.w / max(far, 0.01), 0.2, 1.0);
        gl_Position.z = gl_Position.w * (Slab.x - Slab.y / (Slab.z * side * mix(1.0, 1.08, clamp(far / 2400.0, 0.0, 1.0))));
    }
}
