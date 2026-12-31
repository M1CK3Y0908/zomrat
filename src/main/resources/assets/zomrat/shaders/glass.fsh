#version 120
uniform sampler2D scene;
uniform sampler2D mask;
uniform vec2 inverseSize;
uniform float opacity;
uniform float sheetMask;

void main() {
    vec2 screenUV = gl_FragCoord.xy * inverseSize;
    vec4 shape = texture2D(mask, screenUV);
    // Window coverage lives in alpha, sheet coverage in red. The mask is cleared before
    // every surface, so a sheet must read red directly instead of multiplying by alpha.
    float coverage = mix(shape.a, shape.r, sheetMask);
    if (coverage <= 0.0) discard;
    gl_FragColor = vec4(texture2D(scene, screenUV).rgb, coverage * opacity);
}
