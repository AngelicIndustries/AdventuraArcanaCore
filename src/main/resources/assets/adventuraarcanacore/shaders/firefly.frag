#version 120

varying vec2 offset;
varying float pulse;

void main() {
    float r2 = dot(offset, offset);
    // Widen the hot center to about one pixel in the distance to keep it from flickering.
    float pixel = min(fwidth(offset.x), 0.5);
    float width = 0.008 + 0.24 * pixel * pixel;
    float core = exp(-r2 / width) * sqrt(0.008 / width);
    float inner = exp(-23.0 * r2);
    float haze = exp(-4.4 * r2) * (1.0 - smoothstep(0.52, 1.0, r2));
    vec3 light = vec3(1.6, 1.9, 0.72) * core
               + vec3(0.29, 0.88, 0.035) * inner
               + vec3(0.022, 0.18, 0.018) * haze;
    gl_FragColor = vec4(light * pulse, 0.0);
}
