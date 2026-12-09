#version 120
uniform sampler2D scene;
uniform vec2 sampleStep;

void main() {
    vec2 uv = gl_TexCoord[0].st;
    vec2 diagonal = vec2(sampleStep.x, -sampleStep.y);
    vec3 corners = texture2D(scene, uv + sampleStep).rgb + texture2D(scene, uv - sampleStep).rgb
                 + texture2D(scene, uv + diagonal).rgb + texture2D(scene, uv - diagonal).rgb;
    gl_FragColor = vec4(texture2D(scene, uv).rgb * 0.5 + corners * 0.125, 1.0);
}
