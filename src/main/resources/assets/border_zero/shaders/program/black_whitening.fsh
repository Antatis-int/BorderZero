#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);
    float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));

    gray = (gray - 0.5) * 1.35 + 0.5;
    gray *= 0.92;
    gray = clamp(gray, 0.0, 1.0);

    fragColor = vec4(vec3(gray), color.a);
}
