#version 150

in vec3 Position;

uniform mat4 Unseen; // clipe -> direcao no mundo

out vec3 ray;

void main() {
    gl_Position = vec4(Position.xy, 0.9999999, 1.0);
    vec4 far = Unseen * vec4(Position.xy, 1.0, 1.0);
    vec4 near = Unseen * vec4(Position.xy, -1.0, 1.0);
    ray = far.xyz / far.w - near.xyz / near.w;
}
