#version 120
uniform sampler2D scene;
uniform vec2 sampleStep;

void main() {
    vec2 uv = gl_TexCoord[0].st;
    vec2 dx = vec2(sampleStep.x, 0.0);
    vec2 dy = vec2(0.0, sampleStep.y);
    vec3 axis = texture2D(scene, uv + 2.0 * dx).rgb + texture2D(scene, uv - 2.0 * dx).rgb
              + texture2D(scene, uv + 2.0 * dy).rgb + texture2D(scene, uv - 2.0 * dy).rgb;
    vec3 corners = texture2D(scene, uv + dx + dy).rgb + texture2D(scene, uv - dx - dy).rgb
                 + texture2D(scene, uv + dx - dy).rgb + texture2D(scene, uv - dx + dy).rgb;
    gl_FragColor = vec4((axis + 2.0 * corners) / 12.0, 1.0);
}
