#version 120
uniform sampler2D scene;
uniform sampler2D mask;
uniform vec2 inverseSize;
uniform float opacity;
uniform float sheetMask;

void main() {
    vec2 screenUV = gl_FragCoord.xy * inverseSize;
    vec4 shape = texture2D(mask, screenUV);
    float coverage = shape.a * mix(1.0, shape.r, sheetMask);
    if (coverage <= 0.0) discard;
    gl_FragColor = vec4(texture2D(scene, screenUV).rgb, coverage * opacity);
}
