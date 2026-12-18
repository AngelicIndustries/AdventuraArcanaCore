#version 120

varying vec2 offset;
varying float pulse;

void main() {
    offset = gl_MultiTexCoord0.xy * 2.0 - 1.0;
    vec4 center = gl_ModelViewMatrix * gl_Vertex;
    center.xy += offset * gl_Color.r;
    pulse = gl_Color.g;
    gl_Position = gl_ProjectionMatrix * center;
}
