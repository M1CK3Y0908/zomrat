#version 120

uniform sampler2D u_diffuse_sampler;
uniform sampler2D u_other_sampler;
uniform vec2 u_texel_size;
uniform vec2 u_direction;
uniform float u_radius;
uniform float u_kernel[128];

void main(void)
{
    vec2 uv = gl_TexCoord[0].st;

    if (u_direction.x == 0.0 && texture2D(u_other_sampler, uv).a > 0.0) {
        discard;
    }

    vec4 kernel = texture2D(u_diffuse_sampler, uv);
    vec4 pixel_color = kernel * u_kernel[0];
    pixel_color.rgb *= pixel_color.a;

    for (float f = 1.0; f <= u_radius; f += 1.0) {
        vec2 offset = (u_texel_size * u_direction) * f;
        vec4 left = texture2D(u_diffuse_sampler, uv - offset);
        vec4 right = texture2D(u_diffuse_sampler, uv + offset);

        left.rgb *= left.a;
        right.rgb *= right.a;

        pixel_color = pixel_color + (left + right) * u_kernel[int(f)];
    }

    if (pixel_color.a > 0.0) {
        pixel_color.rgb /= pixel_color.a;
    }

    gl_FragColor = pixel_color;
}
